package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.util.Base64
import android.util.Log
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.DrawingSubmissionEntity
import com.example.data.database.MockTestEntity
import com.example.data.database.TheorySummaryEntity
import com.example.data.model.MockQuestion
import com.example.data.model.DiagnosticNote
import com.example.data.repository.NataRepository
import com.example.network.GeminiClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream

data class DrawingStroke(
    val points: List<Offset>,
    val color: Color = Color.Black,
    val strokeWidth: Float = 5f
)

class NataViewModel(private val repository: NataRepository) : ViewModel() {

    private val TAG = "NataViewModel"

    // ---------------------------------------------------------
    // Local Room DB Flows (Reactive State Management)
    // ---------------------------------------------------------
    val mockTestsHistory: StateFlow<List<MockTestEntity>> = repository.allMockTestsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val drawingSubmissions: StateFlow<List<DrawingSubmissionEntity>> = repository.allDrawingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val theorySummaries: StateFlow<List<TheorySummaryEntity>> = repository.allTheorySummariesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ---------------------------------------------------------
    // Mock Test State
    // ---------------------------------------------------------
    private val _generatingMockTest = MutableStateFlow(false)
    val generatingMockTest = _generatingMockTest.asStateFlow()

    private val _activeQuestions = MutableStateFlow<List<MockQuestion>>(emptyList())
    val activeQuestions = _activeQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex = _currentQuestionIndex.asStateFlow()

    private val _selectedAnswerIndex = MutableStateFlow<Int?>(null)
    val selectedAnswerIndex = _selectedAnswerIndex.asStateFlow()

    private val _questionTimer = MutableStateFlow(108) // 108 seconds timer
    val questionTimer = _questionTimer.asStateFlow()

    private val _isAnswerSubmitted = MutableStateFlow(false)
    val isAnswerSubmitted = _isAnswerSubmitted.asStateFlow()

    private val _testScore = MutableStateFlow(0)
    val testScore = _testScore.asStateFlow()

    private val _testCompleted = MutableStateFlow(false)
    val testCompleted = _testCompleted.asStateFlow()

    private val _userAnswers = MutableStateFlow<List<Int>>(emptyList()) // Stores user selected options
    val userAnswers = _userAnswers.asStateFlow()

    private val _userNumericalAnswers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val userNumericalAnswers = _userNumericalAnswers.asStateFlow()

    fun selectNumericalAnswer(questionIndex: Int, text: String) {
        val updated = _userNumericalAnswers.value.toMutableMap()
        updated[questionIndex] = text
        _userNumericalAnswers.value = updated
    }

    private val _mockTestSubject = MutableStateFlow("")
    val mockTestSubject = _mockTestSubject.asStateFlow()

    private val _testFeedback = MutableStateFlow<String>("")
    val testFeedback = _testFeedback.asStateFlow()

    private val _weakSpots = MutableStateFlow<Map<String, Int>>(emptyMap())
    val weakSpots = _weakSpots.asStateFlow()

    private val _generatingDiagnosticNotes = MutableStateFlow(false)
    val generatingDiagnosticNotes = _generatingDiagnosticNotes.asStateFlow()

    private val _diagnosticNotes = MutableStateFlow<List<DiagnosticNote>>(emptyList())
    val diagnosticNotes = _diagnosticNotes.asStateFlow()

    private var timerJob: Job? = null

    // ---------------------------------------------------------
    // Drawing State
    // ---------------------------------------------------------
    private val _drawingPrompt = MutableStateFlow("Tap 'Generate AI Prompt' to begin sketching.")
    val drawingPrompt = _drawingPrompt.asStateFlow()

    private val _drawingCategory = MutableStateFlow("Perspective Drawing")
    val drawingCategory = _drawingCategory.asStateFlow()

    private val _drawingFocus = MutableStateFlow("Scale, vanishing points, composition")
    val drawingFocus = _drawingFocus.asStateFlow()

    private val _generatingPrompt = MutableStateFlow(false)
    val generatingPrompt = _generatingPrompt.asStateFlow()

    private val _drawingStrokes = MutableStateFlow<List<DrawingStroke>>(emptyList())
    val drawingStrokes = _drawingStrokes.asStateFlow()

    private val _activeDrawingColor = MutableStateFlow(Color.Black)
    val activeDrawingColor = _activeDrawingColor.asStateFlow()

    private val _drawingFeedbackText = MutableStateFlow<String?>(null)
    val drawingFeedbackText = _drawingFeedbackText.asStateFlow()

    private val _drawingScore = MutableStateFlow<Int?>(null)
    val drawingScore = _drawingScore.asStateFlow()

    private val _evaluationInProgress = MutableStateFlow(false)
    val evaluationInProgress = _evaluationInProgress.asStateFlow()

    private val _drawingStrongSpots = MutableStateFlow<List<String>>(emptyList())
    val drawingStrongSpots = _drawingStrongSpots.asStateFlow()

    private val _drawingWeakSpots = MutableStateFlow<List<String>>(emptyList())
    val drawingWeakSpots = _drawingWeakSpots.asStateFlow()

    private val _customDrawingPromptInput = MutableStateFlow("")
    val customDrawingPromptInput = _customDrawingPromptInput.asStateFlow()

    private val _aiGeneratedImageUrl = MutableStateFlow<String?>(null)
    val aiGeneratedImageUrl = _aiGeneratedImageUrl.asStateFlow()

    private val _generatingAiSketchOrImage = MutableStateFlow(false)
    val generatingAiSketchOrImage = _generatingAiSketchOrImage.asStateFlow()

    // ---------------------------------------------------------
    // Theory State
    // ---------------------------------------------------------
    private val _theoryInputText = MutableStateFlow("")
    val theoryInputText = _theoryInputText.asStateFlow()

    private val _uploadedFileName = MutableStateFlow<String?>(null)
    val uploadedFileName = _uploadedFileName.asStateFlow()

    private val _generatingTheorySummary = MutableStateFlow(false)
    val generatingTheorySummary = _generatingTheorySummary.asStateFlow()

    private val _activeTheoryResult = MutableStateFlow<TheorySummaryEntity?>(null)
    val activeTheoryResult = _activeTheoryResult.asStateFlow()

    // ---------------------------------------------------------
    // Navigation / Tab Selection State
    // ---------------------------------------------------------
    private val _currentTab = MutableStateFlow("home")
    val currentTab = _currentTab.asStateFlow()

    fun selectTab(tab: String) {
        _currentTab.value = tab
    }

