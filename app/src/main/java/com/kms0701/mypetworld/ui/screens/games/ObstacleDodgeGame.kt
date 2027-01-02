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
import androidx.compose.material3.Surface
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
import com.kms0701.mypetworld.ui.theme.LavenderPurple
import com.kms0701.mypetworld.ui.theme.MintGreen
import com.kms0701.mypetworld.ui.theme.WarmGray
import kotlin.math.abs
import kotlin.random.Random

private enum class RunnerEntityKind {
    GROUND_ROCK,
    TALL_PILLAR,
    FLYING_HAZARD,
    COIN
}

private data class RunnerObstacle(
    val id: Int,
    val x: Float,
    val height: Float,
    val kind: RunnerEntityKind
)

@Composable
fun ObstacleDodgeGame(
    jumpBonusPercent: Int = 0,
    onPlaySound: (SoundEffect) -> Unit,
    onFinish: (coins: Int, exp: Int, score: Int) -> Unit,
    onBack: () -> Unit
) {
    val groundY = 0.78f
    val jumpVelocity = -0.98f * (1f + (jumpBonusPercent.coerceIn(0, 12) / 200f))
    var petY by remember { mutableFloatStateOf(groundY) }
    var velocityY by remember { mutableFloatStateOf(0f) }
    var jumpsLeft by remember { mutableIntStateOf(2) }
    var obstacles by remember { mutableStateOf<List<RunnerObstacle>>(emptyList()) }
    var score by remember { mutableIntStateOf(0) }
    var bonusCoins by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(true) }
    var isPaused by remember { mutableStateOf(false) }
    var rewardClaimed by remember { mutableStateOf(false) }

    val difficultyLevel = (score / 80 + 1).coerceIn(1, 6)
    val speedFactor = (1.0f + (score / 220f)).coerceAtMost(2.2f)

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
            velocityY = jumpVelocity
            jumpsLeft -= 1
            onPlaySound(SoundEffect.JUMP)
        }
    }

    // VSync frame-synchronized loop with escalating speed & obstacle patterns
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

            val phase = (score / 80 + 1).coerceIn(1, 6)
            val speed = (0.58f + score * 0.0022f).coerceAtMost(1.28f)
            val spawnInterval = (1.12f - (phase - 1) * 0.10f).coerceAtLeast(0.60f)

            spawnTimer += dt
            scoreAccum += dt * (16f + phase * 2f)
            if (scoreAccum >= 1f) {
                score += scoreAccum.toInt()
                scoreAccum -= scoreAccum.toInt()
            }

            velocityY += 2.75f * dt
            petY += velocityY * dt
            if (petY >= groundY) {
                petY = groundY
                velocityY = 0f
                jumpsLeft = 2
            }

            if (spawnTimer >= spawnInterval) {
                val rightmostHazardX = obstacles
                    .filter { it.kind != RunnerEntityKind.COIN }
                    .maxOfOrNull { it.x } ?: -1f
                // Guarantee enough horizontal distance for landing + next jump based on current speed
                val minSafeGapX = (speed * 0.62f).coerceAtLeast(0.42f)
                if (1.12f - rightmostHazardX >= minSafeGapX) {
                    spawnTimer = Random.nextFloat() * 0.14f
                    val roll = Random.nextFloat()
                    val kind = when {
                        phase >= 3 && roll < 0.26f -> RunnerEntityKind.FLYING_HAZARD
                        phase >= 2 && roll < 0.58f -> RunnerEntityKind.TALL_PILLAR
                        else -> RunnerEntityKind.GROUND_ROCK
                    }
                    val hVal = when (kind) {
                        RunnerEntityKind.GROUND_ROCK -> Random.nextFloat() * 0.03f + 0.08f
                        RunnerEntityKind.TALL_PILLAR -> Random.nextFloat() * 0.03f + 0.14f
                        RunnerEntityKind.FLYING_HAZARD -> Random.nextFloat() * 0.05f + 0.19f
                        RunnerEntityKind.COIN -> 0.22f
                    }
                    obstacles = obstacles + RunnerObstacle(
                        id = nextId++,
                        x = 1.12f,
                        height = hVal,
                        kind = kind
                    )
                    if (Random.nextFloat() < 0.55f) {
                        obstacles = obstacles + RunnerObstacle(
                            id = nextId++,
                            x = 1.32f,
                            height = 0.24f,
                            kind = RunnerEntityKind.COIN
                        )
                    }
                }
            }

            val updated = mutableListOf<RunnerObstacle>()
            var hit = false
            for (ob in obstacles) {
                val nx = ob.x - speed * dt
                when (ob.kind) {
                    RunnerEntityKind.COIN -> {
                        val coinY = groundY - ob.height
                        if (abs(nx - 0.22f) < 0.08f && abs(petY - coinY) < 0.11f) {
                            bonusCoins += 8 + phase
                            score += 18
                            onPlaySound(SoundEffect.COIN)
                            continue
                        }
                    }
                    RunnerEntityKind.FLYING_HAZARD -> {
                        // Slightly forgiving hitbox vs visual sprite
                        val hazardY = groundY - ob.height
                        if (abs(nx - 0.22f) < 0.050f && abs((petY - 0.05f) - hazardY) < 0.062f) {
                            hit = true
                        }
                    }
                    RunnerEntityKind.GROUND_ROCK, RunnerEntityKind.TALL_PILLAR -> {
                        val hitX = abs(nx - 0.22f) < 0.048f
                        val hitY = petY > (groundY - ob.height + 0.025f)
                        if (hitX && hitY) {
                            hit = true
                        }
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

    val earnedCoins = (score / 4 + bonusCoins).coerceIn(14, 165)
    val earnedExp = (score / 7).coerceIn(10, 65)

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
                Text("🚀 장애물 피하기", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
                Surface(color = Color(0xFFF3E8FF), shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "🔥 Lv.$difficultyLevel · 속도 x${"%.1f".format(speedFactor)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (difficultyLevel >= 4) CoralPink else LavenderPurple,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("점수: $score", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CoralPink)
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

        Spacer(Modifier.height(6.dp))
        Text(
            text = "터치 점프(2단 점프)! Lv.2 높은 기둥 · Lv.3 비행 장애물 등장!",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = WarmGray
        )
        Spacer(Modifier.height(8.dp))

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
                    when (ob.kind) {
                        RunnerEntityKind.COIN -> {
                            val cy = (groundY - ob.height) * h
                            drawCircle(Color(0xFFFFB703), radius = w * 0.036f, center = Offset(ox, cy))
                            drawCircle(Color(0xFFFFF3B0), radius = w * 0.018f, center = Offset(ox, cy))
                        }
                        RunnerEntityKind.FLYING_HAZARD -> {
                            val cy = (groundY - ob.height) * h
                            val r = w * 0.045f
                            drawCircle(Color(0xFFE63946), radius = r, center = Offset(ox, cy))
                            drawOval(Color(0xFFFFB3C6), Offset(ox - r * 1.1f, cy - r * 0.65f), Size(r * 0.9f, r * 0.45f))
                            drawCircle(Color.White, radius = r * 0.25f, center = Offset(ox - r * 0.25f, cy - r * 0.1f))
                        }
                        RunnerEntityKind.TALL_PILLAR -> {
                            val oh = ob.height * h
                            val ow = w * 0.080f
                            drawRoundRect(
                                color = Color(0xFF6D597A),
                                topLeft = Offset(ox - ow / 2f, gy - oh),
                                size = Size(ow, oh),
                                cornerRadius = CornerRadius(14f, 14f)
                            )
                            // Golden double-jump warning cap
                            drawRoundRect(
                                color = Color(0xFFFFB703),
                                topLeft = Offset(ox - ow / 2f, gy - oh),
                                size = Size(ow, oh * 0.18f),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                        RunnerEntityKind.GROUND_ROCK -> {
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
                }

                val px = w * 0.22f
                val py = petY * h
                val pr = w * 0.060f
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
                        Text("기록: ${score}점 (도달 Lv.$difficultyLevel)", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = CoralPink)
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
