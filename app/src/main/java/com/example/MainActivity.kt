package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.chess.ChessViewModel
import com.example.chess.GameMode
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PuzzlesScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ChessViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val activeMode by viewModel.activeMode.collectAsState()

                    // Crossfade provides clean visually satisfying transitions between screens
                    Crossfade(
                        targetState = activeMode,
                        animationSpec = tween(350),
                        label = "screen_transitions"
                    ) { mode ->
                        when (mode) {
                            is GameMode.Welcome -> {
                                WelcomeScreen(
                                    viewModel = viewModel,
                                    onContinueAsGuest = {
                                        viewModel.signInWithGoogle(
                                            email = "guest@chessarena.io",
                                            name = "Guest Challenger",
                                            avatarUrl = null
                                        )
                                    }
                                )
                            }
                            is GameMode.Menu -> {
                                HomeScreen(
                                    viewModel = viewModel,
                                    onStartGame = { viewModel.startNewGame(it) },
                                    onStartPuzzle = { viewModel.selectPuzzle(com.example.chess.ChessPuzzles.list[0]) }
                                )
                            }
                            is GameMode.VsComputer, is GameMode.PassAndPlay, is GameMode.Analysis, is GameMode.RapidFire -> {
                                GameScreen(
                                    viewModel = viewModel,
                                    onBack = { viewModel.returnToMainMenu() }
                                )
                            }
                            is GameMode.Puzzles -> {
                                PuzzlesScreen(
                                    viewModel = viewModel,
                                    onBack = { viewModel.returnToMainMenu() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