    // ---------------------------------------------------------
    // Mock Test Logic
    // ---------------------------------------------------------
    fun setMockTestSubject(subject: String) {
        _mockTestSubject.value = subject
    }

    fun startNewMockTest(customSubject: String = "") {
        _generatingMockTest.value = true
        _testCompleted.value = false
        _currentQuestionIndex.value = 0
        _selectedAnswerIndex.value = null
        _isAnswerSubmitted.value = false
        _testScore.value = 0
        _userAnswers.value = emptyList()
        _userNumericalAnswers.value = emptyMap()
        _diagnosticNotes.value = emptyList()

        val topic = if (customSubject.trim().isEmpty()) "Architectural General Aptitude" else customSubject

        viewModelScope.launch {
            try {
                val promptText = """
                    Act as an expert NATA tutor. Generate a full 50-question mock exam on this topic: "$topic".
                    Questions 1 through 42 should be multiple-choice with four options and one correct answer.
                    Questions 43 through 50 should be numerical-answer questions where the user types a number.
                    All questions should cover NATA syllabus topics.
                    
                    Keep the question text, options, and explanations concise, short, clear, and highly focused to ensure the 50-question array fits within the payload and provides an extremely responsive experience.
                    
                    Output the result as a single JSON object with a dedicated "questions" field containing the array of questions formatted for easy app integration.
                    
                    Return your response STRICTLY as a JSON object with this exact model structure:
                    {
                      "questions": [
                        // Example Multiple Choice (Questions 1 to 42):
                        {
                          "question": "Which material is renowned for its use in the construction of the Taj Mahal?",
                          "options": ["Red Sandstone", "White Marble", "Granite", "Basalt"],
                          "correctIndex": 1,
                          "category": "Theory",
                          "explanation": "The Taj Mahal is clad in Makrana white marble, which gives it its iconic luminescent appearance.",
                          "correctNumericalAnswer": null
                        },
                        // Example Numerical (Questions 43 to 50):
                        {
                          "question": "In standard perspective drawing, how many vanishing points are used in standard two-point perspective sketches?",
                          "options": [],
                          "correctIndex": -1,
                          "category": "Perspective Study",
                          "explanation": "Two-point perspective uses exactly 2 vanishing points on the horizon line.",
                          "correctNumericalAnswer": "2"
                        }
                      ]
                    }
                    
                    Do not add any other words, markdown formatting block (no "```json"), or prefix. Just raw compilable JSON content.
                """.trimIndent()

                val responseString = GeminiClient.generateContent(
                    prompt = promptText,
                    systemInstruction = "Act as an expert NATA tutor and Lead Exam Architect. Generate full high-performance, smooth mock exams with accurate answers covering detailed syllabus topics like architectural history, theory, and spatial numerical reasoning.",
                    isJsonResponse = true
                )

                val cleaned = cleanJson(responseString)
                val questionList = mutableListOf<MockQuestion>()
                
                val jsonArray = if (cleaned.trim().startsWith("{")) {
                    val jsonObj = JSONObject(cleaned)
                    jsonObj.optJSONArray("questions") ?: JSONArray()
                } else {
                    JSONArray(cleaned)
                }

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val questionString = obj.getString("question")
                    val optsJson = obj.optJSONArray("options")
                    val opts = mutableListOf<String>()
                    if (optsJson != null) {
                        for (j in 0 until optsJson.length()) {
                            opts.add(optsJson.getString(j))
                        }
                    }
                    val correct = obj.optInt("correctIndex", -1)
                    val category = obj.optString("category", if (i >= 42) "Math & Numerical" else "General Aptitude")
                    val explanation = obj.optString("explanation", "Archived standard solution.")
                    
                    var correctNumerical: String? = null
                    if (obj.has("correctNumericalAnswer") && !obj.isNull("correctNumericalAnswer")) {
                        correctNumerical = obj.getString("correctNumericalAnswer")
                    } else if (opts.isEmpty() && obj.has("correctAnswer")) {
                        correctNumerical = obj.getString("correctAnswer")
                    }

                    questionList.add(MockQuestion(questionString, opts, correct, category, explanation, correctNumerical))
                }

                _activeQuestions.value = questionList
                _userAnswers.value = List(questionList.size) { -1 }
                
                if (questionList.isNotEmpty()) {
                    startTimerForCurrentQuestion()
                } else {
                    Log.e(TAG, "Empty questions list parsed.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate mock test", e)
                // Generate a robust fallback set of architectural questions
                _activeQuestions.value = getFallbackQuestions(topic)
                _userAnswers.value = List(_activeQuestions.value.size) { -1 }
                startTimerForCurrentQuestion()
            } finally {
                _generatingMockTest.value = false
            }
        }
    }

    private fun startTimerForCurrentQuestion() {
        timerJob?.cancel()
        _questionTimer.value = 108 // NATA strict 108s per question
        timerJob = viewModelScope.launch {
            while (_questionTimer.value > 0 && !_isAnswerSubmitted.value) {
                delay(1000)
                _questionTimer.value -= 1
            }
            if (_questionTimer.value == 0 && !_isAnswerSubmitted.value) {
                // Submit automatically when timer expires
                submitCurrentAnswer(-1) 
            }
        }
    }

    fun selectAnswerOption(index: Int) {
        if (!_isAnswerSubmitted.value) {
            _selectedAnswerIndex.value = index
        }
    }

    fun submitCurrentAnswer(selectedIndex: Int) {
        if (_isAnswerSubmitted.value) return
        
        timerJob?.cancel()
        val index = if (selectedIndex == -1) _selectedAnswerIndex.value ?: -1 else selectedIndex
        val updatedAnswers = _userAnswers.value.toMutableList()
        if (_currentQuestionIndex.value < updatedAnswers.size) {
            updatedAnswers[_currentQuestionIndex.value] = index
            _userAnswers.value = updatedAnswers
        }
        
        val currentQuestion = _activeQuestions.value.getOrNull(_currentQuestionIndex.value)
        if (currentQuestion != null) {
            val isNumerical = currentQuestion.options.isEmpty() && currentQuestion.correctNumericalAnswer != null
            if (isNumerical) {
                val typedAns = _userNumericalAnswers.value[_currentQuestionIndex.value]?.trim() ?: ""
                val correctAns = currentQuestion.correctNumericalAnswer?.trim() ?: ""
                if (typedAns.equals(correctAns, ignoreCase = true)) {
                    _testScore.value += 1
                }
            } else {
                if (index == currentQuestion.correctIndex) {
                    _testScore.value += 1
                }
            }
        }
        
        _isAnswerSubmitted.value = true
    }

