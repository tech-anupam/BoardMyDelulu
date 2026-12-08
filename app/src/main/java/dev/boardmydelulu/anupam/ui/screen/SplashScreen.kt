package dev.boardmydelulu.anupam.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.boardmydelulu.anupam.R
import dev.boardmydelulu.anupam.util.LocalLowBatteryMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Clean White Studio intro:
 * Crisp kinetic spring entrance of the real BoardMyDelulu emblem, subtle expanding pulse ripple,
 * sharp typography, and "Made By @tech.anupam" attribution.
 */
@Composable
fun SplashScreen(
    isDataReady: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onAnimationFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lowBattery = LocalLowBatteryMode.current

    val logoScale = remember { Animatable(0.76f) }
    val logoAlpha = remember { Animatable(0f) }
    val rippleProgress = remember { Animatable(0f) }
    var showWordmark by remember { mutableStateOf(false) }

    LaunchedEffect(lowBattery) {
        if (lowBattery) {
            logoScale.snapTo(1f)
            logoAlpha.snapTo(1f)
            rippleProgress.snapTo(1f)
            showWordmark = true
            delay(280)
            onAnimationFinished()
            return@LaunchedEffect
        }

        launch {
            logoAlpha.animateTo(1f, tween(220))
        }
        launch {
            logoScale.animateTo(
                1f,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            delay(90)
            rippleProgress.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }

        delay(170)
        showWordmark = true
        delay(850)
        onAnimationFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center
            ) {
                val p = rippleProgress.value
                if (p > 0.01f && p < 0.99f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color(0xFF5B47E8).copy(alpha = (1f - p) * 0.22f),
                            radius = size.minDimension * (0.28f + 0.22f * p),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                Image(
                    painter = painterResource(id = R.drawable.brand_logo),
                    contentDescription = "BoardMyDelulu Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(96.dp)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            alpha = logoAlpha.value
                        }
                        .shadow(14.dp, RoundedCornerShape(26.dp), ambientColor = Color.Black.copy(alpha = 0.14f))
                        .clip(RoundedCornerShape(26.dp))
                )
            }

            Spacer(Modifier.height(10.dp))

            AnimatedVisibility(
                visible = showWordmark,
                enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 3 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "BoardMyDelulu",
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp),
                        color = Color(0xFF11131A)
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFF3F4FA)
                    ) {
                        Text(
                            text = "Made By @tech.anupam",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF5B47E8),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (error != null && !isDataReady) {
                Spacer(Modifier.height(18.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD32F2F)
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onRetry) { Text("Retry") }
            }
        }
    }
}
