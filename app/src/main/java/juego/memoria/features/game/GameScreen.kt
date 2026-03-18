package juego.memoria.features.game

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import juego.memoria.data.model.Card
import juego.memoria.data.model.GameState
import juego.memoria.ui.theme.*

@Composable
fun GameScreen(
    gameState: GameState,
    onCardClick: (Int) -> Unit,
    onHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepNavy, Color(0xFF0D1B35), DeepNavy)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(52.dp))

            TopBar(
                moves = gameState.moves,
                matchedPairs = gameState.matchedPairs,
                elapsedSeconds = gameState.elapsedSeconds,
                onHome = onHome
            )

            Spacer(Modifier.height(18.dp))

            ProgressBar(matched = gameState.matchedPairs, total = 8)

            Spacer(Modifier.height(18.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(gameState.cards, key = { it.id }) { card ->
                    CardItem(card = card, onClick = { onCardClick(card.id) })
                }
            }

            Spacer(Modifier.height(20.dp))

            if (!gameState.isGameOver) {
                Text(
                    text = if (gameState.isChecking) "⏳ Comprobando..." else "Toca una carta para voltearla",
                    color = TextSecondary.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun TopBar(
    moves: Int,
    matchedPairs: Int,
    elapsedSeconds: Int,
    onHome: () -> Unit
) {
    val minutes = elapsedSeconds / 60
    val secs = elapsedSeconds % 60

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(CardBack)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onHome() },
            contentAlignment = Alignment.Center
        ) {
            Text("←", color = TextPrimary, fontSize = 20.sp)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GameStat("⏱", "%02d:%02d".format(minutes, secs))
            GameStat("🎯", "$moves")
            GameStat("✅", "$matchedPairs/8")
        }
    }
}

@Composable
private fun GameStat(label: String, value: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(CardBack)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, fontSize = 12.sp)
            Text(value, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ProgressBar(matched: Int, total: Int) {
    val animatedProgress by animateFloatAsState(
        targetValue = matched.toFloat() / total.toFloat(),
        animationSpec = tween(600, easing = EaseOutCubic),
        label = "progress"
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Progreso", color = TextSecondary, fontSize = 12.sp)
            Text("$matched / $total pares", color = AccentCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(CardBack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(Brush.horizontalGradient(listOf(AccentCyan, AccentPurple)))
            )
        }
    }
}

@Composable
fun CardItem(card: Card, onClick: () -> Unit) {
    val rotation by animateFloatAsState(
        targetValue = if (card.isFlipped || card.isMatched) 180f else 0f,
        animationSpec = tween(durationMillis = 400, easing = EaseInOutCubic),
        label = "flip"
    )
    val scale by animateFloatAsState(
        targetValue = if (card.isMatched) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "glow_${card.id}")
    val matchGlow by infiniteTransition.animateFloat(
        initialValue = 0.4f, targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1000, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "matchGlow"
    )

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .scale(scale)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (card.isMatched)
                    Modifier.drawBehind {
                        drawRoundRect(
                            color = MatchGreen.copy(alpha = matchGlow * 0.4f),
                            cornerRadius = CornerRadius(14.dp.toPx()),
                            topLeft = Offset(-6f, -6f),
                            size = size.copy(width = size.width + 12f, height = size.height + 12f)
                        )
                    }
                else Modifier
            )
            .background(
                when {
                    card.isMatched -> Brush.linearGradient(
                        listOf(MatchGreen.copy(0.4f), Color(0xFF065F46).copy(0.6f))
                    )
                    card.isFlipped -> Brush.linearGradient(
                        listOf(AccentCyan.copy(0.2f), AccentPurple.copy(0.2f))
                    )
                    else -> Brush.linearGradient(listOf(CardBackLight, CardBack))
                }
            )
            .clickable(
                enabled = !card.isMatched && !card.isFlipped,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (rotation > 90f) {
            // Cara delantera — emoji
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f },
                contentAlignment = Alignment.Center
            ) {
                Text(card.emoji, fontSize = 30.sp, textAlign = TextAlign.Center)
            }
        } else {
            // Cara trasera
            Text("✦", color = AccentCyan.copy(0.6f), fontSize = 20.sp)
        }
    }
}