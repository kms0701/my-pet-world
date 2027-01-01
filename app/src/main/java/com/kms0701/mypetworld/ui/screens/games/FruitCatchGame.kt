package com.kms0701.mypetworld.ui.screens.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.kms0701.mypetworld.audio.SoundEffect
import com.kms0701.mypetworld.ui.theme.CoralPink
import com.kms0701.mypetworld.ui.theme.DeepCocoa
import com.kms0701.mypetworld.ui.theme.MintGreen
import com.kms0701.mypetworld.ui.theme.WarmGray
import kotlin.math.abs
import kotlin.random.Random

private enum class FallingKind(val points: Int, val color: Color) {
    APPLE(10, Color(0xFFFF595E)),
    BERRY(15, Color(0xFFFF8FAB)),
    STAR(30, Color(0xFFFFB703)),
    BOMB(-20, Color(0xFF3A3A3A))
}

private data class FallingItem(
    val id: Int,
    val x: Float,
    val y: Float,
    val speed: Float,
    val kind: FallingKind
)

@Composable
fun FruitCatchGame(
    onPlaySound: (SoundEffect) -> Unit,
    onFinish: (coins: Int, exp: Int, score: Int) -> Unit,
    onBack: () -> Unit
) {
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var items by remember { mutableStateOf<List<FallingItem>>(emptyList()) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(25) }
    var isRunning by remember { mutableStateOf(true) }
    var isPaused by remember { mutableStateOf(false) }
    var rewardClaimed by remember { mutableStateOf(false) }

    // Auto-pause when app goes to background
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && isRunning) {
                isPaused = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // VSync frame-synchronized loop with clamped deltaTime
    LaunchedEffect(isRunning, isPaused) {
        if (!isRunning || isPaused) return@LaunchedEffect
        var nextId = (items.maxOfOrNull { it.id } ?: 0) + 1
        var spawnTimer = 0f
        var secAccum = 0f
        var lastFrameNanos = 0L

        while (isRunning && !isPaused && timeLeft > 0) {
            val frameNanos = withFrameNanos { it }
            if (lastFrameNanos == 0L) {
                lastFrameNanos = frameNanos
                continue
            }
            val dt = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastFrameNanos = frameNanos

            spawnTimer += dt
            secAccum += dt

            if (secAccum >= 1f) {
                secAccum -= 1f
                timeLeft = (timeLeft - 1).coerceAtLeast(0)
            }

            if (spawnTimer >= 0.50f) {
                spawnTimer = 0f
                val roll = Random.nextFloat()
                val kind = when {
                    roll < 0.48f -> FallingKind.APPLE
                    roll < 0.72f -> FallingKind.BERRY
                    roll < 0.84f -> FallingKind.STAR
                    else -> FallingKind.BOMB
                }
                items = items + FallingItem(
                    id = nextId++,
                    x = Random.nextFloat() * 0.82f + 0.09f,
                    y = 0.02f,
                    speed = Random.nextFloat() * 0.25f + 0.42f,
                    kind = kind
                )
            }

            val remaining = mutableListOf<FallingItem>()
            for (item in items) {
                val ny = item.y + item.speed * dt
                val caught = ny in 0.80f..0.92f && abs(item.x - playerX) < 0.13f
                if (caught) {
                    if (item.kind == FallingKind.BOMB) {
                        score = (score + item.kind.points).coerceAtLeast(0)
                        onPlaySound(SoundEffect.GAME_FAIL)
                    } else {
                        score += item.kind.points
                        onPlaySound(SoundEffect.COIN)
                    }
                } else if (ny < 1.03f) {
                    remaining += item.copy(y = ny)
                }
            }
            items = remaining
        }
        if (timeLeft <= 0 && isRunning) {
            isRunning = false
            onPlaySound(SoundEffect.GAME_WIN)
        }
    }

    val earnedCoins = (score / 2).coerceIn(15, 110)
    val earnedExp = (score / 4).coerceIn(12, 45)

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
            Text("🍎 과일 잡기", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("⏱️ ${timeLeft}초", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CoralPink)
                if (isRunning) {
                    OutlinedButton(
                        onClick = { isPaused = !isPaused },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isPaused) "▶" else "⏸", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "점수: ${score}점  (좌우로 드래그해서 과일·별을 잡고 폭탄은 피하세요!)",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = WarmGray
        )
        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .pointerInput(isRunning, isPaused) {
                    detectDragGestures { change, _ ->
                        if (isRunning && !isPaused) {
                            playerX = (change.position.x / size.width.toFloat()).coerceIn(0.10f, 0.90f)
                        }
                    }
                }
                .pointerInput(isRunning, isPaused) {
                    detectTapGestures { offset ->
                        if (isRunning && !isPaused) {
                            playerX = (offset.x / size.width.toFloat()).coerceIn(0.10f, 0.90f)
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFCDEFFD), Color(0xFFFFF8F0), Color(0xFFD8F3DC))
                    )
                )
                drawRect(
                    color = Color(0xFF95D5B2),
                    topLeft = Offset(0f, h * 0.88f),
                    size = Size(w, h * 0.12f)
                )

                items.forEach { item ->
                    val cx = item.x * w
                    val cy = item.y * h
                    val r = w * 0.048f
                    drawCircle(item.kind.color, radius = r, center = Offset(cx, cy))
                    if (item.kind == FallingKind.APPLE || item.kind == FallingKind.BERRY) {
                        drawCircle(Color(0xFF52B788), radius = r * 0.35f, center = Offset(cx + r * 0.25f, cy - r * 0.9f))
                    } else if (item.kind == FallingKind.STAR) {
                        drawCircle(Color(0xFFFFF3B0), radius = r * 0.5f, center = Offset(cx, cy))
                    } else if (item.kind == FallingKind.BOMB) {
                        drawCircle(Color(0xFFFF595E), radius = r * 0.30f, center = Offset(cx + r * 0.5f, cy - r * 0.8f))
                    }
                }

                val basketW = w * 0.22f
                val basketH = h * 0.065f
                val bx = playerX * w - basketW / 2f
                val by = h * 0.83f
                drawRoundRect(
                    color = Color(0xFFDDA15E),
                    topLeft = Offset(bx, by),
                    size = Size(basketW, basketH),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawRoundRect(
                    color = Color(0xFFBC6C25),
                    topLeft = Offset(bx - 6f, by - 6f),
                    size = Size(basketW + 12f, basketH * 0.32f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }

            if (isRunning && isPaused) {
                Card(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("⏸️ 일시정지", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { isPaused = false },
                            colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("▶️ 계속하기", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("나가기")
                        }
                    }
                }
            }

            if (!isRunning) {
                Card(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(20.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎉 게임 종료!", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
                        Spacer(Modifier.height(6.dp))
                        Text("최종 점수: ${score}점", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CoralPink)
                        Spacer(Modifier.height(6.dp))
                        Text("보상: 🪙 +$earnedCoins 코인  ·  ⭐ +$earnedExp EXP", fontWeight = FontWeight.Bold, color = MintGreen)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    if (!rewardClaimed) {
                                        rewardClaimed = true
                                        onFinish(earnedCoins, earnedExp, score)
                                    }
                                    onBack()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("보상 받기", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    if (!rewardClaimed) {
                                        onFinish(earnedCoins, earnedExp, score)
                                    }
                                    items = emptyList()
                                    score = 0
                                    timeLeft = 25
                                    playerX = 0.5f
                                    rewardClaimed = false
                                    isPaused = false
                                    isRunning = true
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
}
