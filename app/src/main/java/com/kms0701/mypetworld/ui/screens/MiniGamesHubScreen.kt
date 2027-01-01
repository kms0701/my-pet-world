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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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

private enum class ActiveMiniGame {
    NONE,
    MEMORY,
    NUMBER_GUESS,
    FRUIT_CATCH,
    OBSTACLE_DODGE
}

@Composable
fun MiniGamesHubScreen(
    state: GameSaveState,
    onPlaySound: (SoundEffect) -> Unit,
    onAwardReward: (coins: Int, exp: Int, fruitScore: Int?, dodgeScore: Int?, memoryMoves: Int?, numberWon: Boolean) -> Unit
) {
    var activeGame by remember { mutableStateOf(ActiveMiniGame.NONE) }

    when (activeGame) {
        ActiveMiniGame.MEMORY -> MemoryCardGame(
            onPlaySound = onPlaySound,
            onFinish = { coins, exp, moves -> onAwardReward(coins, exp, null, null, moves, false) },
            onBack = { activeGame = ActiveMiniGame.NONE }
        )

        ActiveMiniGame.NUMBER_GUESS -> NumberGuessGame(
            onPlaySound = onPlaySound,
            onFinish = { coins, exp, won -> onAwardReward(coins, exp, null, null, null, won) },
            onBack = { activeGame = ActiveMiniGame.NONE }
        )

        ActiveMiniGame.FRUIT_CATCH -> FruitCatchGame(
            onPlaySound = onPlaySound,
            onFinish = { coins, exp, score -> onAwardReward(coins, exp, score, null, null, false) },
            onBack = { activeGame = ActiveMiniGame.NONE }
        )

        ActiveMiniGame.OBSTACLE_DODGE -> ObstacleDodgeGame(
            onPlaySound = onPlaySound,
            onFinish = { coins, exp, score -> onAwardReward(coins, exp, null, score, null, false) },
            onBack = { activeGame = ActiveMiniGame.NONE }
        )

        ActiveMiniGame.NONE -> {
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
                        Text("게임을 즐기고 코인과 경험치를 모아요!", fontSize = 13.sp, color = WarmGray)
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

                Spacer(Modifier.height(16.dp))

                MiniGameCard(
                    emoji = "🃏",
                    title = "카드 뒤집기",
                    description = "STAGE 1(4×3) → 2(4×4) → 3(5×4) 시간제한 단계별 도전!",
                    recordText = if (state.bestMemoryMoves > 0) "최고 기록: ${state.bestMemoryMoves}회" else "도전 전",
                    bgColor = Color(0xFFFFE5EC),
                    accentColor = CoralPink,
                    onClick = {
                        onPlaySound(SoundEffect.TAP)
                        activeGame = ActiveMiniGame.MEMORY
                    }
                )
                Spacer(Modifier.height(12.dp))

                MiniGameCard(
                    emoji = "🔢",
                    title = "숫자 맞히기",
                    description = "1~50 → 1~100 → 1~250 → 1~500 라운드마다 범위 확장!",
                    recordText = "성공 횟수: ${state.numberGuessWins}회",
                    bgColor = Color(0xFFE0F2FE),
                    accentColor = SkyBlue,
                    onClick = {
                        onPlaySound(SoundEffect.TAP)
                        activeGame = ActiveMiniGame.NUMBER_GUESS
                    }
                )
                Spacer(Modifier.height(12.dp))

                MiniGameCard(
                    emoji = "🍎",
                    title = "과일 잡기",
                    description = "Lv.1→Lv.4 FEVER! 갈수록 빨라지고 바람·폭탄이 늘어나요!",
                    recordText = "최고 점수: ${state.bestFruitScore}점",
                    bgColor = Color(0xFFD8F3DC),
                    accentColor = MintGreen,
                    onClick = {
                        onPlaySound(SoundEffect.TAP)
                        activeGame = ActiveMiniGame.FRUIT_CATCH
                    }
                )
                Spacer(Modifier.height(12.dp))

                MiniGameCard(
                    emoji = "🚀",
                    title = "장애물 피하기",
                    description = "Lv.1→Lv.6 가속 러너! 높은 기둥·비행 장애물까지 등장!",
                    recordText = "최고 기록: ${state.bestDodgeScore}점",
                    bgColor = Color(0xFFF3E8FF),
                    accentColor = LavenderPurple,
                    onClick = {
                        onPlaySound(SoundEffect.TAP)
                        activeGame = ActiveMiniGame.OBSTACLE_DODGE
                    }
                )
            }
        }
    }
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
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 40.sp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
                Spacer(Modifier.height(3.dp))
                Text(description, fontSize = 13.sp, color = WarmGray)
                Spacer(Modifier.height(6.dp))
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