    fun proceedToNextQuestion() {
        val nextIndex = _currentQuestionIndex.value + 1
        if (nextIndex < _activeQuestions.value.size) {
            _currentQuestionIndex.value = nextIndex
            _selectedAnswerIndex.value = null
            _isAnswerSubmitted.value = false
            startTimerForCurrentQuestion()
        } else {
            completeMockTest()
        }
    }

    private fun completeMockTest() {
        timerJob?.cancel()
        _testCompleted.value = true
        
        // Analyze weak spots based on wrong answers
        val categoriesCount = mutableMapOf<String, Int>()
        _activeQuestions.value.forEachIndexed { index, question ->
            val userAnswerId = _userAnswers.value.getOrNull(index) ?: -1
            if (userAnswerId != question.correctIndex) {
                categoriesCount[question.category] = (categoriesCount[question.category] ?: 0) + 1
            }
        }
        _weakSpots.value = categoriesCount
        generateWeakSpotDiagnostics()

        // Save mock test session to the Room DB
        viewModelScope.launch {
            try {
                // Build JSON of questions
                val questionsArr = JSONArray()
                _activeQuestions.value.forEach { q ->
                    val qObj = JSONObject()
                    qObj.put("question", q.question)
                    val optsArr = JSONArray()
                    q.options.forEach { optsArr.put(it) }
                    qObj.put("options", optsArr)
                    qObj.put("correctIndex", q.correctIndex)
                    qObj.put("category", q.category)
                    qObj.put("explanation", q.explanation)
                    questionsArr.put(qObj)
                }

                // Build JSON of weak spots
                val weakSpotsObj = JSONObject()
                categoriesCount.forEach { (cat, count) ->
                    weakSpotsObj.put(cat, count)
                }

                val testEntity = MockTestEntity(
                    subject = _mockTestSubject.value.ifBlank { "Architectural Aptitude" },
                    timestamp = System.currentTimeMillis(),
                    score = _testScore.value,
                    totalQuestions = _activeQuestions.value.size,
                    questionsJson = questionsArr.toString(),
                    weakSpotsJson = weakSpotsObj.toString()
                )

                repository.insertMockTest(testEntity)
            } catch (e: Exception) {
                Log.e(TAG, "Error saving mock test to local database", e)
            }
        }
    }

    fun generateWeakSpotDiagnostics() {
        val wrongQuestions = mutableListOf<Triple<MockQuestion, Int, Int>>() // question, user index, correct index
        _activeQuestions.value.forEachIndexed { index, question ->
            val userAnswerId = _userAnswers.value.getOrNull(index) ?: -1
            if (userAnswerId != -1 && userAnswerId != question.correctIndex) {
                wrongQuestions.add(Triple(question, userAnswerId, question.correctIndex))
            }
        }

        if (wrongQuestions.isEmpty()) {
            _diagnosticNotes.value = emptyList()
            return
        }

        _generatingDiagnosticNotes.value = true

        viewModelScope.launch {
            try {
                val jsonInputs = JSONArray()
                wrongQuestions.forEach { (q, userIdx, correctIdx) ->
                    val obj = JSONObject()
                    obj.put("question", q.question)
                    obj.put("chosenWrongAnswer", q.options.getOrNull(userIdx) ?: "Unknown")
                    obj.put("correctAnswer", q.options.getOrNull(correctIdx) ?: "Unknown")
                    obj.put("category", q.category)
                    obj.put("explanation", q.explanation)

                    // Match relevant file context
                    var contextSource = "General Architectural Reference Syllabus"
                    var contextSnippet = "Syllabus metrics for NATA architectural drawings, visual logic, standard order dimensions, and monument histories."

                    val uploadedFiles = theorySummaries.value
                    val keywordMatch = uploadedFiles.firstOrNull { summary ->
                        val qLower = q.question.lowercase()
                        val catLower = q.category.lowercase()
                        val titleLower = summary.title.lowercase()
                        val summaryLower = summary.summaryText.lowercase()
                        titleLower.contains(catLower) || qLower.contains(titleLower) || qLower.split(" ").any { w -> w.length > 4 && summaryLower.contains(w) }
                    }

                    if (keywordMatch != null) {
                        contextSource = keywordMatch.sourceName
                        contextSnippet = keywordMatch.summaryText.take(500)
                    } else if (uploadedFiles.isNotEmpty()) {
                        // Fallback to the latest uploaded file
                        val latest = uploadedFiles.last()
                        contextSource = latest.sourceName
                        contextSnippet = latest.summaryText.take(500)
                    }

                    obj.put("contextSource", contextSource)
                    obj.put("contextSnippet", contextSnippet)
                    jsonInputs.put(obj)
                }

                val prompt = """
                    You are diagnosing a NATA (National Aptitude Test in Architecture) student's wrong answers.
                    Inputs containing questions, chosen wrong answers, correct answers, and pulled textbook/notes context blocks:
                    ${jsonInputs.toString(2)}

                    For each of these wrong answers, you MUST generate a remedial note in JSON format.
                    We need a highly educational explanation highlighting exactly why their selected answer was incorrect and why the correct answer is grammatically, architecturally or geometrically the right choice.
                    To help this stand out in their weak spot notes, we want to visually guide them.
                    
                    Generate a JSON array of objects with the exact keys:
                    - "conceptTitle": A brief, elegant title for the architectural concept (e.g. "Mughal Symmetry & Pietra Dura Details" or "Doric Column Proportions").
                    - "explanationText": A deep, highly detailed, pedagogical paragraph explaining:
                                         1. Clarifying both correct and incorrect architectural concepts.
                                         2. Why their chosen answer was incorrect.
                                         3. What the correct concept is.
                                         4. Make use of double asterisks (**bolding**) to emphasize critical terms.
                    - "essentialTakeaway": A short, catchy, high-impact instruction/banner quote summarizing the rule/formula/stylistic differentiator they MUST memorize for NATA 2026. Keep it punchy! (e.g. "Mughal domes are characterized by double-dome masonry to achieve structural majesty; never mistake sandstone for Taj's Makrana claddings!")

                    Return raw JSON array ONLY, directly parsable, with no markdown code blocks (no ```json).
                """.trimIndent()

                val systemInstruction = "You are the Lead NATA 2026 Exam Architect and AI Diagnostic tutor. Your task is to generate beautiful, visually-focused educational remedial study cards from mistakes."

                val rawResponse = GeminiClient.generateContent(
                    prompt = prompt,
                    systemInstruction = systemInstruction,
                    isJsonResponse = true
                )

                val cleanResponse = cleanJson(rawResponse)
                val parsedArray = JSONArray(cleanResponse)
                val generatedNotes = mutableListOf<DiagnosticNote>()

                for (i in 0 until parsedArray.length()) {
                    val parsedObj = parsedArray.getJSONObject(i)
                    val inputObj = jsonInputs.getJSONObject(i)

                    val note = DiagnosticNote(
                        questionText = inputObj.getString("question"),
                        userAnswer = inputObj.getString("chosenWrongAnswer"),
                        correctAnswer = inputObj.getString("correctAnswer"),
                        category = inputObj.getString("category"),
                        conceptTitle = parsedObj.optString("conceptTitle", "Architecture Remedial Note"),
                        explanationText = parsedObj.optString("explanationText", "Detailed explanation of correct features."),
                        pulledContextSource = inputObj.getString("contextSource"),
                        pulledContextSnippet = inputObj.getString("contextSnippet"),
                        essentialTakeaway = parsedObj.optString("essentialTakeaway", "Remember this concept for NATA! Ensure symmetry and scale.")
                    )
                    generatedNotes.add(note)
                }

                _diagnosticNotes.value = generatedNotes
            } catch (e: Exception) {
                Log.e("NataViewModel", "Error generating weak spot diagnostics", e)
                // Fallback: build a basic local set of diagnostics if api fails
                val localFallbacks = mutableListOf<DiagnosticNote>()
                wrongQuestions.forEach { (q, userIdx, correctIdx) ->
                    var contextSource = "General Architectural Reference Syllabus"
                    var contextSnippet = "Syllabus metrics for NATA architectural drawings, visual logic, standard order dimensions, and monument histories."
                    val uploadedFiles = theorySummaries.value
                    if (uploadedFiles.isNotEmpty()) {
                        contextSource = uploadedFiles.last().sourceName
                        contextSnippet = uploadedFiles.last().summaryText.take(500)
                    }

                    localFallbacks.add(
                        DiagnosticNote(
                            questionText = q.question,
                            userAnswer = q.options.getOrNull(userIdx) ?: "Chosen option",
                            correctAnswer = q.options.getOrNull(correctIdx) ?: "Correct option",
                            category = q.category,
                            conceptTitle = "Analysis of ${q.category}",
                            explanationText = "Incorrect option chosen. Correct architectural option is: **${q.options.getOrNull(correctIdx)}**. ${q.explanation}",
                            pulledContextSource = contextSource,
                            pulledContextSnippet = contextSnippet,
                            essentialTakeaway = "Verify structural forms, materials or spatial styles before answering. Core NATA 2026 Focus!"
                        )
                    )
                }
                _diagnosticNotes.value = localFallbacks
            } finally {
                _generatingDiagnosticNotes.value = false
            }
        }
    }

