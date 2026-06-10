package com.example.data.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface NataDao {
    // Mock Tests queries
    @Query("SELECT * FROM mock_tests ORDER BY timestamp DESC")
    fun getAllMockTestsFlow(): Flow<List<MockTestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockTest(test: MockTestEntity): Long

    @Query("DELETE FROM mock_tests WHERE id = :id")
    suspend fun deleteMockTestById(id: Long)

    @Query("DELETE FROM mock_tests")
    suspend fun deleteAllMockTests()

    // Drawing submissions queries
    @Query("SELECT * FROM drawing_submissions ORDER BY timestamp DESC")
    fun getAllDrawingsFlow(): Flow<List<DrawingSubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrawing(drawing: DrawingSubmissionEntity): Long

    @Query("DELETE FROM drawing_submissions WHERE id = :id")
    suspend fun deleteDrawingById(id: Long)

    @Query("DELETE FROM drawing_submissions")
    suspend fun deleteAllDrawings()

    // Theory summaries queries
    @Query("SELECT * FROM theory_summaries ORDER BY timestamp DESC")
    fun getAllTheorySummariesFlow(): Flow<List<TheorySummaryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTheorySummary(theory: TheorySummaryEntity): Long

    @Query("DELETE FROM theory_summaries WHERE id = :id")
    suspend fun deleteTheorySummaryById(id: Long)

    @Query("DELETE FROM theory_summaries")
    suspend fun deleteAllTheorySummaries()
}

@Database(
    entities = [
        MockTestEntity::class,
        DrawingSubmissionEntity::class,
        TheorySummaryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NataDatabase : RoomDatabase() {
    abstract fun nataDao(): NataDao

    companion object {
        @Volatile
        private var INSTANCE: NataDatabase? = null

        fun getDatabase(context: Context): NataDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NataDatabase::class.java,
                    "nata_prep_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
