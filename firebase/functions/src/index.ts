import * as admin from "firebase-admin";
import { onCall, HttpsError } from "firebase-functions/v2/https";
import { defineSecret } from "firebase-functions/params";

admin.initializeApp();
const db = admin.firestore();
const geminiApiKey = defineSecret("GEMINI_API_KEY");

interface AskAssistantRequest {
  universityId?: string;
  question?: string;
  language?: string;
  history?: Array<{ sender: string; content: string }>;
}

interface GroundedSource {
  title: string;
  category: string;
  verifiedOfficial: boolean;
}

const SUPPORTED_LANGUAGES: Record<string, string> = {
  en: "English",
  te: "Telugu (తెలుగు)",
  hi: "Hindi (हिन्दी)",
};

/**
 * Simple sliding-window per-UID rate limiter stored in Firestore.
 * Limits each authenticated user to 20 AI requests per 10 minutes.
 */
async function enforceRateLimit(uid: string): Promise<void> {
  const now = Date.now();
  const windowMs = 10 * 60 * 1000;
  const maxRequests = 20;
  const ref = db.collection("_rateLimits").doc(`ai_${uid}`);

  await db.runTransaction(async (tx) => {
    const snap = await tx.get(ref);
    const data = snap.data() as { timestamps?: number[] } | undefined;
    const recent = (data?.timestamps ?? []).filter((ts) => now - ts < windowMs);
    if (recent.length >= maxRequests) {
      throw new HttpsError(
        "resource-exhausted",
        "Too many AI requests. Please wait a few minutes before asking again."
      );
    }
    recent.push(now);
    tx.set(ref, { timestamps: recent, updatedAt: now });
  });
}

function tokenizeQuery(text: string): string[] {
  return text
    .toLowerCase()
    .replace(/[^a-z0-9\u0C00-\u0C7F\u0900-\u097F\s]/g, " ")
    .split(/\s+/)
    .filter((w) => w.length >= 2)
    .slice(0, 12);
}

function scoreMatch(haystack: string, tokens: string[]): number {
  const lower = haystack.toLowerCase();
  return tokens.reduce((score, tok) => (lower.includes(tok) ? score + 1 : score), 0);
}

/**
 * Retrieval-grounded Gemini AI assistant strictly isolated by universityId.
 * Protected by Firebase Auth + App Check + per-user rate limit.
 */
export const askCampusAssistant = onCall(
  {
    secrets: [geminiApiKey],
    enforceAppCheck: true,
    region: "asia-south1",
    timeoutSeconds: 30,
  },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "Authentication is required to use the AI Assistant.");
    }

    const payload = (request.data ?? {}) as AskAssistantRequest;
    const universityId = (payload.universityId ?? "").trim();
    const question = (payload.question ?? "").trim();
    const languageCode = SUPPORTED_LANGUAGES[payload.language ?? "en"] ? (payload.language ?? "en") : "en";

    if (!universityId) {
      throw new HttpsError("invalid-argument", "universityId is required.");
    }
    if (question.length < 2 || question.length > 600) {
      throw new HttpsError("invalid-argument", "Question must be between 2 and 600 characters.");
    }

    // Tenant isolation check: if user has a bound universityId claim, enforce match
    const claimUni = request.auth.token.universityId as string | undefined;
    const role = (request.auth.token.role as string | undefined) ?? "student";
    if (role !== "super_admin" && claimUni && claimUni !== universityId) {
      throw new HttpsError("permission-denied", "Access to another university's AI assistant is forbidden.");
    }

    await enforceRateLimit(request.auth.uid);

    const tokens = tokenizeQuery(question);

    // Retrieve university-isolated context documents in parallel
    const [uniSnap, kbSnap, faqSnap, locSnap, eventSnap] = await Promise.all([
      db.collection("universities").doc(universityId).get(),
      db.collection("aiKnowledgeDocuments").where("universityId", "==", universityId).limit(40).get(),
      db.collection("faqs").where("universityId", "==", universityId).limit(40).get(),
      db.collection("campusLocations").where("universityId", "==", universityId).limit(40).get(),
      db.collection("events").where("universityId", "==", universityId).limit(20).get(),
    ]);

    if (!uniSnap.exists) {
      throw new HttpsError("not-found", "Selected university was not found.");
    }

    const uniName = (uniSnap.data()?.name as string | undefined) ?? universityId;
    const contextChunks: Array<{ score: number; text: string; source: GroundedSource }> = [];

    kbSnap.forEach((doc) => {
      const d = doc.data();
      const text = `[Official Doc: ${d.title ?? "Guide"}] ${d.content ?? ""}`;
      contextChunks.push({
        score: scoreMatch(text, tokens) + (d.isVerifiedOfficial ? 1 : 0),
        text,
        source: {
          title: String(d.title ?? "University Document"),
          category: String(d.category ?? "Official"),
          verifiedOfficial: Boolean(d.isVerifiedOfficial ?? true),
        },
      });
    });

    faqSnap.forEach((doc) => {
      const d = doc.data();
      const text = `[FAQ: ${d.question ?? ""}] ${d.answer ?? ""}`;
      contextChunks.push({
        score: scoreMatch(text, tokens),
        text,
        source: {
          title: String(d.sourceTitle ?? d.question ?? "Campus FAQ"),
          category: String(d.category ?? "FAQ"),
          verifiedOfficial: true,
        },
      });
    });

    locSnap.forEach((doc) => {
      const d = doc.data();
      const text = `[Campus Facility: ${d.name ?? ""} (${d.category ?? ""})] ${d.description ?? ""} | Hours: ${d.openingHours ?? "Not specified"} | Contact: ${d.contactPhone ?? "N/A"}`;
      contextChunks.push({
        score: scoreMatch(text, tokens),
        text,
        source: {
          title: String(d.name ?? "Campus Location"),
          category: "Campus Explorer",
          verifiedOfficial: true,
        },
      });
    });

    eventSnap.forEach((doc) => {
      const d = doc.data();
      const text = `[Event: ${d.title ?? ""}] Venue: ${d.venue ?? ""} | Organizer: ${d.organizer ?? ""} | ${d.description ?? ""}`;
      contextChunks.push({
        score: scoreMatch(text, tokens),
        text,
        source: {
          title: String(d.title ?? "Campus Event"),
          category: "Events",
          verifiedOfficial: true,
        },
      });
    });

    const topChunks = contextChunks
      .sort((a, b) => b.score - a.score)
      .filter((c) => c.score > 0)
      .slice(0, 6);

    const groundingContext =
      topChunks.length > 0
        ? topChunks.map((c, idx) => `(${idx + 1}) ${c.text}`).join("\n")
        : "No university-specific verified records matched this query.";

    const systemPrompt = [
      `You are the CampusStart AI Assistant for ${uniName}.`,
      `Respond in ${SUPPORTED_LANGUAGES[languageCode]}.`,
      "STRICT GROUNDING RULES:",
      "1. Use ONLY the Verified University Context below for university-specific facts (locations, timings, admission docs, portals, events, services).",
      "2. Never invent or guess exam dates, fees, admission deadlines, phone numbers, or official policies.",
      "3. Clearly distinguish 'Verified University Info' from 'General Suggestion' (if giving general study/campus advice).",
      "4. If the verified context does not contain the answer, explicitly state that official information for that question is not available in the university knowledge base and advise contacting the student support desk.",
      "",
      "VERIFIED UNIVERSITY CONTEXT:",
      groundingContext,
    ].join("\n");

    const recentHistory = (payload.history ?? [])
      .slice(-6)
      .map((m) => ({
        role: m.sender === "USER" ? "user" : "model",
        parts: [{ text: String(m.content ?? "").slice(0, 600) }],
      }));

    const apiKey = geminiApiKey.value();
    const geminiUrl = `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${apiKey}`;

    const response = await fetch(geminiUrl, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        systemInstruction: { parts: [{ text: systemPrompt }] },
        contents: [
          ...recentHistory,
          { role: "user", parts: [{ text: question }] },
        ],
        generationConfig: {
          temperature: 0.2,
          maxOutputTokens: 700,
        },
      }),
    });

    if (!response.ok) {
      throw new HttpsError("internal", "AI service temporarily unavailable. Please retry.");
    }

    const json = (await response.json()) as {
      candidates?: Array<{ content?: { parts?: Array<{ text?: string }> } }>;
    };
    const answerText =
      json.candidates?.[0]?.content?.parts?.[0]?.text?.trim() ??
      "Official information for this question is currently unavailable. Please contact student support.";

    return {
      answer: answerText,
      language: languageCode,
      isVerifiedGrounded: topChunks.length > 0,
      sources: topChunks.map((c) => c.source),
    };
  }
);

