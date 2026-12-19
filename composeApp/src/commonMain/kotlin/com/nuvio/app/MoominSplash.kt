package com.nuvio.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

private val SplashDeepRed = Color(0xFF5E1A12)
private val SplashRed = Color(0xFFCC0A0D)
private val SplashEmber = Color(0xFFD8340E)
private val SplashOrange = Color(0xFFF87F23)
private val SplashCream = Color(0xFFF0DFCB)

/** Moomin launch splash: red gradient, decorative shapes and the MOOMIN wordmark fading in. */
@Composable
internal fun MoominSplash(onFinished: () -> Unit) {
    val currentOnFinished = rememberUpdatedState(onFinished)
    val shapes = remember { Animatable(0f) }
    val title = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            val a = async { shapes.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
            val b = async { title.animateTo(1f, tween(750, delayMillis = 150, easing = FastOutSlowInEasing)) }
            a.await()
            b.await()
        }
        kotlinx.coroutines.delay(550)
        currentOnFinished.value()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().alpha(shapes.value)) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0f to SplashDeepRed,
                        0.34f to SplashRed,
                        0.66f to SplashEmber,
                        1f to SplashOrange,
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.55f, h),
                ),
            )
            // soft glow
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xCCFF9696), Color(0x4DFF7878), Color.Transparent),
                    center = Offset(w * 0.66f, h * 0.43f),
                    radius = w * 0.31f,
                ),
                radius = w * 0.31f,
                center = Offset(w * 0.66f, h * 0.43f),
            )
            // top-left orange ring
            drawCircle(
                color = SplashOrange.copy(alpha = 0.55f),
                radius = w * 0.17f,
                center = Offset(w * 0.2f, h * 0.31f),
                style = Stroke(width = w * 0.056f),
            )
            // top-right faceted shard
            val sx = w * 0.56f
            val sw = w * 0.46f
            val sh = h * 0.285f
            val light = Path().apply {
                moveTo(sx + sw * 0.06f, 0f); lineTo(sx + sw * 0.62f, 0f)
                lineTo(sx + sw * 0.38f, sh * 0.55f); close()
            }
            val mid = Path().apply {
                moveTo(sx + sw * 0.62f, 0f); lineTo(sx + sw, 0f)
                lineTo(sx + sw, sh * 0.72f); lineTo(sx + sw * 0.38f, sh * 0.55f); close()
            }
            val dark = Path().apply {
                moveTo(sx, sh * 0.36f); lineTo(sx + sw * 0.38f, sh * 0.55f)
                lineTo(sx + sw, sh * 0.72f); lineTo(sx + sw * 0.72f, sh); close()
            }
            drawPath(light, Brush.verticalGradient(listOf(SplashCream, Color(0xFFF0A56A)), endY = sh))
            drawPath(mid, Brush.verticalGradient(listOf(SplashOrange, Color(0xFFCC4A12)), endY = sh))
            drawPath(dark, Brush.verticalGradient(listOf(Color(0xFFE0601A), Color(0xFFA32A0D)), endY = sh))
            // bottom-right thick orange ring
            drawCircle(
                color = SplashOrange,
                radius = w * 0.17f,
                center = Offset(w * 0.77f, h * 0.84f),
                style = Stroke(width = w * 0.077f),
            )
            // bottom-left wedge
            val wedge = Path().apply {
                moveTo(w * 0.036f, h * 0.915f); lineTo(w * 0.364f, h * 0.89f)
                lineTo(w * 0.31f, h); lineTo(w * 0.04f, h); close()
            }
            drawPath(wedge, Brush.linearGradient(listOf(SplashOrange, Color(0xFFCC4A12))))
        }
        Text(
            text = "MOOMIN",
            modifier = Modifier.alpha(title.value).scale(0.92f + 0.08f * title.value),
            color = SplashCream,
            fontSize = 84.sp,
            lineHeight = 88.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 3.sp,
            maxLines = 1,
            softWrap = false,
        )
    }
}
