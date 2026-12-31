package com.kms0701.mypetworld.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.kms0701.mypetworld.model.CareEffectType
import com.kms0701.mypetworld.model.GrowthStage
import com.kms0701.mypetworld.model.PetSpecies
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PetCharacterCanvas(
    species: PetSpecies,
    stage: GrowthStage,
    isSleeping: Boolean = false,
    activeEffect: CareEffectType = CareEffectType.NONE,
    hatId: String? = null,
    faceId: String? = null,
    neckId: String? = null,
    silhouetteMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "petAnim")
    val bounce by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSleeping) 1800 else 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )
    val effectPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "effectPhase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Stage scale factor: Baby is smallest & rounder, Adult is largest & majestic
        val stageScale = when (stage) {
            GrowthStage.BABY -> 0.78f
            GrowthStage.CHILD -> 0.88f
            GrowthStage.TEEN -> 0.96f
            GrowthStage.ADULT -> 1.05f
        }

        val unit = minOf(w, h) * 0.34f * stageScale
        val floatOffset = if (isSleeping) bounce * 4f else -bounce * (unit * 0.08f)
        val bodyCenterY = h * 0.64f + floatOffset
        val headCenterY = bodyCenterY - unit * (if (stage == GrowthStage.BABY) 0.70f else 0.84f)

        // Colors per species (or silhouette)
        val primaryColor = if (silhouetteMode) {
            Color(0xFF8C7E74)
        } else when (species) {
            PetSpecies.PUPPY -> Color(0xFFE6B17E)
            PetSpecies.KITTY -> Color(0xFFFFCBA4)
            PetSpecies.BUNNY -> Color(0xFFFFF5F7)
        }
        val secondaryColor = if (silhouetteMode) {
            Color(0xFF776A61)
        } else when (species) {
            PetSpecies.PUPPY -> Color(0xFF9C6644)
            PetSpecies.KITTY -> Color(0xFFF4A261)
            PetSpecies.BUNNY -> Color(0xFFFFC2D1)
        }
        val bellyColor = if (silhouetteMode) Color(0xFF9B8E84) else Color(0xFFFFF8F0)
        val outlineColor = if (silhouetteMode) Color(0xFF6B5E55) else Color(0xFF4A3728)

        // Ground shadow
        drawOval(
            color = Color(0x334A3728),
            topLeft = Offset(cx - unit * 0.82f, h * 0.82f),
            size = Size(unit * 1.64f, unit * 0.28f)
        )

        // Adult aura glow
        if (!silhouetteMode && stage == GrowthStage.ADULT) {
            drawCircle(
                color = Color(0x33FFD166),
                radius = unit * 1.48f,
                center = Offset(cx, bodyCenterY - unit * 0.35f)
            )
        }

        // Tail behind body
        drawPetTail(
            species = species,
            cx = cx,
            bodyY = bodyCenterY,
            unit = unit,
            wag = bounce,
            color = secondaryColor,
            outline = outlineColor
        )

        // Body
        val bodyW = unit * (if (stage == GrowthStage.BABY) 1.24f else 1.38f)
        val bodyH = unit * (if (stage == GrowthStage.BABY) 1.02f else 1.22f)
        drawOval(
            color = primaryColor,
            topLeft = Offset(cx - bodyW / 2f, bodyCenterY - bodyH / 2f),
            size = Size(bodyW, bodyH)
        )
        drawOval(
            color = outlineColor,
            topLeft = Offset(cx - bodyW / 2f, bodyCenterY - bodyH / 2f),
            size = Size(bodyW, bodyH),
            style = Stroke(width = unit * 0.055f)
        )
        // Belly patch
        drawOval(
            color = bellyColor,
            topLeft = Offset(cx - bodyW * 0.30f, bodyCenterY - bodyH * 0.22f),
            size = Size(bodyW * 0.60f, bodyH * 0.62f)
        )

        // Little paws
        val pawRadius = unit * 0.20f
        drawCircle(primaryColor, radius = pawRadius, center = Offset(cx - bodyW * 0.28f, bodyCenterY + bodyH * 0.44f))
        drawCircle(outlineColor, radius = pawRadius, center = Offset(cx - bodyW * 0.28f, bodyCenterY + bodyH * 0.44f), style = Stroke(unit * 0.045f))
        drawCircle(primaryColor, radius = pawRadius, center = Offset(cx + bodyW * 0.28f, bodyCenterY + bodyH * 0.44f))
        drawCircle(outlineColor, radius = pawRadius, center = Offset(cx + bodyW * 0.28f, bodyCenterY + bodyH * 0.44f), style = Stroke(unit * 0.045f))

        // Neck accessories (behind chin, on neck)
        if (!silhouetteMode && neckId != null) {
            drawNeckAccessory(neckId, cx, bodyCenterY - bodyH * 0.38f, unit)
        }

        // Ears behind/beside head
        val headRadius = unit * (if (stage == GrowthStage.BABY) 0.78f else 0.74f)
        drawPetEars(
            species = species,
            cx = cx,
            headY = headCenterY,
            headR = headRadius,
            primary = primaryColor,
            secondary = secondaryColor,
            outline = outlineColor,
            stage = stage
        )

        // Head
        drawCircle(
            color = primaryColor,
            radius = headRadius,
            center = Offset(cx, headCenterY)
        )
        drawCircle(
            color = outlineColor,
            radius = headRadius,
            center = Offset(cx, headCenterY),
            style = Stroke(width = unit * 0.055f)
        )

        if (!silhouetteMode) {
            // Rosy cheeks
            val cheekColor = Color(0xFFFF8FAB).copy(alpha = 0.55f)
            drawOval(
                color = cheekColor,
                topLeft = Offset(cx - headRadius * 0.68f, headCenterY + headRadius * 0.08f),
                size = Size(headRadius * 0.30f, headRadius * 0.18f)
            )
            drawOval(
                color = cheekColor,
                topLeft = Offset(cx + headRadius * 0.38f, headCenterY + headRadius * 0.08f),
                size = Size(headRadius * 0.30f, headRadius * 0.18f)
            )

            // Eyes
            val eyeY = headCenterY - headRadius * 0.08f
            val eyeOffsetX = headRadius * 0.36f
            val isHappySquint = activeEffect == CareEffectType.PETTING || activeEffect == CareEffectType.EATING || activeEffect == CareEffectType.LEVEL_UP
            if (isSleeping) {
                // Closed peaceful sleeping eyes
                drawArc(
                    color = outlineColor,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - eyeOffsetX - headRadius * 0.14f, eyeY - headRadius * 0.06f),
                    size = Size(headRadius * 0.28f, headRadius * 0.18f),
                    style = Stroke(width = unit * 0.05f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = outlineColor,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx + eyeOffsetX - headRadius * 0.14f, eyeY - headRadius * 0.06f),
                    size = Size(headRadius * 0.28f, headRadius * 0.18f),
                    style = Stroke(width = unit * 0.05f, cap = StrokeCap.Round)
                )
            } else if (isHappySquint) {
                // Happy ^ ^ eyes
                drawArc(
                    color = outlineColor,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - eyeOffsetX - headRadius * 0.14f, eyeY - headRadius * 0.08f),
                    size = Size(headRadius * 0.28f, headRadius * 0.20f),
                    style = Stroke(width = unit * 0.055f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = outlineColor,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx + eyeOffsetX - headRadius * 0.14f, eyeY - headRadius * 0.08f),
                    size = Size(headRadius * 0.28f, headRadius * 0.20f),
                    style = Stroke(width = unit * 0.055f, cap = StrokeCap.Round)
                )
            } else {
                val eyeR = headRadius * 0.135f
                drawCircle(outlineColor, radius = eyeR, center = Offset(cx - eyeOffsetX, eyeY))
                drawCircle(outlineColor, radius = eyeR, center = Offset(cx + eyeOffsetX, eyeY))
                // Eye sparkle highlights
                drawCircle(Color.White, radius = eyeR * 0.36f, center = Offset(cx - eyeOffsetX - eyeR * 0.26f, eyeY - eyeR * 0.26f))
                drawCircle(Color.White, radius = eyeR * 0.36f, center = Offset(cx + eyeOffsetX - eyeR * 0.26f, eyeY - eyeR * 0.26f))
            }

            // Nose & cute mouth
            val noseY = headCenterY + headRadius * 0.14f
            if (species == PetSpecies.PUPPY) {
                // Puppy snout
                drawOval(
                    color = bellyColor,
                    topLeft = Offset(cx - headRadius * 0.30f, noseY - headRadius * 0.12f),
                    size = Size(headRadius * 0.60f, headRadius * 0.40f)
                )
                drawOval(
                    color = outlineColor,
                    topLeft = Offset(cx - headRadius * 0.10f, noseY - headRadius * 0.06f),
                    size = Size(headRadius * 0.20f, headRadius * 0.13f)
                )
            } else {
                // Kitty/Bunny pink triangle nose
                val nosePath = Path().apply {
                    moveTo(cx - headRadius * 0.09f, noseY - headRadius * 0.03f)
                    lineTo(cx + headRadius * 0.09f, noseY - headRadius * 0.03f)
                    lineTo(cx, noseY + headRadius * 0.08f)
                    close()
                }
                drawPath(nosePath, color = Color(0xFFFF758F))
            }

            // Cat whiskers
            if (species == PetSpecies.KITTY) {
                val wy = noseY + headRadius * 0.04f
                drawLine(outlineColor, Offset(cx - headRadius * 0.46f, wy - 4f), Offset(cx - headRadius * 0.85f, wy - 10f), strokeWidth = 3f)
                drawLine(outlineColor, Offset(cx - headRadius * 0.46f, wy + 5f), Offset(cx - headRadius * 0.85f, wy + 8f), strokeWidth = 3f)
                drawLine(outlineColor, Offset(cx + headRadius * 0.46f, wy - 4f), Offset(cx + headRadius * 0.85f, wy - 10f), strokeWidth = 3f)
                drawLine(outlineColor, Offset(cx + headRadius * 0.46f, wy + 5f), Offset(cx + headRadius * 0.85f, wy + 8f), strokeWidth = 3f)
            }

            // Mouth
            if (activeEffect == CareEffectType.EATING) {
                drawCircle(Color(0xFFFF758F), radius = headRadius * 0.11f, center = Offset(cx, noseY + headRadius * 0.20f))
            } else {
                drawArc(
                    color = outlineColor,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - headRadius * 0.16f, noseY + headRadius * 0.08f),
                    size = Size(headRadius * 0.16f, headRadius * 0.14f),
                    style = Stroke(width = unit * 0.04f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = outlineColor,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx, noseY + headRadius * 0.08f),
                    size = Size(headRadius * 0.16f, headRadius * 0.14f),
                    style = Stroke(width = unit * 0.04f, cap = StrokeCap.Round)
                )
            }

            // Stage visual accents
            when (stage) {
                GrowthStage.BABY -> {
                    // Cute tiny sprout on head if no hat
                    if (hatId == null) {
                        val topY = headCenterY - headRadius
                        drawLine(Color(0xFF52B788), Offset(cx, topY), Offset(cx, topY - unit * 0.18f), strokeWidth = 5f, cap = StrokeCap.Round)
                        drawOval(Color(0xFF74C69D), Offset(cx - unit * 0.18f, topY - unit * 0.26f), Size(unit * 0.18f, unit * 0.11f))
                        drawOval(Color(0xFF52B788), Offset(cx, topY - unit * 0.26f), Size(unit * 0.18f, unit * 0.11f))
                    }
                }
                GrowthStage.CHILD -> {
                    // Small star charm on belly
                    drawStar(Offset(cx, bodyCenterY + bodyH * 0.08f), unit * 0.12f, Color(0xFFFFB703))
                }
                GrowthStage.TEEN -> {
                    // Floating twin sparkles
                    drawStar(Offset(cx - unit * 0.92f, headCenterY - unit * 0.35f), unit * 0.13f, Color(0xFFFFD166))
                    drawStar(Offset(cx + unit * 0.92f, headCenterY - unit * 0.20f), unit * 0.11f, Color(0xFF72EFDD))
                }
                GrowthStage.ADULT -> {
                    // Floating golden sparkles around adult pet
                    drawStar(Offset(cx - unit * 1.05f, headCenterY - unit * 0.30f), unit * 0.16f, Color(0xFFFFB703))
                    drawStar(Offset(cx + unit * 1.05f, headCenterY - unit * 0.25f), unit * 0.16f, Color(0xFFFFB703))
                    drawStar(Offset(cx, headCenterY - headRadius - unit * 0.42f), unit * 0.14f, Color(0xFFFF758F))
                }
            }

            // Face accessories
            if (faceId != null) {
                drawFaceAccessory(faceId, cx, eyeY, headRadius, outlineColor)
            }

            // Hat accessories
            if (hatId != null) {
                drawHatAccessory(hatId, cx, headCenterY - headRadius * 0.90f, headRadius)
            }

            // Care effects (bubbles, hearts, sparkles)
            when (activeEffect) {
                CareEffectType.BATHING -> {
                    val rise = effectPhase * unit * 0.7f
                    listOf(-0.7f, -0.25f, 0.3f, 0.75f).forEachIndexed { idx, xFrac ->
                        val bx = cx + unit * xFrac
                        val by = bodyCenterY - rise - idx * 14f
                        drawCircle(Color(0x99A9DEF9), radius = unit * (0.14f + (idx % 2) * 0.05f), center = Offset(bx, by))
                        drawCircle(Color.White, radius = unit * 0.04f, center = Offset(bx - 4f, by - 4f))
                    }
                }
                CareEffectType.PETTING, CareEffectType.LEVEL_UP -> {
                    val rise = effectPhase * unit * 0.65f
                    drawHeart(Offset(cx - unit * 0.55f, headCenterY - headRadius - rise), unit * 0.18f, Color(0xFFFF5D8F))
                    drawHeart(Offset(cx + unit * 0.55f, headCenterY - headRadius * 0.8f - rise * 1.2f), unit * 0.15f, Color(0xFFFF8FAB))
                }
                CareEffectType.EATING -> {
                    val rise = effectPhase * unit * 0.45f
                    drawStar(Offset(cx - unit * 0.65f, headCenterY - rise), unit * 0.14f, Color(0xFFFFB703))
                    drawStar(Offset(cx + unit * 0.65f, headCenterY - rise), unit * 0.14f, Color(0xFFFF758F))
                }
                else -> Unit
            }
        }
    }
}

