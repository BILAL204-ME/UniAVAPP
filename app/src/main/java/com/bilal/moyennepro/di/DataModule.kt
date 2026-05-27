package com.bilal.moyennepro.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.bilal.moyennepro.data.local.AppDatabase
import com.bilal.moyennepro.data.local.dao.GradeDao
import com.bilal.moyennepro.data.local.dao.ModuleDao
import com.bilal.moyennepro.data.seed.ModuleSeedData
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    private const val DB_NAME = "moyennepro.db"

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        appScope: CoroutineScope,
    ): AppDatabase {
        lateinit var database: AppDatabase

        val seedCallback = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                seedData(appScope, database)
            }

            override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
                super.onDestructiveMigration(db)
                seedData(appScope, database)
            }
        }

        database = Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
            .addCallback(seedCallback)
            .fallbackToDestructiveMigration()
            .build()

        return database
    }

    private fun seedData(scope: CoroutineScope, database: AppDatabase) {
        scope.launch {
            if (database.moduleDao().count() == 0) {
                database.moduleDao().upsertAll(ModuleSeedData.getModules())
            }
        }
    }

    @Provides
    fun provideModuleDao(db: AppDatabase): ModuleDao = db.moduleDao()

    @Provides
    fun provideGradeDao(db: AppDatabase): GradeDao = db.gradeDao()
}

