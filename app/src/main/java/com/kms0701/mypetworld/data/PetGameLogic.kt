package com.kms0701.mypetworld.data

import com.kms0701.mypetworld.model.AccessorySlot
import com.kms0701.mypetworld.model.GameCatalog
import com.kms0701.mypetworld.model.GameSaveState
import com.kms0701.mypetworld.model.GrowthStage
import com.kms0701.mypetworld.model.PetSpecies
import com.kms0701.mypetworld.model.PetState

data class ActionResult(
    val state: GameSaveState,
    val leveledUp: Boolean = false,
    val evolvedTo: GrowthStage? = null,
    val coinsEarned: Int = 0,
    val message: String = ""
)

object PetGameLogic {

    fun clampStat(value: Int): Int = value.coerceIn(0, 100)

    fun hatchNewPet(
        state: GameSaveState,
        species: PetSpecies,
        rawName: String,
        petId: String = "pet_${species.name.lowercase()}_${System.currentTimeMillis()}"
    ): GameSaveState {
        val cleanName = rawName.trim().ifEmpty { species.defaultName }.take(10)
        val newPet = PetState(
            id = petId,
            species = species,
            name = cleanName,
            level = 1,
            exp = 0,
            hunger = 82,
            cleanliness = 90,
            energy = 90,
            happiness = 85
        )
        val updatedPets = state.pets.filterNot { it.species == species } + newPet
        return state.copy(
            pets = updatedPets,
            activePetId = newPet.id,
            unlockedCodex = state.unlockedCodex + newPet.codexKey
        )
    }

    fun selectActivePet(state: GameSaveState, petId: String): GameSaveState {
        if (state.pets.none { it.id == petId }) return state
        return state.copy(activePetId = petId)
    }

    fun renameActivePet(state: GameSaveState, newName: String): GameSaveState {
        val pet = state.activePet ?: return state
        val clean = newName.trim().ifEmpty { pet.name }.take(10)
        return updatePet(state, pet.copy(name = clean))
    }

    fun applyExp(pet: PetState, expGain: Int): Triple<PetState, Boolean, GrowthStage?> {
        if (expGain <= 0) return Triple(pet, false, null)
        var level = pet.level
        var exp = pet.exp + expGain
        val oldStage = pet.growthStage
        var leveledUp = false

        while (exp >= (40 + (level - 1) * 25) && level < 30) {
            exp -= (40 + (level - 1) * 25)
            level += 1
            leveledUp = true
        }
        val updated = pet.copy(level = level, exp = exp)
        val newStage = updated.growthStage
        val evolvedTo = if (newStage != oldStage) newStage else null
        return Triple(updated, leveledUp, evolvedTo)
    }

    fun feedPet(state: GameSaveState, foodId: String): ActionResult {
        val pet = state.activePet ?: return ActionResult(state)
        val food = GameCatalog.foodById(foodId) ?: return ActionResult(state)

        val currentCount = state.foodInventory[foodId] ?: 0
        if (!food.isUnlimited && currentCount <= 0) {
            return ActionResult(state, message = "${food.name}이(가) 부족해요! 상점에서 구매해 주세요.")
        }

        val updatedInv = if (food.isUnlimited) {
            state.foodInventory
        } else {
            val next = currentCount - 1
            if (next <= 0) state.foodInventory - foodId else state.foodInventory + (foodId to next)
        }

        val fedPet = pet.copy(
            hunger = clampStat(pet.hunger + food.hungerGain),
            happiness = clampStat(pet.happiness + food.happinessGain),
            cleanliness = clampStat(pet.cleanliness - 4),
            isSleeping = false
        )
        val (grownPet, leveledUp, evolvedTo) = applyExp(fedPet, food.expGain)
        val coinBonus = if (leveledUp) 30 else 5

        val nextState = updatePet(state, grownPet).copy(
            coins = state.coins + coinBonus,
            foodInventory = updatedInv,
            unlockedCodex = state.unlockedCodex + grownPet.codexKey
        )
        return ActionResult(
            state = nextState,
            leveledUp = leveledUp,
            evolvedTo = evolvedTo,
            coinsEarned = coinBonus,
            message = "${food.emoji} ${food.name} 냠냠! (+${food.expGain} EXP)"
        )
    }

