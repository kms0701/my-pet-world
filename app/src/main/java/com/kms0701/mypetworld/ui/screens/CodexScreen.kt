package com.kms0701.mypetworld.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.kms0701.mypetworld.model.GameSaveState
import com.kms0701.mypetworld.model.GrowthStage
import com.kms0701.mypetworld.model.PetSpecies
import com.kms0701.mypetworld.model.PetState
import com.kms0701.mypetworld.ui.components.PetCharacterCanvas
import com.kms0701.mypetworld.ui.theme.CoralPink
import com.kms0701.mypetworld.ui.theme.DeepCocoa
import com.kms0701.mypetworld.ui.theme.MintGreen
import com.kms0701.mypetworld.ui.theme.SunnyGold
import com.kms0701.mypetworld.ui.theme.WarmGray

@Composable
fun CodexScreen(
    state: GameSaveState,
    onSelectPet: (String) -> Unit,
    onRenameActivePet: (String) -> Unit,
    onOpenHatchNewEgg: () -> Unit
) {
    val totalEntries = PetSpecies.entries.size * GrowthStage.entries.size
    val unlockedCount = state.unlockedCodex.size
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf(state.activePet?.name ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("📖 성장 도감 & 내 펫", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
        Spacer(Modifier.height(4.dp))
        Text(
            text = "아기 → 어린이 → 청소년 → 성체 → 전설(Lv.15)까지 모아보세요!",
            fontSize = 13.sp,
            color = WarmGray
        )

        Spacer(Modifier.height(12.dp))

        // Completion Progress Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("도감 수집률", fontWeight = FontWeight.Bold, color = DeepCocoa)
                    Text(
                        text = "$unlockedCount / $totalEntries 완성",
                        fontWeight = FontWeight.ExtraBold,
                        color = CoralPink
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { unlockedCount.toFloat() / totalEntries.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = SunnyGold,
                    trackColor = Color(0xFFFFECC2)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // My Pets Switcher & Hatch New Egg
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4E6)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🐾 함께하는 펫 (${state.pets.size}마리)", fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                renameText = state.activePet?.name ?: ""
                                showRenameDialog = true
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("이름 변경", fontSize = 12.sp)
                        }
                        Button(
                            onClick = onOpenHatchNewEgg,
                            colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("🥚 새 알 부화", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.pets.forEach { pet ->
                        val isActive = pet.id == state.activePet?.id
                        Surface(
                            color = if (isActive) Color.White else Color(0xFFFFF9F2),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .width(98.dp)
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) CoralPink else Color(0xFFEAD8C8),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectPet(pet.id) }
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(pet.species.emoji, fontSize = 24.sp)
                                Text(
                                    text = pet.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepCocoa
                                )
                                Text(
                                    text = "Lv.${pet.level} ${pet.growthStage.displayName}",
                                    fontSize = 11.sp,
                                    color = if (isActive) CoralPink else WarmGray
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Codex Grid per Species
        PetSpecies.entries.forEach { species ->
            Text(
                text = "${species.emoji} ${species.displayName} 성장 단계",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepCocoa
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GrowthStage.entries.forEach { stage ->
                    val key = PetState.codexKeyFor(species, stage)
                    val unlocked = key in state.unlockedCodex
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (unlocked) Color.White else Color(0xFFF3EFEA)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (unlocked) 3.dp else 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PetCharacterCanvas(
                                species = species,
                                stage = stage,
                                silhouetteMode = !unlocked,
                                modifier = Modifier.size(64.dp)
                            )
                            Text(
                                text = "${stage.badgeEmoji} ${stage.displayName}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (unlocked) DeepCocoa else WarmGray,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (unlocked) "달성!" else "Lv.${stage.minLevel}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (unlocked) MintGreen else WarmGray
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("✏️ 펫 이름 변경", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { if (it.length <= 10) renameText = it },
                    singleLine = true,
                    label = { Text("새 이름 (최대 10자)") },
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameActivePet(renameText)
                        showRenameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPink)
                ) {
                    Text("저장")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("취소")
                }
            }
        )
    }
}
