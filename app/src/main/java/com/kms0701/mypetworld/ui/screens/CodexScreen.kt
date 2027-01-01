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
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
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
    onOpenHatchNewEgg: () -> Unit,
    onExportBackupBytes: () -> ByteArray,
    onImportBackupBytes: (ByteArray) -> Pair<Boolean, String>
) {
    val totalEntries = PetSpecies.entries.size * GrowthStage.entries.size
    val unlockedCount = state.unlockedCodex.size
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf(state.activePet?.name ?: "") }
    var showBackupDialog by remember { mutableStateOf(false) }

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
            Text("📖 성장 도감 & 내 펫", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
            OutlinedButton(
                onClick = { showBackupDialog = true },
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("💾 백업/복원", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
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

    if (showBackupDialog) {
        BackupRestoreDialog(
            onExportBackupBytes = onExportBackupBytes,
            onImportBackupBytes = onImportBackupBytes,
            onDismiss = { showBackupDialog = false }
        )
    }
}

@Composable
private fun BackupRestoreDialog(
    onExportBackupBytes: () -> ByteArray,
    onImportBackupBytes: (ByteArray) -> Pair<Boolean, String>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var statusText by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri: Uri? ->
        if (uri != null) {
            val result = runCatching {
                val bytes = onExportBackupBytes()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                } ?: error("파일을 쓸 수 없습니다.")
            }
            if (result.isSuccess) {
                isError = false
                statusText = "✅ 백업 파일(.mpw) 저장 완료! (무결성 서명 포함)"
            } else {
                isError = true
                statusText = "⚠️ 파일 저장에 실패했습니다. 다시 시도해 주세요."
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val bytesResult = runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    input.readBytes()
                } ?: error("파일을 읽을 수 없습니다.")
            }
            bytesResult.fold(
                onSuccess = { bytes ->
                    val (ok, msg) = onImportBackupBytes(bytes)
                    isError = !ok
                    statusText = msg
                },
                onFailure = {
                    isError = true
                    statusText = "⚠️ 선택한 파일을 열 수 없습니다."
                }
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("💾 오프라인 파일 백업 & 복원", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "기기 변경·재설치에 대비해 무결성 서명이 포함된 백업 파일(.mpw)을 스마트폰이나 드라이브에 안전하게 저장·복원할 수 있습니다.",
                    fontSize = 12.sp,
                    color = WarmGray
                )
                Button(
                    onClick = { exportLauncher.launch("MyPetWorld_backup.mpw") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("📤 백업 파일(.mpw) 내보내기", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { importLauncher.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPink),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("📥 백업 파일(.mpw) 불러오기", fontWeight = FontWeight.Bold)
                }

                if (statusText != null) {
                    Surface(
                        color = if (isError) Color(0xFFFFE5EC) else Color(0xFFD8F3DC),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusText!!,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isError) CoralPink else DeepCocoa,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("닫기")
            }
        }
    )
}