/**
 * Server-enforced RBAC role assignment (super_admin or university_admin within own tenant).
 */
export const setUserRole = onCall(
  { enforceAppCheck: true, region: "asia-south1" },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "Authentication required.");
    }
    const callerRole = request.auth.token.role as string | undefined;
    const callerUni = request.auth.token.universityId as string | undefined;

    const targetUid = String(request.data?.targetUid ?? "").trim();
    const targetRole = String(request.data?.role ?? "").trim();
    const targetUniId = String(request.data?.universityId ?? "").trim();
    const allowedRoles = ["student", "faculty", "university_admin", "super_admin"];

    if (!targetUid || !targetUniId || !allowedRoles.includes(targetRole)) {
      throw new HttpsError("invalid-argument", "Invalid targetUid, universityId, or role.");
    }

    if (callerRole === "super_admin") {
      // Super admin can assign any role across universities
    } else if (
      callerRole === "university_admin" &&
      callerUni === targetUniId &&
      (targetRole === "student" || targetRole === "faculty")
    ) {
      // University admin can assign student/faculty within their own university
    } else {
      throw new HttpsError("permission-denied", "Insufficient privileges to assign this role.");
    }

    await admin.auth().setCustomUserClaims(targetUid, {
      role: targetRole,
      universityId: targetUniId,
    });
    await db.collection("students").doc(targetUid).set(
      {
        role: targetRole,
        universityId: targetUniId,
        updatedAt: admin.firestore.FieldValue.serverTimestamp(),
      },
      { merge: true }
    );

    return { success: true, targetUid, role: targetRole, universityId: targetUniId };
  }
);

/**
 * Account deletion workflow compliant with Google Play user data deletion requirements.
 */
export const requestAccountDeletion = onCall(
  { enforceAppCheck: true, region: "asia-south1" },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "Authentication required.");
    }
    const uid = request.auth.uid;

    // Delete student profile & personal subcollections
    await db.recursiveDelete(db.collection("students").doc(uid));
    await db.recursiveDelete(db.collection("aiConversations").doc(uid));

    // Delete user storage uploads if any
    const bucket = admin.storage().bucket();
    await bucket.deleteFiles({ prefix: `users/${uid}/` }).catch(() => undefined);

    // Finally delete Firebase Auth record
    await admin.auth().deleteUser(uid);

    return { deleted: true, uid };
  }
);
