package com.kms0701.mypetworld

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kms0701.mypetworld.audio.SoundEffect
import com.kms0701.mypetworld.ui.screens.CodexScreen
import com.kms0701.mypetworld.ui.screens.HatchScreen
import com.kms0701.mypetworld.ui.screens.HomeScreen
import com.kms0701.mypetworld.ui.screens.MiniGamesHubScreen
import com.kms0701.mypetworld.ui.screens.ShopScreen
import com.kms0701.mypetworld.ui.theme.CoralPink
import com.kms0701.mypetworld.ui.theme.CreamBackground
import com.kms0701.mypetworld.ui.theme.MyPetWorldTheme
import com.kms0701.mypetworld.viewmodel.PetWorldViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyPetWorldTheme {
                PetWorldApp()
            }
        }
    }
}

@Composable
private fun PetWorldApp(viewModel: PetWorldViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    val isLoaded by viewModel.isLoaded.collectAsState()
    val activeEffect by viewModel.activeEffect.collectAsState()
    val currentTapMotion by viewModel.currentTapMotion.collectAsState()
    val tapMotionTrigger by viewModel.tapMotionTrigger.collectAsState()
    val statusBanner by viewModel.statusBanner.collectAsState()
    val levelUpEvent by viewModel.levelUpEvent.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var forceHatchScreen by remember { mutableStateOf(false) }

    if (!isLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = CoralPink)
        }
        return
    }

    if (state.pets.isEmpty() || forceHatchScreen) {
        HatchScreen(
            canCancel = state.pets.isNotEmpty(),
            onCancel = { forceHatchScreen = false },
            onPlaySound = viewModel::playSound,
            onHatchComplete = { species, name ->
                viewModel.hatchPet(species, name)
                forceHatchScreen = false
                selectedTab = 0
            }
        )
        return
    }

    val navItems = listOf(
        "🏠" to "홈",
        "🎮" to "미니게임",
        "🛍️" to "상점",
        "📖" to "도감"
    )

    Scaffold(
        containerColor = CreamBackground,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                navItems.forEachIndexed { index, (emoji, label) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            if (selectedTab != index) {
                                viewModel.playSound(SoundEffect.TAP)
                                selectedTab = index
                            }
                        },
                        icon = { Text(emoji, fontSize = 22.sp) },
                        label = {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    state = state,
                    activeEffect = activeEffect,
                    currentTapMotion = currentTapMotion,
                    tapMotionTrigger = tapMotionTrigger,
                    statusBanner = statusBanner,
                    levelUpEvent = levelUpEvent,
                    onFeed = viewModel::feedPet,
                    onBathe = viewModel::bathePet,
                    onToggleSleep = viewModel::toggleSleep,
                    onPetAffection = viewModel::petAffection,
                    onTapPetCharacter = viewModel::onPetCharacterTapped,
                    onCurePet = viewModel::curePet,
                    onClaimMission = viewModel::claimMission,
                    onResetMissions = viewModel::resetMissions,
                    onToggleSound = viewModel::toggleSound,
                    onDismissLevelUp = viewModel::dismissLevelUpEvent
                )

                1 -> MiniGamesHubScreen(
                    state = state,
                    onPlaySound = viewModel::playSound,
                    onStartSession = viewModel::startMiniGameSession,
                    onClaimAchievement = viewModel::claimAchievement,
                    onAwardReward = { coins, exp, fruit, dodge, memMoves, memCleared, numWon, numRound, kind, sessionId ->
                        viewModel.awardMiniGameReward(
                            coinsEarned = coins,
                            expEarned = exp,
                            fruitScore = fruit,
                            dodgeScore = dodge,
                            memoryMoves = memMoves,
                            memoryCleared = memCleared,
                            numberGuessWon = numWon,
                            numberBestRound = numRound,
                            gameKind = kind,
                            sessionId = sessionId
                        )
                    }
                )

                2 -> ShopScreen(
                    state = state,
                    statusBanner = statusBanner,
                    onBuyFood = viewModel::buyFood,
                    onBuyExpBoost = viewModel::buyExpBoost,
                    onBuyMedicine = viewModel::buyMedicine,
                    onBuyOrToggleAccessory = viewModel::buyOrToggleAccessory,
                    onBuyOrSelectRoom = viewModel::buyOrSelectRoom
                )

                3 -> CodexScreen(
                    state = state,
                    onSelectPet = { petId ->
                        viewModel.selectPet(petId)
                        selectedTab = 0
                    },
                    onRenameActivePet = viewModel::renameActivePet,
                    onOpenHatchNewEgg = {
                        viewModel.playSound(SoundEffect.TAP)
                        forceHatchScreen = true
                    },
                    onExportBackupBytes = viewModel::exportBackupBytes,
                    onImportBackupBytes = viewModel::importBackupBytes
                )
            }
        }
    }
}
