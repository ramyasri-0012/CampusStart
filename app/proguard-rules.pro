# CampusStart 2.0 ProGuard / R8 Rules
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.android.demo.campusstart.navigation.**$$serializer { *; }
-keepclassmembers class com.android.demo.campusstart.navigation.** { *** Companion; }
-keepclasseswithmembers class com.android.demo.campusstart.navigation.** { kotlinx.serialization.KSerializer serializer(...); }
