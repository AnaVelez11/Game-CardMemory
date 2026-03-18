package juego.memoria.features

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import juego.memoria.ui.theme.*

@Composable
fun HomeScreen(onStartGame: () -> Unit) {

    val infiniteTransition = rememberInfiniteTransition(label = "bg")

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            tween(2000, easing = EaseInOutSine), RepeatMode.Reverse
        ), label = "glow"
    )

    val floatY by infiniteTransition.animateFloat(
        initialValue = -8f, targetValue = 8f,
        animationSpec = infiniteRepeatable(
            tween(2500, easing = EaseInOutSine), RepeatMode.Reverse
        ), label = "float"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(DeepNavy, Color(0xFF0D1B35), DeepNavy))
            )
            .drawBehind {
                drawCircle(
                    color = AccentCyan.copy(alpha = glowAlpha * 0.15f),
                    radius = size.width * 0.6f,
                    center = Offset(size.width * 0.5f, size.height * 0.3f)
                )
                drawCircle(
                    color = AccentPurple.copy(alpha = glowAlpha * 0.12f),
                    radius = size.width * 0.5f,
                    center = Offset(size.width * 0.2f, size.height * 0.7f)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // Preview flotante de cartas
            Box(modifier = Modifier.offset(y = floatY.dp).padding(bottom = 28.dp)) {
                EmojiGridPreview()
            }

            // Título principal
            Text(
                text = "MEMORY",
                style = TextStyle(
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 10.sp,
                    brush = Brush.horizontalGradient(
                        listOf(AccentCyan, AccentPurple, AccentPink)
                    ),
                    shadow = Shadow(
                        color = AccentCyan.copy(0.6f),
                        offset = Offset(0f, 4f),
                        blurRadius = 20f
                    )
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = "QUEST",
                style = TextStyle(
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 10.sp,
                    brush = Brush.horizontalGradient(
                        listOf(AccentPurple, AccentPink, AccentGold)
                    ),
                    shadow = Shadow(
                        color = AccentPurple.copy(0.6f),
                        offset = Offset(0f, 4f),
                        blurRadius = 20f
                    )
                ),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "¿Puedes encontrar todos los pares?",
                color = TextSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            // Chips de info
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatChip("🃏", "16 Cartas")
                StatChip("🎯", "8 Pares")
                StatChip("⚡", "4 × 4")
            }

            Spacer(Modifier.height(36.dp))

            // Botón Jugar
            Button(
                onClick = onStartGame,
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(58.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(32.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(listOf(AccentCyan, AccentPurple)),
                            shape = RoundedCornerShape(32.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "▶  JUGAR",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Encuentra todas las parejas para ganar",
                color = TextSecondary.copy(0.5f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun EmojiGridPreview() {
    val items = listOf("🦊" to true, "🐼" to false, "🦁" to true, "🐸" to false)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (emoji, shown) ->
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (shown)
                            Brush.linearGradient(listOf(CardBackLight, CardBack))
                        else
                            Brush.linearGradient(listOf(AccentCyan.copy(0.3f), AccentPurple.copy(0.3f)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (shown) Text(emoji, fontSize = 26.sp)
                else Text("✦", color = AccentCyan, fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun StatChip(icon: String, label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(CardBack)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(icon, fontSize = 14.sp)
            Text(label, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}