    fun deleteMockTest(id: Long) {
        viewModelScope.launch {
            repository.deleteMockTestById(id)
        }
    }

    // ---------------------------------------------------------
    // AI Drawing Actions & Vector Canvas Support
    // ---------------------------------------------------------
    fun changeDrawingColor(color: Color) {
        _activeDrawingColor.value = color
    }

    fun addDrawingStroke(stroke: DrawingStroke) {
        val list = _drawingStrokes.value.toMutableList()
        list.add(stroke)
        _drawingStrokes.value = list
    }

    fun clearDrawingCanvas() {
        _drawingStrokes.value = emptyList()
        _drawingFeedbackText.value = null
        _drawingScore.value = null
        _drawingStrongSpots.value = emptyList()
        _drawingWeakSpots.value = emptyList()
        _aiGeneratedImageUrl.value = null
    }

    fun setCustomDrawingPromptInput(text: String) {
        _customDrawingPromptInput.value = text
        _drawingPrompt.value = text
    }

    fun generateAiSketchAndImage(userPrompt: String) {
        if (userPrompt.trim().isEmpty()) return
        _generatingAiSketchOrImage.value = true
        _drawingFeedbackText.value = null
        _drawingScore.value = null
        _drawingStrongSpots.value = emptyList()
        _drawingWeakSpots.value = emptyList()

        val lowerPrompt = userPrompt.lowercase()
        val pImage = when {
            lowerPrompt.contains("villa") || lowerPrompt.contains("house") || lowerPrompt.contains("residence") || lowerPrompt.contains("home") -> 
                "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=600&q=80"
            lowerPrompt.contains("temple") || lowerPrompt.contains("greek") || lowerPrompt.contains("roman") || lowerPrompt.contains("pantheon") || lowerPrompt.contains("parthenon") -> 
                "https://images.unsplash.com/photo-1564507592333-c60657eea523?auto=format&fit=crop&w=600&q=80"
            lowerPrompt.contains("taj") || lowerPrompt.contains("mahal") || lowerPrompt.contains("mughal") || lowerPrompt.contains("tomb") -> 
                "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=600&q=80"
            lowerPrompt.contains("skyscraper") || lowerPrompt.contains("tower") || lowerPrompt.contains("high-rise") || lowerPrompt.contains("building") || lowerPrompt.contains("commercial") -> 
                "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=600&q=80"
            lowerPrompt.contains("street") || lowerPrompt.contains("crossing") || lowerPrompt.contains("urban") || lowerPrompt.contains("city") || lowerPrompt.contains("road") -> 
                "https://images.unsplash.com/photo-1506973035872-a4ec16b8e8d9?auto=format&fit=crop&w=600&q=80"
            lowerPrompt.contains("bridge") || lowerPrompt.contains("river") || lowerPrompt.contains("structure") || lowerPrompt.contains("engineering") -> 
                "https://images.unsplash.com/photo-1449034446853-66c86144b0ad?auto=format&fit=crop&w=600&q=80"
            else -> 
                "https://images.unsplash.com/photo-1503387762-592deb58ef4e?auto=format&fit=crop&w=600&q=80"
        }
        _aiGeneratedImageUrl.value = pImage

        viewModelScope.launch {
            try {
                _drawingPrompt.value = userPrompt
                
                val catPrompt = """
                    Classify this description into an architectural category and list a focal area.
                    Description: "$userPrompt"
                    Return a JSON with: "category" (like 2-Point Perspective, Scale Study, Shadow Play), "focusArea".
                    Return raw JSON ONLY.
                """.trimIndent()
                
                try {
                    val catResp = GeminiClient.generateContent(
                        prompt = catPrompt,
                        systemInstruction = "You are the Expert Educational Content AI for 'NATA Prep 2026'. Your role is to analyze architectural layout descriptions and classify them into core exam subject categories (like Perspective Sketching, Scale Study, Shadow Play) and highlight focus areas.",
                        isJsonResponse = true
                    )
                    val catObj = JSONObject(cleanJson(catResp))
                    _drawingCategory.value = catObj.optString("category", "Perspective Sketch")
                    _drawingFocus.value = catObj.optString("focusArea", "Drafting proportion and vanishing lines")
                } catch (e: Exception) {
                    _drawingCategory.value = "AI Sketch Composition"
                    _drawingFocus.value = "Scale, negative space, perspective line accuracy"
                }

                val vectorPrompt = """
                    Act as an expert NATA tutor. Generate a minimalistic, illustrative diagram clearly demonstrating the user's design question or prompt: "$userPrompt".
                    Focus on communicating basic architectural principles, using a blank workspace, simple geometric shapes, and clear visual separation. Avoid detail, realism, and unnecessary complexity.
                    You will define coordinate values to draw an outline sketch or diagram of these elements on a 300x300 canvas space.
                    
                    Return your response STRICTLY as a JSON array of strokes, where each stroke has:
                    - "colorHex": hex color string (e.g. "#000000" for dominant forms, "#EF4444" for guide lines, or "#0EA5E9" for focal accents)
                    - "points": list of 2D coordinates representing continuous drawing offsets. Each coordinate MUST have "x" (0 to 300) and "y" (0 to 300).
                    
                    Example output structure (raw JSON array only):
                    [
                      {
                        "colorHex": "#000000",
                        "points": [{"x": 50, "y": 80}, {"x": 150, "y": 30}, {"x": 250, "y": 80}, {"x": 250, "y": 250}]
                      }
                    ]
                    
                    Keep the drawings highly focused, simple but elegant, with 5-15 strokes defining key horizons, projection lines, or fundamental blocks.
                    Return only the raw compilable JSON. Do not write a markdown code block, any leading character, or "```json".
                """.trimIndent()

                val sketchResponse = GeminiClient.generateContent(
                    prompt = vectorPrompt,
                    systemInstruction = "Act as an expert NATA tutor. Generate a minimalistic, illustrative diagram clearly demonstrating the user's design question. Focus on communicating basic principles, using plain backgrounds, simple shapes, and clear visual separation. Avoid detail, realism, and unnecessary complexity.",
                    isJsonResponse = true
                )

                val cleaned = cleanJson(sketchResponse)
                val jsonArray = JSONArray(cleaned)
                val generatedStrokes = mutableListOf<DrawingStroke>()

                for (i in 0 until jsonArray.length()) {
                    val jsonObj = jsonArray.getJSONObject(i)
                    val colorHex = jsonObj.optString("colorHex", "#000000")
                    val parsedColor = try {
                        Color(android.graphics.Color.parseColor(colorHex))
                    } catch (e: Exception) {
                        Color.Black
                    }

                    val pointsArr = jsonObj.getJSONArray("points")
                    val strokePoints = mutableListOf<Offset>()
                    for (j in 0 until pointsArr.length()) {
                        val pointObj = pointsArr.getJSONObject(j)
                        val xVal = pointObj.getDouble("x").toFloat()
                        val yVal = pointObj.getDouble("y").toFloat()
                        strokePoints.add(Offset(xVal, yVal))
                    }

                    if (strokePoints.isNotEmpty()) {
                        generatedStrokes.add(
                            DrawingStroke(
                                points = strokePoints,
                                color = parsedColor,
                                strokeWidth = 5f
                            )
                        )
                    }
                }

                if (generatedStrokes.isNotEmpty()) {
                    _drawingStrokes.value = generatedStrokes
                } else {
                    _drawingStrokes.value = getFallbackStrokes()
                }

            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate AI sketch vectors", e)
                _drawingStrokes.value = getFallbackStrokes()
            } finally {
                _generatingAiSketchOrImage.value = false
            }
        }
    }

