package com.kms0701.mypetworld.ui.screens.games

import androidx.compose.foundation.background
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
import com.kms0701.mypetworld.audio.SoundEffect
import com.kms0701.mypetworld.ui.theme.CoralPink
import com.kms0701.mypetworld.ui.theme.DeepCocoa
import com.kms0701.mypetworld.ui.theme.MintGreen
import com.kms0701.mypetworld.ui.theme.WarmGray
import kotlinx.coroutines.delay

private data class MemoryCard(
    val id: Int,
    val emoji: String,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

private fun createShuffledDeck(): List<MemoryCard> {
    val symbols = listOf("🐶", "🐱", "🐰", "🍎", "🍰", "⭐")
    return (symbols + symbols).shuffled().mapIndexed { index, emoji ->
        MemoryCard(id = index, emoji = emoji)
    }
}

@Composable
fun MemoryCardGame(
    onPlaySound: (SoundEffect) -> Unit,
    onFinish: (coins: Int, exp: Int, moves: Int) -> Unit,
    onBack: () -> Unit
) {
    var cards by remember { mutableStateOf(createShuffledDeck()) }
    var firstSelectedId by remember { mutableStateOf<Int?>(null) }
    var secondSelectedId by remember { mutableStateOf<Int?>(null) }
    var moves by remember { mutableIntStateOf(0) }
    var isChecking by remember { mutableStateOf(false) }
    var isWon by remember { mutableStateOf(false) }
    var rewardClaimed by remember { mutableStateOf(false) }

    LaunchedEffect(secondSelectedId) {
        val firstId = firstSelectedId ?: return@LaunchedEffect
        val secondId = secondSelectedId ?: return@LaunchedEffect
        isChecking = true
        val c1 = cards.first { it.id == firstId }
        val c2 = cards.first { it.id == secondId }
        if (c1.emoji == c2.emoji) {
            onPlaySound(SoundEffect.COIN)
            delay(280L)
            cards = cards.map {
                if (it.id == firstId || it.id == secondId) it.copy(isMatched = true) else it
            }
        } else {
            delay(650L)
            cards = cards.map {
                if (it.id == firstId || it.id == secondId) it.copy(isFaceUp = false) else it
            }
        }
        firstSelectedId = null
        secondSelectedId = null
        isChecking = false

        if (cards.all { it.isMatched } && !isWon) {
            isWon = true
            onPlaySound(SoundEffect.GAME_WIN)
        }
    }

    val earnedCoins = (90 - (moves - 6).coerceAtLeast(0) * 4).coerceIn(30, 90)
    val earnedExp = 28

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
                Text("← 나가기")
            }
            Text("🃏 카드 뒤집기", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
            Text("시도: ${moves}회", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CoralPink)
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "같은 그림의 카드 6쌍을 모두 찾아보세요!",
            fontSize = 14.sp,
            color = WarmGray
        )
        Spacer(Modifier.height(16.dp))

        // 4 rows x 3 columns grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (row in 0 until 4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0 until 3) {
                        val card = cards[row * 3 + col]
                        val bg = when {
                            card.isMatched -> Color(0xFFD8F3DC)
                            card.isFaceUp -> Color.White
                            else -> Color(0xFFFFD8BE)
                        }
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.95f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = !isChecking && !card.isFaceUp && !card.isMatched && !isWon) {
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
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = bg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (card.isFaceUp || card.isMatched) card.emoji else "❓",
                                    fontSize = if (card.isFaceUp || card.isMatched) 38.sp else 28.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        if (isWon) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CC))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🎉 모두 맞혔어요! (${moves}회)", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
                    Spacer(Modifier.height(6.dp))
                    Text("보상: 🪙 +$earnedCoins 코인  ·  ⭐ +$earnedExp EXP", fontWeight = FontWeight.Bold, color = MintGreen)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (!rewardClaimed) {
                                    rewardClaimed = true
                                    onFinish(earnedCoins, earnedExp, moves)
                                }
                                onBack()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("보상 받고 돌아가기", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                if (!rewardClaimed) {
                                    onFinish(earnedCoins, earnedExp, moves)
                                }
                                cards = createShuffledDeck()
                                firstSelectedId = null
                                secondSelectedId = null
                                moves = 0
                                isWon = false
                                rewardClaimed = false
                            },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("다시 하기")
                        }
                    }
                }
            }
        }
    }
}
