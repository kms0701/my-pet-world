package com.kms0701.mypetworld.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms0701.mypetworld.model.CareEffectType
import com.kms0701.mypetworld.model.GameCatalog
import com.kms0701.mypetworld.model.GameSaveState
import com.kms0701.mypetworld.model.GrowthStage
import com.kms0701.mypetworld.model.PetState
import com.kms0701.mypetworld.ui.components.PetCharacterCanvas
import com.kms0701.mypetworld.ui.components.RoomBackgroundCanvas
import com.kms0701.mypetworld.ui.theme.CoralPink
import com.kms0701.mypetworld.ui.theme.DeepCocoa
import com.kms0701.mypetworld.ui.theme.LavenderPurple
import com.kms0701.mypetworld.ui.theme.MintGreen
import com.kms0701.mypetworld.ui.theme.SkyBlue
import com.kms0701.mypetworld.ui.theme.SunnyGold
import com.kms0701.mypetworld.ui.theme.WarmGray

@Composable
fun HomeScreen(
    state: GameSaveState,
    activeEffect: CareEffectType,
    statusBanner: String?,
    evolvedStage: GrowthStage?,
    onFeed: (String) -> Unit,
    onBathe: () -> Unit,
    onToggleSleep: () -> Unit,
    onPetAffection: () -> Unit,
    onToggleSound: () -> Unit,
    onDismissEvolution: () -> Unit
) {
    val pet = state.activePet ?: return
    var showFeedDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Top header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${pet.species.emoji} ${pet.name}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepCocoa
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = Color(0xFFFFE3E8),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Lv.${pet.level} ${pet.growthStage.displayName}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoralPink,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "EXP ${pet.exp}/${pet.expToNextLevel}",
                        fontSize = 11.sp,
                        color = WarmGray,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(8.dp))
                    LinearProgressIndicator(
                        progress = { (pet.exp.toFloat() / pet.expToNextLevel.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .width(105.dp)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = SunnyGold,
                        trackColor = Color(0xFFFFECC2)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Color(0xFFFFF3CC),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        text = "🪙 ${state.coins}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFB36A00),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable { onToggleSound() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (state.soundEnabled) "🔊" else "🔇",
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Pet Room Interactive Stage
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                RoomBackgroundCanvas(
                    roomId = state.selectedRoomId,
                    isSleeping = pet.isSleeping,
                    modifier = Modifier.fillMaxSize()
                )

                // Mood chip top-left
                Surface(
                    color = Color.White.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${pet.mood.emoji} ${pet.mood.label}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepCocoa,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Tappable pet character
                Box(
                    modifier = Modifier
                        .size(215.dp)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                        .clickable { onPetAffection() },
                    contentAlignment = Alignment.Center
                ) {
                    PetCharacterCanvas(
                        species = pet.species,
                        stage = pet.growthStage,
                        isSleeping = pet.isSleeping,
                        activeEffect = activeEffect,
                        hatId = pet.equippedHatId,
                        faceId = pet.equippedFaceId,
                        neckId = pet.equippedNeckId,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Status toast pill
                if (statusBanner != null) {
                    Surface(
                        color = DeepCocoa.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 50.dp, start = 16.dp, end = 16.dp)
                    ) {
                        Text(
                            text = statusBanner,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Pet Status Gauges Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatBarItem(
                        label = "🍎 배부름",
                        value = pet.hunger,
                        color = CoralPink,
                        modifier = Modifier.weight(1f)
                    )
                    StatBarItem(
                        label = "🛁 청결",
                        value = pet.cleanliness,
                        color = SkyBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatBarItem(
                        label = "💤 체력",
                        value = pet.energy,
                        color = LavenderPurple,
                        modifier = Modifier.weight(1f)
                    )
                    StatBarItem(
                        label = "❤️ 행복",
                        value = pet.happiness,
                        color = MintGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // 4 Care Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CareActionButton(
                emoji = "🍎",
                label = "먹이 주기",
                bgColor = Color(0xFFFFE5EC),
                accentColor = CoralPink,
                onClick = { showFeedDialog = true },
                modifier = Modifier.weight(1f)
            )
            CareActionButton(
                emoji = "🛁",
                label = "목욕시키기",
                bgColor = Color(0xFFE0F2FE),
                accentColor = SkyBlue,
                onClick = onBathe,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CareActionButton(
                emoji = if (pet.isSleeping) "☀️" else "💤",
                label = if (pet.isSleeping) "깨우기" else "잠재우기",
                bgColor = Color(0xFFF3E8FF),
                accentColor = LavenderPurple,
                onClick = onToggleSleep,
                modifier = Modifier.weight(1f)
            )
            CareActionButton(
                emoji = "❤️",
                label = "쓰다듬기",
                bgColor = Color(0xFFD8F3DC),
                accentColor = MintGreen,
                onClick = onPetAffection,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "💡 팁: 펫을 직접 터치해도 쓰다듬을 수 있어요!",
            fontSize = 12.sp,
            color = WarmGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (showFeedDialog) {
        FeedPickerDialog(
            state = state,
            onPickFood = { foodId ->
                showFeedDialog = false
                onFeed(foodId)
            },
            onDismiss = { showFeedDialog = false }
        )
    }

    if (evolvedStage != null) {
        EvolutionCelebrationDialog(
            pet = pet,
            stage = evolvedStage,
            onDismiss = onDismissEvolution
        )
    }
}

@Composable
private fun StatBarItem(
    label: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepCocoa)
            Text("$value%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.18f)
        )
    }
}

@Composable
private fun CareActionButton(
    emoji: String,
    label: String,
    bgColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(emoji, fontSize = 26.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor
            )
        }
    }
}

@Composable
private fun FeedPickerDialog(
    state: GameSaveState,
    onPickFood: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🍎 어떤 먹이를 줄까요?", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GameCatalog.foods.forEach { food ->
                    val count = state.foodInventory[food.id] ?: 0
                    val available = food.isUnlimited || count > 0
                    Surface(
                        color = if (available) Color(0xFFFFF8F0) else Color(0xFFF3F0ED),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = available) { onPickFood(food.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(food.emoji, fontSize = 26.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = food.name,
                                    fontWeight = FontWeight.Bold,
                                    color = if (available) DeepCocoa else WarmGray
                                )
                                Text(
                                    text = "배부름 +${food.hungerGain} · EXP +${food.expGain}",
                                    fontSize = 12.sp,
                                    color = WarmGray
                                )
                            }
                            Text(
                                text = if (food.isUnlimited) "무료" else "${count}개",
                                fontWeight = FontWeight.Bold,
                                color = if (available) MintGreen else WarmGray
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("닫기")
            }
        }
    )
}

@Composable
private fun EvolutionCelebrationDialog(
    pet: PetState,
    stage: GrowthStage,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "✨ ${pet.name}이(가) 성장했어요!",
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                PetCharacterCanvas(
                    species = pet.species,
                    stage = stage,
                    activeEffect = CareEffectType.LEVEL_UP,
                    hatId = pet.equippedHatId,
                    faceId = pet.equippedFaceId,
                    neckId = pet.equippedNeckId,
                    modifier = Modifier.size(160.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${stage.badgeEmoji} ${stage.displayName} 단계 달성!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CoralPink
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stage.description,
                    fontSize = 14.sp,
                    color = WarmGray,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CoralPink),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("최고야! 🎉", fontWeight = FontWeight.Bold)
            }
        }
    )
}