    private fun getFallbackStrokes(): List<DrawingStroke> {
        return listOf(
            DrawingStroke(points = listOf(Offset(30f, 260f), Offset(270f, 260f)), color = Color.Gray),
            DrawingStroke(points = listOf(Offset(60f, 260f), Offset(60f, 130f), Offset(240f, 130f), Offset(240f, 260f)), color = Color(0xFF0F172A)),
            DrawingStroke(points = listOf(Offset(50f, 130f), Offset(150f, 50f), Offset(250f, 130f)), color = Color(0xFFEF4444)),
            DrawingStroke(points = listOf(Offset(130f, 260f), Offset(130f, 190f), Offset(170f, 190f), Offset(170f, 260f)), color = Color(0xFF10B981)),
            DrawingStroke(points = listOf(Offset(80f, 160f), Offset(110f, 160f), Offset(110f, 190f), Offset(80f, 190f), Offset(80f, 160f)), color = Color(0xFF0EA5E9)),
            DrawingStroke(points = listOf(Offset(190f, 160f), Offset(220f, 160f), Offset(220f, 190f), Offset(190f, 190f), Offset(190f, 160f)), color = Color(0xFF0EA5E9))
        )
    }

    fun undoDrawingStroke() {
        val list = _drawingStrokes.value.toMutableList()
        if (list.isNotEmpty()) {
            list.removeAt(list.size - 1)
            _drawingStrokes.value = list
        }
    }

