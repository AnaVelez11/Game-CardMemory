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
import androidx.compose.ui.draw.scale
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
fun ResultScreen(
    moves: Int,
    elapsedSeconds: Int,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit
) {
    val minutes = elapsedSeconds / 60
    val secs = elapsedSeconds % 60
    val timeStr = "%02d:%02d".format(minutes, secs)

    val stars = when {
        moves <= 12 -> 3
        moves <= 18 -> 2
        else -> 1
    }

    val infiniteTransition = rememberInfiniteTransition(label = "result")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f, targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1500, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "glow"
    )

    val trophyScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "trophy"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepNavy, Color(0xFF0D1B35), DeepNavy)))
            .drawBehind {
                drawCircle(
                    color = AccentGold.copy(alpha = glowAlpha * 0.1f),
                    radius = size.width * 0.7f,
                    center = Offset(size.width * 0.5f, size.height * 0.3f)
                )
                drawCircle(
                    color = AccentPurple.copy(alpha = glowAlpha * 0.08f),
                    radius = size.width * 0.5f,
                    center = Offset(size.width * 0.5f, size.height * 0.65f)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Text("🏆", fontSize = 80.sp, modifier = Modifier.scale(trophyScale))

            Spacer(Modifier.height(12.dp))

            Text(
                text = "¡VICTORIA!",
                style = TextStyle(
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 6.sp,
                    brush = Brush.horizontalGradient(listOf(AccentGold, AccentCyan, AccentPink)),
                    shadow = Shadow(AccentGold.copy(0.5f), Offset(0f, 4f), 16f)
                )
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Encontraste todos los pares",
                color = TextSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            // Estrellas
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 1..3) {
                    Text(
                        text = if (i <= stars) "⭐" else "☆",
                        fontSize = if (i <= stars) 36.sp else 28.sp
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // Tarjeta de stats
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(CardBackLight, SurfaceCard)))
                    .padding(24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        "RESULTADO",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ResultStat("🎯", "Movimientos", "$moves")
                        ResultStat("⏱", "Tiempo", timeStr)
                        ResultStat("⭐", "Estrellas", "$stars / 3")
                    }

                    val msg = when (stars) {
                        3 -> "🔥 ¡Memoria perfecta! Eres increíble."
                        2 -> "💪 ¡Muy bien! Sigue practicando."
                        else -> "🌱 Continúa mejorando tu memoria."
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentCyan.copy(0.08f))
                            .padding(12.dp)
                    ) {
                        Text(msg, color = AccentCyan, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // Botón Jugar de nuevo
            Button(
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(28.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(listOf(AccentCyan, AccentPurple)),
                            shape = RoundedCornerShape(28.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🔄  JUGAR DE NUEVO", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Botón Inicio
            Button(
                onClick = onHome,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CardBack),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("🏠  INICIO", color = TextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Medium, letterSpacing = 2.sp)
            }
        }
    }
}

@Composable
private fun ResultStat(icon: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 24.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}