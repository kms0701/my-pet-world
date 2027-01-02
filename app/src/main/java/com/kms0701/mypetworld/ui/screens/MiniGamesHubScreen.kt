package com.kms0701.mypetworld.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms0701.mypetworld.audio.SoundEffect
import com.kms0701.mypetworld.model.GameSaveState
import com.kms0701.mypetworld.model.MiniGameKind
import com.kms0701.mypetworld.ui.screens.games.FruitCatchGame
import com.kms0701.mypetworld.ui.screens.games.MemoryCardGame
import com.kms0701.mypetworld.ui.screens.games.NumberGuessGame
import com.kms0701.mypetworld.ui.screens.games.ObstacleDodgeGame
import com.kms0701.mypetworld.ui.theme.CoralPink
import com.kms0701.mypetworld.ui.theme.DeepCocoa
import com.kms0701.mypetworld.ui.theme.LavenderPurple
import com.kms0701.mypetworld.ui.theme.MintGreen
import com.kms0701.mypetworld.ui.theme.SkyBlue
import com.kms0701.mypetworld.ui.theme.WarmGray

@Composable
fun MiniGamesHubScreen(
    state: GameSaveState,
    onPlaySound: (SoundEffect) -> Unit,
    onStartSession: (MiniGameKind) -> String,
    onClaimAchievement: (String) -> Unit,
    onAwardReward: (
        coins: Int,
        exp: Int,
        fruitScore: Int?,
        dodgeScore: Int?,
        memoryMoves: Int?,
        memoryCleared: Boolean,
        numberWon: Boolean,
        numberBestRound: Int,
        gameKind: MiniGameKind,
        sessionId: String
    ) -> Unit
) {
    var activeGame by remember { mutableStateOf<MiniGameKind?>(null) }
    var currentSessionId by remember { mutableStateOf("") }
    var showRecordsDialog by remember { mutableStateOf(false) }

    val pet = state.activePet
    val claimableAchCount = state.achievements.count { it.unlocked && !it.claimed }

    fun launchGame(kind: MiniGameKind) {
        onPlaySound(SoundEffect.TAP)
        currentSessionId = onStartSession(kind)
        activeGame = kind
    }

    when (activeGame) {
        MiniGameKind.MEMORY -> MemoryCardGame(
            previewBonusPercent = pet?.memoryPreviewBonusPercent ?: 0,
            onPlaySound = onPlaySound,
            onFinish = { coins, exp, moves, cleared ->
                onAwardReward(coins, exp, null, null, moves, cleared, false, 0, MiniGameKind.MEMORY, currentSessionId)
            },
            onBack = { activeGame = null }
        )

        MiniGameKind.NUMBER_GUESS -> NumberGuessGame(
            rewardBonusPercent = pet?.numberRewardBonusPercent ?: 0,
            onPlaySound = onPlaySound,
            onFinish = { coins, exp, won, bestRound ->
                onAwardReward(coins, exp, null, null, null, false, won, bestRound, MiniGameKind.NUMBER_GUESS, currentSessionId)
            },
            onBack = { activeGame = null }
        )

        MiniGameKind.FRUIT_CATCH -> FruitCatchGame(
            basketBonusPercent = pet?.fruitBasketBonusPercent ?: 0,
            onPlaySound = onPlaySound,
            onFinish = { coins, exp, score ->
                onAwardReward(coins, exp, score, null, null, false, false, 0, MiniGameKind.FRUIT_CATCH, currentSessionId)
            },
            onBack = { activeGame = null }
        )

        MiniGameKind.OBSTACLE_DODGE -> ObstacleDodgeGame(
            jumpBonusPercent = pet?.dodgeJumpBonusPercent ?: 0,
            onPlaySound = onPlaySound,
            onFinish = { coins, exp, score ->
                onAwardReward(coins, exp, null, score, null, false, false, 0, MiniGameKind.OBSTACLE_DODGE, currentSessionId)
            },
            onBack = { activeGame = null }
        )

        null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("🎮 미니게임 4종", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
                        Text("게임할수록 펫 능력치도 함께 자라요!", fontSize = 13.sp, color = WarmGray)
                    }
                    Surface(
                        color = Color(0xFFFFF3CC),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "🪙 ${state.coins}",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFB36A00),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Personal Records & Achievements quick card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            onPlaySound(SoundEffect.TAP)
                            showRecordsDialog = true
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (claimableAchCount > 0) Color(0xFFFFF3CC) else Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (claimableAchCount > 0) {
                                    "🎖️ 업적 보상 받기 ($claimableAchCount) · 📊 개인 기록"
                                } else {
                                    "📊 개인 기록 & 🎖️ 업적 (${state.achievements.count { it.unlocked }}/${state.achievements.size})"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepCocoa
                            )
                            Text(
                                text = "총 플레이 ${state.totalMiniGamesPlayed}회 · 누적 획득 🪙 ${state.totalMiniGameCoinsEarned}",
                                fontSize = 11.sp,
                                color = WarmGray
                            )
                        }
                        Text("보기 →", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CoralPink)
                    }
                }

                Spacer(Modifier.height(14.dp))

                MiniGameCard(
                    emoji = "🃏",
                    title = "카드 뒤집기",
                    description = "STAGE 1→3 단계별 도전 · 🧠 지능 성장 (확인 시간 +${pet?.memoryPreviewBonusPercent ?: 0}%)",
                    recordText = "클리어 ${state.memoryClears}회" +
                        if (state.bestMemoryMoves > 0) " · 최소 ${state.bestMemoryMoves}회" else "",
                    bgColor = Color(0xFFFFE5EC),
                    accentColor = CoralPink,
                    onClick = { launchGame(MiniGameKind.MEMORY) }
                )
                Spacer(Modifier.height(12.dp))

                MiniGameCard(
                    emoji = "🔢",
                    title = "숫자 맞히기",
                    description = "1~50→1~1000 연속 도전 · 🎯 집중력 성장 (보상 +${pet?.numberRewardBonusPercent ?: 0}%)",
                    recordText = "성공 ${state.numberGuessWins}회 · 최고 ROUND ${maxOf(1, state.bestNumberRound)}",
                    bgColor = Color(0xFFE0F2FE),
                    accentColor = SkyBlue,
                    onClick = { launchGame(MiniGameKind.NUMBER_GUESS) }
                )
                Spacer(Modifier.height(12.dp))

                MiniGameCard(
                    emoji = "🍎",
                    title = "과일 잡기",
                    description = "Lv.1→4 FEVER · ⚡ 민첩성 성장 (바구니 +${pet?.fruitBasketBonusPercent ?: 0}%)",
                    recordText = "최고 점수: ${state.bestFruitScore}점",
                    bgColor = Color(0xFFD8F3DC),
                    accentColor = MintGreen,
                    onClick = { launchGame(MiniGameKind.FRUIT_CATCH) }
                )
                Spacer(Modifier.height(12.dp))

                MiniGameCard(
                    emoji = "🚀",
                    title = "장애물 피하기",
                    description = "Lv.1→6 가속 러너 · 💪 체력 성장 (점프 보조 +${pet?.dodgeJumpBonusPercent ?: 0}%)",
                    recordText = "최고 기록: ${state.bestDodgeScore}점",
                    bgColor = Color(0xFFF3E8FF),
                    accentColor = LavenderPurple,
                    onClick = { launchGame(MiniGameKind.OBSTACLE_DODGE) }
                )
            }
        }
    }

    if (showRecordsDialog) {
        RecordsAndAchievementsDialog(
            state = state,
            onClaimAchievement = onClaimAchievement,
            onDismiss = { showRecordsDialog = false }
        )
    }
}

