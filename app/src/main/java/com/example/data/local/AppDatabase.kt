package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SavedProjectEntity::class,
        BudgetEntity::class,
        CustomerEntity::class,
        GeneratedDocEntity::class,
        AcademyProgressEntity::class,
        AiCacheEntity::class,
        ActivityLogEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedProjectDao(): SavedProjectDao
    abstract fun budgetDao(): BudgetDao
    abstract fun customerDao(): CustomerDao
    abstract fun generatedDocDao(): GeneratedDocDao
    abstract fun academyProgressDao(): AcademyProgressDao
    abstract fun aiCacheDao(): AiCacheDao
    abstract fun activityLogDao(): ActivityLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "three_es_events_super_ai.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
