package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mock_tests")
data class MockTestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subject: String,
    val timestamp: Long,
    val score: Int,
    val totalQuestions: Int,
    val questionsJson: String,
    val weakSpotsJson: String
)

@Entity(tableName = "drawing_submissions")
data class DrawingSubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val prompt: String,
    val category: String,
    val promptFocus: String,
    val sketchBase64: String?,
    val feedbackText: String?,
    val score: Int?,
    val strongSpotsJson: String?,
    val weakSpotsJson: String?,
    val timestamp: Long
)

@Entity(tableName = "theory_summaries")
data class TheorySummaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val sourceName: String,
    val summaryText: String,
    val namesJson: String,
    val buildingsJson: String,
    val locationsJson: String,
    val category: String,
    val timestamp: Long
)
