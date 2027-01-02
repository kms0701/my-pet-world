package com.kms0701.mypetworld.data

import com.kms0701.mypetworld.model.AccessorySlot
import com.kms0701.mypetworld.model.GameCatalog
import com.kms0701.mypetworld.model.GameSaveState
import com.kms0701.mypetworld.model.GrowthStage
import com.kms0701.mypetworld.model.LevelUpEvent
import com.kms0701.mypetworld.model.PetSpecies
import com.kms0701.mypetworld.model.PetState

data class ActionResult(
    val state: GameSaveState,
    val leveledUp: Boolean = false,
    val evolvedTo: GrowthStage? = null,
    val levelUpEvent: LevelUpEvent? = null,
    val coinsEarned: Int = 0,
    val message: String = ""
)

object PetGameLogic {

    const val MAX_LEVEL = 50
    const val EXP_BOOST_PRICE = 80
    const val EXP_BOOST_PACK_CHARGES = 5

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

        while (exp >= (40 + (level - 1) * 25) && level < MAX_LEVEL) {
            exp -= (40 + (level - 1) * 25)
            level += 1
            leveledUp = true
        }
        val boostedPet = if (leveledUp) {
            // Level-up vitality boost restores +15 to all stats
            pet.copy(
                level = level,
                exp = exp,
                hunger = clampStat(pet.hunger + 15),
                cleanliness = clampStat(pet.cleanliness + 15),
                energy = clampStat(pet.energy + 15),
                happiness = clampStat(pet.happiness + 15)
            )
        } else {
            pet.copy(level = level, exp = exp)
        }
        val newStage = boostedPet.growthStage
        val evolvedTo = if (newStage != oldStage) newStage else null
        return Triple(boostedPet, leveledUp, evolvedTo)
    }

    private fun applyProgressWithBoostAndMilestones(
        state: GameSaveState,
        basePet: PetState,
        baseExpGain: Int,
        baseCoinsEarned: Int,
        baseMessage: String,
        incrementStreak: Boolean = false
    ): ActionResult {
        val oldLevel = basePet.level
        val nextStreak = if (incrementStreak) (state.careStreak + 1).coerceAtMost(5) else state.careStreak
        val streakBonusExp = if (incrementStreak && nextStreak >= 2) nextStreak * 2 else 0

        val hasBoost = state.expBoostCharges > 0
        val effectiveExp = (baseExpGain + streakBonusExp) * if (hasBoost) 2 else 1
        val remainingBoost = if (hasBoost) (state.expBoostCharges - 1).coerceAtLeast(0) else 0

        val (grownPet, leveledUp, evolvedTo) = applyExp(basePet, effectiveExp)

        // Level passive coin bonus
        val coinMultiplier = 1.0 + (basePet.coinBonusPercent / 100.0)
        val scaledBaseCoins = (baseCoinsEarned * coinMultiplier).toInt().coerceAtLeast(baseCoinsEarned)

        var totalCoins = scaledBaseCoins
        var updatedInv = state.foodInventory
        var milestoneGiftText: String? = null
        var levelUpEvent: LevelUpEvent? = null

        if (leveledUp) {
            val levelCoins = 30 + grownPet.level * 5
            totalCoins += levelCoins

            val giftNotes = mutableListOf<String>()
            for (lvl in (oldLevel + 1)..grownPet.level) {
                when (lvl) {
                    2 -> {
                        updatedInv = addFood(updatedInv, "apple_snack", 2)
                        giftNotes += "🍎 아삭아삭 사과 2개"
                    }
                    3 -> {
                        updatedInv = addFood(updatedInv, "carrot_muffin", 2)
                        giftNotes += "🧁 꿀 당근 머핀 2개"
                    }
                    5 -> {
                        updatedInv = addFood(updatedInv, "strawberry_cake", 2)
                        giftNotes += "🍰 딸기 케이크 2개"
                    }
                    6 -> {
                        updatedInv = addFood(updatedInv, "rainbow_macaron", 1)
                        giftNotes += "🌈 무지개 마카롱 1개"
                    }
                    8 -> {
                        totalCoins += 120
                        giftNotes += "🪙 보너스 120 코인"
                    }
                    9 -> {
                        updatedInv = addFood(updatedInv, "rainbow_macaron", 2)
                        giftNotes += "🌈 무지개 마카롱 2개"
                    }
                    12 -> {
                        totalCoins += 200
                        giftNotes += "🪙 보너스 200 코인"
                    }
                    15 -> {
                        updatedInv = addFood(updatedInv, "rainbow_macaron", 3)
                        totalCoins += 300
                        giftNotes += "🌈 무지개 마카롱 3개 + 🪙 300 코인"
                    }
                }
            }
            if (giftNotes.isNotEmpty()) {
                milestoneGiftText = giftNotes.joinToString(" · ")
            }

            levelUpEvent = LevelUpEvent(
                petName = grownPet.name,
                oldLevel = oldLevel,
                newLevel = grownPet.level,
                coinsBonus = levelCoins,
                evolvedTo = evolvedTo,
                milestoneGiftText = milestoneGiftText,
                newTitle = grownPet.title
            )
        }

        val nextState = updatePet(state, grownPet).copy(
            coins = state.coins + totalCoins,
            foodInventory = updatedInv,
            unlockedCodex = state.unlockedCodex + grownPet.codexKey,
            expBoostCharges = remainingBoost,
            careStreak = nextStreak
        )

        val boostTag = if (hasBoost) " ⚡2배!" else ""
        val streakTag = if (incrementStreak && nextStreak >= 2) " 🔥${nextStreak}콤보!" else ""
        val finalMsg = "$baseMessage (+${effectiveExp} EXP$boostTag$streakTag)"

        return ActionResult(
            state = nextState,
            leveledUp = leveledUp,
            evolvedTo = evolvedTo,
            levelUpEvent = levelUpEvent,
            coinsEarned = totalCoins,
            message = finalMsg
        )
    }

    private fun addFood(inv: Map<String, Int>, foodId: String, amount: Int): Map<String, Int> {
        return inv + (foodId to ((inv[foodId] ?: 0) + amount))
    }

    fun feedPet(state: GameSaveState, foodId: String): ActionResult {
        val pet = state.activePet ?: return ActionResult(state)
        val food = GameCatalog.foodById(foodId) ?: return ActionResult(state)

        if (pet.isSleeping) {
            return ActionResult(state, message = "💤 ${pet.name}이(가) 자는 중이에요! 먼저 깨워주세요.")
        }
        if (pet.hunger >= 98) {
            return ActionResult(state, message = "😋 배가 이미 꽉 찼어요! 조금 뒤에 다시 주세요.")
        }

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
        val preState = state.copy(
            foodInventory = updatedInv,
            missionFeedCount = state.missionFeedCount + 1
        )
        return applyProgressWithBoostAndMilestones(
            state = preState,
            basePet = fedPet,
            baseExpGain = food.expGain,
            baseCoinsEarned = 5,
            baseMessage = "${food.emoji} ${food.name} 냠냠!",
            incrementStreak = true
        )
    }

    fun bathePet(state: GameSaveState): ActionResult {
        val pet = state.activePet ?: return ActionResult(state)
        if (pet.isSleeping) {
            return ActionResult(state, message = "💤 ${pet.name}이(가) 자는 중이에요! 먼저 깨워주세요.")
        }
        if (pet.cleanliness >= 95) {
            return ActionResult(state, message = "✨ 이미 반짝반짝 깨끗해요!")
        }
        val bathed = pet.copy(
            cleanliness = 100,
            happiness = clampStat(pet.happiness + 12),
            energy = clampStat(pet.energy - 5),
            isSleeping = false
        )
        return applyProgressWithBoostAndMilestones(
            state = state,
            basePet = bathed,
            baseExpGain = 16,
            baseCoinsEarned = 6,
            baseMessage = "🛁 보글보글 목욕 완료!",
            incrementStreak = true
        )
    }

    const val PET_REWARD_COOLDOWN_MS = 15_000L
    const val SLEEP_REWARD_COOLDOWN_MS = 10L * 60L * 1000L
    const val EMERGENCY_CURE_COOLDOWN_MS = 12L * 60L * 60L * 1000L

    fun toggleSleep(state: GameSaveState, nowMillis: Long = System.currentTimeMillis()): ActionResult {
        val pet = state.activePet ?: return ActionResult(state)
        return if (!pet.isSleeping) {
            val canClaimReward = state.lastSleepRewardMillis == 0L ||
                (nowMillis - state.lastSleepRewardMillis) >= SLEEP_REWARD_COOLDOWN_MS
            if (canClaimReward) {
                val sleeping = pet.copy(
                    isSleeping = true,
                    energy = clampStat(pet.energy + 35),
                    happiness = clampStat(pet.happiness + 6)
                )
                applyProgressWithBoostAndMilestones(
                    state = state.copy(lastSleepRewardMillis = nowMillis),
                    basePet = sleeping,
                    baseExpGain = 12,
                    baseCoinsEarned = 4,
                    baseMessage = "💤 포근하게 잠들었어요!",
                    incrementStreak = false
                )
            } else {
                val sleeping = pet.copy(isSleeping = true)
                ActionResult(
                    state = updatePet(state, sleeping),
                    message = "💤 조용히 쉬고 있어요! (수면 보상은 10분마다 받을 수 있어요)"
                )
            }
        } else {
            val awake = pet.copy(isSleeping = false)
            ActionResult(
                state = updatePet(state, awake),
                message = "☀️ 개운하게 일어났어요!"
            )
        }
    }

    fun petAffection(state: GameSaveState, nowMillis: Long = System.currentTimeMillis()): ActionResult {
        val pet = state.activePet ?: return ActionResult(state)
        if (pet.isSick) {
            return ActionResult(state, message = "🤒 ${pet.name}이(가) 아파서 쉬고 싶어요! 💊 먼저 치료해 주세요.")
        }
        if (pet.isSleeping) {
            return ActionResult(state, message = "💤 쿨쿨 자는 중이에요. '깨우기' 버튼으로 깨워주세요!")
        }
        if (pet.energy < 15) {
            return ActionResult(state, message = "🥱 너무 피곤해요! 잠재우기로 체력을 회복해 주세요.")
        }

        val elapsed = nowMillis - state.lastPetRewardMillis
        if (state.lastPetRewardMillis > 0L && elapsed < PET_REWARD_COOLDOWN_MS) {
            val remainSec = ((PET_REWARD_COOLDOWN_MS - elapsed) / 1000L + 1L).coerceAtLeast(1L)
            return ActionResult(state, message = "⏳ 다음 쓰다듬기 보상까지 ${remainSec}초")
        }

        val happyPet = pet.copy(
            happiness = clampStat(pet.happiness + 12),
            energy = clampStat(pet.energy - 2)
        )
        val preState = state.copy(
            missionPetCount = state.missionPetCount + 1,
            lastPetRewardMillis = nowMillis
        )
        return applyProgressWithBoostAndMilestones(
            state = preState,
            basePet = happyPet,
            baseExpGain = 10,
            baseCoinsEarned = 3,
            baseMessage = "❤️ ${pet.name}이(가) 꼬리를 흔들며 좋아해요!",
            incrementStreak = true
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
            val nextHunger = clampStat(pet.hunger - 2)
            val nextClean = clampStat(pet.cleanliness - 1)
            pet.copy(
                hunger = nextHunger,
                cleanliness = nextClean,
                energy = clampStat(pet.energy - 1),
                happiness = clampStat(pet.happiness - 1),
                isSick = pet.isSick || nextHunger <= 12 || nextClean <= 12
            )
        }
        return updatePet(state, updated).copy(careStreak = 0)
    }

    /**
     * Offline elapsed time balance:
     * - 0..59 min: grace period (zero decay, no penalty for short breaks)
     * - 1..24 hours (awake): per hour -> hunger -4, cleanliness -3, energy -2, happiness -3
     * - 1..24 hours (sleeping): per hour -> energy +10, hunger -2, cleanliness -1
     * - Sickness triggers only when hunger <= 15 or cleanliness <= 15 (~16-20h of full neglect)
     */
    fun applyOfflineElapsedTime(state: GameSaveState, nowMillis: Long): Pair<GameSaveState, String?> {
        val pet = state.activePet ?: return state to null
        if (state.lastSavedAtMillis <= 0L || nowMillis <= state.lastSavedAtMillis) {
            return state to null
        }
        val elapsedMinutes = ((nowMillis - state.lastSavedAtMillis) / 60_000L).coerceAtMost(24L * 60L)
        if (elapsedMinutes < 60L) return state to null

        val elapsedHours = (elapsedMinutes / 60L).toInt().coerceAtLeast(1)
        val updated = if (pet.isSleeping) {
            val nextHunger = clampStat(pet.hunger - elapsedHours * 2)
            pet.copy(
                energy = clampStat(pet.energy + elapsedHours * 10),
                hunger = nextHunger,
                cleanliness = clampStat(pet.cleanliness - elapsedHours),
                isSick = pet.isSick || nextHunger <= 15
            )
        } else {
            val nextHunger = clampStat(pet.hunger - elapsedHours * 4)
            val nextClean = clampStat(pet.cleanliness - elapsedHours * 3)
            val nextEnergy = clampStat(pet.energy - elapsedHours * 2)
            val nextHappy = clampStat(pet.happiness - elapsedHours * 3)
            pet.copy(
                hunger = nextHunger,
                cleanliness = nextClean,
                energy = nextEnergy,
                happiness = nextHappy,
                isSick = pet.isSick || nextHunger <= 15 || nextClean <= 15
            )
        }

        val banner = if (updated.isSick) {
            "🤒 ${elapsedHours}시간 동안 자리를 비워 ${updated.name}이(가) 아파졌어요! 💊 치료해 주세요."
        } else if (pet.isSleeping) {
            "💤 ${elapsedHours}시간 동안 푹 자고 체력이 회복되었어요!"
        } else {
            "🕰️ ${elapsedHours}시간 만에 돌아오셨네요! ${updated.name}이(가) 반가워해요."
        }
        return updatePet(state, updated).copy(careStreak = 0, lastSavedAtMillis = nowMillis) to banner
    }

    fun buyMedicine(state: GameSaveState): ActionResult {
        val price = 45
        if (state.coins < price) {
            return ActionResult(state, message = "코인이 부족해요! (${price} 코인 필요)")
        }
        return ActionResult(
            state = state.copy(
                coins = state.coins - price,
                medicineCount = state.medicineCount + 1
            ),
            message = "💊 펫 구급약 구매 완료! (보유: ${state.medicineCount + 1}개)"
        )
    }

    fun curePet(state: GameSaveState, nowMillis: Long = System.currentTimeMillis()): ActionResult {
        val pet = state.activePet ?: return ActionResult(state)
        if (!pet.isSick) {
            return ActionResult(state, message = "${pet.name}은(는) 지금 아주 건강해요!")
        }
        val (nextMedicine, nextCoins, usedEmergency) = when {
            state.medicineCount > 0 -> Triple(state.medicineCount - 1, state.coins, false)
            state.coins >= 45 -> Triple(0, state.coins - 45, false)
            else -> {
                val canUseFree = state.lastEmergencyCureMillis == 0L ||
                    (nowMillis - state.lastEmergencyCureMillis) >= EMERGENCY_CURE_COOLDOWN_MS
                if (!canUseFree) {
                    val remainingHours = ((EMERGENCY_CURE_COOLDOWN_MS - (nowMillis - state.lastEmergencyCureMillis)) / 3_600_000L + 1L)
                        .coerceAtLeast(1L)
                    return ActionResult(
                        state,
                        message = "⏳ 무료 응급 치료는 ${remainingHours}시간 후 다시 이용할 수 있어요. 미니게임으로 45코인을 모아 구급약을 써보세요!"
                    )
                }
                Triple(0, state.coins, true)
            }
        }
        val curedPet = pet.copy(
            isSick = false,
            hunger = clampStat(pet.hunger + 20),
            cleanliness = clampStat(pet.cleanliness + 20),
            energy = clampStat(pet.energy + 20),
            happiness = clampStat(pet.happiness + 25)
        )
        val preState = state.copy(
            medicineCount = nextMedicine,
            coins = nextCoins,
            lastEmergencyCureMillis = if (usedEmergency) nowMillis else state.lastEmergencyCureMillis
        )
        val msg = if (usedEmergency) {
            "🏥 무료 응급 치료 완료! (12시간 쿨다운) ${pet.name}이(가) 기운을 차렸어요!"
        } else {
            "💊 치료 완료! ${pet.name}이(가) 다시 건강해졌어요!"
        }
        return applyProgressWithBoostAndMilestones(
            state = preState,
            basePet = curedPet,
            baseExpGain = 22,
            baseCoinsEarned = 10,
            baseMessage = msg,
            incrementStreak = false
        )
    }

    const val MINI_GAME_MAX_COINS_PER_RUN = 180
    const val MINI_GAME_MAX_EXP_PER_RUN = 80
    private const val MAX_TRACKED_SESSIONS = 50

    fun awardMiniGameReward(
        state: GameSaveState,
        coinsEarned: Int,
        expEarned: Int,
        fruitScore: Int? = null,
        dodgeScore: Int? = null,
        memoryMoves: Int? = null,
        memoryCleared: Boolean = false,
        numberGuessWon: Boolean = false,
        numberBestRound: Int = 0,
        gameKind: com.kms0701.mypetworld.model.MiniGameKind? = null,
        sessionId: String? = null
    ): ActionResult {
        // Prevent duplicate reward claims for any recent mini-game session
        if (!sessionId.isNullOrBlank() && sessionId in state.claimedMiniGameSessionIds) {
            return ActionResult(state, message = "이미 보상을 받은 게임 기록입니다.")
        }

        val pet = state.activePet
        val focusBonusMult = if (gameKind == com.kms0701.mypetworld.model.MiniGameKind.NUMBER_GUESS && pet != null) {
            1.0 + (pet.numberRewardBonusPercent / 100.0)
        } else 1.0

        val cappedCoins = (coinsEarned * focusBonusMult).toInt().coerceIn(0, MINI_GAME_MAX_COINS_PER_RUN)
        val cappedExp = (expEarned * focusBonusMult).toInt().coerceIn(0, MINI_GAME_MAX_EXP_PER_RUN)
        val nextSessions = if (!sessionId.isNullOrBlank()) {
            (state.claimedMiniGameSessionIds + sessionId).takeLast(MAX_TRACKED_SESSIONS)
        } else {
            state.claimedMiniGameSessionIds
        }

        val baseNext = state.copy(
            bestFruitScore = if (fruitScore != null) maxOf(state.bestFruitScore, fruitScore) else state.bestFruitScore,
            bestDodgeScore = if (dodgeScore != null) maxOf(state.bestDodgeScore, dodgeScore) else state.bestDodgeScore,
            bestMemoryMoves = if (memoryMoves != null && memoryMoves > 0) {
                if (state.bestMemoryMoves == 0) memoryMoves else minOf(state.bestMemoryMoves, memoryMoves)
            } else state.bestMemoryMoves,
            memoryClears = if (memoryCleared) state.memoryClears + 1 else state.memoryClears,
            numberGuessWins = if (numberGuessWon) state.numberGuessWins + 1 else state.numberGuessWins,
            bestNumberRound = maxOf(state.bestNumberRound, numberBestRound),
            totalMiniGamesPlayed = state.totalMiniGamesPlayed + 1,
            totalMiniGameCoinsEarned = state.totalMiniGameCoinsEarned + cappedCoins,
            totalMiniGameExpEarned = state.totalMiniGameExpEarned + cappedExp,
            missionGameCount = state.missionGameCount + 1,
            claimedMiniGameSessionIds = nextSessions
        )

        if (pet == null) {
            return ActionResult(baseNext.copy(coins = baseNext.coins + cappedCoins), coinsEarned = cappedCoins)
        }

        fun statGrowthGain(current: Int): Int = when {
            current >= 100 -> 0
            current < 30 -> 5   // Fast early growth
            current < 70 -> 3   // Steady mid-game growth
            else -> 2           // Gradual late-game tapering
        }

        var masteryBonusCoins = 0
        val (nextInt, nextFocus, nextAgi, nextStam, statNote) = when (gameKind) {
            com.kms0701.mypetworld.model.MiniGameKind.MEMORY -> {
                val g = statGrowthGain(pet.intelligence)
                if (g == 0) {
                    masteryBonusCoins = 15
                    StatTuple(100, pet.focus, pet.agility, pet.stamina, "🧠지능 MAX! 🪙+15")
                } else {
                    StatTuple(clampStat(pet.intelligence + g), pet.focus, pet.agility, pet.stamina, "🧠지능+$g")
                }
            }
            com.kms0701.mypetworld.model.MiniGameKind.NUMBER_GUESS -> {
                val g = statGrowthGain(pet.focus)
                if (g == 0) {
                    masteryBonusCoins = 15
                    StatTuple(pet.intelligence, 100, pet.agility, pet.stamina, "🎯집중력 MAX! 🪙+15")
                } else {
                    StatTuple(pet.intelligence, clampStat(pet.focus + g), pet.agility, pet.stamina, "🎯집중력+$g")
                }
            }
            com.kms0701.mypetworld.model.MiniGameKind.FRUIT_CATCH -> {
                val g = statGrowthGain(pet.agility)
                if (g == 0) {
                    masteryBonusCoins = 15
                    StatTuple(pet.intelligence, pet.focus, 100, pet.stamina, "⚡민첩성 MAX! 🪙+15")
                } else {
                    StatTuple(pet.intelligence, pet.focus, clampStat(pet.agility + g), pet.stamina, "⚡민첩성+$g")
                }
            }
            com.kms0701.mypetworld.model.MiniGameKind.OBSTACLE_DODGE -> {
                val g = statGrowthGain(pet.stamina)
                if (g == 0) {
                    masteryBonusCoins = 15
                    StatTuple(pet.intelligence, pet.focus, pet.agility, 100, "💪지구력 MAX! 🪙+15")
                } else {
                    StatTuple(pet.intelligence, pet.focus, pet.agility, clampStat(pet.stamina + g), "💪지구력+$g")
                }
            }
            null -> StatTuple(pet.intelligence, pet.focus, pet.agility, pet.stamina, "")
        }

        val playedPet = pet.copy(
            happiness = clampStat(pet.happiness + 12),
            energy = clampStat(pet.energy - 6),
            hunger = clampStat(pet.hunger - 5),
            intelligence = nextInt,
            focus = nextFocus,
            agility = nextAgi,
            stamina = nextStam,
            isSleeping = false
        )
        val totalCappedCoins = (cappedCoins + masteryBonusCoins).coerceAtMost(MINI_GAME_MAX_COINS_PER_RUN + 15)
        val msg = if (statNote.isNotEmpty()) "🎉 보상 획득! ($statNote)" else "🎉 미니게임 보상 획득!"
        return applyProgressWithBoostAndMilestones(
            state = baseNext,
            basePet = playedPet,
            baseExpGain = cappedExp,
            baseCoinsEarned = totalCappedCoins,
            baseMessage = msg,
            incrementStreak = false
        )
    }

    private data class StatTuple(
        val intelligence: Int,
        val focus: Int,
        val agility: Int,
        val stamina: Int,
        val label: String
    )

    fun claimAchievement(state: GameSaveState, achievementId: String): ActionResult {
        val ach = state.achievements.firstOrNull { it.id == achievementId } ?: return ActionResult(state)
        if (!ach.unlocked || ach.claimed) {
            return ActionResult(state, message = "아직 달성하지 않았거나 이미 수령한 업적입니다.")
        }
        var nextInv = state.foodInventory
        var extraNote = ""
        if (ach.id == "ach_champion") {
            nextInv = addFood(nextInv, "rainbow_macaron", 2)
            extraNote = " + 🌈 무지개 마카롱 2개"
        }
        val nextState = state.copy(
            coins = state.coins + ach.rewardCoins,
            foodInventory = nextInv,
            claimedAchievementIds = state.claimedAchievementIds + achievementId
        )
        return ActionResult(
            state = nextState,
            coinsEarned = ach.rewardCoins,
            message = "🎖️ 업적 달성! ${ach.emoji} ${ach.title} (🪙 +${ach.rewardCoins}$extraNote)"
        )
    }

    fun claimMission(state: GameSaveState, missionId: String): ActionResult {
        val pet = state.activePet ?: return ActionResult(state)
        val mission = state.missions.firstOrNull { it.id == missionId } ?: return ActionResult(state)
        if (!mission.isCompleted || mission.claimed) {
            return ActionResult(state, message = "아직 완료되지 않았거나 이미 받은 미션이에요.")
        }
        val preState = state.copy(claimedMissionIds = state.claimedMissionIds + missionId)
        return applyProgressWithBoostAndMilestones(
            state = preState,
            basePet = pet,
            baseExpGain = mission.rewardExp,
            baseCoinsEarned = mission.rewardCoins,
            baseMessage = "🎯 미션 완료! ${mission.title}",
            incrementStreak = false
        )
    }

    fun resetMissions(state: GameSaveState): ActionResult {
        return ActionResult(
            state = state.copy(
                missionFeedCount = 0,
                missionPetCount = 0,
                missionGameCount = 0,
                claimedMissionIds = emptySet()
            ),
            message = "🔄 새로운 미션 3개가 도착했어요!"
        )
    }

    fun buyExpBoost(state: GameSaveState): ActionResult {
        if (state.coins < EXP_BOOST_PRICE) {
            return ActionResult(state, message = "코인이 부족해요! (${EXP_BOOST_PRICE} 코인 필요)")
        }
        return ActionResult(
            state = state.copy(
                coins = state.coins - EXP_BOOST_PRICE,
                expBoostCharges = state.expBoostCharges + EXP_BOOST_PACK_CHARGES
            ),
            message = "⚡ EXP 2배 부스터 ${EXP_BOOST_PACK_CHARGES}회 충전 완료!"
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