private fun DrawScope.drawPetTail(
    species: PetSpecies,
    cx: Float,
    bodyY: Float,
    unit: Float,
    wag: Float,
    color: Color,
    outline: Color
) {
    val wagOffset = (wag - 0.5f) * unit * 0.22f
    when (species) {
        PetSpecies.BUNNY -> {
            val tailCenter = Offset(cx + unit * 0.72f, bodyY + unit * 0.12f + wagOffset * 0.4f)
            drawCircle(Color.White, radius = unit * 0.22f, center = tailCenter)
            drawCircle(outline, radius = unit * 0.22f, center = tailCenter, style = Stroke(unit * 0.045f))
        }
        PetSpecies.KITTY -> {
            val path = Path().apply {
                moveTo(cx + unit * 0.55f, bodyY + unit * 0.20f)
                quadraticTo(
                    cx + unit * 1.15f,
                    bodyY + wagOffset,
                    cx + unit * 0.92f,
                    bodyY - unit * 0.48f + wagOffset
                )
            }
            drawPath(path, color = outline, style = Stroke(width = unit * 0.20f, cap = StrokeCap.Round))
            drawPath(path, color = color, style = Stroke(width = unit * 0.12f, cap = StrokeCap.Round))
        }
        PetSpecies.PUPPY -> {
            val path = Path().apply {
                moveTo(cx + unit * 0.55f, bodyY + unit * 0.12f)
                quadraticTo(
                    cx + unit * 0.98f,
                    bodyY - unit * 0.10f + wagOffset,
                    cx + unit * 0.85f,
                    bodyY - unit * 0.35f + wagOffset
                )
            }
            drawPath(path, color = outline, style = Stroke(width = unit * 0.20f, cap = StrokeCap.Round))
            drawPath(path, color = color, style = Stroke(width = unit * 0.13f, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawPetEars(
    species: PetSpecies,
    cx: Float,
    headY: Float,
    headR: Float,
    primary: Color,
    secondary: Color,
    outline: Color,
    stage: GrowthStage
) {
    val stroke = Stroke(width = headR * 0.07f)
    when (species) {
        PetSpecies.PUPPY -> {
            val earW = headR * 0.44f
            val earH = headR * (if (stage == GrowthStage.ADULT) 0.96f else 0.84f)
            // Left floppy ear
            drawOval(secondary, Offset(cx - headR * 1.12f, headY - headR * 0.32f), Size(earW, earH))
            drawOval(outline, Offset(cx - headR * 1.12f, headY - headR * 0.32f), Size(earW, earH), style = stroke)
            // Right floppy ear
            drawOval(secondary, Offset(cx + headR * 0.68f, headY - headR * 0.32f), Size(earW, earH))
            drawOval(outline, Offset(cx + headR * 0.68f, headY - headR * 0.32f), Size(earW, earH), style = stroke)
        }
        PetSpecies.KITTY -> {
            val leftEar = Path().apply {
                moveTo(cx - headR * 0.82f, headY - headR * 0.25f)
                lineTo(cx - headR * 0.68f, headY - headR * 1.18f)
                lineTo(cx - headR * 0.14f, headY - headR * 0.82f)
                close()
            }
            val rightEar = Path().apply {
                moveTo(cx + headR * 0.82f, headY - headR * 0.25f)
                lineTo(cx + headR * 0.68f, headY - headR * 1.18f)
                lineTo(cx + headR * 0.14f, headY - headR * 0.82f)
                close()
            }
            drawPath(leftEar, primary)
            drawPath(leftEar, outline, style = stroke)
            drawPath(rightEar, primary)
            drawPath(rightEar, outline, style = stroke)
            // Inner pink ears
            val innerLeft = Path().apply {
                moveTo(cx - headR * 0.68f, headY - headR * 0.42f)
                lineTo(cx - headR * 0.60f, headY - headR * 0.96f)
                lineTo(cx - headR * 0.28f, headY - headR * 0.76f)
                close()
            }
            val innerRight = Path().apply {
                moveTo(cx + headR * 0.68f, headY - headR * 0.42f)
                lineTo(cx + headR * 0.60f, headY - headR * 0.96f)
                lineTo(cx + headR * 0.28f, headY - headR * 0.76f)
                close()
            }
            drawPath(innerLeft, Color(0xFFFFB3C6))
            drawPath(innerRight, Color(0xFFFFB3C6))
        }
        PetSpecies.BUNNY -> {
            val earW = headR * 0.42f
            val earH = headR * (if (stage == GrowthStage.ADULT) 1.38f else 1.22f)
            // Left tall ear
            drawOval(primary, Offset(cx - headR * 0.66f, headY - headR * 1.82f), Size(earW, earH))
            drawOval(outline, Offset(cx - headR * 0.66f, headY - headR * 1.82f), Size(earW, earH), style = stroke)
            drawOval(secondary, Offset(cx - headR * 0.56f, headY - headR * 1.66f), Size(earW * 0.52f, earH * 0.70f))
            // Right tall ear
            drawOval(primary, Offset(cx + headR * 0.24f, headY - headR * 1.82f), Size(earW, earH))
            drawOval(outline, Offset(cx + headR * 0.24f, headY - headR * 1.82f), Size(earW, earH), style = stroke)
            drawOval(secondary, Offset(cx + headR * 0.34f, headY - headR * 1.66f), Size(earW * 0.52f, earH * 0.70f))
        }
    }
}

private fun DrawScope.drawHatAccessory(hatId: String, cx: Float, topY: Float, headR: Float) {
    when (hatId) {
        "hat_ribbon" -> {
            drawOval(Color(0xFFFF5D8F), Offset(cx - headR * 0.55f, topY - headR * 0.28f), Size(headR * 0.50f, headR * 0.34f))
            drawOval(Color(0xFFFF5D8F), Offset(cx + headR * 0.05f, topY - headR * 0.28f), Size(headR * 0.50f, headR * 0.34f))
            drawCircle(Color(0xFFFFC2D1), radius = headR * 0.14f, center = Offset(cx, topY - headR * 0.10f))
        }
        "hat_crown" -> {
            val path = Path().apply {
                moveTo(cx - headR * 0.45f, topY + headR * 0.05f)
                lineTo(cx - headR * 0.52f, topY - headR * 0.42f)
                lineTo(cx - headR * 0.18f, topY - headR * 0.18f)
                lineTo(cx, topY - headR * 0.52f)
                lineTo(cx + headR * 0.18f, topY - headR * 0.18f)
                lineTo(cx + headR * 0.52f, topY - headR * 0.42f)
                lineTo(cx + headR * 0.45f, topY + headR * 0.05f)
                close()
            }
            drawPath(path, Color(0xFFFFB703))
            drawPath(path, Color(0xFF9C6644), style = Stroke(width = 4f))
            drawCircle(Color(0xFFFF5D8F), radius = headR * 0.07f, center = Offset(cx, topY - headR * 0.12f))
        }
        "hat_beret" -> {
            drawOval(Color(0xFFE63946), Offset(cx - headR * 0.68f, topY - headR * 0.36f), Size(headR * 1.36f, headR * 0.46f))
            drawLine(Color(0xFF9B2226), Offset(cx, topY - headR * 0.36f), Offset(cx + headR * 0.08f, topY - headR * 0.50f), strokeWidth = 6f, cap = StrokeCap.Round)
        }
        "hat_straw" -> {
            drawOval(Color(0xFFF4D35E), Offset(cx - headR * 0.85f, topY - headR * 0.10f), Size(headR * 1.70f, headR * 0.28f))
            drawArc(Color(0xFFEE964B), 180f, 180f, true, Offset(cx - headR * 0.52f, topY - headR * 0.46f), Size(headR * 1.04f, headR * 0.78f))
            drawRect(Color(0xFFFF5D8F), Offset(cx - headR * 0.50f, topY - headR * 0.12f), Size(headR * 1.00f, headR * 0.12f))
        }
        "hat_wizard" -> {
            drawOval(Color(0xFF5A189A), Offset(cx - headR * 0.80f, topY - headR * 0.08f), Size(headR * 1.60f, headR * 0.26f))
            val cone = Path().apply {
                moveTo(cx - headR * 0.50f, topY + headR * 0.04f)
                lineTo(cx + headR * 0.10f, topY - headR * 0.96f)
                lineTo(cx + headR * 0.50f, topY + headR * 0.04f)
                close()
            }
            drawPath(cone, Color(0xFF7B2CBF))
            drawStar(Offset(cx, topY - headR * 0.32f), headR * 0.14f, Color(0xFFFFD166))
        }
    }
}

private fun DrawScope.drawFaceAccessory(faceId: String, cx: Float, eyeY: Float, headR: Float, outline: Color) {
    val eyeOffsetX = headR * 0.36f
    when (faceId) {
        "face_glasses" -> {
            val r = headR * 0.24f
            drawCircle(Color(0x44FFFFFF), radius = r, center = Offset(cx - eyeOffsetX, eyeY))
            drawCircle(Color(0x44FFFFFF), radius = r, center = Offset(cx + eyeOffsetX, eyeY))
            drawCircle(outline, radius = r, center = Offset(cx - eyeOffsetX, eyeY), style = Stroke(5f))
            drawCircle(outline, radius = r, center = Offset(cx + eyeOffsetX, eyeY), style = Stroke(5f))
            drawLine(outline, Offset(cx - eyeOffsetX + r, eyeY), Offset(cx + eyeOffsetX - r, eyeY), strokeWidth = 5f)
        }
        "face_sunglasses" -> {
            val lensW = headR * 0.44f
            val lensH = headR * 0.30f
            drawRoundRect(Color(0xFF22223B), Offset(cx - eyeOffsetX - lensW / 2f, eyeY - lensH / 2f), Size(lensW, lensH), CornerRadius(12f, 12f))
            drawRoundRect(Color(0xFF22223B), Offset(cx + eyeOffsetX - lensW / 2f, eyeY - lensH / 2f), Size(lensW, lensH), CornerRadius(12f, 12f))
            drawLine(Color(0xFF22223B), Offset(cx - eyeOffsetX + lensW / 2f, eyeY - 2f), Offset(cx + eyeOffsetX - lensW / 2f, eyeY - 2f), strokeWidth = 6f)
        }
        "face_star_blush" -> {
            drawStar(Offset(cx - headR * 0.56f, eyeY + headR * 0.24f), headR * 0.13f, Color(0xFFFFB703))
            drawStar(Offset(cx + headR * 0.56f, eyeY + headR * 0.24f), headR * 0.13f, Color(0xFFFFB703))
        }
    }
}

private fun DrawScope.drawNeckAccessory(neckId: String, cx: Float, neckY: Float, unit: Float) {
    when (neckId) {
        "neck_scarf" -> {
            drawRoundRect(
                color = Color(0xFFE63946),
                topLeft = Offset(cx - unit * 0.54f, neckY - unit * 0.10f),
                size = Size(unit * 1.08f, unit * 0.26f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = Color(0xFFD62828),
                topLeft = Offset(cx + unit * 0.14f, neckY + unit * 0.08f),
                size = Size(unit * 0.24f, unit * 0.44f),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }
        "neck_bowtie" -> {
            drawOval(Color(0xFF48CAE4), Offset(cx - unit * 0.34f, neckY - unit * 0.10f), Size(unit * 0.32f, unit * 0.24f))
            drawOval(Color(0xFF48CAE4), Offset(cx + unit * 0.02f, neckY - unit * 0.10f), Size(unit * 0.32f, unit * 0.24f))
            drawCircle(Color(0xFF0096C7), radius = unit * 0.09f, center = Offset(cx, neckY + unit * 0.02f))
        }
        "neck_bell" -> {
            drawRoundRect(
                color = Color(0xFFFF758F),
                topLeft = Offset(cx - unit * 0.48f, neckY - unit * 0.06f),
                size = Size(unit * 0.96f, unit * 0.14f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawCircle(Color(0xFFFFB703), radius = unit * 0.15f, center = Offset(cx, neckY + unit * 0.12f))
            drawCircle(Color(0xFF9C6644), radius = unit * 0.15f, center = Offset(cx, neckY + unit * 0.12f), style = Stroke(3.5f))
        }
    }
}

private fun DrawScope.drawStar(center: Offset, radius: Float, color: Color) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val angle = Math.toRadians((i * 36 - 90).toDouble())
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawHeart(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + size * 0.6f)
        cubicTo(
            center.x - size * 1.1f, center.y - size * 0.1f,
            center.x - size * 0.55f, center.y - size * 0.95f,
            center.x, center.y - size * 0.35f
        )
        cubicTo(
            center.x + size * 0.55f, center.y - size * 0.95f,
            center.x + size * 1.1f, center.y - size * 0.1f,
            center.x, center.y + size * 0.6f
        )
        close()
    }
    drawPath(path, color = color)
}
