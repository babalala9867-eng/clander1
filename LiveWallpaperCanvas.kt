package com.noorcalendar.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.noorcalendar.app.data.WallpaperId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiveWallpaperCanvas(
    wallpaper: WallpaperId,
    nightMode: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wallpaper_anim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val gradientColors = when (wallpaper) {
            WallpaperId.ISLAMIC_EMERALD -> if (nightMode) {
                listOf(Color(0xFF021B17), Color(0xFF04382B), Color(0xFF065F46))
            } else {
                listOf(Color(0xFF042F2E), Color(0xFF065F46), Color(0xFF0F766E))
            }
            WallpaperId.MOONLIT_NIGHT -> listOf(
                Color(0xFF050816), Color(0xFF0F1B3D), Color(0xFF172554)
            )
            WallpaperId.MOUNTAIN_DAWN -> listOf(
                Color(0xFF1E293B), Color(0xFF9A3412), Color(0xFFF59E0B)
            )
            WallpaperId.GOLDEN_DUNES -> listOf(
                Color(0xFF451A03), Color(0xFF92400E), Color(0xFFD97706)
            )
            WallpaperId.OCEAN_WAVES -> listOf(
                Color(0xFF041C2C), Color(0xFF075985), Color(0xFF0284C7)
            )
            WallpaperId.RAINY_BOKEH -> listOf(
                Color(0xFF0B1320), Color(0xFF162235), Color(0xFF1F2F46)
            )
        }

        drawRect(
            brush = Brush.verticalGradient(colors = gradientColors),
            size = size
        )

        when (wallpaper) {
            WallpaperId.ISLAMIC_EMERALD -> {
                val radius = minOf(w, h) * 0.22f
                val step = radius * 2.1f
                var gx = 0f
                while (gx <= w + step) {
                    var gy = 0f
                    while (gy <= h + step) {
                        rotate(degrees = phase * 18f, pivot = Offset(gx, gy)) {
                            drawCircle(
                                color = Color(0x22E6C25A),
                                radius = radius * 0.55f,
                                center = Offset(gx, gy),
                                style = Stroke(width = 2f)
                            )
                            drawRect(
                                color = Color(0x1EE6C25A),
                                topLeft = Offset(gx - radius * 0.5f, gy - radius * 0.5f),
                                size = androidx.compose.ui.geometry.Size(radius, radius),
                                style = Stroke(width = 2f)
                            )
                        }
                        gy += step
                    }
                    gx += step
                }
            }

            WallpaperId.MOONLIT_NIGHT -> {
                for (i in 0 until 36) {
                    val sx = ((i * 73) % 100) / 100f * w
                    val sy = ((i * 41) % 100) / 100f * h
                    val alpha = 0.35f + 0.55f * ((sin(phase * 2f + i) + 1f) / 2f)
                    drawCircle(
                        color = Color.White.copy(alpha = alpha),
                        radius = if (i % 3 == 0) 4f else 2.2f,
                        center = Offset(sx, sy)
                    )
                }
                val moonCenter = Offset(w * 0.8f, h * 0.18f)
                val moonRadius = minOf(w, h) * 0.08f
                drawCircle(color = Color(0xFFFEF3C7), radius = moonRadius, center = moonCenter)
                drawCircle(
                    color = Color(0xFF0A122C),
                    radius = moonRadius * 0.86f,
                    center = Offset(moonCenter.x - moonRadius * 0.35f, moonCenter.y - moonRadius * 0.12f)
                )
            }

            WallpaperId.MOUNTAIN_DAWN, WallpaperId.GOLDEN_DUNES, WallpaperId.OCEAN_WAVES -> {
                for (layer in 0 until 4) {
                    val wavePath = Path().apply {
                        moveTo(0f, h)
                        val baseY = h * (0.52f + layer * 0.11f)
                        var x = 0f
                        while (x <= w) {
                            val y = baseY + sin(x * 0.008f + phase + layer * 1.2f) * 32f
                            lineTo(x, y)
                            x += 18f
                        }
                        lineTo(w, h)
                        close()
                    }
                    val overlay = when (wallpaper) {
                        WallpaperId.OCEAN_WAVES -> Color(0x28BAE6FD)
                        WallpaperId.GOLDEN_DUNES -> Color(0x28FCD34D)
                        else -> Color(0x440F172A)
                    }
                    drawPath(path = wavePath, color = overlay)
                }
            }

            WallpaperId.RAINY_BOKEH -> {
                for (i in 0 until 32) {
                    val rx = ((i * 37) % 100) / 100f * w
                    val ry = ((((i * 29) / 100f) + phase / (2f * PI.toFloat())) % 1f) * h
                    drawLine(
                        color = Color(0x40CBD5E1),
                        start = Offset(rx, ry),
                        end = Offset(rx + 6f, ry + 24f),
                        strokeWidth = 2f
                    )
                }
            }
        }
    }
}
