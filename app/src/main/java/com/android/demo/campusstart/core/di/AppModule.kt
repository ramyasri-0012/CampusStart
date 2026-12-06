package com.android.demo.campusstart.core.di

import android.content.Context
import com.android.demo.campusstart.core.common.DefaultDispatcherProvider
import com.android.demo.campusstart.core.common.DispatcherProvider
import com.android.demo.campusstart.core.network.AndroidConnectivityObserver
import com.android.demo.campusstart.core.network.ConnectivityObserver
import com.android.demo.campusstart.data.local.CampusDao
import com.android.demo.campusstart.data.local.CampusDatabase
import com.android.demo.campusstart.data.local.dao.MultiCampusDao
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.storage.FirebaseStorage
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Wraps optional Firebase SDK instances so the app runs cleanly in local Demo Mode
 * even when google-services.json has not yet been provisioned.
 */
@Singleton
class FirebaseClientProvider(
    @param:ApplicationContext private val context: Context
) {
    val isConfigured: Boolean
        get() = FirebaseApp.getApps(context).isNotEmpty()

    val auth: FirebaseAuth?
        get() = if (isConfigured) FirebaseAuth.getInstance() else null

    val firestore: FirebaseFirestore?
        get() = if (isConfigured) FirebaseFirestore.getInstance() else null

    val storage: FirebaseStorage?
        get() = if (isConfigured) FirebaseStorage.getInstance() else null

    val functions: FirebaseFunctions?
        get() = if (isConfigured) FirebaseFunctions.getInstance("asia-south1") else null
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideCampusDatabase(
        @ApplicationContext context: Context
    ): CampusDatabase = CampusDatabase.getDatabase(context)

    @Provides
    fun provideCampusDao(database: CampusDatabase): CampusDao = database.campusDao()

    @Provides
    fun provideMultiCampusDao(database: CampusDatabase): MultiCampusDao = database.multiCampusDao()

    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider()

    @Provides
    @Singleton
    fun provideFirebaseClientProvider(
        @ApplicationContext context: Context
    ): FirebaseClientProvider = FirebaseClientProvider(context)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkBindingModule {

    @Binds
    @Singleton
    abstract fun bindConnectivityObserver(
        impl: AndroidConnectivityObserver
    ): ConnectivityObserver
}
