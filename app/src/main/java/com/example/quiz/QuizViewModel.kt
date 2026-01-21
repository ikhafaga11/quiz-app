package com.example.quiz

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QuizScreenState(
    val quizData: List<QuizUIState>,
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val selectedAnswerIndex: Int? = null,
    val isQuizFinished: Boolean = false,
    val quizLength: Int? = quizData.size,


)

class QuizViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(
        QuizScreenState(
            listOf(
                QuizUIState(
                    question = "What is the first book of the bible?",
                    answers = listOf("Exodus", "Genesis", "Leviticus"),
                    correctAnswerIndex = 1
                ), QuizUIState(
                    question = "How many days did God take to create the world?",
                    answers = listOf("7 days", "3 days", "0 days"),
                    correctAnswerIndex = 0
                )
            )
        )
    )
    val uiState: StateFlow<QuizScreenState> = _uiState.asStateFlow()

    fun onSelectedAnswer(index: Int?) {
        _uiState.value = _uiState.value.copy(
            selectedAnswerIndex = index
        )
    }

    fun nextQuestion() {
        val currentIndex = _uiState.value.currentQuestionIndex
        val isLastQuestion = currentIndex == _uiState.value.quizData.lastIndex
        val isCorrect =
            _uiState.value.selectedAnswerIndex == _uiState.value.quizData[currentIndex].correctAnswerIndex

        _uiState.value = if (isLastQuestion) {
            _uiState.value.copy(
                score = if (isCorrect) _uiState.value.score + 1 else _uiState.value.score,
                isQuizFinished = true
            )
        } else {
            _uiState.value.copy(
                score = if (isCorrect) _uiState.value.score + 1 else _uiState.value.score,
                currentQuestionIndex = _uiState.value.currentQuestionIndex + 1,
                selectedAnswerIndex = null
            )
        }
    }


    fun resetUI() {
        _uiState.value = _uiState.value.copy(
            currentQuestionIndex = 0,
            score = 0,
            selectedAnswerIndex = null,
            isQuizFinished = false,
        )
    }
}
