package com.example.data.repository

import com.example.data.database.NataDao
import com.example.data.database.MockTestEntity
import com.example.data.database.DrawingSubmissionEntity
import com.example.data.database.TheorySummaryEntity
import kotlinx.coroutines.flow.Flow

class NataRepository(private val nataDao: NataDao) {

    // Mock Tests
    val allMockTestsFlow: Flow<List<MockTestEntity>> = nataDao.getAllMockTestsFlow()

    suspend fun insertMockTest(test: MockTestEntity): Long {
        return nataDao.insertMockTest(test)
    }

    suspend fun deleteMockTestById(id: Long) {
        nataDao.deleteMockTestById(id)
    }

    suspend fun deleteAllMockTests() {
        nataDao.deleteAllMockTests()
    }

    // Drawings
    val allDrawingsFlow: Flow<List<DrawingSubmissionEntity>> = nataDao.getAllDrawingsFlow()

    suspend fun insertDrawing(drawing: DrawingSubmissionEntity): Long {
        return nataDao.insertDrawing(drawing)
    }

    suspend fun deleteDrawingById(id: Long) {
        nataDao.deleteDrawingById(id)
    }

    suspend fun deleteAllDrawings() {
        nataDao.deleteAllDrawings()
    }

    // Theory Summaries
    val allTheorySummariesFlow: Flow<List<TheorySummaryEntity>> = nataDao.getAllTheorySummariesFlow()

    suspend fun insertTheorySummary(theory: TheorySummaryEntity): Long {
        return nataDao.insertTheorySummary(theory)
    }

    suspend fun deleteTheorySummaryById(id: Long) {
        nataDao.deleteTheorySummaryById(id)
    }

    suspend fun deleteAllTheorySummaries() {
        nataDao.deleteAllTheorySummaries()
    }
}
