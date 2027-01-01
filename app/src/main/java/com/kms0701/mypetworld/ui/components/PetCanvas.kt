package com.kms0701.mypetworld.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import com.kms0701.mypetworld.model.CareEffectType
import com.kms0701.mypetworld.model.GrowthStage
import com.kms0701.mypetworld.model.MotionTransform
import com.kms0701.mypetworld.model.PetMotionEvaluator
import com.kms0701.mypetworld.model.PetSpecies
import com.kms0701.mypetworld.model.PetTapMotion
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PetCharacterCanvas(
    species: PetSpecies,
    stage: GrowthStage,
    isSleeping: Boolean = false,
    isSick: Boolean = false,
    activeEffect: CareEffectType = CareEffectType.NONE,
    tapMotion: PetTapMotion? = null,
    tapMotionTrigger: Int = 0,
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

    val motionProgress = remember { Animatable(1f) }
    LaunchedEffect(tapMotionTrigger, tapMotion) {
        if (tapMotion != null && tapMotionTrigger > 0) {
            motionProgress.snapTo(0f)
            motionProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = tapMotion.durationMs, easing = LinearEasing)
            )
        }
    }

    val isMotionActive = tapMotion != null && motionProgress.value in 0.001f..0.999f
    val transform = if (isMotionActive && tapMotion != null) {
        PetMotionEvaluator.evaluate(tapMotion, motionProgress.value)
    } else {
        MotionTransform()
    }

    Canvas(
        modifier = modifier.graphicsLayer {
            val moveRange = minOf(size.width, size.height) * 0.24f
            translationX = transform.offsetX * moveRange
            translationY = transform.offsetY * moveRange
            rotationZ = transform.rotationZ
            scaleX = transform.scaleX
            scaleY = transform.scaleY
        }
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        val stageScale = when (stage) {
            GrowthStage.BABY -> 0.78f
            GrowthStage.CHILD -> 0.88f
            GrowthStage.TEEN -> 0.96f
            GrowthStage.ADULT -> 1.05f
            GrowthStage.LEGEND -> 1.10f
        }

        val unit = minOf(w, h) * 0.34f * stageScale
        val floatOffset = if (isSleeping) bounce * 4f else -bounce * (unit * 0.08f)
        val bodyCenterY = h * 0.64f + floatOffset
        val headCenterY = bodyCenterY - unit * (if (stage == GrowthStage.BABY) 0.70f else 0.84f)

        val primaryColor = if (silhouetteMode) {
            Color(0xFF8C7E74)
        } else when (species) {
            PetSpecies.PUPPY -> Color(0xFFE6B17E)
            PetSpecies.CORGI -> Color(0xFFE79A53)
            PetSpecies.KITTY -> Color(0xFFFFCBA4)
            PetSpecies.TUXEDO_CAT -> Color(0xFF3E3E4E)
            PetSpecies.BUNNY -> Color(0xFFFFF5F7)
            PetSpecies.HAMSTER -> Color(0xFFF3C98B)
            PetSpecies.PANDA -> Color(0xFFFFFDF9)
            PetSpecies.FOX -> Color(0xFFF48444)
            PetSpecies.PENGUIN -> Color(0xFF457B9D)
            PetSpecies.CHICK -> Color(0xFFFFE066)
        }

        val secondaryColor = if (silhouetteMode) {
            Color(0xFF776A61)
        } else when (species) {
            PetSpecies.PUPPY -> Color(0xFF9C6644)
            PetSpecies.CORGI -> Color(0xFFD67D3E)
            PetSpecies.KITTY -> Color(0xFFF4A261)
            PetSpecies.TUXEDO_CAT -> Color(0xFF282834)
            PetSpecies.BUNNY -> Color(0xFFFFC2D1)
            PetSpecies.HAMSTER -> Color(0xFFE0A458)
            PetSpecies.PANDA -> Color(0xFF2F2F38)
            PetSpecies.FOX -> Color(0xFFD9652B)
            PetSpecies.PENGUIN -> Color(0xFF2B5975)
            PetSpecies.CHICK -> Color(0xFFFFC933)
        }

        val bellyColor = if (silhouetteMode) {
            Color(0xFF9B8E84)
        } else when (species) {
            PetSpecies.CHICK -> Color(0xFFFFF3B0)
            else -> Color(0xFFFFFBF5)
        }

        val outlineColor = if (silhouetteMode) Color(0xFF6B5E55) else Color(0xFF4A3728)

        // Ground shadow
        drawOval(
            color = Color(0x334A3728),
            topLeft = Offset(cx - unit * 0.82f, h * 0.82f),
            size = Size(unit * 1.64f, unit * 0.28f)
        )

        // Adult & Legend aura glow + Legend angel wings
        if (!silhouetteMode && stage == GrowthStage.ADULT) {
            drawCircle(
                color = Color(0x33FFD166),
                radius = unit * 1.48f,
                center = Offset(cx, bodyCenterY - unit * 0.35f)
            )
        } else if (!silhouetteMode && stage == GrowthStage.LEGEND) {
            drawCircle(
                color = Color(0x2EFF8FAB),
                radius = unit * 1.68f,
                center = Offset(cx, bodyCenterY - unit * 0.35f)
            )
            drawCircle(
                color = Color(0x38FFD166),
                radius = unit * 1.38f,
                center = Offset(cx, bodyCenterY - unit * 0.35f)
            )
            // Glowing pastel wings behind body
            val wingLift = (bounce - 0.5f) * unit * 0.16f
            drawOval(
                color = Color(0xEEFFFDF9),
                topLeft = Offset(cx - unit * 1.36f, bodyCenterY - unit * 0.58f + wingLift),
                size = Size(unit * 0.78f, unit * 0.52f)
            )
            drawOval(
                color = Color(0xFFFFD166),
                topLeft = Offset(cx - unit * 1.36f, bodyCenterY - unit * 0.58f + wingLift),
                size = Size(unit * 0.78f, unit * 0.52f),
                style = Stroke(width = 4f)
            )
            drawOval(
                color = Color(0xEEFFFDF9),
                topLeft = Offset(cx + unit * 0.58f, bodyCenterY - unit * 0.58f + wingLift),
                size = Size(unit * 0.78f, unit * 0.52f)
            )
            drawOval(
                color = Color(0xFFFFD166),
                topLeft = Offset(cx + unit * 0.58f, bodyCenterY - unit * 0.58f + wingLift),
                size = Size(unit * 0.78f, unit * 0.52f),
                style = Stroke(width = 4f)
            )
        }

        // Tail behind body (for non-bird species)
        if (species != PetSpecies.PENGUIN && species != PetSpecies.CHICK) {
            drawPetTail(
                species = species,
                cx = cx,
                bodyY = bodyCenterY,
                unit = unit,
                wag = bounce,
                color = secondaryColor,
                outline = outlineColor,
                silhouetteMode = silhouetteMode
            )
        }

        // Body
        val bodyW = unit * (if (stage == GrowthStage.BABY) 1.24f else 1.38f)
        val bodyH = unit * (if (stage == GrowthStage.BABY) 1.02f else 1.22f)

        // Side wings for Penguin & Chick
        if (species == PetSpecies.PENGUIN || species == PetSpecies.CHICK) {
            val flap = (bounce - 0.5f) * unit * 0.14f
            val wingW = unit * 0.36f
            val wingH = unit * 0.62f
            drawOval(
                color = primaryColor,
                topLeft = Offset(cx - bodyW * 0.64f, bodyCenterY - bodyH * 0.18f + flap),
                size = Size(wingW, wingH)
            )
            drawOval(
                color = outlineColor,
                topLeft = Offset(cx - bodyW * 0.64f, bodyCenterY - bodyH * 0.18f + flap),
                size = Size(wingW, wingH),
                style = Stroke(width = unit * 0.045f)
            )
            drawOval(
                color = primaryColor,
                topLeft = Offset(cx + bodyW * 0.64f - wingW, bodyCenterY - bodyH * 0.18f + flap),
                size = Size(wingW, wingH)
            )
            drawOval(
                color = outlineColor,
                topLeft = Offset(cx + bodyW * 0.64f - wingW, bodyCenterY - bodyH * 0.18f + flap),
                size = Size(wingW, wingH),
                style = Stroke(width = unit * 0.045f)
            )
        }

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
            topLeft = Offset(cx - bodyW * 0.32f, bodyCenterY - bodyH * 0.24f),
            size = Size(bodyW * 0.64f, bodyH * 0.66f)
        )

        // Panda dark shoulder/chest band
        if (!silhouetteMode && species == PetSpecies.PANDA) {
            drawRoundRect(
                color = secondaryColor,
                topLeft = Offset(cx - bodyW * 0.48f, bodyCenterY - bodyH * 0.38f),
                size = Size(bodyW * 0.96f, bodyH * 0.26f),
                cornerRadius = CornerRadius(20f, 20f)
            )
        }

        // Little paws / feet
        val pawRadius = unit * 0.20f
        val pawColor = if (silhouetteMode) primaryColor else when (species) {
            PetSpecies.PANDA -> secondaryColor
            PetSpecies.TUXEDO_CAT -> Color(0xFFFFFBF5)
            PetSpecies.PENGUIN, PetSpecies.CHICK -> Color(0xFFFF9F1C)
            else -> primaryColor
        }
        drawCircle(pawColor, radius = pawRadius, center = Offset(cx - bodyW * 0.28f, bodyCenterY + bodyH * 0.44f))
        drawCircle(outlineColor, radius = pawRadius, center = Offset(cx - bodyW * 0.28f, bodyCenterY + bodyH * 0.44f), style = Stroke(unit * 0.045f))
        drawCircle(pawColor, radius = pawRadius, center = Offset(cx + bodyW * 0.28f, bodyCenterY + bodyH * 0.44f))
        drawCircle(outlineColor, radius = pawRadius, center = Offset(cx + bodyW * 0.28f, bodyCenterY + bodyH * 0.44f), style = Stroke(unit * 0.045f))

        // Neck accessories
        if (!silhouetteMode && neckId != null) {
            drawNeckAccessory(neckId, cx, bodyCenterY - bodyH * 0.38f, unit)
        }

        // Ears / Head tuft behind head
        val headRadius = unit * (if (stage == GrowthStage.BABY) 0.78f else 0.74f)
        drawPetEars(
            species = species,
            cx = cx,
            headY = headCenterY,
            headR = headRadius,
            primary = primaryColor,
            secondary = secondaryColor,
            outline = outlineColor,
            stage = stage,
            silhouetteMode = silhouetteMode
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
            // Species-specific face masks & markings
            when (species) {
                PetSpecies.PENGUIN -> {
                    // Cute white penguin face heart/mask
                    drawOval(
                        color = Color.White,
                        topLeft = Offset(cx - headRadius * 0.68f, headCenterY - headRadius * 0.36f),
                        size = Size(headRadius * 1.36f, headRadius * 1.18f)
                    )
                }
                PetSpecies.FOX, PetSpecies.CORGI -> {
                    // White lower cheeks / muzzle fur
                    drawOval(
                        color = Color(0xFFFFFBF5),
                        topLeft = Offset(cx - headRadius * 0.78f, headCenterY - headRadius * 0.02f),
                        size = Size(headRadius * 1.56f, headRadius * 0.86f)
                    )
                }
                PetSpecies.HAMSTER -> {
                    // Plump cream cheek pouches
                    drawCircle(
                        color = Color(0xFFFFF3DD),
                        radius = headRadius * 0.42f,
                        center = Offset(cx - headRadius * 0.48f, headCenterY + headRadius * 0.24f)
                    )
                    drawCircle(
                        color = Color(0xFFFFF3DD),
                        radius = headRadius * 0.42f,
                        center = Offset(cx + headRadius * 0.48f, headCenterY + headRadius * 0.24f)
                    )
                }
                PetSpecies.TUXEDO_CAT -> {
                    // White muzzle chin patch
                    drawOval(
                        color = Color(0xFFFFFBF5),
                        topLeft = Offset(cx - headRadius * 0.44f, headCenterY + headRadius * 0.06f),
                        size = Size(headRadius * 0.88f, headRadius * 0.66f)
                    )
                }
                else -> Unit
            }

            val eyeY = headCenterY - headRadius * 0.08f
            val eyeOffsetX = headRadius * 0.36f

            // Panda dark eye patches
            if (species == PetSpecies.PANDA) {
                drawOval(
                    color = secondaryColor,
                    topLeft = Offset(cx - eyeOffsetX - headRadius * 0.23f, eyeY - headRadius * 0.22f),
                    size = Size(headRadius * 0.46f, headRadius * 0.38f)
                )
                drawOval(
                    color = secondaryColor,
                    topLeft = Offset(cx + eyeOffsetX - headRadius * 0.23f, eyeY - headRadius * 0.22f),
                    size = Size(headRadius * 0.46f, headRadius * 0.38f)
                )
            }

            // Rosy cheeks
            val cheekColor = Color(0xFFFF8FAB).copy(alpha = 0.55f)
            drawOval(
                color = cheekColor,
                topLeft = Offset(cx - headRadius * 0.68f, headCenterY + headRadius * 0.10f),
                size = Size(headRadius * 0.30f, headRadius * 0.18f)
            )
            drawOval(
                color = cheekColor,
                topLeft = Offset(cx + headRadius * 0.38f, headCenterY + headRadius * 0.10f),
                size = Size(headRadius * 0.30f, headRadius * 0.18f)
            )

            // Eyes (use bright eye color on dark fur like Tuxedo Cat or Panda patches)
            val eyeStrokeColor = if (species == PetSpecies.TUXEDO_CAT || species == PetSpecies.PANDA) {
                Color(0xFFFFF8F0)
            } else {
                outlineColor
            }
            val isHappySquint = activeEffect == CareEffectType.PETTING ||
                activeEffect == CareEffectType.EATING ||
                activeEffect == CareEffectType.LEVEL_UP

            if (isSick) {
                // Cute dizzy X eyes + forehead sweat drop
                val d = headRadius * 0.11f
                drawLine(eyeStrokeColor, Offset(cx - eyeOffsetX - d, eyeY - d), Offset(cx - eyeOffsetX + d, eyeY + d), strokeWidth = unit * 0.05f, cap = StrokeCap.Round)
                drawLine(eyeStrokeColor, Offset(cx - eyeOffsetX + d, eyeY - d), Offset(cx - eyeOffsetX - d, eyeY + d), strokeWidth = unit * 0.05f, cap = StrokeCap.Round)
                drawLine(eyeStrokeColor, Offset(cx + eyeOffsetX - d, eyeY - d), Offset(cx + eyeOffsetX + d, eyeY + d), strokeWidth = unit * 0.05f, cap = StrokeCap.Round)
                drawLine(eyeStrokeColor, Offset(cx + eyeOffsetX + d, eyeY - d), Offset(cx + eyeOffsetX - d, eyeY + d), strokeWidth = unit * 0.05f, cap = StrokeCap.Round)
                // Blue sweat drop
                drawCircle(Color(0xFF4EA8DE), radius = headRadius * 0.11f, center = Offset(cx + headRadius * 0.62f, headCenterY - headRadius * 0.42f))
                drawCircle(Color.White, radius = headRadius * 0.035f, center = Offset(cx + headRadius * 0.59f, headCenterY - headRadius * 0.45f))
            } else if (isSleeping) {
                drawArc(
                    color = eyeStrokeColor,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - eyeOffsetX - headRadius * 0.14f, eyeY - headRadius * 0.06f),
                    size = Size(headRadius * 0.28f, headRadius * 0.18f),
                    style = Stroke(width = unit * 0.05f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = eyeStrokeColor,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx + eyeOffsetX - headRadius * 0.14f, eyeY - headRadius * 0.06f),
                    size = Size(headRadius * 0.28f, headRadius * 0.18f),
                    style = Stroke(width = unit * 0.05f, cap = StrokeCap.Round)
                )
            } else if (isHappySquint) {
                drawArc(
                    color = eyeStrokeColor,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - eyeOffsetX - headRadius * 0.14f, eyeY - headRadius * 0.08f),
                    size = Size(headRadius * 0.28f, headRadius * 0.20f),
                    style = Stroke(width = unit * 0.055f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = eyeStrokeColor,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx + eyeOffsetX - headRadius * 0.14f, eyeY - headRadius * 0.08f),
                    size = Size(headRadius * 0.28f, headRadius * 0.20f),
                    style = Stroke(width = unit * 0.055f, cap = StrokeCap.Round)
                )
            } else {
                val eyeR = headRadius * 0.135f
                val pupilColor = if (species == PetSpecies.TUXEDO_CAT) Color(0xFFFFD166) else outlineColor
                drawCircle(pupilColor, radius = eyeR, center = Offset(cx - eyeOffsetX, eyeY))
                drawCircle(pupilColor, radius = eyeR, center = Offset(cx + eyeOffsetX, eyeY))
                if (species == PetSpecies.TUXEDO_CAT) {
                    drawCircle(outlineColor, radius = eyeR * 0.52f, center = Offset(cx - eyeOffsetX, eyeY))
                    drawCircle(outlineColor, radius = eyeR * 0.52f, center = Offset(cx + eyeOffsetX, eyeY))
                }
                drawCircle(Color.White, radius = eyeR * 0.38f, center = Offset(cx - eyeOffsetX - eyeR * 0.24f, eyeY - eyeR * 0.24f))
                drawCircle(Color.White, radius = eyeR * 0.38f, center = Offset(cx + eyeOffsetX - eyeR * 0.24f, eyeY - eyeR * 0.24f))
            }

            // Nose / Beak & Mouth
            val noseY = headCenterY + headRadius * 0.14f
            when (species) {
                PetSpecies.PENGUIN, PetSpecies.CHICK -> {
                    // Cute orange beak
                    val beak = Path().apply {
                        moveTo(cx - headRadius * 0.17f, noseY - headRadius * 0.04f)
                        lineTo(cx + headRadius * 0.17f, noseY - headRadius * 0.04f)
                        lineTo(cx, noseY + headRadius * 0.20f)
                        close()
                    }
                    drawPath(beak, Color(0xFFFF9F1C))
                    drawPath(beak, outlineColor, style = Stroke(width = 3f))
                }
                PetSpecies.PUPPY, PetSpecies.CORGI, PetSpecies.PANDA, PetSpecies.FOX -> {
                    if (species == PetSpecies.PUPPY) {
                        drawOval(
                            color = bellyColor,
                            topLeft = Offset(cx - headRadius * 0.30f, noseY - headRadius * 0.12f),
                            size = Size(headRadius * 0.60f, headRadius * 0.40f)
                        )
                    }
                    drawOval(
                        color = outlineColor,
                        topLeft = Offset(cx - headRadius * 0.10f, noseY - headRadius * 0.06f),
                        size = Size(headRadius * 0.20f, headRadius * 0.13f)
                    )
                }
                else -> {
                    val nosePath = Path().apply {
                        moveTo(cx - headRadius * 0.09f, noseY - headRadius * 0.03f)
                        lineTo(cx + headRadius * 0.09f, noseY - headRadius * 0.03f)
                        lineTo(cx, noseY + headRadius * 0.08f)
                        close()
                    }
                    drawPath(nosePath, color = Color(0xFFFF758F))
                }
            }

            // Whiskers for cats & hamster
            if (species == PetSpecies.KITTY || species == PetSpecies.TUXEDO_CAT || species == PetSpecies.HAMSTER) {
                val wy = noseY + headRadius * 0.04f
                val whiskerColor = if (species == PetSpecies.TUXEDO_CAT) Color(0xFFE0E0E8) else outlineColor
                drawLine(whiskerColor, Offset(cx - headRadius * 0.46f, wy - 4f), Offset(cx - headRadius * 0.85f, wy - 10f), strokeWidth = 3f)
                drawLine(whiskerColor, Offset(cx - headRadius * 0.46f, wy + 5f), Offset(cx - headRadius * 0.85f, wy + 8f), strokeWidth = 3f)
                drawLine(whiskerColor, Offset(cx + headRadius * 0.46f, wy - 4f), Offset(cx + headRadius * 0.85f, wy - 10f), strokeWidth = 3f)
                drawLine(whiskerColor, Offset(cx + headRadius * 0.46f, wy + 5f), Offset(cx + headRadius * 0.85f, wy + 8f), strokeWidth = 3f)
            }

            // Mouth (for non-beak species)
            if (species != PetSpecies.PENGUIN && species != PetSpecies.CHICK) {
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
            }

            // Stage visual accents
            when (stage) {
                GrowthStage.BABY -> {
                    if (hatId == null && species != PetSpecies.CHICK) {
                        val topY = headCenterY - headRadius
                        drawLine(Color(0xFF52B788), Offset(cx, topY), Offset(cx, topY - unit * 0.18f), strokeWidth = 5f, cap = StrokeCap.Round)
                        drawOval(Color(0xFF74C69D), Offset(cx - unit * 0.18f, topY - unit * 0.26f), Size(unit * 0.18f, unit * 0.11f))
                        drawOval(Color(0xFF52B788), Offset(cx, topY - unit * 0.26f), Size(unit * 0.18f, unit * 0.11f))
                    }
                }
                GrowthStage.CHILD -> {
                    drawStar(Offset(cx, bodyCenterY + bodyH * 0.08f), unit * 0.12f, Color(0xFFFFB703))
                }
                GrowthStage.TEEN -> {
                    drawStar(Offset(cx - unit * 0.92f, headCenterY - unit * 0.35f), unit * 0.13f, Color(0xFFFFD166))
                    drawStar(Offset(cx + unit * 0.92f, headCenterY - unit * 0.20f), unit * 0.11f, Color(0xFF72EFDD))
                }
                GrowthStage.ADULT -> {
                    drawStar(Offset(cx - unit * 1.05f, headCenterY - unit * 0.30f), unit * 0.16f, Color(0xFFFFB703))
                    drawStar(Offset(cx + unit * 1.05f, headCenterY - unit * 0.25f), unit * 0.16f, Color(0xFFFFB703))
                    drawStar(Offset(cx, headCenterY - headRadius - unit * 0.42f), unit * 0.14f, Color(0xFFFF758F))
                }
                GrowthStage.LEGEND -> {
                    drawStar(Offset(cx - unit * 1.12f, headCenterY - unit * 0.36f), unit * 0.18f, Color(0xFFFFB703))
                    drawStar(Offset(cx + unit * 1.12f, headCenterY - unit * 0.32f), unit * 0.18f, Color(0xFF72EFDD))
                    drawStar(Offset(cx - unit * 0.65f, headCenterY - headRadius - unit * 0.38f), unit * 0.15f, Color(0xFFFF758F))
                    drawStar(Offset(cx + unit * 0.65f, headCenterY - headRadius - unit * 0.38f), unit * 0.15f, Color(0xFF9B5DE5))
                    drawStar(Offset(cx, headCenterY - headRadius - unit * 0.56f), unit * 0.19f, Color(0xFFFFD166))
                }
            }

            if (faceId != null) {
                drawFaceAccessory(faceId, cx, eyeY, headRadius, outlineColor)
            }
            if (hatId != null) {
                drawHatAccessory(hatId, cx, headCenterY - headRadius * 0.90f, headRadius)
            }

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

            if (isMotionActive && tapMotion != null) {
                drawTapMotionParticles(
                    motion = tapMotion,
                    progress = motionProgress.value,
                    cx = cx,
                    cy = headCenterY,
                    unit = unit
                )
            }
        }
    }
}