@Composable
private fun RecordsAndAchievementsDialog(
    state: GameSaveState,
    onClaimAchievement: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val unlockedCount = state.achievements.count { it.unlocked }
    val completionPct = (unlockedCount * 100) / state.achievements.size.coerceAtLeast(1)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("📊 개인 기록 & 🎖️ 업적", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = Color(0xFFFFF8F0),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("📈 누적 플레이 기록 (업적 달성률 $completionPct%)", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = DeepCocoa)
                        Text("• 총 미니게임 플레이: ${state.totalMiniGamesPlayed}회", fontSize = 12.sp, color = WarmGray)
                        Text("• 누적 획득 보상: 🪙 ${state.totalMiniGameCoinsEarned} · ⭐ ${state.totalMiniGameExpEarned} EXP", fontSize = 12.sp, color = WarmGray)
                        Text("• 최고 기록: 카드 ${state.memoryClears}회 · 숫자 R${state.bestNumberRound} · 과일 ${state.bestFruitScore}점 · 장애물 ${state.bestDodgeScore}점", fontSize = 11.sp, color = WarmGray)
                    }
                }

                Text("🎖️ 업적 목록 ($unlockedCount/${state.achievements.size})", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = DeepCocoa)

                state.achievements.forEach { ach ->
                    Surface(
                        color = if (ach.claimed) Color(0xFFF3F0ED) else Color.White,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(ach.emoji, fontSize = 24.sp)
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ach.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DeepCocoa)
                                    Text(
                                        text = "${ach.description} (${ach.current}/${ach.target})",
                                        fontSize = 11.sp,
                                        color = WarmGray
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                when {
                                    ach.claimed -> Text("완료 ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MintGreen)
                                    ach.unlocked -> Button(
                                        onClick = { onClaimAchievement(ach.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPink),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("🪙+${ach.rewardCoins}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    else -> Text("🪙${ach.rewardCoins}", fontSize = 11.sp, color = WarmGray)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            androidx.compose.material3.LinearProgressIndicator(
                                progress = { (ach.current.toFloat() / ach.target.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (ach.unlocked) MintGreen else CoralPink,
                                trackColor = Color(0xFFFFE5EC)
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
private fun MiniGameCard(
    emoji: String,
    title: String,
    description: String,
    recordText: String,
    bgColor: Color,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 38.sp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
                Spacer(Modifier.height(3.dp))
                Text(description, fontSize = 12.sp, color = WarmGray)
                Spacer(Modifier.height(5.dp))
                Text(recordText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accentColor)
            }
            Surface(
                color = accentColor,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "PLAY",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}
