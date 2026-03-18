package juego.memoria.features.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import juego.memoria.data.model.Card
import juego.memoria.data.model.GameState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel : ViewModel() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val emojis = listOf(
        "🦊", "🐼", "🦁", "🐸",
        "🦋", "🐙", "🦄", "🐬"
    )

    private var timerJob: Job? = null

    init {
        startNewGame()
    }

    fun startNewGame() {
        timerJob?.cancel()

        val pairs = emojis.flatMap { listOf(it, it) }.shuffled()
        val cards = pairs.mapIndexed { index, emoji ->
            Card(
                id = index,
                pairId = emojis.indexOf(emoji),
                emoji = emoji
            )
        }

        _gameState.value = GameState(cards = cards)
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                if (!_gameState.value.isGameOver) {
                    _gameState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    fun onCardClicked(cardId: Int) {
        val state = _gameState.value

        // Bloquear si está verificando, juego terminado, ya hay 2 cartas volteadas
        if (state.isChecking || state.isGameOver) return
        if (state.flippedCards.size >= 2) return

        val card = state.cards[cardId]

        // Bloquear si ya está emparejada o volteada
        if (card.isMatched || card.isFlipped) return

        // Voltear la carta
        val updatedCards = state.cards.toMutableList()
        updatedCards[cardId] = card.copy(isFlipped = true)
        val newFlipped = state.flippedCards + cardId

        _gameState.update {
            it.copy(cards = updatedCards, flippedCards = newFlipped)
        }

        if (newFlipped.size == 2) {
            checkForMatch(newFlipped)
        }
    }

    private fun checkForMatch(flippedIds: List<Int>) {
        _gameState.update { it.copy(isChecking = true) }

        viewModelScope.launch {
            delay(1000L) // Retardo de 1 segundo antes de ocultar

            val state = _gameState.value
            val card1 = state.cards[flippedIds[0]]
            val card2 = state.cards[flippedIds[1]]

            if (card1.pairId == card2.pairId) {
                // ✅ Pareja encontrada
                val updatedCards = state.cards.toMutableList()
                updatedCards[flippedIds[0]] = updatedCards[flippedIds[0]].copy(isMatched = true)
                updatedCards[flippedIds[1]] = updatedCards[flippedIds[1]].copy(isMatched = true)

                val newMatchedPairs = state.matchedPairs + 1
                val isGameOver = newMatchedPairs == emojis.size

                if (isGameOver) timerJob?.cancel()

                _gameState.update {
                    it.copy(
                        cards = updatedCards,
                        flippedCards = emptyList(),
                        moves = it.moves + 1,
                        matchedPairs = newMatchedPairs,
                        isGameOver = isGameOver,
                        isChecking = false
                    )
                }
            } else {
                // ❌ No coinciden — volver a ocultar
                val updatedCards = state.cards.toMutableList()
                updatedCards[flippedIds[0]] = updatedCards[flippedIds[0]].copy(isFlipped = false)
                updatedCards[flippedIds[1]] = updatedCards[flippedIds[1]].copy(isFlipped = false)

                _gameState.update {
                    it.copy(
                        cards = updatedCards,
                        flippedCards = emptyList(),
                        moves = it.moves + 1,
                        isChecking = false
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    // Factory para crear el ViewModel sin librería viewmodel-compose adicional
    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return GameViewModel() as T
            }
        }
    }
}