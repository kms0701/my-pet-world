package com.kms0701.mypetworld.ui.screens.games

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.kms0701.mypetworld.audio.SoundEffect
import com.kms0701.mypetworld.ui.theme.CoralPink
import com.kms0701.mypetworld.ui.theme.DeepCocoa
import com.kms0701.mypetworld.ui.theme.LavenderPurple
import com.kms0701.mypetworld.ui.theme.MintGreen
import com.kms0701.mypetworld.ui.theme.WarmGray
import kotlinx.coroutines.delay

private data class MemoryCard(
    val id: Int,
    val emoji: String,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

private data class MemoryStageConfig(
    val stage: Int,
    val rows: Int,
    val cols: Int,
    val timeLimitSec: Int,
    val mismatchDelayMs: Long,
    val baseCoins: Int,
    val baseExp: Int
)

private fun stageConfigFor(stage: Int): MemoryStageConfig = when (stage) {
    1 -> MemoryStageConfig(1, rows = 4, cols = 3, timeLimitSec = 45, mismatchDelayMs = 700L, baseCoins = 45, baseExp = 24)
    2 -> MemoryStageConfig(2, rows = 4, cols = 4, timeLimitSec = 55, mismatchDelayMs = 650L, baseCoins = 65, baseExp = 32)
    else -> MemoryStageConfig(3, rows = 5, cols = 4, timeLimitSec = 65, mismatchDelayMs = 600L, baseCoins = 95, baseExp = 44)
}

private fun createShuffledDeck(pairCount: Int): List<MemoryCard> {
    val allSymbols = listOf("🐶", "🐱", "🐰", "🦊", "🐼", "🐧", "🍎", "🍰", "⭐", "🌈")
    val symbols = allSymbols.take(pairCount)
    return (symbols + symbols).shuffled().mapIndexed { index, emoji ->
        MemoryCard(id = index, emoji = emoji)
    }
}

@Composable
fun MemoryCardGame(
    previewBonusPercent: Int = 0,
    onPlaySound: (SoundEffect) -> Unit,
    onFinish: (coins: Int, exp: Int, moves: Int, cleared: Boolean) -> Unit,
    onBack: () -> Unit
) {
    var stage by remember { mutableIntStateOf(1) }
    val config = stageConfigFor(stage)
    val effectiveMismatchDelayMs = (config.mismatchDelayMs * (1f + previewBonusPercent / 100f)).toLong()

    var cards by remember(stage) { mutableStateOf(createShuffledDeck((config.rows * config.cols) / 2)) }
    var firstSelectedId by remember(stage) { mutableStateOf<Int?>(null) }
    var secondSelectedId by remember(stage) { mutableStateOf<Int?>(null) }
    var moves by remember(stage) { mutableIntStateOf(0) }
    var timeLeft by remember(stage) { mutableIntStateOf(config.timeLimitSec) }
    var isChecking by remember(stage) { mutableStateOf(false) }
    var isWon by remember(stage) { mutableStateOf(false) }
    var isTimeOut by remember(stage) { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var totalCoinsEarned by remember { mutableIntStateOf(0) }
    var totalExpEarned by remember { mutableIntStateOf(0) }
    var anyCleared by remember { mutableStateOf(false) }
    var rewardClaimed by remember { mutableStateOf(false) }

    // Pause countdown timer when app goes to background
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) isPaused = true
            else if (event == Lifecycle.Event.ON_RESUME) isPaused = false
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Countdown timer
    LaunchedEffect(stage, isWon, isTimeOut, isPaused) {
        while (!isWon && !isTimeOut && !isPaused && timeLeft > 0) {
            delay(1000L)
            timeLeft = (timeLeft - 1).coerceAtLeast(0)
            if (timeLeft == 0 && !isWon) {
                isTimeOut = true
                onPlaySound(SoundEffect.GAME_FAIL)
            }
        }
    }

    LaunchedEffect(secondSelectedId) {
        val firstId = firstSelectedId ?: return@LaunchedEffect
        val secondId = secondSelectedId ?: return@LaunchedEffect
        isChecking = true
        val c1 = cards.first { it.id == firstId }
        val c2 = cards.first { it.id == secondId }
        if (c1.emoji == c2.emoji) {
            onPlaySound(SoundEffect.COIN)
            delay(240L)
            cards = cards.map {
                if (it.id == firstId || it.id == secondId) it.copy(isMatched = true) else it
            }
        } else {
            delay(effectiveMismatchDelayMs)
            cards = cards.map {
                if (it.id == firstId || it.id == secondId) it.copy(isFaceUp = false) else it
            }
        }
        firstSelectedId = null
        secondSelectedId = null
        isChecking = false

        if (cards.all { it.isMatched } && !isWon) {
            isWon = true
            anyCleared = true
            val stageCoins = (config.baseCoins + timeLeft).coerceIn(config.baseCoins, config.baseCoins + 45)
            totalCoinsEarned += stageCoins
            totalExpEarned += config.baseExp
            onPlaySound(SoundEffect.GAME_WIN)
        }
    }

    val finalCoins = if (totalCoinsEarned > 0) totalCoinsEarned else 12
    val finalExp = if (totalExpEarned > 0) totalExpEarned else 10

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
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
                Text("🃏 카드 뒤집기", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
                Surface(color = Color(0xFFF3E8FF), shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "🔥 STAGE $stage (${config.rows}×${config.cols})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = LavenderPurple,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("⏱️ ${timeLeft}초", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = CoralPink)
                Text("시도 ${moves}회", fontSize = 11.sp, color = WarmGray)
            }
        }

        Spacer(Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            for (row in 0 until config.rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    for (col in 0 until config.cols) {
                        val card = cards[row * config.cols + col]
                        val bg = when {
                            card.isMatched -> Color(0xFFD8F3DC)
                            card.isFaceUp -> Color.White
                            else -> Color(0xFFFFD8BE)
                        }
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(if (config.rows >= 5) 1.05f else 0.96f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !isChecking && !card.isFaceUp && !card.isMatched && !isWon && !isTimeOut) {
                                    onPlaySound(SoundEffect.TAP)
                                    cards = cards.map {
                                        if (it.id == card.id) it.copy(isFaceUp = true) else it
                                    }
                                    if (firstSelectedId == null) {
                                        firstSelectedId = card.id
                                    } else {
                                        moves += 1
                                        secondSelectedId = card.id
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = bg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (card.isFaceUp || card.isMatched) card.emoji else "❓",
                                    fontSize = when {
                                        config.cols >= 4 && (card.isFaceUp || card.isMatched) -> 28.sp
                                        card.isFaceUp || card.isMatched -> 36.sp
                                        else -> 22.sp
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (isWon || isTimeOut) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CC))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isWon) "🎉 STAGE $stage 클리어! (${moves}회)" else "⏰ 시간 초과! (STAGE $stage)",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepCocoa
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "누적 보상: 🪙 +$finalCoins 코인 · ⭐ +$finalExp EXP",
                        fontWeight = FontWeight.Bold,
                        color = MintGreen,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isWon && stage < 3) {
                            Button(
                                onClick = { stage += 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPink),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("🔥 STAGE ${stage + 1} 도전!", fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            onClick = {
                                if (!rewardClaimed) {
                                    rewardClaimed = true
                                    onFinish(finalCoins, finalExp, moves, anyCleared)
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
