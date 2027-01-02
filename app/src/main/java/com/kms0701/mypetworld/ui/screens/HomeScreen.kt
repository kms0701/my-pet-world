package com.kms0701.mypetworld.ui.screens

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
import androidx.compose.material3.OutlinedButton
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
import com.kms0701.mypetworld.model.LevelUpEvent
import com.kms0701.mypetworld.model.PetState
import com.kms0701.mypetworld.model.PetTapMotion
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
    currentTapMotion: PetTapMotion?,
    tapMotionTrigger: Int,
    statusBanner: String?,
    levelUpEvent: LevelUpEvent?,
    onFeed: (String) -> Unit,
    onBathe: () -> Unit,
    onToggleSleep: () -> Unit,
    onPetAffection: () -> Unit,
    onTapPetCharacter: () -> Unit,
    onCurePet: () -> Unit,
    onClaimMission: (String) -> Unit,
    onResetMissions: () -> Unit,
    onToggleSound: () -> Unit,
    onDismissLevelUp: () -> Unit
) {
    val pet = state.activePet ?: return
    var showFeedDialog by remember { mutableStateOf(false) }
    var showMissionDialog by remember { mutableStateOf(false) }
    val claimableCount = state.missions.count { it.isCompleted && !it.claimed }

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
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${pet.species.emoji} ${pet.name}",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepCocoa
                    )
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = Color(0xFFFFE3E8),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Lv.${pet.level} ${pet.growthStage.displayName}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoralPink,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = buildString {
                        append(pet.title)
                        if (pet.coinBonusPercent > 0) append(" · 코인 +${pet.coinBonusPercent}%")
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LavenderPurple
                )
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
                            .width(96.dp)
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
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFB36A00),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { onToggleSound() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (state.soundEnabled) "🔊" else "🔇",
                            fontSize = 17.sp
                        )
                    }
                }
            }
        }

        // Active Buffs & Mission Quick Bar
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (claimableCount > 0) Color(0xFFFFE066) else Color.White,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showMissionDialog = true }
            ) {
                Text(
                    text = if (claimableCount > 0) "🎯 미션 보상 받기 ($claimableCount)" else "🎯 레벨업 미션",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepCocoa,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            if (state.expBoostCharges > 0) {
                Surface(
                    color = Color(0xFFE0F2FE),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "⚡ EXP 2배 (${state.expBoostCharges}회)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SkyBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
            if (state.careStreak >= 2) {
                Surface(
                    color = Color(0xFFFFE5EC),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "🔥 ${state.careStreak}콤보",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoralPink,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Pet Room Interactive Stage
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(275.dp),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                RoomBackgroundCanvas(
                    roomId = state.selectedRoomId,
                    isSleeping = pet.isSleeping,
                    modifier = Modifier.fillMaxSize()
                )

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

                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                        .clickable { onTapPetCharacter() },
                    contentAlignment = Alignment.Center
                ) {
                    PetCharacterCanvas(
                        species = pet.species,
                        stage = pet.growthStage,
                        isSleeping = pet.isSleeping,
                        isSick = pet.isSick,
                        activeEffect = activeEffect,
                        tapMotion = currentTapMotion,
                        tapMotionTrigger = tapMotionTrigger,
                        hatId = pet.equippedHatId,
                        faceId = pet.equippedFaceId,
                        neckId = pet.equippedNeckId,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (statusBanner != null) {
                    Surface(
                        color = DeepCocoa.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 48.dp, start = 16.dp, end = 16.dp)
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

        if (pet.isSick) {
            Spacer(Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD6E0))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🤒 ${pet.name}이(가) 아파요!", fontWeight = FontWeight.ExtraBold, color = DeepCocoa, fontSize = 14.sp)
                        Text(
                            text = if (state.medicineCount > 0) "보유 구급약 ${state.medicineCount}개 사용" else "구급약 45코인 (부족 시 무료 응급치료)",
                            fontSize = 11.sp,
                            color = WarmGray
                        )
                    }
                    Button(
                        onClick = onCurePet,
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPink),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("💊 치료하기", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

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
                    StatBarItem("🍎 배부름", pet.hunger, CoralPink, Modifier.weight(1f))
                    StatBarItem("🛁 청결", pet.cleanliness, SkyBlue, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatBarItem("💤 체력", pet.energy, LavenderPurple, Modifier.weight(1f))
                    StatBarItem("❤️ 행복", pet.happiness, MintGreen, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniStatBar("🧠지능", pet.intelligence, CoralPink, Modifier.weight(1f))
                    MiniStatBar("🎯집중", pet.focus, SkyBlue, Modifier.weight(1f))
                    MiniStatBar("⚡민첩", pet.agility, MintGreen, Modifier.weight(1f))
                    MiniStatBar("💪지구력", pet.stamina, LavenderPurple, Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 4 Care Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CareActionButton("🍎", "먹이 주기", Color(0xFFFFE5EC), CoralPink, { showFeedDialog = true }, Modifier.weight(1f))
            CareActionButton("🛁", "목욕시키기", Color(0xFFE0F2FE), SkyBlue, onBathe, Modifier.weight(1f))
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
            CareActionButton("❤️", "쓰다듬기", Color(0xFFD8F3DC), MintGreen, onPetAffection, Modifier.weight(1f))
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "💡 팁: 연속 돌보기 콤보 & 상점 ⚡EXP 2배 물약으로 빠르게 레벨업하세요!",
            fontSize = 11.sp,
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

    if (showMissionDialog) {
        MissionsDialog(
            state = state,
            onClaim = onClaimMission,
            onReset = onResetMissions,
            onDismiss = { showMissionDialog = false }
        )
    }

    if (levelUpEvent != null) {
        LevelUpCelebrationDialog(
            pet = pet,
            event = levelUpEvent,
            onDismiss = onDismissLevelUp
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
private fun MiniStatBar(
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
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DeepCocoa)
            Text(
                text = if (value >= 100) "MAX" else "$value",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (value >= 100) SunnyGold else color
            )
        }
        Spacer(Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = if (value >= 100) SunnyGold else color,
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
            .height(72.dp)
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
            Text(emoji, fontSize = 25.sp)
            Spacer(Modifier.width(8.dp))
            Text(label, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = accentColor)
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
            TextButton(onClick = onDismiss) { Text("닫기") }
        }
    )
}

@Composable
private fun MissionsDialog(
    state: GameSaveState,
    onClaim: (String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val allClaimed = state.missions.all { it.claimed }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🎯 오늘의 레벨업 미션", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.missions.forEach { mission ->
                    Surface(
                        color = if (mission.claimed) Color(0xFFF3F0ED) else Color(0xFFFFF8F0),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(mission.emoji, fontSize = 26.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mission.title, fontWeight = FontWeight.Bold, color = DeepCocoa, fontSize = 14.sp)
                                Text(
                                    text = "진행: ${mission.current}/${mission.target} · ⭐+${mission.rewardExp} 🪙+${mission.rewardCoins}",
                                    fontSize = 11.sp,
                                    color = WarmGray
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            when {
                                mission.claimed -> Text("완료 ✓", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MintGreen)
                                mission.isCompleted -> Button(
                                    onClick = { onClaim(mission.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPink),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("받기", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                else -> Text("${mission.current}/${mission.target}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WarmGray)
                            }
                        }
                    }
                }
                if (allClaimed) {
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("🔄 새 미션 3개 다시 받기", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("닫기") }
        }
    )
}

@Composable
private fun LevelUpCelebrationDialog(
    pet: PetState,
    event: LevelUpEvent,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (event.evolvedTo != null) {
                    "✨ ${event.petName} 진화 & 레벨업!"
                } else {
                    "🎉 ${event.petName} 레벨업!"
                },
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
                    stage = event.evolvedTo ?: pet.growthStage,
                    activeEffect = CareEffectType.LEVEL_UP,
                    hatId = pet.equippedHatId,
                    faceId = pet.equippedFaceId,
                    neckId = pet.equippedNeckId,
                    modifier = Modifier.size(150.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Lv.${event.oldLevel}  →  Lv.${event.newLevel}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CoralPink
                )
                Text(
                    text = event.newTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = LavenderPurple
                )
                if (event.evolvedTo != null) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = Color(0xFFFFF3CC),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${event.evolvedTo.badgeEmoji} ${event.evolvedTo.displayName} 단계로 진화했어요!",
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepCocoa,
                                fontSize = 14.sp
                            )
                            Text(
                                text = event.evolvedTo.description,
                                fontSize = 12.sp,
                                color = WarmGray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = Color(0xFFF3F8F4),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🪙 보너스 +${event.coinsBonus} 코인 · 💚 모든 상태 +15% 회복",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MintGreen,
                            textAlign = TextAlign.Center
                        )
                        if (event.milestoneGiftText != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "🎁 마일스톤 선물: ${event.milestoneGiftText}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CoralPink,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CoralPink),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("멋져요! 🎉", fontWeight = FontWeight.Bold)
            }
        }
    )
}