    fun bathePet(state: GameSaveState): ActionResult {
        val pet = state.activePet ?: return ActionResult(state)
        val bathed = pet.copy(
            cleanliness = 100,
            happiness = clampStat(pet.happiness + 12),
            energy = clampStat(pet.energy - 5),
            isSleeping = false
        )
        val (grownPet, leveledUp, evolvedTo) = applyExp(bathed, 16)
        val coinBonus = if (leveledUp) 30 else 6
        val nextState = updatePet(state, grownPet).copy(
            coins = state.coins + coinBonus,
            unlockedCodex = state.unlockedCodex + grownPet.codexKey
        )
        return ActionResult(
            state = nextState,
            leveledUp = leveledUp,
            evolvedTo = evolvedTo,
            coinsEarned = coinBonus,
            message = "🛁 보글보글 목욕 완료! 반짝반짝 깨끗해졌어요!"
        )
    }

    fun toggleSleep(state: GameSaveState): ActionResult {
        val pet = state.activePet ?: return ActionResult(state)
        return if (!pet.isSleeping) {
            val sleeping = pet.copy(
                isSleeping = true,
                energy = clampStat(pet.energy + 35),
                happiness = clampStat(pet.happiness + 6)
            )
            val (grownPet, leveledUp, evolvedTo) = applyExp(sleeping, 12)
            val coinBonus = if (leveledUp) 30 else 4
            val nextState = updatePet(state, grownPet).copy(
                coins = state.coins + coinBonus,
                unlockedCodex = state.unlockedCodex + grownPet.codexKey
            )
            ActionResult(
                state = nextState,
                leveledUp = leveledUp,
                evolvedTo = evolvedTo,
                coinsEarned = coinBonus,
                message = "💤 포근하게 잠들었어요. 체력이 쑥쑥 회복돼요!"
            )
        } else {
            val awake = pet.copy(
                isSleeping = false,
                energy = clampStat(pet.energy + 15)
            )
            ActionResult(
                state = updatePet(state, awake),
                message = "☀️ 개운하게 일어났어요!"
            )
        }
    }

    fun petAffection(state: GameSaveState): ActionResult {
        val pet = state.activePet ?: return ActionResult(state)
        val happyPet = pet.copy(
            happiness = clampStat(pet.happiness + 14),
            isSleeping = false
        )
        val (grownPet, leveledUp, evolvedTo) = applyExp(happyPet, 10)
        val coinBonus = if (leveledUp) 30 else 3
        val nextState = updatePet(state, grownPet).copy(
            coins = state.coins + coinBonus,
            unlockedCodex = state.unlockedCodex + grownPet.codexKey
        )
        return ActionResult(
            state = nextState,
            leveledUp = leveledUp,
            evolvedTo = evolvedTo,
            coinsEarned = coinBonus,
            message = "❤️ ${pet.name}이(가) 꼬리를 흔들며 좋아해요!"
        )
    }

    fun applyPeriodicTick(state: GameSaveState): GameSaveState {
        val pet = state.activePet ?: return state
        val updated = if (pet.isSleeping) {
            pet.copy(
                energy = clampStat(pet.energy + 8),
                hunger = clampStat(pet.hunger - 1)
            )
        } else {
            pet.copy(
                hunger = clampStat(pet.hunger - 2),
                cleanliness = clampStat(pet.cleanliness - 1),
                energy = clampStat(pet.energy - 1),
                happiness = clampStat(pet.happiness - 1)
            )
        }
        return updatePet(state, updated)
    }

    fun awardMiniGameReward(
        state: GameSaveState,
        coinsEarned: Int,
        expEarned: Int,
        fruitScore: Int? = null,
        dodgeScore: Int? = null,
        memoryMoves: Int? = null,
        numberGuessWon: Boolean = false
    ): ActionResult {
        val pet = state.activePet
        var nextState = state.copy(
            coins = state.coins + coinsEarned.coerceAtLeast(0),
            bestFruitScore = if (fruitScore != null) maxOf(state.bestFruitScore, fruitScore) else state.bestFruitScore,
            bestDodgeScore = if (dodgeScore != null) maxOf(state.bestDodgeScore, dodgeScore) else state.bestDodgeScore,
            bestMemoryMoves = if (memoryMoves != null && memoryMoves > 0) {
                if (state.bestMemoryMoves == 0) memoryMoves else minOf(state.bestMemoryMoves, memoryMoves)
            } else state.bestMemoryMoves,
            numberGuessWins = if (numberGuessWon) state.numberGuessWins + 1 else state.numberGuessWins
        )

        if (pet == null) {
            return ActionResult(nextState, coinsEarned = coinsEarned)
        }

        val playedPet = pet.copy(
            happiness = clampStat(pet.happiness + 12),
            energy = clampStat(pet.energy - 6),
            hunger = clampStat(pet.hunger - 5),
            isSleeping = false
        )
        val (grownPet, leveledUp, evolvedTo) = applyExp(playedPet, expEarned)
        val totalCoins = coinsEarned + if (leveledUp) 30 else 0
        nextState = updatePet(nextState, grownPet).copy(
            coins = nextState.coins + if (leveledUp) 30 else 0,
            unlockedCodex = nextState.unlockedCodex + grownPet.codexKey
        )
        return ActionResult(
            state = nextState,
            leveledUp = leveledUp,
            evolvedTo = evolvedTo,
            coinsEarned = totalCoins,
            message = "🎉 보상 획득! 코인 +$totalCoins, EXP +$expEarned"
        )
    }

