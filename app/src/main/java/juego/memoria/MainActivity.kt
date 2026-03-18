package juego.memoria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import juego.memoria.features.game.GameScreen
import juego.memoria.features.HomeScreen
import juego.memoria.features.ResultScreen
import juego.memoria.ui.theme.DeepNavy
import juego.memoria.ui.theme.MemoryGameTheme
import juego.memoria.features.game.GameViewModel

// Pantallas disponibles — sin Navigation Compose
enum class Screen { HOME, GAME, RESULT }

class MainActivity : ComponentActivity() {

    // ViewModel instanciado con factory, sin librería adicional
    private val viewModel: GameViewModel by viewModels { GameViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MemoryGameTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DeepNavy
                ) {
                    MemoryGameApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun MemoryGameApp(viewModel: GameViewModel) {
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()

    // Estado de navegación local
    var currentScreen by remember { mutableStateOf(Screen.HOME) }

    // Navegar automáticamente a RESULT cuando termina el juego
    LaunchedEffect(gameState.isGameOver) {
        if (gameState.isGameOver) {
            currentScreen = Screen.RESULT
        }
    }

    // BackHandler para GAME → HOME
    BackHandler(enabled = currentScreen == Screen.GAME) {
        currentScreen = Screen.HOME
    }

    when (currentScreen) {
        Screen.HOME -> {
            HomeScreen(
                onStartGame = {
                    viewModel.startNewGame()
                    currentScreen = Screen.GAME
                }
            )
        }

        Screen.GAME -> {
            GameScreen(
                gameState = gameState,
                onCardClick = { cardId -> viewModel.onCardClicked(cardId) },
                onHome = {
                    currentScreen = Screen.HOME
                }
            )
        }

        Screen.RESULT -> {
            ResultScreen(
                moves = gameState.moves,
                elapsedSeconds = gameState.elapsedSeconds,
                onPlayAgain = {
                    viewModel.startNewGame()
                    currentScreen = Screen.GAME
                },
                onHome = {
                    currentScreen = Screen.HOME
                }
            )
        }
    }
}