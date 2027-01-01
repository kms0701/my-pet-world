package com.kms0701.mypetworld.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms0701.mypetworld.model.AccessorySlot
import com.kms0701.mypetworld.model.GameCatalog
import com.kms0701.mypetworld.model.GameSaveState
import com.kms0701.mypetworld.ui.components.PetCharacterCanvas
import com.kms0701.mypetworld.ui.components.RoomBackgroundCanvas
import com.kms0701.mypetworld.ui.theme.CoralPink
import com.kms0701.mypetworld.ui.theme.DeepCocoa
import com.kms0701.mypetworld.ui.theme.MintGreen
import com.kms0701.mypetworld.ui.theme.SkyBlue
import com.kms0701.mypetworld.ui.theme.WarmGray

@Composable
fun ShopScreen(
    state: GameSaveState,
    statusBanner: String?,
    onBuyFood: (String) -> Unit,
    onBuyExpBoost: () -> Unit,
    onBuyMedicine: () -> Unit,
    onBuyOrToggleAccessory: (String) -> Unit,
    onBuyOrSelectRoom: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("🍎 먹이·부스터", "🎀 꾸미기", "🏠 방 배경")
    val pet = state.activePet

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🛍️ 상점 & 꾸미기", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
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

        if (statusBanner != null) {
            Spacer(Modifier.height(8.dp))
            Surface(
                color = Color(0xFFFFE3E8),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusBanner,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepCocoa,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Live preview card for Dress-up and Rooms
        if (pet != null && selectedTab != 0) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    RoomBackgroundCanvas(
                        roomId = state.selectedRoomId,
                        isSleeping = false,
                        modifier = Modifier.fillMaxSize()
                    )
                    PetCharacterCanvas(
                        species = pet.species,
                        stage = pet.growthStage,
                        hatId = pet.equippedHatId,
                        faceId = pet.equippedFaceId,
                        neckId = pet.equippedNeckId,
                        modifier = Modifier.size(138.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            modifier = Modifier.clip(RoundedCornerShape(16.dp))
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    ShopRowCard(
                        emoji = "⚡",
                        title = "EXP 2배 부스터 물약 (5회)",
                        subtitle = "다음 5번의 돌보기·미니게임·미션 경험치가 2배!\n현재 남은 횟수: ${state.expBoostCharges}회",
                        buttonLabel = "🪙 80",
                        buttonColor = SkyBlue,
                        onClick = onBuyExpBoost
                    )
                    ShopRowCard(
                        emoji = "💊",
                        title = "펫 구급약",
                        subtitle = "펫이 아플 때 즉시 치료하고 활력을 회복시켜요!\n현재 보유: ${state.medicineCount}개",
                        buttonLabel = "🪙 45",
                        buttonColor = MintGreen,
                        onClick = onBuyMedicine
                    )
                    GameCatalog.foods.filterNot { it.isUnlimited }.forEach { food ->
                        val ownedCount = state.foodInventory[food.id] ?: 0
                        ShopRowCard(
                            emoji = food.emoji,
                            title = food.name,
                            subtitle = "${food.description}\n배부름 +${food.hungerGain} · EXP +${food.expGain} (보유: ${ownedCount}개)",
                            buttonLabel = "🪙 ${food.price}",
                            buttonColor = CoralPink,
                            onClick = { onBuyFood(food.id) }
                        )
                    }
                }

                1 -> {
                    GameCatalog.accessories.forEach { item ->
                        val owned = item.id in state.ownedAccessories
                        val equipped = when (item.slot) {
                            AccessorySlot.HAT -> pet?.equippedHatId == item.id
                            AccessorySlot.FACE -> pet?.equippedFaceId == item.id
                            AccessorySlot.NECK -> pet?.equippedNeckId == item.id
                        }
                        val label = when {
                            equipped -> "착용 중 ✓"
                            owned -> "착용하기"
                            else -> "🪙 ${item.price}"
                        }
                        val btnColor = when {
                            equipped -> MintGreen
                            owned -> SkyBlue
                            else -> CoralPink
                        }
                        ShopRowCard(
                            emoji = item.emoji,
                            title = "${item.name} (${item.slot.label})",
                            subtitle = item.description,
                            buttonLabel = label,
                            buttonColor = btnColor,
                            onClick = { onBuyOrToggleAccessory(item.id) }
                        )
                    }
                }

                2 -> {
                    GameCatalog.rooms.forEach { room ->
                        val owned = room.id in state.ownedRooms
                        val applied = state.selectedRoomId == room.id
                        val label = when {
                            applied -> "적용 중 ✓"
                            owned -> "적용하기"
                            else -> "🪙 ${room.price}"
                        }
                        val btnColor = when {
                            applied -> MintGreen
                            owned -> SkyBlue
                            else -> CoralPink
                        }
                        ShopRowCard(
                            emoji = room.emoji,
                            title = room.name,
                            subtitle = room.description,
                            buttonLabel = label,
                            buttonColor = btnColor,
                            onClick = { onBuyOrSelectRoom(room.id) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ShopRowCard(
    emoji: String,
    title: String,
    subtitle: String,
    buttonLabel: String,
    buttonColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 32.sp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = DeepCocoa)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, fontSize = 12.sp, color = WarmGray, lineHeight = 16.sp)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(buttonLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
