package com.example.nativeplantapp.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.nativeplantapp.data.local.PlantDatabase
import com.example.nativeplantapp.data.local.dao.PlantDao
import com.example.nativeplantapp.data.mappers.toEntity
import com.example.nativeplantapp.data.remote.PlantApi
import com.example.nativeplantapp.data.remote.PlantWsClient
import com.example.nativeplantapp.data.remote.PlantWsClientImpl
import com.example.nativeplantapp.data.repository.OfflineFirstPlantRepository
import com.example.nativeplantapp.domain.model.Plant
import com.example.nativeplantapp.domain.model.SyncStatus
import com.example.nativeplantapp.domain.repository.PlantRepository
import com.example.nativeplantapp.domain.usecase.AddPlantUseCase
import com.example.nativeplantapp.domain.usecase.DeletePlantUseCase
import com.example.nativeplantapp.domain.usecase.GetPlantsUseCase
import com.example.nativeplantapp.domain.usecase.UpdatePlantUseCase
import com.example.nativeplantapp.domain.usecase.GetPlantUseCase
import com.example.nativeplantapp.domain.usecase.ObserveSyncErrorsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDateTime
import javax.inject.Provider
import javax.inject.Qualifier
import javax.inject.Singleton

@Retention(AnnotationRetention.RUNTIME) @Qualifier
annotation class ApplicationScope
@Retention(AnnotationRetention.RUNTIME) @Qualifier annotation class DefaultDispatcher
@Retention(AnnotationRetention.RUNTIME) @Qualifier annotation class IoDispatcher
@Retention(AnnotationRetention.RUNTIME) @Qualifier annotation class MainDispatcher


@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val BASE_URL = "http://10.0.2.2:3000/api/"

    // --- Coroutine Dispatchers and Scopes ---
    @Provides @Singleton @DefaultDispatcher
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

    @Provides @Singleton @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides @Singleton @MainDispatcher
    fun provideMainDispatcher(): CoroutineDispatcher = Dispatchers.Main

    @Provides @ApplicationScope @Singleton
    fun provideApplicationScope(@DefaultDispatcher defaultDispatcher: CoroutineDispatcher): CoroutineScope =
        CoroutineScope(SupervisorJob() + defaultDispatcher)

    // ------------------------------------------------
    // API/Retrofit Providers
    // ------------------------------------------------

    @Provides @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides @Singleton
    fun providePlantApi(retrofit: Retrofit): PlantApi {
        return retrofit.create(PlantApi::class.java)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(/* optional interceptors */): OkHttpClient {
        return OkHttpClient.Builder().build()
    }

    @Provides
    @Singleton
    fun providePlantWsClient(client: OkHttpClient): PlantWsClient {
        // Hilt will inject the OkHttpClient provided above
        return PlantWsClientImpl(client)
    }



    @Provides @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): PlantDatabase {
        return Room.databaseBuilder(
            context,
            PlantDatabase::class.java,
            "plant_database"
        )
            .fallbackToDestructiveMigration(true)
            .build()
    }

    @Provides @Singleton
    fun providePlantDao(db: PlantDatabase): PlantDao = db.plantDao()

    // --- Repository and Use Cases ---
    @Provides
    @Singleton
    fun providePlantRepository(
        dao: PlantDao,
        api: PlantApi,
        wsClient: PlantWsClient,
        @ApplicationScope scope: CoroutineScope
    ): PlantRepository {
        return OfflineFirstPlantRepository(
            dao = dao,
            api = api,
            wsClient = wsClient,
            scope = scope
        )
    }

    @Provides
    @Singleton
    fun provideAddPlantUseCase(repo: PlantRepository) = AddPlantUseCase(repo)

    @Provides
    @Singleton
    fun provideUpdatePlantUseCase(repo: PlantRepository) = UpdatePlantUseCase(repo)

    @Provides
    @Singleton
    fun provideDeletePlantUseCase(repo: PlantRepository) = DeletePlantUseCase(repo)

    @Provides
    @Singleton
    fun provideGetPlantsUseCase(repo: PlantRepository) = GetPlantsUseCase(repo)

    @Provides
    @Singleton
    fun provideGetPlantUseCase(repo: PlantRepository) = GetPlantUseCase(repo)

    @Provides
    @Singleton
    fun provideObserveSyncErrorsUseCase(repo: PlantRepository) = ObserveSyncErrorsUseCase(repo)
}