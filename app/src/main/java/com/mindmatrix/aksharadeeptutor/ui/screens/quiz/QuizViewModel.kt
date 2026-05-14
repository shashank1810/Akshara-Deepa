package com.mindmatrix.aksharadeeptutor.ui.screens.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.mindmatrix.aksharadeeptutor.data.repository.QuizRepository
import com.mindmatrix.aksharadeeptutor.domain.model.GapArea
import com.mindmatrix.aksharadeeptutor.domain.model.Question
import com.mindmatrix.aksharadeeptutor.domain.model.QuizResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class QuizPhase { NOT_STARTED, IN_PROGRESS, REVIEW, COMPLETED }

data class QuizUiState(
    val chapterId: Int = 0,
    val subjectId: Int = 0,
    val chapterName: String = "",
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val timeRemainingMs: Long = QUIZ_DURATION_MS,
    val phase: QuizPhase = QuizPhase.NOT_STARTED,
    val score: Int = 0,
    val gapAreas: List<GapArea> = emptyList(),
    val isLoading: Boolean = false,
    val isEmpty: Boolean = false
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentQuestionIndex)

    val progress: Float
        get() = if (questions.isEmpty()) 0f
        else (currentQuestionIndex + 1).toFloat() / questions.size

    val timerProgress: Float
        get() = timeRemainingMs.toFloat() / QUIZ_DURATION_MS

    val timerSeconds: Int
        get() = (timeRemainingMs / 1000).toInt()

    val isLastQuestion: Boolean
        get() = currentQuestionIndex == questions.size - 1

    val totalQuestions: Int
        get() = questions.size
}

private const val QUIZ_DURATION_MS = 90_000L
private const val TIMER_TICK_MS = 1000L

// SavedStateHandle keys
private const val KEY_CHAPTER_ID = "quiz_chapter_id"
private const val KEY_SUBJECT_ID = "quiz_subject_id"
private const val KEY_CHAPTER_NAME = "quiz_chapter_name"
private const val KEY_QUESTION_INDEX = "quiz_question_index"
private const val KEY_SELECTED_ANSWERS = "quiz_selected_answers"
private const val KEY_TIME_REMAINING = "quiz_time_remaining"
private const val KEY_PHASE = "quiz_phase"
private const val KEY_QUESTION_IDS = "quiz_question_ids"

