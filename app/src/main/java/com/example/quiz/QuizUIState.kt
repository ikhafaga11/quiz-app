package com.example.quiz

data class QuizUIState(
    val question: String,
    val answers: List<String>,
    val correctAnswerIndex: Int
)

val quizQuestions = listOf(
    QuizUIState(
        question = "What is the first book of the bible?",
        answers = listOf("Exodus", "Genesis", "Leviticus"),
        correctAnswerIndex = 1
    ),
    QuizUIState(
        question = "How many days did God take to create the world?",
        answers = listOf("7 days", "3 days", "0 days"),
        correctAnswerIndex = 0
    )
)