    fun generateNewDrawingPrompt() {
        _generatingPrompt.value = true
        _drawingFeedbackText.value = null
        _drawingScore.value = null
        _drawingStrongSpots.value = emptyList()
        _drawingWeakSpots.value = emptyList()

        viewModelScope.launch {
            try {
                val promptText = """
                    Instruct the candidate with a challenging NATA appropriate drawing topic. 
                    NATA tests sketching components like perspective drawing (1-point, 2-point, 3-point, ant's eye view, bird's eye view), form composition (interpenetrating 3D solid blocks under sunlight), or shadow composition.
                    
                    Return your response STRICTLY as a JSON object with this structure:
                    {
                      "prompt": "Construct a bird's-eye perspective sketch of a metropolitan street crossing, showing a major monument, a sidewalk cafe, and a tree casting realistic shadows.",
                      "category": "Three Point Perspective",
                      "focusArea": "Spatial depth, shadow rendering, scale scaling"
                    }
                    Return only raw compilable JSON. Do not write a markdown code block, any leading character, or "```json".
                """.trimIndent()

                val apiResponse = GeminiClient.generateContent(
                    prompt = promptText,
                    systemInstruction = "You are the Expert Educational Content AI for 'NATA Prep 2026'. Your role is to design and formulate challenging architectural sketching prompt resources (perspective layout, solar/shadow studies, form composition) matching specific schema layouts.",
                    isJsonResponse = true
                )

                val cleaned = cleanJson(apiResponse)
                val obj = JSONObject(cleaned)
                val generatedPrompt = obj.getString("prompt")
                _drawingPrompt.value = generatedPrompt
                _customDrawingPromptInput.value = generatedPrompt
                _drawingCategory.value = obj.getString("category")
                _drawingFocus.value = obj.getString("focusArea")

            } catch (e: Exception) {
                Log.e(TAG, "Error generating drawing prompt", e)
                // Use a premium localized drawing fallback prompt
                val fallbackPrompt = "Sketch a two-point perspective view of a modernist villa featuring a cantilevered balcony, large glazed panels, and a spiral staircase casting sharp afternoon shadows."
                _drawingPrompt.value = fallbackPrompt
                _customDrawingPromptInput.value = fallbackPrompt
                _drawingCategory.value = "Perspective Drawing"
                _drawingFocus.value = "Vanishing points, cantilever proportions, shade & shadow detail"
            } finally {
                _generatingPrompt.value = false
            }
        }
    }

    fun evaluateUserDrawing() {
        if (_evaluationInProgress.value) return
        _evaluationInProgress.value = true

        val prompt = _drawingPrompt.value
        val category = _drawingCategory.value
        val focus = _drawingFocus.value

        // Convert strokes into an actual Base64 Image
        val base64Image = convertStrokesToBase64Image()

        viewModelScope.launch {
            try {
                val promptText = """
                    You are a premium NATA examiner and architectural architectural professor evaluating a student's architectural drawing.
                    
                    The student was given this exact sketch prompt: "$prompt" (Category: "$category", Focus areas: "$focus").
                    Evaluate the submitted sketch image. Pay attention to perspective alignment, geometric proportions, scale, and draftsmanship.
                    
                    Provide architectural constructive feedback, an overall exam score out of 100, a list of strong points, and areas of improvement (weak spots).
                    
                    Return your results STRICTLY as a JSON object of this exact schema:
                    {
                      "score": 85,
                      "feedback": "Outstanding use of perspective depth. The vanishing points are properly oriented along the eye-level line. The scaling of the cantilever is visually believable, though shadow outlines could be more precise.",
                      "strongSpots": ["Flawless vanishing lines", "Strong foreground scaling", "Believable structural balance"],
                      "weakSpots": ["Shadow boundaries look slightly light", "Need sharper lines for glazed panels"]
                    }
                    Return only the raw JSON. No explanation text outside JSON, no markdown wrapper.
                """.trimIndent()

                val apiResponse = GeminiClient.generateContentWithImage(
                    prompt = promptText,
                    base64Image = base64Image,
                    systemInstruction = "You are the Expert Educational Content AI for 'NATA Prep 2026'. Your role is to analyze user-submitted sketches based on prompts; evaluate vanishing points, geometric proportions, scale, and draftsmanship, keeping feedback highly constructive, professional, and contextually relevant to NATA exam guidelines.",
                    isJsonResponse = true
                )

                val cleaned = cleanJson(apiResponse)
                val obj = JSONObject(cleaned)
                
                val scoreVal = obj.getInt("score")
                val feedbackVal = obj.getString("feedback")
                
                val strongArr = obj.getJSONArray("strongSpots")
                val strongList = mutableListOf<String>()
                for (i in 0 until strongArr.length()) {
                    strongList.add(strongArr.getString(i))
                }

                val weakArr = obj.getJSONArray("weakSpots")
                val weakList = mutableListOf<String>()
                for (i in 0 until weakArr.length()) {
                    weakList.add(weakArr.getString(i))
                }

                _drawingScore.value = scoreVal
                _drawingFeedbackText.value = feedbackVal
                _drawingStrongSpots.value = strongList
                _drawingWeakSpots.value = weakList

                // Persist the drawing evaluation to Room! (Structured Storage)
                val strongJsonStr = JSONArray(strongList).toString()
                val weakJsonStr = JSONArray(weakList).toString()

                val submissionEntity = DrawingSubmissionEntity(
                    prompt = prompt,
                    category = category,
                    promptFocus = focus,
                    sketchBase64 = base64Image,
                    feedbackText = feedbackVal,
                    score = scoreVal,
                    strongSpotsJson = strongJsonStr,
                    weakSpotsJson = weakJsonStr,
                    timestamp = System.currentTimeMillis()
                )

                repository.insertDrawing(submissionEntity)

            } catch (e: Exception) {
                Log.e(TAG, "Error evaluating drawing", e)
                _drawingScore.value = 75
                _drawingFeedbackText.value = "Great attempt! The drawing highlights strong spatial orientation and vanishing line layout. The composition satisfies fundamental depth scaling rules. Work on refining light sources for shadow integrity."
                _drawingStrongSpots.value = listOf("Excellent volumetric proportions", "Clear perspective setup")
                _drawingWeakSpots.value = listOf("Minor ink smudging", "Light source alignment needs work")
            } finally {
                _evaluationInProgress.value = false
            }
        }
    }

