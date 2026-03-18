package juego.memoria.data.model

data class GameState(
    val cards: List<Card> = emptyList(),
    val flippedCards: List<Int> = emptyList(),
    val moves: Int = 0,
    val matchedPairs: Int = 0,
    val isGameOver: Boolean = false,
    val isChecking: Boolean = false,
    val elapsedSeconds: Int = 0
)