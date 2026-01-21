package com.example.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceDim
            ) {
                App()
            }
        }
    }
}

@Composable
fun App() {
    val quizViewModel: QuizViewModel = viewModel()
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            HomeScreen(onQuizStart = {
                navController.navigate("questions")

            })
        }
        composable("questions") {
            QuizQuestion(
                viewModel = quizViewModel,
                onQuizFinished = {
                    navController.navigate("results")
                })
        }
        composable("results") {
            ResultsScreen(
                viewModel = quizViewModel, onRestartQuiz = {
                    navController.navigate("home")
                })
        }
    }
}

@Composable
fun QuizQuestion(
    viewModel: QuizViewModel, modifier: Modifier = Modifier, onQuizFinished: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val question = state.quizData[state.currentQuestionIndex].question
    val answers = state.quizData[state.currentQuestionIndex].answers
    val selectedAnswerIndex = state.selectedAnswerIndex

    LaunchedEffect(state.isQuizFinished) {
        if (state.isQuizFinished) {
            onQuizFinished()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .selectableGroup(),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                question,
                fontSize = 20.sp,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = modifier
                    .weight(1f)
                    .padding(16.dp)
            )
        }

        answers.forEachIndexed { index, text ->
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .selectable(
                        selected = (index == selectedAnswerIndex),
                        onClick = { viewModel.onSelectedAnswer(index) },
                        role = Role.RadioButton,
                    ),
            ) {
                Spacer(modifier = Modifier.weight(0.5f))
                RadioButton(
                    selected = (index == selectedAnswerIndex),
                    onClick = null,
                )
                Spacer(modifier = modifier.padding(8.dp))
                Text(
                    text, fontSize = 20.sp, color = Color.Black, modifier = modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(enabled = selectedAnswerIndex != null, onClick = { viewModel.nextQuestion() }) {
                Text(stringResource(R.string.confirm_btn))
            }
        }
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier, onQuizStart: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row {
            Text("Welcome to the Bible Quiz!", fontSize = 20.sp, color = Color.Black)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row {
            Button(onClick = onQuizStart) {
                Text("Start Quiz")
            }
        }
    }
}

@Composable
fun ResultsScreen(
    viewModel: QuizViewModel, modifier: Modifier = Modifier, onRestartQuiz: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val score = state.score
    val quizLength = state.quizLength
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row {
            Text(
                "Congratulations, you have completed the bible quiz! 🙌",
                textAlign = TextAlign.Center, fontSize = 20.sp, color = Color.Black,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row {
            Text(
                buildAnnotatedString {

                    append("You have scored ")

                    withStyle(style = SpanStyle(color = Color.Black, fontWeight = Bold)) {
                        append("$score out of $quizLength")
                    }

                },
                textAlign = TextAlign.Center, fontSize = 20.sp, color = Color.Black,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row {
            Button(onClick = {
                viewModel.resetUI()
                onRestartQuiz()
            }) {
                Text("Start again?")
            }
        }
    }
}