class QuizViewModel(
    private val quizRepository: QuizRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        restoreState()
    }

    /**
     * Restores quiz state after process death using SavedStateHandle.
     */
    private fun restoreState() {
        val savedPhase = savedStateHandle.get<String>(KEY_PHASE)
        if (savedPhase != null && savedPhase != QuizPhase.NOT_STARTED.name) {
            val chapterId = savedStateHandle.get<Int>(KEY_CHAPTER_ID) ?: return
            val subjectId = savedStateHandle.get<Int>(KEY_SUBJECT_ID) ?: return
            val chapterName = savedStateHandle.get<String>(KEY_CHAPTER_NAME) ?: ""
            val questionIndex = savedStateHandle.get<Int>(KEY_QUESTION_INDEX) ?: 0
            val timeRemaining = savedStateHandle.get<Long>(KEY_TIME_REMAINING) ?: QUIZ_DURATION_MS
            val questionIds = savedStateHandle.get<IntArray>(KEY_QUESTION_IDS)

            viewModelScope.launch {
                val questions = if (questionIds != null) {
                    quizRepository.getQuestionsByIds(questionIds.toList())
                } else {
                    quizRepository.getQuizQuestions(chapterId)
                }

                // Restore selected answers from saved string "0:1,1:3,2:0"
                val answersStr = savedStateHandle.get<String>(KEY_SELECTED_ANSWERS) ?: ""
                val answers = if (answersStr.isNotEmpty()) {
                    answersStr.split(",").associate {
                        val parts = it.split(":")
                        parts[0].toInt() to parts[1].toInt()
                    }
                } else emptyMap()

                _uiState.update {
                    it.copy(
                        chapterId = chapterId,
                        subjectId = subjectId,
                        chapterName = chapterName,
                        questions = questions,
                        currentQuestionIndex = questionIndex,
                        selectedAnswers = answers,
                        timeRemainingMs = timeRemaining,
                        phase = QuizPhase.valueOf(savedPhase)
                    )
                }

                if (savedPhase == QuizPhase.IN_PROGRESS.name) {
                    startTimer()
                }
            }
        }
    }

    private fun saveState() {
        val state = _uiState.value
        savedStateHandle[KEY_CHAPTER_ID] = state.chapterId
        savedStateHandle[KEY_SUBJECT_ID] = state.subjectId
        savedStateHandle[KEY_CHAPTER_NAME] = state.chapterName
        savedStateHandle[KEY_QUESTION_INDEX] = state.currentQuestionIndex
        savedStateHandle[KEY_TIME_REMAINING] = state.timeRemainingMs
        savedStateHandle[KEY_PHASE] = state.phase.name
        savedStateHandle[KEY_QUESTION_IDS] = state.questions.map { it.id }.toIntArray()

        // Encode answers as "index:answer,index:answer"
        val answersStr = state.selectedAnswers.entries
            .joinToString(",") { "${it.key}:${it.value}" }
        savedStateHandle[KEY_SELECTED_ANSWERS] = answersStr
    }

    fun startQuiz(chapterId: Int, subjectId: Int, chapterName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val questions = quizRepository.getQuizQuestions(chapterId)

            if (questions.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, isEmpty = true, phase = QuizPhase.NOT_STARTED) }
                return@launch
            }

            _uiState.update {
                it.copy(
                    chapterId = chapterId,
                    subjectId = subjectId,
                    chapterName = chapterName,
                    questions = questions,
                    currentQuestionIndex = 0,
                    selectedAnswers = emptyMap(),
                    timeRemainingMs = QUIZ_DURATION_MS,
                    phase = QuizPhase.IN_PROGRESS,
                    score = 0,
                    gapAreas = emptyList(),
                    isLoading = false,
                    isEmpty = false
                )
            }
            saveState()
            startTimer()
        }
    }

    fun selectAnswer(questionIndex: Int, optionIndex: Int) {
        _uiState.update { state ->
            val newAnswers = state.selectedAnswers.toMutableMap()
            newAnswers[questionIndex] = optionIndex
            state.copy(selectedAnswers = newAnswers)
        }
        saveState()
    }

    fun goToNextQuestion() {
        _uiState.update { state ->
            if (state.currentQuestionIndex < state.questions.size - 1) {
                state.copy(currentQuestionIndex = state.currentQuestionIndex + 1)
            } else state
        }
        saveState()
    }

    fun goToPreviousQuestion() {
        _uiState.update { state ->
            if (state.currentQuestionIndex > 0) {
                state.copy(currentQuestionIndex = state.currentQuestionIndex - 1)
            } else state
        }
        saveState()
    }

    fun submitQuiz() {
        timerJob?.cancel()
        val state = _uiState.value
        val timeTaken = QUIZ_DURATION_MS - state.timeRemainingMs

        var score = 0
        state.questions.forEachIndexed { index, question ->
            val selected = state.selectedAnswers[index]
            if (selected == question.correctOptionIndex) {
                score++
            }
        }

        _uiState.update {
            it.copy(
                phase = QuizPhase.REVIEW,
                score = score,
                currentQuestionIndex = 0
            )
        }

        viewModelScope.launch {
            val result = QuizResult(
                chapterId = state.chapterId,
                subjectId = state.subjectId,
                score = score,
                totalQuestions = state.questions.size,
                timeTakenMs = timeTaken
            )
            val gaps = quizRepository.submitQuizResult(result)
            _uiState.update { it.copy(gapAreas = gaps, phase = QuizPhase.COMPLETED) }
            saveState()
        }
    }

    fun resetQuiz() {
        timerJob?.cancel()
        _uiState.update { QuizUiState() }
        savedStateHandle.remove<Int>(KEY_CHAPTER_ID)
        savedStateHandle.remove<String>(KEY_PHASE)
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.timeRemainingMs > 0 && _uiState.value.phase == QuizPhase.IN_PROGRESS) {
                delay(TIMER_TICK_MS)
                _uiState.update { state ->
                    val newTime = (state.timeRemainingMs - TIMER_TICK_MS).coerceAtLeast(0)
                    state.copy(timeRemainingMs = newTime)
                }
                saveState()
            }
            // Auto-submit when timer hits zero
            if (_uiState.value.timeRemainingMs <= 0 && _uiState.value.phase == QuizPhase.IN_PROGRESS) {
                submitQuiz()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    class Factory(
        private val quizRepository: QuizRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            val savedStateHandle = extras.createSavedStateHandle()
            return QuizViewModel(quizRepository, savedStateHandle) as T
        }
    }
}
