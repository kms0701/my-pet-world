package com.kms0701.mypetworld.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms0701.mypetworld.audio.SoundEffect
import com.kms0701.mypetworld.model.CareEffectType
import com.kms0701.mypetworld.model.GrowthStage
import com.kms0701.mypetworld.model.PetSpecies
import com.kms0701.mypetworld.ui.components.PetCharacterCanvas
import com.kms0701.mypetworld.ui.theme.CoralPink
import com.kms0701.mypetworld.ui.theme.CreamBackground
import com.kms0701.mypetworld.ui.theme.DeepCocoa
import com.kms0701.mypetworld.ui.theme.MintGreen
import com.kms0701.mypetworld.ui.theme.WarmGray
import kotlinx.coroutines.launch

private enum class HatchStep {
    CHOOSE_EGG,
    CRACK_EGG,
    NAME_PET
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HatchScreen(
    canCancel: Boolean,
    onCancel: () -> Unit,
    onPlaySound: (SoundEffect) -> Unit,
    onHatchComplete: (PetSpecies, String) -> Unit
) {
    var step by remember { mutableStateOf(HatchStep.CHOOSE_EGG) }
    var selectedSpecies by remember { mutableStateOf(PetSpecies.PUPPY) }
    var tapCount by remember { mutableIntStateOf(0) }
    var petName by remember { mutableStateOf(PetSpecies.PUPPY.defaultName) }

    val requiredTaps = 5
    val shakeAnim = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF4E6), CreamBackground, Color(0xFFFFEBF0))
                )
            )
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = if (step == HatchStep.CHOOSE_EGG) Arrangement.Top else Arrangement.Center
        ) {
            when (step) {
                HatchStep.CHOOSE_EGG -> {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "🥚 나만의 펫 월드",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepCocoa
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "10종의 귀여운 알 중 하나를 골라주세요!",
                        fontSize = 14.sp,
                        color = WarmGray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))

                    // Selected egg highlight card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EggCanvas(
                                species = selectedSpecies,
                                crackLevel = 0,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.size(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${selectedSpecies.emoji} ${selectedSpecies.eggTitle}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepCocoa
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = selectedSpecies.eggSubtitle,
                                    fontSize = 12.sp,
                                    color = WarmGray
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    onPlaySound(SoundEffect.TAP)
                                    val pick = PetSpecies.entries.random()
                                    selectedSpecies = pick
                                    petName = pick.defaultName
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("🎲 랜덤", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // 2-column grid of all 10 eggs
                    val rows = PetSpecies.entries.chunked(2)
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { species ->
                                val isSelected = selectedSpecies == species
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.dp,
                                            color = if (isSelected) CoralPink else Color(0xFFEAD8C8),
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            onPlaySound(SoundEffect.TAP)
                                            selectedSpecies = species
                                            petName = species.defaultName
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) Color(0xFFFFF0F3) else Color.White
                                    ),
                                    shape = RoundedCornerShape(18.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp, horizontal = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        EggCanvas(
                                            species = species,
                                            crackLevel = 0,
                                            modifier = Modifier.size(52.dp)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "${species.emoji} ${species.displayName}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DeepCocoa,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = species.eggTitle,
                                            fontSize = 11.sp,
                                            color = if (isSelected) CoralPink else WarmGray,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            onPlaySound(SoundEffect.TAP)
                            tapCount = 0
                            step = HatchStep.CRACK_EGG
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPink)
                    ) {
                        Text("${selectedSpecies.emoji} ${selectedSpecies.eggTitle} 부화하기!", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    if (canCancel) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("돌아가기", color = WarmGray)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                HatchStep.CRACK_EGG -> {
                    val wobbleTransition = rememberInfiniteTransition(label = "eggWobble")
                    val idleWobble by wobbleTransition.animateFloat(
                        initialValue = -4f,
                        targetValue = 4f,
                        animationSpec = infiniteRepeatable(
                            tween(650, easing = FastOutSlowInEasing),
                            RepeatMode.Reverse
                        ),
                        label = "wobble"
                    )

                    Text(
                        text = "알을 톡톡 터치해서 깨워주세요!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepCocoa,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "남은 터치: ${(requiredTaps - tapCount).coerceAtLeast(0)}번",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoralPink
                    )
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { tapCount.toFloat() / requiredTaps.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = CoralPink,
                        trackColor = Color(0xFFFFD6E0)
                    )

                    Spacer(Modifier.height(28.dp))
                    Box(
                        modifier = Modifier
                            .size(230.dp)
                            .rotate(idleWobble + shakeAnim.value)
                            .clickable {
                                if (tapCount < requiredTaps) {
                                    tapCount += 1
                                    scope.launch {
                                        shakeAnim.snapTo(-14f)
                                        shakeAnim.animateTo(14f, tween(70))
                                        shakeAnim.animateTo(-8f, tween(60))
                                        shakeAnim.animateTo(0f, tween(60))
                                    }
                                    if (tapCount >= requiredTaps) {
                                        onPlaySound(SoundEffect.HATCH)
                                        step = HatchStep.NAME_PET
                                    } else {
                                        onPlaySound(SoundEffect.EGG_CRACK)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        EggCanvas(
                            species = selectedSpecies,
                            crackLevel = tapCount,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "톡! 톡! 안에서 움직이는 소리가 들려요!",
                        fontSize = 14.sp,
                        color = WarmGray
                    )
                }

                HatchStep.NAME_PET -> {
                    Text(
                        text = "🎉 짠! ${selectedSpecies.displayName}가 태어났어요!",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepCocoa,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))

                    PetCharacterCanvas(
                        species = selectedSpecies,
                        stage = GrowthStage.BABY,
                        activeEffect = CareEffectType.PETTING,
                        modifier = Modifier.size(210.dp)
                    )

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "귀여운 펫의 이름을 지어주세요",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WarmGray
                    )
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = petName,
                        onValueChange = { if (it.length <= 10) petName = it },
                        label = { Text("펫 이름 (최대 10자)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        selectedSpecies.suggestedNames.forEach { suggestion ->
                            SuggestionChip(
                                onClick = {
                                    onPlaySound(SoundEffect.TAP)
                                    petName = suggestion
                                },
                                label = { Text(suggestion) }
                            )
                        }
                    }

                    Spacer(Modifier.height(22.dp))
                    Button(
                        onClick = {
                            onPlaySound(SoundEffect.LEVEL_UP)
                            onHatchComplete(selectedSpecies, petName)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MintGreen)
                    ) {
                        Text("🐾 나만의 펫 월드 시작하기!", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EggCanvas(
    species: PetSpecies,
    crackLevel: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val eggColor = when (species) {
            PetSpecies.PUPPY -> Color(0xFFFFF1D6)
            PetSpecies.CORGI -> Color(0xFFFFDFB8)
            PetSpecies.KITTY -> Color(0xFFFFD8CC)
            PetSpecies.TUXEDO_CAT -> Color(0xFFDCE1F5)
            PetSpecies.BUNNY -> Color(0xFFE8D8FF)
            PetSpecies.HAMSTER -> Color(0xFFFFF0C9)
            PetSpecies.PANDA -> Color(0xFFE6F7EC)
            PetSpecies.FOX -> Color(0xFFFFD6BA)
            PetSpecies.PENGUIN -> Color(0xFFD4F1FF)
            PetSpecies.CHICK -> Color(0xFFFFF5B8)
        }
        val patternColor = when (species) {
            PetSpecies.PUPPY -> Color(0xFFDDA15E)
            PetSpecies.CORGI -> Color(0xFFE07A38)
            PetSpecies.KITTY -> Color(0xFFFF8FAB)
            PetSpecies.TUXEDO_CAT -> Color(0xFF4A4E69)
            PetSpecies.BUNNY -> Color(0xFFB388EB)
            PetSpecies.HAMSTER -> Color(0xFFD4A373)
            PetSpecies.PANDA -> Color(0xFF52B788)
            PetSpecies.FOX -> Color(0xFFF48444)
            PetSpecies.PENGUIN -> Color(0xFF4EA8DE)
            PetSpecies.CHICK -> Color(0xFFFFB703)
        }

        // Shadow
        drawOval(
            color = Color(0x284A3728),
            topLeft = Offset(w * 0.22f, h * 0.84f),
            size = Size(w * 0.56f, h * 0.12f)
        )

        // Egg shell
        drawOval(
            color = eggColor,
            topLeft = Offset(w * 0.18f, h * 0.10f),
            size = Size(w * 0.64f, h * 0.78f)
        )

        // Pattern per species
        when (species) {
            PetSpecies.PUPPY, PetSpecies.HAMSTER, PetSpecies.PANDA -> {
                drawCircle(patternColor, radius = w * 0.08f, center = Offset(w * 0.38f, h * 0.36f))
                drawCircle(patternColor, radius = w * 0.06f, center = Offset(w * 0.62f, h * 0.52f))
                drawCircle(patternColor, radius = w * 0.05f, center = Offset(w * 0.42f, h * 0.66f))
            }
            PetSpecies.KITTY, PetSpecies.CORGI, PetSpecies.FOX -> {
                drawOval(patternColor.copy(alpha = 0.72f), Offset(w * 0.24f, h * 0.36f), Size(w * 0.52f, h * 0.09f))
                drawOval(patternColor.copy(alpha = 0.72f), Offset(w * 0.22f, h * 0.56f), Size(w * 0.56f, h * 0.09f))
            }
            PetSpecies.PENGUIN, PetSpecies.CHICK -> {
                drawCircle(patternColor.copy(alpha = 0.7f), radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.36f))
                drawCircle(patternColor.copy(alpha = 0.7f), radius = w * 0.065f, center = Offset(w * 0.38f, h * 0.56f))
                drawCircle(patternColor.copy(alpha = 0.7f), radius = w * 0.065f, center = Offset(w * 0.62f, h * 0.56f))
            }
            PetSpecies.BUNNY, PetSpecies.TUXEDO_CAT -> {
                drawCircle(patternColor, radius = w * 0.07f, center = Offset(w * 0.46f, h * 0.44f))
                drawCircle(patternColor, radius = w * 0.07f, center = Offset(w * 0.56f, h * 0.44f))
                drawCircle(patternColor, radius = w * 0.06f, center = Offset(w * 0.51f, h * 0.50f))
            }
        }

        // Egg outline
        drawOval(
            color = Color(0xFF4A3728),
            topLeft = Offset(w * 0.18f, h * 0.10f),
            size = Size(w * 0.64f, h * 0.78f),
            style = Stroke(width = w * 0.03f)
        )

        // Progressive cracks
        if (crackLevel >= 1) {
            val crack1 = Path().apply {
                moveTo(w * 0.50f, h * 0.30f)
                lineTo(w * 0.44f, h * 0.42f)
                lineTo(w * 0.54f, h * 0.48f)
            }
            drawPath(crack1, Color(0xFF4A3728), style = Stroke(width = w * 0.024f, cap = StrokeCap.Round))
        }
        if (crackLevel >= 2) {
            val crack2 = Path().apply {
                moveTo(w * 0.54f, h * 0.48f)
                lineTo(w * 0.66f, h * 0.44f)
                lineTo(w * 0.74f, h * 0.52f)
            }
            drawPath(crack2, Color(0xFF4A3728), style = Stroke(width = w * 0.024f, cap = StrokeCap.Round))
        }
        if (crackLevel >= 3) {
            val crack3 = Path().apply {
                moveTo(w * 0.44f, h * 0.42f)
                lineTo(w * 0.32f, h * 0.48f)
                lineTo(w * 0.24f, h * 0.43f)
            }
            drawPath(crack3, Color(0xFF4A3728), style = Stroke(width = w * 0.026f, cap = StrokeCap.Round))
        }
        if (crackLevel >= 4) {
            val crack4 = Path().apply {
                moveTo(w * 0.54f, h * 0.48f)
                lineTo(w * 0.48f, h * 0.62f)
                lineTo(w * 0.58f, h * 0.70f)
            }
            drawPath(crack4, Color(0xFF4A3728), style = Stroke(width = w * 0.028f, cap = StrokeCap.Round))
        }
    }
}