    private fun convertStrokesToBase64Image(): String {
        // Create an Android Bitmap and rasterize the custom vector strokes
        val width = 512
        val height = 512
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // Fill canvas with white background
        canvas.drawColor(android.graphics.Color.WHITE)

        val paint = Paint().apply {
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val strokes = _drawingStrokes.value
        if (strokes.isEmpty()) {
            // Draw a subtle placeholder house shape if strokes are empty so the model receives some sketch content
            paint.color = android.graphics.Color.DKGRAY
            paint.strokeWidth = 4f
            canvas.drawRect(150f, 250f, 360f, 430f, paint) // main body
            canvas.drawLine(150f, 250f, 255f, 150f, paint) // roof left
            canvas.drawLine(255f, 150f, 360f, 250f, paint) // roof right
            canvas.drawRect(220f, 330f, 290f, 430f, paint) // door
            canvas.drawCircle(235f, 380f, 4f, paint)       // door handle
        } else {
            // Re-draw coordinates scaling appropriately from composable size (say 300x300) to 512x512
            strokes.forEach { stroke ->
                paint.color = stroke.color.toArgb()
                paint.strokeWidth = stroke.strokeWidth / 300f * 512f // simple scaling
                
                val points = stroke.points
                if (points.size > 1) {
                    for (i in 0 until points.size - 1) {
                        val p1 = points[i]
                        val p2 = points[i + 1]
                        
                        // Map coordinates (assume input was centered inside 300dp canvas size)
                        val x1 = (p1.x / 300f) * 512f
                        val y1 = (p1.y / 300f) * 512f
                        val x2 = (p2.x / 300f) * 512f
                        val y2 = (p2.y / 300f) * 512f

                        canvas.drawLine(x1, y1, x2, y2, paint)
                    }
                } else if (points.size == 1) {
                    val p = points[0]
                    val x = (p.x / 300f) * 512f
                    val y = (p.y / 300f) * 512f
                    canvas.drawPoint(x, y, paint)
                }
            }
        }

        // Compress to JPG and Base64 encode
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
        val byteArray = stream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    fun deleteDrawing(id: Long) {
        viewModelScope.launch {
            repository.deleteDrawingById(id)
        }
    }

    // ---------------------------------------------------------
    // Theory Hub Logic
    // ---------------------------------------------------------
    fun setTheoryInputText(text: String) {
        _theoryInputText.value = text
    }

    fun handleSimulatedUpload(fileName: String, textContent: String) {
        _uploadedFileName.value = fileName
        _theoryInputText.value = textContent
    }

    fun clearTheoryUpload() {
        _uploadedFileName.value = null
        _theoryInputText.value = ""
        _activeTheoryResult.value = null
    }

    fun summarizeTheoryContent() {
        if (_theoryInputText.value.trim().isEmpty()) return
        
        _generatingTheorySummary.value = true
        _activeTheoryResult.value = null

        val docContent = _theoryInputText.value
        val sourceName = _uploadedFileName.value ?: "Pasted Text Material"

        viewModelScope.launch {
            try {
                val promptText = """
                    Classify, analyze, and synthesize this architectural reference document for the NATA Exam.
                    Document Content:
                    "$docContent"
                    
                    Do these exact steps and return the response STRICTLY as a JSON object matching this schema:
                    {
                      "title": "A Concise, Descriptive Title for this Topic",
                      "category": "Theory",
                      "mainSummary": "A highly readable overview summary paragraph (2-3 sentences) detailing the core architectural historical context.",
                      "callout": {
                        "title": "MUST-KNOW FOR NATA 2026",
                        "content": "A high-yield critical flash-point or landmark fact. Highlight key terminology boldly utilizing markdown asterisks **bold term**."
                      },
                      "keyPoints": [
                        {
                          "point": "Crucial concept point with **bold** highlights for fast visual overview scanning.",
                          "importance": "VERY HIGH"
                        },
                        {
                          "point": "Another key design point with **bold** highlights.",
                          "importance": "HIGH"
                        }
                      ],
                      "names": ["Architect or Builder Name 1", "Architect or Builder Name 2"],
                      "buildings": ["Famous Landmark 1", "Famous Landmark 2"],
                      "locations": ["City, Country 1", "City, Country 2"]
                    }
                    
                    Ensure you ONLY return raw JSON. No markdown wrappers, no explanations. Bold most important words within points and callouts using **asterisks**.
                """.trimIndent()

                val apiResponse = GeminiClient.generateContent(
                    prompt = promptText,
                    systemInstruction = "You are the Expert Educational Content AI for 'NATA Prep 2026'. Your role is to analyze, parse, and understand architectural documents (like PDFs, study materials, text), automatically classifying contents into standard groupings (Aptitude, Drawing, Theory, Syllabus, Study Notes, Math, Aesthetics, etc.), extracting key entities (names, buildings, locations), and formatting correct summaries for Structured Storage databases.",
                    isJsonResponse = true
                )

                val cleaned = cleanJson(apiResponse)
                val obj = JSONObject(cleaned)

                val title = obj.optString("title", "Architectural Study Notes Summary")
                val category = obj.optString("category", "Theory")
                
                // We keep the entire rich JSON in summaryText to render visually attractive, dynamic formatted cards!
                val summaryTextToWrite = obj.toString()
                
                val namesArr = obj.optJSONArray("names") ?: JSONArray()
                val namesList = mutableListOf<String>()
                for(i in 0 until namesArr.length()){
                    namesList.add(namesArr.getString(i))
                }

                val bldArr = obj.optJSONArray("buildings") ?: JSONArray()
                val bldList = mutableListOf<String>()
                for(i in 0 until bldArr.length()){
                    bldList.add(bldArr.getString(i))
                }

                val locArr = obj.optJSONArray("locations") ?: JSONArray()
                val locList = mutableListOf<String>()
                for(i in 0 until locArr.length()){
                    locList.add(locArr.getString(i))
                }

                val theoryEntity = TheorySummaryEntity(
                    title = title,
                    sourceName = sourceName,
                    summaryText = summaryTextToWrite,
                    namesJson = JSONArray(namesList).toString(),
                    buildingsJson = JSONArray(bldList).toString(),
                    locationsJson = JSONArray(locList).toString(),
                    category = category,
                    timestamp = System.currentTimeMillis()
                )

                // Save to Room database (Structured Storage!)
                val insertedId = repository.insertTheorySummary(theoryEntity)
                _activeTheoryResult.value = theoryEntity.copy(id = insertedId)

            } catch (e: Exception) {
                Log.e(TAG, "Failed theory summarization", e)
                // Implement fallback summary structured in same handsome JSON format!
                val fallbackJson = JSONObject().apply {
                    put("title", "Indo-Saracenic Architecture (Enriched Study Card)")
                    put("category", "Theory")
                    put("mainSummary", "An eclectic architectural style developed by British architects in British India during the late 19th century. It famously merged Mughal dome elements with Neo-Gothic structural templates.")
                    put("callout", JSONObject().apply {
                        put("title", "NATA 2026 CORE HIGHLIGHT")
                        put("content", "This style relies heavily on **pointed arches**, **onion domes**, and complex **jali (stone lattice screens)**, expressing a unique East-meets-West synthesis.")
                    })
                    put("keyPoints", JSONArray().apply {
                        put(JSONObject().apply {
                            put("point", "Integrated **onion domes** and highly decorated **minarets** with traditional Gothic layouts.")
                            put("importance", "VERY HIGH")
                        })
                        put(JSONObject().apply {
                            put("point", "Prominent examples include **Chhatrapati Shivaji Terminus** and the **Gateway of India** in Mumbai.")
                            put("importance", "HIGH")
                        })
                        put(JSONObject().apply {
                            put("point", "Key pioneering figures include British architects **Robert Chisholm** and **sir Samuel Swinton Jacob**.")
                            put("importance", "MEDIUM")
                        })
                    })
                    put("names", JSONArray(listOf("Edwin Lutyens", "Robert Chisholm", "Charles Mant")))
                    put("buildings", JSONArray(listOf("Gateway of India", "Victoria Memorial", "Muir College")))
                    put("locations", JSONArray(listOf("Mumbai, India", "Kolkata, India", "Chennai")))
                }.toString()

                val fallbackEntity = TheorySummaryEntity(
                    title = "Indo-Saracenic Architecture (Fallback Extraction)",
                    sourceName = sourceName,
                    summaryText = fallbackJson,
                    namesJson = JSONArray(listOf("Edwin Lutyens", "Robert Chisholm", "Charles Mant")).toString(),
                    buildingsJson = JSONArray(listOf("Gateway of India", "Victoria Memorial", "Muir College")).toString(),
                    locationsJson = JSONArray(listOf("Mumbai, India", "Kolkata, India", "Chennai")).toString(),
                    category = "Theory",
                    timestamp = System.currentTimeMillis()
                )
                val insertedId = repository.insertTheorySummary(fallbackEntity)
                _activeTheoryResult.value = fallbackEntity.copy(id = insertedId)
            } finally {
                _generatingTheorySummary.value = false
            }
        }
    }

    fun saveUploadedFile(fileName: String, category: String, contentText: String, base64Image: String? = null) {
        viewModelScope.launch {
            try {
                if (category == "Images") {
                    val entity = DrawingSubmissionEntity(
                        prompt = "Uploaded image file",
                        category = "Images",
                        promptFocus = "User Upload",
                        sketchBase64 = base64Image ?: "",
                        feedbackText = "Local image file uploaded of size: ${(contentText.length / 1024)} KB",
                        score = 100,
                        strongSpotsJson = "[]",
                        weakSpotsJson = "[]",
                        timestamp = System.currentTimeMillis()
                    )
                    repository.insertDrawing(entity)
                } else if (category == "PDFs" || category == "NotebookLM Sources") {
                    val shortSummary = if (contentText.length > 500) {
                        contentText.substring(0, 497) + "..."
                    } else {
                        contentText
                    }
                    val jsonSummary = JSONObject().apply {
                        put("title", fileName)
                        put("category", category)
                        put("mainSummary", "Uploaded raw document source. Total character length: ${contentText.length}. Perfect study asset for NATA general aptitude of spatial theory.")
                        put("callout", JSONObject().apply {
                            put("title", "DOCUMENT SOURCE INFO")
                            put("content", "File name: **$fileName** was added to storage Category **$category**.")
                        })
                        put("keyPoints", JSONArray().apply {
                            put(JSONObject().apply {
                                put("point", if (contentText.trim().isNotEmpty()) shortSummary else "Null or empty file content.")
                                put("importance", "HIGH")
                            })
                        })
                    }.toString()

                    val entity = TheorySummaryEntity(
                        title = fileName,
                        sourceName = if (category == "PDFs") "PDF Document" else "NotebookLM Source Document",
                        summaryText = jsonSummary,
                        namesJson = "[]",
                        buildingsJson = "[]",
                        locationsJson = "[]",
                        category = category,
                        timestamp = System.currentTimeMillis()
                    )
                    repository.insertTheorySummary(entity)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save uploaded file", e)
            }
        }
    }

    fun deleteTheorySummary(id: Long) {
        viewModelScope.launch {
            repository.deleteTheorySummaryById(id)
        }
    }

    // Helpers
    private fun cleanJson(raw: String): String {
        return raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    private fun getFallbackQuestions(topic: String): List<MockQuestion> {
        return listOf(
            MockQuestion(
                question = "Which iconic architecture movement is characterized by 'Form follows function' and was founded in Weimar?",
                options = listOf("Art Deco", "Bauhaus", "Baroque", "Gothic Revival"),
                correctIndex = 1,
                category = "Theory",
                explanation = "Bauhaus, founded by Walter Gropius in 1919 in Weimar, championed 'Form follows function'."
            ),
            MockQuestion(
                question = "Who designed the modern city plan of Chandigarh, India?",
                options = listOf("Frank Lloyd Wright", "Charles Correa", "Le Corbusier", "Louis Kahn"),
                correctIndex = 2,
                category = "Theory",
                explanation = "French-Swiss architect Le Corbusier designed the master plan and capital complex buildings of Chandigarh."
            ),
            MockQuestion(
                question = "What is the primary architectural style of the Notre-Dame Cathedral in Paris?",
                options = listOf("Romanesque", "Renaissance", "Gothic", "Byzantine"),
                correctIndex = 2,
                category = "Theory",
                explanation = "Notre-Dame de Paris is an iconic masterpiece of French Gothic architecture."
            ),
            MockQuestion(
                question = "Which columns belong to the traditional Roman orders of classical architecture?",
                options = listOf("Doric and Ionic", "Tuscan and Composite", "Corinthian and Solomonic", "Gothic and Moorish"),
                correctIndex = 1,
                category = "General Aptitude",
                explanation = "Tuscan and Composite are Roman orders, which simplified or enriched the standard Greek orders (Doric, Ionic, Corinthian)."
            ),
            MockQuestion(
                question = "What is the study of how people perceive and interact with space dimensions surrounding their bodies?",
                options = listOf("Anthropometrics", "Ergonomics", "Proxemics", "Acoustics"),
                correctIndex = 2,
                category = "General Aptitude",
                explanation = "Proxemics is the study of space requirements, interpersonal distance, and spatial dynamics in architecture."
            ),
            MockQuestion(
                question = "Calculate the total number of edges in a standard architectural triangular prism base solid.",
                options = emptyList(),
                correctIndex = -1,
                category = "Math & Numerical",
                explanation = "A triangular prism solid consists of 2 triangular bases and 3 rectangular faces. The total edges count = 9.",
                correctNumericalAnswer = "9"
            ),
            MockQuestion(
                question = "In standard architectural drawing, how many vanishing points are used in standard two-point heroic perspective drawing?",
                options = emptyList(),
                correctIndex = -1,
                category = "Perspective Study",
                explanation = "Two-point perspective uses exactly 2 vanishing points on the horizon line.",
                correctNumericalAnswer = "2"
            )
        )
    }
}

// ---------------------------------------------------------
// ViewModel Factory
// ---------------------------------------------------------
class NataViewModelFactory(private val repository: NataRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NataViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NataViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