private fun DrawScope.drawTapMotionParticles(
    motion: PetTapMotion,
    progress: Float,
    cx: Float,
    cy: Float,
    unit: Float
) {
    val alpha = sin(progress * Math.PI).toFloat().coerceIn(0f, 1f)
    val spread = unit * (0.75f + progress * 0.65f)
    when (motion) {
        PetTapMotion.HEART_FLOAT, PetTapMotion.SNUGGLE_PURR, PetTapMotion.SHY_BLUSH, PetTapMotion.TICKLE_GIGGLE -> {
            drawHeart(Offset(cx - spread * 0.7f, cy - spread * 0.5f), unit * 0.19f, Color(0xFFFF5D8F).copy(alpha = alpha))
            drawHeart(Offset(cx + spread * 0.7f, cy - spread * 0.65f), unit * 0.16f, Color(0xFFFF8FAB).copy(alpha = alpha))
        }
        PetTapMotion.STAR_BURST, PetTapMotion.HERO_POSE, PetTapMotion.SPIN_360, PetTapMotion.BACKFLIP -> {
            val colors = listOf(Color(0xFFFFB703), Color(0xFFFF758F), Color(0xFF4EA8DE), Color(0xFF52B788))
            for (i in 0 until 6) {
                val angle = Math.toRadians(i * 60.0 + progress * 90.0)
                val sx = cx + (spread * cos(angle)).toFloat()
                val sy = cy + (spread * 0.8f * sin(angle)).toFloat()
                drawStar(Offset(sx, sy), unit * 0.14f, colors[i % colors.size].copy(alpha = alpha))
            }
        }
        PetTapMotion.RAINBOW_TWIRL, PetTapMotion.SUPER_GROW, PetTapMotion.HAPPY_SHAKE -> {
            val colors = listOf(Color(0xFFFF595E), Color(0xFFFFCA3A), Color(0xFF8AC926), Color(0xFF1982C4), Color(0xFF9B5DE5))
            colors.forEachIndexed { idx, col ->
                val angle = Math.toRadians(idx * 72.0 - progress * 120.0)
                val rx = cx + (spread * cos(angle)).toFloat()
                val ry = cy + (spread * 0.75f * sin(angle)).toFloat()
                drawCircle(col.copy(alpha = alpha * 0.85f), radius = unit * 0.11f, center = Offset(rx, ry))
            }
        }
        PetTapMotion.ZOOM_DASH, PetTapMotion.ROLL_OVER, PetTapMotion.MOONWALK -> {
            val lineColor = Color(0xFF4EA8DE).copy(alpha = alpha * 0.7f)
            drawLine(lineColor, Offset(cx - unit * 1.2f, cy - unit * 0.2f), Offset(cx - unit * 0.7f, cy - unit * 0.2f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(lineColor, Offset(cx + unit * 0.7f, cy + unit * 0.1f), Offset(cx + unit * 1.2f, cy + unit * 0.1f), strokeWidth = 5f, cap = StrokeCap.Round)
        }
        else -> {
            drawStar(Offset(cx - spread * 0.65f, cy - spread * 0.45f), unit * 0.13f, Color(0xFFFFD166).copy(alpha = alpha))
            drawStar(Offset(cx + spread * 0.65f, cy - spread * 0.45f), unit * 0.13f, Color(0xFF72EFDD).copy(alpha = alpha))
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
    outline: Color,
    silhouetteMode: Boolean
) {
    val wagOffset = (wag - 0.5f) * unit * 0.22f
    when (species) {
        PetSpecies.BUNNY, PetSpecies.CORGI, PetSpecies.HAMSTER, PetSpecies.PANDA -> {
            val tailColor = when {
                silhouetteMode -> color
                species == PetSpecies.PANDA -> color
                species == PetSpecies.HAMSTER -> color
                else -> Color.White
            }
            val r = if (species == PetSpecies.HAMSTER) unit * 0.15f else unit * 0.22f
            val tailCenter = Offset(cx + unit * 0.72f, bodyY + unit * 0.12f + wagOffset * 0.4f)
            drawCircle(tailColor, radius = r, center = tailCenter)
            drawCircle(outline, radius = r, center = tailCenter, style = Stroke(unit * 0.045f))
        }
        PetSpecies.FOX -> {
            // Big fluffy fox tail with white tip
            val tip = Offset(cx + unit * 1.08f, bodyY - unit * 0.22f + wagOffset)
            drawOval(
                color = if (silhouetteMode) color else Color(0xFFF48444),
                topLeft = Offset(cx + unit * 0.48f, bodyY - unit * 0.34f + wagOffset * 0.5f),
                size = Size(unit * 0.78f, unit * 0.56f)
            )
            drawOval(
                color = outline,
                topLeft = Offset(cx + unit * 0.48f, bodyY - unit * 0.34f + wagOffset * 0.5f),
                size = Size(unit * 0.78f, unit * 0.56f),
                style = Stroke(width = unit * 0.05f)
            )
            if (!silhouetteMode) {
                drawCircle(Color(0xFFFFFBF5), radius = unit * 0.19f, center = tip)
            }
        }
        PetSpecies.KITTY, PetSpecies.TUXEDO_CAT -> {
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
        else -> {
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
    stage: GrowthStage,
    silhouetteMode: Boolean
) {
    val stroke = Stroke(width = headR * 0.07f)
    when (species) {
        PetSpecies.PUPPY -> {
            val earW = headR * 0.44f
            val earH = headR * (if (stage == GrowthStage.ADULT) 0.96f else 0.84f)
            drawOval(secondary, Offset(cx - headR * 1.12f, headY - headR * 0.32f), Size(earW, earH))
            drawOval(outline, Offset(cx - headR * 1.12f, headY - headR * 0.32f), Size(earW, earH), style = stroke)
            drawOval(secondary, Offset(cx + headR * 0.68f, headY - headR * 0.32f), Size(earW, earH))
            drawOval(outline, Offset(cx + headR * 0.68f, headY - headR * 0.32f), Size(earW, earH), style = stroke)
        }
        PetSpecies.CORGI, PetSpecies.FOX -> {
            // Big tall pointed ears
            val heightMult = if (species == PetSpecies.FOX) 1.42f else 1.32f
            val leftEar = Path().apply {
                moveTo(cx - headR * 0.86f, headY - headR * 0.22f)
                lineTo(cx - headR * 0.78f, headY - headR * heightMult)
                lineTo(cx - headR * 0.14f, headY - headR * 0.82f)
                close()
            }
            val rightEar = Path().apply {
                moveTo(cx + headR * 0.86f, headY - headR * 0.22f)
                lineTo(cx + headR * 0.78f, headY - headR * heightMult)
                lineTo(cx + headR * 0.14f, headY - headR * 0.82f)
                close()
            }
            drawPath(leftEar, primary)
            drawPath(leftEar, outline, style = stroke)
            drawPath(rightEar, primary)
            drawPath(rightEar, outline, style = stroke)
            if (!silhouetteMode) {
                val innerColor = if (species == PetSpecies.FOX) Color(0xFFFFF3DD) else Color(0xFFFFB3C6)
                val innerLeft = Path().apply {
                    moveTo(cx - headR * 0.70f, headY - headR * 0.40f)
                    lineTo(cx - headR * 0.66f, headY - headR * (heightMult - 0.26f))
                    lineTo(cx - headR * 0.28f, headY - headR * 0.76f)
                    close()
                }
                val innerRight = Path().apply {
                    moveTo(cx + headR * 0.70f, headY - headR * 0.40f)
                    lineTo(cx + headR * 0.66f, headY - headR * (heightMult - 0.26f))
                    lineTo(cx + headR * 0.28f, headY - headR * 0.76f)
                    close()
                }
                drawPath(innerLeft, innerColor)
                drawPath(innerRight, innerColor)
            }
        }
        PetSpecies.KITTY, PetSpecies.TUXEDO_CAT -> {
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
            if (!silhouetteMode) {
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
        }
        PetSpecies.BUNNY -> {
            val earW = headR * 0.42f
            val earH = headR * (if (stage == GrowthStage.ADULT) 1.38f else 1.22f)
            drawOval(primary, Offset(cx - headR * 0.66f, headY - headR * 1.82f), Size(earW, earH))
            drawOval(outline, Offset(cx - headR * 0.66f, headY - headR * 1.82f), Size(earW, earH), style = stroke)
            drawOval(secondary, Offset(cx - headR * 0.56f, headY - headR * 1.66f), Size(earW * 0.52f, earH * 0.70f))
            drawOval(primary, Offset(cx + headR * 0.24f, headY - headR * 1.82f), Size(earW, earH))
            drawOval(outline, Offset(cx + headR * 0.24f, headY - headR * 1.82f), Size(earW, earH), style = stroke)
            drawOval(secondary, Offset(cx + headR * 0.34f, headY - headR * 1.66f), Size(earW * 0.52f, earH * 0.70f))
        }
        PetSpecies.HAMSTER, PetSpecies.PANDA -> {
            val r = if (species == PetSpecies.PANDA) headR * 0.34f else headR * 0.28f
            val earColor = if (species == PetSpecies.PANDA) secondary else primary
            drawCircle(earColor, radius = r, center = Offset(cx - headR * 0.66f, headY - headR * 0.74f))
            drawCircle(outline, radius = r, center = Offset(cx - headR * 0.66f, headY - headR * 0.74f), style = stroke)
            drawCircle(earColor, radius = r, center = Offset(cx + headR * 0.66f, headY - headR * 0.74f))
            drawCircle(outline, radius = r, center = Offset(cx + headR * 0.66f, headY - headR * 0.74f), style = stroke)
            if (!silhouetteMode && species == PetSpecies.HAMSTER) {
                drawCircle(Color(0xFFFFB3C6), radius = r * 0.55f, center = Offset(cx - headR * 0.66f, headY - headR * 0.74f))
                drawCircle(Color(0xFFFFB3C6), radius = r * 0.55f, center = Offset(cx + headR * 0.66f, headY - headR * 0.74f))
            }
        }
        PetSpecies.CHICK -> {
            // Cute 2-feather head tuft
            val topY = headY - headR * 0.96f
            drawOval(primary, Offset(cx - headR * 0.22f, topY - headR * 0.26f), Size(headR * 0.22f, headR * 0.34f))
            drawOval(outline, Offset(cx - headR * 0.22f, topY - headR * 0.26f), Size(headR * 0.22f, headR * 0.34f), style = stroke)
            drawOval(primary, Offset(cx, topY - headR * 0.32f), Size(headR * 0.22f, headR * 0.38f))
            drawOval(outline, Offset(cx, topY - headR * 0.32f), Size(headR * 0.22f, headR * 0.38f), style = stroke)
        }
        PetSpecies.PENGUIN -> Unit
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