    fun buyFood(state: GameSaveState, foodId: String): ActionResult {
        val food = GameCatalog.foodById(foodId) ?: return ActionResult(state)
        if (food.isUnlimited) return ActionResult(state, message = "기본 사료는 무료로 언제든 줄 수 있어요!")
        if (state.coins < food.price) {
            return ActionResult(state, message = "코인이 부족해요! 미니게임으로 코인을 모아보세요.")
        }
        val current = state.foodInventory[foodId] ?: 0
        val nextState = state.copy(
            coins = state.coins - food.price,
            foodInventory = state.foodInventory + (foodId to (current + 1))
        )
        return ActionResult(nextState, message = "${food.emoji} ${food.name} 구매 완료!")
    }

    fun buyOrToggleAccessory(state: GameSaveState, accessoryId: String): ActionResult {
        val item = GameCatalog.accessoryById(accessoryId) ?: return ActionResult(state)
        val pet = state.activePet ?: return ActionResult(state)

        val alreadyOwned = accessoryId in state.ownedAccessories
        var nextState = state
        if (!alreadyOwned) {
            if (state.coins < item.price) {
                return ActionResult(state, message = "코인이 부족해요! (${item.price} 코인 필요)")
            }
            nextState = state.copy(
                coins = state.coins - item.price,
                ownedAccessories = state.ownedAccessories + accessoryId
            )
        }

        val updatedPet = when (item.slot) {
            AccessorySlot.HAT -> pet.copy(
                equippedHatId = if (alreadyOwned && pet.equippedHatId == accessoryId) null else accessoryId
            )
            AccessorySlot.FACE -> pet.copy(
                equippedFaceId = if (alreadyOwned && pet.equippedFaceId == accessoryId) null else accessoryId
            )
            AccessorySlot.NECK -> pet.copy(
                equippedNeckId = if (alreadyOwned && pet.equippedNeckId == accessoryId) null else accessoryId
            )
        }
        val equippedNow = when (item.slot) {
            AccessorySlot.HAT -> updatedPet.equippedHatId == accessoryId
            AccessorySlot.FACE -> updatedPet.equippedFaceId == accessoryId
            AccessorySlot.NECK -> updatedPet.equippedNeckId == accessoryId
        }
        val msg = when {
            !alreadyOwned -> "${item.emoji} ${item.name} 구매 및 착용 완료!"
            equippedNow -> "${item.emoji} ${item.name} 착용했어요!"
            else -> "${item.name} 착용을 해제했어요."
        }
        return ActionResult(updatePet(nextState, updatedPet), message = msg)
    }

    fun buyOrSelectRoom(state: GameSaveState, roomId: String): ActionResult {
        val room = GameCatalog.roomById(roomId)
        val alreadyOwned = roomId in state.ownedRooms
        return if (!alreadyOwned) {
            if (state.coins < room.price) {
                ActionResult(state, message = "코인이 부족해요! (${room.price} 코인 필요)")
            } else {
                ActionResult(
                    state = state.copy(
                        coins = state.coins - room.price,
                        ownedRooms = state.ownedRooms + roomId,
                        selectedRoomId = roomId
                    ),
                    message = "${room.emoji} ${room.name} 구매 및 적용 완료!"
                )
            }
        } else {
            ActionResult(
                state = state.copy(selectedRoomId = roomId),
                message = "${room.emoji} ${room.name}(으)로 배경을 바꿨어요!"
            )
        }
    }

    private fun updatePet(state: GameSaveState, pet: PetState): GameSaveState {
        return state.copy(
            pets = state.pets.map { if (it.id == pet.id) pet else it }
        )
    }
}
