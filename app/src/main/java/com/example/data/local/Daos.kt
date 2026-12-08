package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedProjectDao {
    @Query("SELECT * FROM saved_projects ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SavedProjectEntity>>

    @Query("SELECT * FROM saved_projects ORDER BY createdAt DESC")
    suspend fun getAllSnapshot(): List<SavedProjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(project: SavedProjectEntity): Long

    @Query("DELETE FROM saved_projects WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM saved_projects")
    suspend fun deleteAll()
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets ORDER BY updatedAt DESC")
    suspend fun getAllSnapshot(): List<BudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity): Long

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM budgets")
    suspend fun deleteAll()
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers ORDER BY createdAt DESC")
    suspend fun getAllSnapshot(): List<CustomerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: CustomerEntity): Long

    @Update
    suspend fun update(customer: CustomerEntity)

    @Query("DELETE FROM customers WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM customers")
    suspend fun deleteAll()
}

@Dao
interface GeneratedDocDao {
    @Query("SELECT * FROM generated_documents ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<GeneratedDocEntity>>

    @Query("SELECT * FROM generated_documents ORDER BY createdAt DESC")
    suspend fun getAllSnapshot(): List<GeneratedDocEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(doc: GeneratedDocEntity): Long

    @Query("DELETE FROM generated_documents WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM generated_documents")
    suspend fun deleteAll()
}

@Dao
interface AcademyProgressDao {
    @Query("SELECT * FROM academy_progress")
    fun observeAll(): Flow<List<AcademyProgressEntity>>

    @Query("SELECT * FROM academy_progress")
    suspend fun getAllSnapshot(): List<AcademyProgressEntity>

    @Query("SELECT * FROM academy_progress WHERE courseId = :courseId LIMIT 1")
    suspend fun getByCourseId(courseId: String): AcademyProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: AcademyProgressEntity)

    @Query("DELETE FROM academy_progress")
    suspend fun deleteAll()
}

@Dao
interface AiCacheDao {
    @Query("SELECT * FROM ai_cache WHERE promptHash = :hash LIMIT 1")
    suspend fun getByHash(hash: String): AiCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: AiCacheEntity)

    @Query("DELETE FROM ai_cache")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM ai_cache")
    fun observeCount(): Flow<Int>
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT 25")
    fun observeRecent(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ActivityLogEntity)

    @Query("DELETE FROM activity_logs")
    suspend fun clearAll()
}
