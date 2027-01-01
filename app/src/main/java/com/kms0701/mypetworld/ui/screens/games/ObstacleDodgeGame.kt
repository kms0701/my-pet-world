package com.kms0701.mypetworld.ui.screens.games

import androidx.compose.foundation.Canvas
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

private data class RunnerObstacle(
    val id: Int,
    val x: Float,
    val height: Float,
    val isCoin: Boolean = false
)

@Composable
fun ObstacleDodgeGame(
    onPlaySound: (SoundEffect) -> Unit,
    onFinish: (coins: Int, exp: Int, score: Int) -> Unit,
    onBack: () -> Unit
) {
    val groundY = 0.78f
    var petY by remember { mutableFloatStateOf(groundY) }
    var velocityY by remember { mutableFloatStateOf(0f) }
    var jumpsLeft by remember { mutableIntStateOf(2) }
    var obstacles by remember { mutableStateOf<List<RunnerObstacle>>(emptyList()) }
    var score by remember { mutableIntStateOf(0) }
    var bonusCoins by remember { mutableIntStateOf(0) }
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

    fun jump() {
        if (!isRunning || isPaused) return
        if (jumpsLeft > 0) {
            velocityY = -0.95f
            jumpsLeft -= 1
            onPlaySound(SoundEffect.JUMP)
        }
    }

    // VSync frame-synchronized loop with clamped deltaTime
    LaunchedEffect(isRunning, isPaused) {
        if (!isRunning || isPaused) return@LaunchedEffect
        var nextId = (obstacles.maxOfOrNull { it.id } ?: 0) + 1
        var spawnTimer = 0f
        var scoreAccum = 0f
        var lastFrameNanos = 0L

        while (isRunning && !isPaused) {
            val frameNanos = withFrameNanos { it }
            if (lastFrameNanos == 0L) {
                lastFrameNanos = frameNanos
                continue
            }
            val dt = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastFrameNanos = frameNanos

            val speed = (0.55f + score * 0.0012f).coerceAtMost(0.95f)
            spawnTimer += dt
            scoreAccum += dt * 15f
            if (scoreAccum >= 1f) {
                score += scoreAccum.toInt()
                scoreAccum -= scoreAccum.toInt()
            }

            velocityY += 2.6f * dt
            petY += velocityY * dt
            if (petY >= groundY) {
                petY = groundY
                velocityY = 0f
                jumpsLeft = 2
            }

            if (spawnTimer >= 1.15f) {
                spawnTimer = Random.nextFloat() * 0.25f
                obstacles = obstacles + RunnerObstacle(
                    id = nextId++,
                    x = 1.12f,
                    height = Random.nextFloat() * 0.05f + 0.08f,
                    isCoin = false
                )
                if (Random.nextFloat() < 0.55f) {
                    obstacles = obstacles + RunnerObstacle(
                        id = nextId++,
                        x = 1.28f,
                        height = 0.22f,
                        isCoin = true
                    )
                }
            }

            val updated = mutableListOf<RunnerObstacle>()
            var hit = false
            for (ob in obstacles) {
                val nx = ob.x - speed * dt
                if (ob.isCoin) {
                    val coinY = groundY - ob.height
                    if (abs(nx - 0.22f) < 0.08f && abs(petY - coinY) < 0.11f) {
                        bonusCoins += 8
                        score += 15
                        onPlaySound(SoundEffect.COIN)
                        continue
                    }
                } else {
                    val hitX = abs(nx - 0.22f) < 0.065f
                    val hitY = petY > (groundY - ob.height + 0.02f)
                    if (hitX && hitY) {
                        hit = true
                    }
                }
                if (nx > -0.15f) {
                    updated += ob.copy(x = nx)
                }
            }
            obstacles = updated

            if (hit) {
                isRunning = false
                onPlaySound(SoundEffect.GAME_FAIL)
            }
        }
    }

    val earnedCoins = (score / 5 + bonusCoins).coerceIn(12, 120)
    val earnedExp = (score / 8).coerceIn(10, 45)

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
            Text("🚀 장애물 피하기", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("점수: $score", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CoralPink)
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
            text = "화면을 터치해 점프! (2단 점프 가능 · 노란 코인을 모으세요!)",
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
                    detectTapGestures { jump() }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val gy = h * groundY

                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFBDE0FE), Color(0xFFFFF8F0))
                    )
                )
                drawRect(
                    color = Color(0xFF74C69D),
                    topLeft = Offset(0f, gy),
                    size = Size(w, h - gy)
                )

                obstacles.forEach { ob ->
                    val ox = ob.x * w
                    if (ob.isCoin) {
                        val cy = (groundY - ob.height) * h
                        drawCircle(Color(0xFFFFB703), radius = w * 0.036f, center = Offset(ox, cy))
                        drawCircle(Color(0xFFFFF3B0), radius = w * 0.018f, center = Offset(ox, cy))
                    } else {
                        val oh = ob.height * h
                        val ow = w * 0.085f
                        drawRoundRect(
                            color = Color(0xFF9C6644),
                            topLeft = Offset(ox - ow / 2f, gy - oh),
                            size = Size(ow, oh),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                    }
                }

                val px = w * 0.22f
                val py = petY * h
                val pr = w * 0.062f
                drawCircle(Color(0xFFFF8FAB), radius = pr, center = Offset(px, py - pr))
                drawCircle(Color(0xFFFF8FAB), radius = pr * 0.42f, center = Offset(px - pr * 0.55f, py - pr * 1.72f))
                drawCircle(Color(0xFFFF8FAB), radius = pr * 0.42f, center = Offset(px + pr * 0.55f, py - pr * 1.72f))
                drawCircle(DeepCocoa, radius = pr * 0.16f, center = Offset(px + pr * 0.30f, py - pr * 1.10f))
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
                        Text("🏁 달리기 완료!", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
                        Spacer(Modifier.height(6.dp))
                        Text("기록: ${score}점", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CoralPink)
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
                                    petY = groundY
                                    velocityY = 0f
                                    jumpsLeft = 2
                                    obstacles = emptyList()
                                    score = 0
                                    bonusCoins = 0
                                    rewardClaimed = false
                                    isPaused = false
                                    isRunning = true
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("다시 도전")
                            }
                        }
                    }
                }
            }
        }
    }
}
