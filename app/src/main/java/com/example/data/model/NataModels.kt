package com.example.data.model

import java.io.Serializable

data class MockQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val category: String,
    val explanation: String,
    val correctNumericalAnswer: String? = null
) : Serializable

data class MockTestSession(
    val id: Long = 0L,
    val subject: String,
    val timestamp: Long = System.currentTimeMillis(),
    val score: Int,
    val totalQuestions: Int,
    val questionsJson: String, // Store questions list as JSON string
    val weakSpotsJson: String  // Store weak spots analyzed as JSON string or key-value map
) : Serializable

data class DrawingSubmission(
    val id: Long = 0L,
    val prompt: String,
    val category: String,
    val promptFocus: String,
    val sketchBase64: String?, // String representations of drawn strokes or simulated sketch
    val feedbackText: String?,
    val score: Int?,
    val strongSpotsJson: String?,
    val weakSpotsJson: String?,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

data class TheorySummary(
    val id: Long = 0L,
    val title: String,
    val sourceName: String,
    val summaryText: String,
    val namesJson: String,      // JSON string of prominent architects / names
    val buildingsJson: String,  // JSON string of highlighted buildings / monuments
    val locationsJson: String,  // JSON string of countries / locations
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

data class DiagnosticNote(
    val id: String = java.util.UUID.randomUUID().toString(),
    val questionText: String,
    val userAnswer: String,
    val correctAnswer: String,
    val category: String,
    val conceptTitle: String,
    val explanationText: String,
    val pulledContextSource: String,
    val pulledContextSnippet: String,
    val essentialTakeaway: String
) : Serializable
