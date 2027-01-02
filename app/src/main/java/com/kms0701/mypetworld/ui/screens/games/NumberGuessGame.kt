package com.kms0701.mypetworld.ui.screens.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms0701.mypetworld.audio.SoundEffect
import com.kms0701.mypetworld.ui.theme.CoralPink
import com.kms0701.mypetworld.ui.theme.DeepCocoa
import com.kms0701.mypetworld.ui.theme.LavenderPurple
import com.kms0701.mypetworld.ui.theme.MintGreen
import com.kms0701.mypetworld.ui.theme.SkyBlue
import kotlin.random.Random

private data class GuessRoundConfig(
    val round: Int,
    val maxNumber: Int,
    val maxAttempts: Int,
    val baseCoins: Int,
    val baseExp: Int
)

private fun guessConfigFor(round: Int): GuessRoundConfig = when (round) {
    1 -> GuessRoundConfig(1, maxNumber = 50, maxAttempts = 7, baseCoins = 30, baseExp = 20)
    2 -> GuessRoundConfig(2, maxNumber = 100, maxAttempts = 7, baseCoins = 45, baseExp = 26)
    3 -> GuessRoundConfig(3, maxNumber = 250, maxAttempts = 8, baseCoins = 65, baseExp = 34)
    4 -> GuessRoundConfig(4, maxNumber = 500, maxAttempts = 9, baseCoins = 85, baseExp = 42)
    else -> GuessRoundConfig(round, maxNumber = 1000, maxAttempts = 10, baseCoins = 105, baseExp = 50)
}

@Composable
fun NumberGuessGame(
    rewardBonusPercent: Int = 0,
    onPlaySound: (SoundEffect) -> Unit,
    onFinish: (coins: Int, exp: Int, won: Boolean, bestRound: Int) -> Unit,
    onBack: () -> Unit
) {
    var round by remember { mutableIntStateOf(1) }
    val config = guessConfigFor(round)

    var secret by remember(round) { mutableIntStateOf(Random.nextInt(1, config.maxNumber + 1)) }
    var inputText by remember(round) { mutableStateOf("") }
    var attemptsLeft by remember(round) { mutableIntStateOf(config.maxAttempts) }
    var minHint by remember(round) { mutableIntStateOf(1) }
    var maxHint by remember(round) { mutableIntStateOf(config.maxNumber) }
    var feedback by remember(round) { mutableStateOf("1부터 ${config.maxNumber} 사이의 비밀 숫자를 맞혀보세요!") }
    var gameEnded by remember(round) { mutableStateOf(false) }
    var won by remember(round) { mutableStateOf(false) }

    var totalCoinsEarned by remember { mutableIntStateOf(0) }
    var totalExpEarned by remember { mutableIntStateOf(0) }
    var anyWon by remember { mutableStateOf(false) }
    var bestRoundReached by remember { mutableIntStateOf(1) }
    var rewardClaimed by remember { mutableStateOf(false) }

    fun submitGuess() {
        val guess = inputText.toIntOrNull()
        if (guess == null || guess !in 1..config.maxNumber) {
            feedback = "1~${config.maxNumber} 사이의 숫자를 입력해 주세요!"
            return
        }
        inputText = ""
        if (guess == secret) {
            won = true
            anyWon = true
            gameEnded = true
            totalCoinsEarned += config.baseCoins + attemptsLeft * 8
            totalExpEarned += config.baseExp
            onPlaySound(SoundEffect.GAME_WIN)
            feedback = "🎉 ROUND $round 정답! 비밀 숫자는 $secret 이었어요!"
        } else {
            attemptsLeft -= 1
            if (attemptsLeft <= 0) {
                won = false
                gameEnded = true
                onPlaySound(SoundEffect.GAME_FAIL)
                feedback = "😢 아쉬워요! 정답은 $secret 이었어요."
            } else if (guess < secret) {
                minHint = maxOf(minHint, guess + 1)
                onPlaySound(SoundEffect.TAP)
                feedback = "⬆️ UP! $guess 보다 더 큰 숫자예요!"
            } else {
                maxHint = minOf(maxHint, guess - 1)
                onPlaySound(SoundEffect.TAP)
                feedback = "⬇️ DOWN! $guess 보다 더 작은 숫자예요!"
            }
        }
    }

    val finalCoins = if (totalCoinsEarned > 0) totalCoinsEarned else 12
    val finalExp = if (totalExpEarned > 0) totalExpEarned else 10

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = onBack, shape = RoundedCornerShape(14.dp)) {
                Text("← 나가기", fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🔢 숫자 맞히기", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
                Surface(color = Color(0xFFF3E8FF), shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "🔥 ROUND $round (1~${config.maxNumber})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = LavenderPurple,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Text("기회: ${attemptsLeft}회", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CoralPink)
        }

        Spacer(Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = Color(0xFFE0F2FE),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "힌트 범위: $minHint ~ $maxHint",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SkyBlue,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = feedback,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepCocoa,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = Color(0xFFFFF8F0),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(0.65f)
                ) {
                    Text(
                        text = if (inputText.isEmpty()) "?" else inputText,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CoralPink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (!gameEnded) {
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("⌫", "0", "확인")
            )
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        row.forEach { key ->
                            val isConfirm = key == "확인"
                            val isDelete = key == "⌫"
                            Button(
                                onClick = {
                                    when {
                                        isConfirm -> submitGuess()
                                        isDelete -> {
                                            onPlaySound(SoundEffect.TAP)
                                            if (inputText.isNotEmpty()) inputText = inputText.dropLast(1)
                                        }
                                        else -> {
                                            onPlaySound(SoundEffect.TAP)
                                            if (inputText.length < 4) inputText += key
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        isConfirm -> MintGreen
                                        isDelete -> Color(0xFFFFD8BE)
                                        else -> Color.White
                                    },
                                    contentColor = if (isConfirm) Color.White else DeepCocoa
                                )
                            ) {
                                Text(key, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CC))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (won) "🏆 ROUND $round 클리어!" else "💪 ROUND $round 종료!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepCocoa
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "누적 보상: 🪙 +$finalCoins 코인 · ⭐ +$finalExp EXP",
                        fontWeight = FontWeight.Bold,
                        color = MintGreen
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (won) {
                            Button(
                                onClick = {
                                    round += 1
                                    bestRoundReached = maxOf(bestRoundReached, round)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPink),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("🔥 ROUND ${round + 1} 도전!", fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            onClick = {
                                if (!rewardClaimed) {
                                    rewardClaimed = true
                                    onFinish(finalCoins, finalExp, anyWon, bestRoundReached)
                                }
                                onBack()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("보상 받기", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
