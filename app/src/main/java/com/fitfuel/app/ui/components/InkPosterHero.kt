package com.fitfuel.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts

/**
 * Original woodblock-inspired editorial hero banner for FITFUEL.
 * Features a warm ochre disc, delicate botanical ink-leaf sprig,
 * minimalist grain bowl + dumbbell silhouette, and vermilion stamp seal.
 */
@Composable
fun InkPosterHero(
    greeting: String,
    remainingKcal: Int,
    goalKcal: Int,
    streakDays: Int,
    onCustomizeClick: () -> Unit,
    onGoalsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inkColor = FitColors.textPrimary
    val paperColor = FitColors.surface
    val ochreColor = FitColors.carbs
    val sealColor = Color(0xFFB34232)
    val isOver = remainingKcal < 0

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(paperColor)
            .border(1.dp, FitColors.border, RoundedCornerShape(24.dp))
    ) {
        // Original decorative botanical bamboo-leaf sprig & woodblock centerpiece
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
        ) {
            val w = size.width
            val h = size.height

            // Delicate top-left bamboo stem & leaves in monochrome ink
            val stemPath = Path().apply {
                moveTo(-8f, h * 0.24f)
                quadraticBezierTo(w * 0.14f, h * 0.16f, w * 0.28f, h * 0.04f)
            }
            drawPath(stemPath, color = inkColor, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))

            val leafCoords = listOf(
                Triple(w * 0.05f, h * 0.16f, -32f),
                Triple(w * 0.13f, h * 0.12f, 22f),
                Triple(w * 0.18f, h * 0.08f, -18f),
                Triple(w * 0.23f, h * 0.13f, 40f),
                Triple(w * 0.09f, h * 0.25f, 18f)
            )
            leafCoords.forEach { (lx, ly, angleOffset) ->
                val leaf = Path().apply {
                    moveTo(lx, ly)
                    quadraticBezierTo(lx + 18.dp.toPx(), ly - 10.dp.toPx() + angleOffset * 0.2f, lx + 30.dp.toPx(), ly + angleOffset * 0.45f)
                    quadraticBezierTo(lx + 14.dp.toPx(), ly + 10.dp.toPx() + angleOffset * 0.15f, lx, ly)
                    close()
                }
                drawPath(leaf, color = inkColor.copy(alpha = 0.88f))
            }

            // Soft organic warm ochre sun disc behind silhouette centerpiece
            val centerX = w * 0.50f
            val centerY = h * 0.56f
            drawCircle(
                color = ochreColor.copy(alpha = 0.72f),
                radius = 58.dp.toPx(),
                center = Offset(centerX, centerY)
            )

            // Secondary subtle sage ink crescent shadow at base
            drawArc(
                color = inkColor.copy(alpha = 0.10f),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(centerX - 68.dp.toPx(), centerY + 34.dp.toPx()),
                size = Size(136.dp.toPx(), 20.dp.toPx()),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Subtle steam curls above grain bowl
            val steam1 = Path().apply {
                moveTo(centerX - 28.dp.toPx(), centerY - 22.dp.toPx())
                quadraticBezierTo(centerX - 36.dp.toPx(), centerY - 36.dp.toPx(), centerX - 24.dp.toPx(), centerY - 46.dp.toPx())
            }
            val steam2 = Path().apply {
                moveTo(centerX - 14.dp.toPx(), centerY - 24.dp.toPx())
                quadraticBezierTo(centerX - 8.dp.toPx(), centerY - 38.dp.toPx(), centerX - 18.dp.toPx(), centerY - 50.dp.toPx())
            }
            drawPath(steam1, color = inkColor.copy(alpha = 0.65f), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
            drawPath(steam2, color = inkColor.copy(alpha = 0.55f), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

            // Wholesome grain bowl (left of centerpiece) in crisp charcoal ink
            val bowlLeft = centerX - 54.dp.toPx()
            val bowlTop = centerY - 6.dp.toPx()
            val bowlPath = Path().apply {
                moveTo(bowlLeft, bowlTop)
                lineTo(bowlLeft + 62.dp.toPx(), bowlTop)
                cubicTo(
                    bowlLeft + 58.dp.toPx(), bowlTop + 34.dp.toPx(),
                    bowlLeft + 4.dp.toPx(), bowlTop + 34.dp.toPx(),
                    bowlLeft, bowlTop
                )
                close()
            }
            drawPath(bowlPath, color = inkColor)
            // Grain mound highlight dots inside rim
            drawArc(
                color = paperColor.copy(alpha = 0.9f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(bowlLeft + 8.dp.toPx(), bowlTop - 13.dp.toPx()),
                size = Size(46.dp.toPx(), 24.dp.toPx()),
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )
            // Bowl foot
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(bowlLeft + 18.dp.toPx(), bowlTop + 26.dp.toPx()),
                size = Size(26.dp.toPx(), 6.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            // Minimalist chopsticks line accent
            drawLine(
                color = inkColor,
                start = Offset(bowlLeft + 42.dp.toPx(), bowlTop - 6.dp.toPx()),
                end = Offset(bowlLeft + 68.dp.toPx(), bowlTop - 28.dp.toPx()),
                strokeWidth = 2.4.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Minimalist woodblock dumbbell (right/lower foreground)
            val dbX = centerX + 20.dp.toPx()
            val dbY = centerY + 18.dp.toPx()
            // Bar
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(dbX - 4.dp.toPx(), dbY - 3.dp.toPx()),
                size = Size(48.dp.toPx(), 6.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            // Left plates
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(dbX - 2.dp.toPx(), dbY - 19.dp.toPx()),
                size = Size(8.dp.toPx(), 38.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            drawRoundRect(
                color = paperColor,
                topLeft = Offset(dbX + 0.5.dp.toPx(), dbY - 12.dp.toPx()),
                size = Size(3.dp.toPx(), 24.dp.toPx()),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
            )
            // Right plates
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(dbX + 34.dp.toPx(), dbY - 19.dp.toPx()),
                size = Size(8.dp.toPx(), 38.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            drawRoundRect(
                color = paperColor,
                topLeft = Offset(dbX + 36.5.dp.toPx(), dbY - 12.dp.toPx()),
                size = Size(3.dp.toPx(), 24.dp.toPx()),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
            )
            // Subtle bottom grounding hairline
            drawLine(
                color = inkColor.copy(alpha = 0.25f),
                start = Offset(w * 0.14f, h * 0.80f),
                end = Offset(w * 0.86f, h * 0.80f),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Foreground poster typography & controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Spacer(modifier = Modifier.width(68.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "FITFUEL",
                        fontFamily = FitFonts.display,
                        fontSize = 31.sp,
                        letterSpacing = 4.sp,
                        color = inkColor
                    )
                    Text(
                        text = greeting.uppercase(java.util.Locale.US),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                        color = FitColors.textSecondary
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Vermilion square seal button (opens theme/palette)
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(sealColor)
                            .clickable { onCustomizeClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "FF",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF8F3E9),
                            letterSpacing = 0.5.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.dp, FitColors.border, CircleShape)
                            .clickable { onGoalsClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = "Goals",
                            tint = FitColors.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(126.dp))

            // Hairline pill summary at bottom of poster
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isOver) "${-remainingKcal} kcal over goal" else "$remainingKcal kcal left",
                    fontFamily = FitFonts.display,
                    fontSize = 19.sp,
                    color = if (isOver) FitColors.danger else inkColor
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$streakDays DAY STREAK",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = FitColors.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(FitColors.primaryDim)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                    Text(
                        text = "Goal $goalKcal",
                        fontSize = 10.sp,
                        color = FitColors.textSecondary
                    )
                }
            }
        }
    }
}

/**
 * Reference-inspired muted sand rounded action tile with monochrome ink line-art icon,
 * serif label, and spaced uppercase subtitle.
 */
@Composable
fun InkActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    detail: String,
    backgroundColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ink = FitColors.textPrimary
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(backgroundColor)
            .border(1.dp, FitColors.border, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(1.3.dp, ink.copy(alpha = 0.72f), CircleShape)
                    .background(FitColors.surface.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = ink, modifier = Modifier.size(20.dp))
            }
            Text(
                text = title,
                fontFamily = FitFonts.display,
                fontSize = 18.sp,
                color = ink,
                maxLines = 1
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = FitColors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = detail,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = FitColors.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
