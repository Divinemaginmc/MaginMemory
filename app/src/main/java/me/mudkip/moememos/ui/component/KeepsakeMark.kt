package me.mudkip.moememos.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.mudkip.moememos.ui.theme.TimelessAmber
import me.mudkip.moememos.ui.theme.TimelessGold
import me.mudkip.moememos.ui.theme.TimelessGoldSoft

/**
 * The Keepsake: a golden hourglass inside an amber crystal capsule.
 * Drawn in Compose Canvas so it scales crisply and stays lightweight.
 */
@Composable
fun KeepsakeMark(
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    accent: Color = TimelessGold,
    glow: Color = TimelessAmber,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        // Warm halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(cx, cy - h * 0.08f),
                radius = w * 0.52f
            ),
            radius = w * 0.52f,
            center = Offset(cx, cy)
        )

        // Capsule body
        val capsuleW = w * 0.46f
        val capsuleH = h * 0.72f
        val capsuleLeft = cx - capsuleW / 2f
        val capsuleTop = cy - capsuleH / 2f
        val capsuleCorner = CornerRadius(capsuleW * 0.22f, capsuleW * 0.22f)

        // Outer capsule
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFE7C07A), Color(0xFFC98A42), Color(0xFFB06D2D)),
                start = Offset(capsuleLeft, capsuleTop),
                end = Offset(capsuleLeft + capsuleW, capsuleTop + capsuleH)
            ),
            topLeft = Offset(capsuleLeft, capsuleTop),
            size = Size(capsuleW, capsuleH),
            cornerRadius = capsuleCorner
        )

        // Inner glass
        val inset = capsuleW * 0.08f
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFF6E4BE), Color(0xFFEBCB8C), Color(0xFFD8A55A)),
                start = Offset(capsuleLeft + inset, capsuleTop + inset),
                end = Offset(capsuleLeft + capsuleW - inset, capsuleTop + capsuleH - inset)
            ),
            topLeft = Offset(capsuleLeft + inset, capsuleTop + inset),
            size = Size(capsuleW - inset * 2, capsuleH - inset * 2),
            cornerRadius = CornerRadius(capsuleW * 0.18f, capsuleW * 0.18f)
        )

        // Glass highlight
        val highlight = Path().apply {
            moveTo(capsuleLeft + capsuleW * 0.18f, capsuleTop + capsuleH * 0.16f)
            cubicTo(
                capsuleLeft + capsuleW * 0.18f, capsuleTop + capsuleH * 0.05f,
                capsuleLeft + capsuleW * 0.45f, capsuleTop + capsuleH * 0.05f,
                capsuleLeft + capsuleW * 0.40f, capsuleTop + capsuleH * 0.16f
            )
            lineTo(capsuleLeft + capsuleW * 0.30f, capsuleTop + capsuleH * 0.62f)
            cubicTo(
                capsuleLeft + capsuleW * 0.28f, capsuleTop + capsuleH * 0.74f,
                capsuleLeft + capsuleW * 0.20f, capsuleTop + capsuleH * 0.74f,
                capsuleLeft + capsuleW * 0.18f, capsuleTop + capsuleH * 0.62f
            )
            close()
        }
        drawPath(highlight, color = Color.White.copy(alpha = 0.22f))

        // Top/bottom caps
        val capH = capsuleH * 0.085f
        drawRoundRect(
            color = Color(0xFFB87433),
            topLeft = Offset(capsuleLeft + capsuleW * 0.08f, capsuleTop + capsuleH * 0.03f),
            size = Size(capsuleW * 0.84f, capH),
            cornerRadius = CornerRadius(capH / 2f, capH / 2f)
        )
        drawRoundRect(
            color = TimelessGoldSoft.copy(alpha = 0.75f),
            topLeft = Offset(capsuleLeft + capsuleW * 0.14f, capsuleTop + capsuleH * 0.045f),
            size = Size(capsuleW * 0.62f, capH * 0.28f),
            cornerRadius = CornerRadius(capH, capH)
        )
        drawRoundRect(
            color = Color(0xFFB87433),
            topLeft = Offset(capsuleLeft + capsuleW * 0.08f, capsuleTop + capsuleH - capsuleH * 0.115f),
            size = Size(capsuleW * 0.84f, capH),
            cornerRadius = CornerRadius(capH / 2f, capH / 2f)
        )

        // Hourglass frame
        val hgLeft = cx - capsuleW * 0.24f
        val hgRight = cx + capsuleW * 0.24f
        val hgTop = capsuleTop + capsuleH * 0.20f
        val hgBottom = capsuleTop + capsuleH * 0.80f
        val hgMidY = (hgTop + hgBottom) / 2f
        val neck = capsuleW * 0.045f
        val frameColor = Color(0xFFAA6528)

        fun drawHourglassFrame() {
            val p = Path().apply {
                moveTo(hgLeft, hgTop)
                lineTo(hgRight, hgTop)
                lineTo(hgRight, hgTop + capsuleH * 0.03f)
                lineTo(hgRight - capsuleW * 0.08f, hgTop + capsuleH * 0.03f)
                lineTo(hgRight - capsuleW * 0.08f, hgTop + capsuleH * 0.18f)
                cubicTo(
                    hgRight - capsuleW * 0.08f, hgMidY - capsuleH * 0.08f,
                    cx + neck * 2.4f, hgMidY - capsuleH * 0.04f,
                    cx + neck, hgMidY
                )
                cubicTo(
                    cx + neck * 2.4f, hgMidY + capsuleH * 0.04f,
                    hgRight - capsuleW * 0.08f, hgMidY + capsuleH * 0.08f,
                    hgRight - capsuleW * 0.08f, hgBottom - capsuleH * 0.18f
                )
                lineTo(hgRight - capsuleW * 0.08f, hgBottom - capsuleH * 0.03f)
                lineTo(hgRight, hgBottom - capsuleH * 0.03f)
                lineTo(hgRight, hgBottom)
                lineTo(hgLeft, hgBottom)
                lineTo(hgLeft, hgBottom - capsuleH * 0.03f)
                lineTo(hgLeft + capsuleW * 0.08f, hgBottom - capsuleH * 0.03f)
                lineTo(hgLeft + capsuleW * 0.08f, hgBottom - capsuleH * 0.18f)
                cubicTo(
                    hgLeft + capsuleW * 0.08f, hgMidY + capsuleH * 0.08f,
                    cx - neck * 2.4f, hgMidY + capsuleH * 0.04f,
                    cx - neck, hgMidY
                )
                cubicTo(
                    cx - neck * 2.4f, hgMidY - capsuleH * 0.04f,
                    hgLeft + capsuleW * 0.08f, hgMidY - capsuleH * 0.08f,
                    hgLeft + capsuleW * 0.08f, hgTop + capsuleH * 0.18f
                )
                lineTo(hgLeft + capsuleW * 0.08f, hgTop + capsuleH * 0.03f)
                lineTo(hgLeft, hgTop + capsuleH * 0.03f)
                close()
            }
            drawPath(p, color = frameColor)
            drawPath(p, color = Color(0xFFEAC27B).copy(alpha = 0.35f), style = Stroke(width = w * 0.004f))
        }
        drawHourglassFrame()

        // Top chamber sand/glass
        val topGlass = Path().apply {
            moveTo(cx - capsuleW * 0.13f, hgTop + capsuleH * 0.055f)
            lineTo(cx + capsuleW * 0.13f, hgTop + capsuleH * 0.055f)
            lineTo(cx + capsuleW * 0.13f, hgTop + capsuleH * 0.17f)
            cubicTo(
                cx + capsuleW * 0.13f, hgMidY - capsuleH * 0.10f,
                cx + neck * 1.8f, hgMidY - capsuleH * 0.05f,
                cx, hgMidY - capsuleH * 0.015f
            )
            cubicTo(
                cx - neck * 1.8f, hgMidY - capsuleH * 0.05f,
                cx - capsuleW * 0.13f, hgMidY - capsuleH * 0.10f,
                cx - capsuleW * 0.13f, hgTop + capsuleH * 0.17f
            )
            close()
        }
        drawPath(topGlass, color = Color(0xFFFFF8EA).copy(alpha = 0.72f))

        val topSand = Path().apply {
            moveTo(cx - capsuleW * 0.10f, hgTop + capsuleH * 0.13f)
            lineTo(cx + capsuleW * 0.10f, hgTop + capsuleH * 0.13f)
            lineTo(cx + capsuleW * 0.10f, hgTop + capsuleH * 0.17f)
            cubicTo(
                cx + capsuleW * 0.10f, hgMidY - capsuleH * 0.11f,
                cx + neck * 1.4f, hgMidY - capsuleH * 0.06f,
                cx, hgMidY - capsuleH * 0.025f
            )
            cubicTo(
                cx - neck * 1.4f, hgMidY - capsuleH * 0.06f,
                cx - capsuleW * 0.10f, hgMidY - capsuleH * 0.11f,
                cx - capsuleW * 0.10f, hgTop + capsuleH * 0.17f
            )
            close()
        }
        drawPath(topSand, brush = Brush.verticalGradient(listOf(Color(0xFFF3D28E), accent)))

        // Bottom chamber
        val bottomGlass = Path().apply {
            moveTo(cx, hgMidY + capsuleH * 0.015f)
            cubicTo(
                cx + neck * 1.8f, hgMidY + capsuleH * 0.05f,
                cx + capsuleW * 0.13f, hgMidY + capsuleH * 0.10f,
                cx + capsuleW * 0.13f, hgBottom - capsuleH * 0.17f
            )
            lineTo(cx + capsuleW * 0.13f, hgBottom - capsuleH * 0.055f)
            lineTo(cx - capsuleW * 0.13f, hgBottom - capsuleH * 0.055f)
            lineTo(cx - capsuleW * 0.13f, hgBottom - capsuleH * 0.17f)
            cubicTo(
                cx - capsuleW * 0.13f, hgMidY + capsuleH * 0.10f,
                cx - neck * 1.8f, hgMidY + capsuleH * 0.05f,
                cx, hgMidY + capsuleH * 0.015f
            )
            close()
        }
        drawPath(bottomGlass, color = Color(0xFFFFF6DE).copy(alpha = 0.58f))

        val bottomSand = Path().apply {
            moveTo(cx - capsuleW * 0.12f, hgBottom - capsuleH * 0.055f)
            lineTo(cx + capsuleW * 0.12f, hgBottom - capsuleH * 0.055f)
            lineTo(cx + capsuleW * 0.12f, hgBottom - capsuleH * 0.12f)
            cubicTo(
                cx + capsuleW * 0.08f, hgBottom - capsuleH * 0.20f,
                cx + capsuleW * 0.03f, hgBottom - capsuleH * 0.24f,
                cx, hgBottom - capsuleH * 0.28f
            )
            cubicTo(
                cx - capsuleW * 0.03f, hgBottom - capsuleH * 0.24f,
                cx - capsuleW * 0.08f, hgBottom - capsuleH * 0.20f,
                cx - capsuleW * 0.12f, hgBottom - capsuleH * 0.12f
            )
            close()
        }
        drawPath(bottomSand, brush = Brush.verticalGradient(listOf(accent, Color(0xFFCC8A3B))))

        // The falling grain — "one preserved moment"
        drawCircle(
            color = Color(0xFFFBE29A),
            radius = capsuleW * 0.032f,
            center = Offset(cx, hgMidY + capsuleH * 0.01f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.8f),
            radius = capsuleW * 0.012f,
            center = Offset(cx - capsuleW * 0.008f, hgMidY + capsuleH * 0.003f)
        )

        // Subtle M fold hint in top chamber
        val m = Path().apply {
            moveTo(cx - capsuleW * 0.06f, hgTop + capsuleH * 0.09f)
            lineTo(cx, hgTop + capsuleH * 0.14f)
            lineTo(cx + capsuleW * 0.06f, hgTop + capsuleH * 0.09f)
        }
        drawPath(m, color = Color(0xFFB07A45).copy(alpha = 0.28f), style = Stroke(width = w * 0.008f))

        // Edge shadow
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, Color(0x22000000)),
                startX = cx + capsuleW * 0.15f,
                endX = capsuleLeft + capsuleW
            ),
            topLeft = Offset(capsuleLeft + inset, capsuleTop + inset),
            size = Size(capsuleW - inset * 2, capsuleH - inset * 2),
            cornerRadius = CornerRadius(capsuleW * 0.18f, capsuleW * 0.18f)
        )
    }
}
