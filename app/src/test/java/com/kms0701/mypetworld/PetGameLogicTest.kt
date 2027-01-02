package com.kms0701.mypetworld

import com.kms0701.mypetworld.data.PetGameLogic
import com.kms0701.mypetworld.model.GameSaveState
import com.kms0701.mypetworld.model.GrowthStage
import com.kms0701.mypetworld.model.PetSpecies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PetGameLogicTest {

    @Test
    fun hatchNewPet_createsPetAndUnlocksBabyCodex() {
        val initial = GameSaveState()
        val hatched = PetGameLogic.hatchNewPet(initial, PetSpecies.PUPPY, "초코")

        val pet = hatched.activePet
        assertNotNull(pet)
        assertEquals("초코", pet!!.name)
        assertEquals(PetSpecies.PUPPY, pet.species)
        assertEquals(GrowthStage.BABY, pet.growthStage)
        assertTrue("PUPPY_BABY" in hatched.unlockedCodex)
    }

    @Test
    fun feedAndGrow_levelsUpAndEvolvesThroughStages() {
        var state = PetGameLogic.hatchNewPet(GameSaveState(coins = 500), PetSpecies.KITTY, "모찌")
        // Give enough EXP across 2 sessions to reach Lv.3 (CHILD)
        state = PetGameLogic.awardMiniGameReward(state, coinsEarned = 50, expEarned = 70, sessionId = "s1").state
        val result = PetGameLogic.awardMiniGameReward(state, coinsEarned = 50, expEarned = 70, sessionId = "s2")
        state = result.state

        val pet = state.activePet!!
        assertTrue(result.leveledUp)
        assertTrue(pet.level >= 3)
        assertEquals(GrowthStage.CHILD, pet.growthStage)
        assertTrue("KITTY_CHILD" in state.unlockedCodex)
    }

    @Test
    fun shop_buyAccessoryAndRoom_deductsCoinsAndApplies() {
        var state = PetGameLogic.hatchNewPet(GameSaveState(coins = 300), PetSpecies.BUNNY, "루비")

        val accRes = PetGameLogic.buyOrToggleAccessory(state, "hat_ribbon")
        state = accRes.state
        assertEquals(240, state.coins)
        assertTrue("hat_ribbon" in state.ownedAccessories)
        assertEquals("hat_ribbon", state.activePet!!.equippedHatId)

        // Toggling owned accessory unequips it without charging coins
        val unequipRes = PetGameLogic.buyOrToggleAccessory(state, "hat_ribbon")
        state = unequipRes.state
        assertEquals(240, state.coins)
        assertEquals(null, state.activePet!!.equippedHatId)

        // Buying a room deducts coins and selects it
        val roomRes = PetGameLogic.buyOrSelectRoom(state, "cloud_room")
        state = roomRes.state
        assertEquals(140, state.coins)
        assertEquals("cloud_room", state.selectedRoomId)
    }

    @Test
    fun careActions_updateStatsAndClampProperly() {
        var state = PetGameLogic.hatchNewPet(GameSaveState(), PetSpecies.PUPPY, "보리")
        val bathRes = PetGameLogic.bathePet(state)
        state = bathRes.state
        assertEquals(100, state.activePet!!.cleanliness)

        val sleepRes = PetGameLogic.toggleSleep(state)
        state = sleepRes.state
        assertTrue(state.activePet!!.isSleeping)

        val wakeRes = PetGameLogic.toggleSleep(state)
        state = wakeRes.state
        assertFalse(state.activePet!!.isSleeping)
    }

    @Test
    fun allTenSpecies_hatchAndUnlockDistinctCodexEntries() {
        assertEquals(10, PetSpecies.entries.size)
        var state = GameSaveState()
        PetSpecies.entries.forEach { species ->
            state = PetGameLogic.hatchNewPet(state, species, species.defaultName, petId = "id_${species.name}")
        }
        assertEquals(10, state.pets.size)
        assertEquals(10, state.unlockedCodex.size)
    }

    @Test
    fun expBoost_doublesExpAndConsumesCharge() {
        var state = PetGameLogic.hatchNewPet(GameSaveState(coins = 200), PetSpecies.FOX, "여울")
        state = PetGameLogic.buyExpBoost(state).state
        assertEquals(120, state.coins)
        assertEquals(PetGameLogic.EXP_BOOST_PACK_CHARGES, state.expBoostCharges)

        // Feed basic kibble (base 10 EXP -> boosted 20 EXP)
        val feedRes = PetGameLogic.feedPet(state, "basic_kibble")
        assertEquals(20, feedRes.state.activePet!!.exp)
        assertEquals(PetGameLogic.EXP_BOOST_PACK_CHARGES - 1, feedRes.state.expBoostCharges)
    }

    @Test
    fun missions_progressClaimAndResetWorkCorrectly() {
        var state = PetGameLogic.hatchNewPet(GameSaveState(), PetSpecies.CORGI, "식빵이")
        state = state.copy(pets = state.pets.map { it.copy(hunger = 20) })
        repeat(3) {
            state = PetGameLogic.feedPet(state, "basic_kibble").state
        }
        val feedMission = state.missions.first { it.id == "mission_feed" }
        assertTrue(feedMission.isCompleted)
        assertFalse(feedMission.claimed)

        val claimRes = PetGameLogic.claimMission(state, "mission_feed")
        assertTrue("mission_feed" in claimRes.state.claimedMissionIds)

        val resetState = PetGameLogic.resetMissions(claimRes.state).state
        assertEquals(0, resetState.missionFeedCount)
        assertTrue(resetState.claimedMissionIds.isEmpty())
    }

    @Test
    fun legendStage_unlocksAtLevel15WithMilestoneGifts() {
        var state = PetGameLogic.hatchNewPet(GameSaveState(coins = 100), PetSpecies.PENGUIN, "핑구")
        var lastResult = PetGameLogic.awardMiniGameReward(state, coinsEarned = 10, expEarned = 80, sessionId = "l_0")
        state = lastResult.state
        var sawMilestone = lastResult.levelUpEvent?.milestoneGiftText != null
        for (i in 1..45) {
            lastResult = PetGameLogic.awardMiniGameReward(state, coinsEarned = 10, expEarned = 80, sessionId = "l_$i")
            state = lastResult.state
            if (lastResult.levelUpEvent?.milestoneGiftText != null) sawMilestone = true
        }
        val pet = state.activePet!!
        assertTrue(pet.level >= 15)
        assertEquals(GrowthStage.LEGEND, pet.growthStage)
        assertTrue("PENGUIN_LEGEND" in state.unlockedCodex)
        assertTrue(sawMilestone)
    }

    @Test
    fun offlineElapsedTime_gracePeriodAndLongNeglectWithCure() {
        val startMillis = 1_000_000L
        val state = PetGameLogic.hatchNewPet(GameSaveState(coins = 100, medicineCount = 1), PetSpecies.HAMSTER, "햄찌")
            .copy(lastSavedAtMillis = startMillis)

        // 45 minutes offline -> within 1-hour grace period -> zero decay, no sickness
        val fortyFiveMinLater = startMillis + 45L * 60L * 1000L
        val (afterShortBreak, shortBanner) = PetGameLogic.applyOfflineElapsedTime(state, fortyFiveMinLater)
        assertEquals(state.activePet!!.hunger, afterShortBreak.activePet!!.hunger)
        assertFalse(afterShortBreak.activePet!!.isSick)
        assertEquals(null, shortBanner)

        // 18 hours offline while awake -> hunger drops below 15 -> becomes sick
        val eighteenHoursLater = startMillis + 18L * 60L * 60L * 1000L
        val (afterOffline, banner) = PetGameLogic.applyOfflineElapsedTime(state, eighteenHoursLater)
        assertNotNull(banner)
        assertTrue(afterOffline.activePet!!.isSick)

        // Cure consumes 1 medicine and clears sickness
        val cureRes = PetGameLogic.curePet(afterOffline)
        assertFalse(cureRes.state.activePet!!.isSick)
        assertEquals(0, cureRes.state.medicineCount)

        // Buy medicine deducts 45 coins
        val buyRes = PetGameLogic.buyMedicine(cureRes.state)
        assertEquals(1, buyRes.state.medicineCount)
    }

    @Test
    fun backupImport_rejectsTamperedOrLegacyMpw1Payload() {
        val forged = "MPW2|k1|H4sIAAAAAAAAA6tWKkktLlGyUlAqS8wpTtVRKi1OLfJMUbJSUMrJTE4tLklNUaoFAL3m6q4hAAAA|deadbeef0000"
        val res = com.kms0701.mypetworld.data.PetStorageRepository.importBackupBytes(forged.toByteArray())
        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull()?.message?.contains("변조") == true)

        // Legacy MPW1 format is completely rejected
        val legacy = "MPW1:eyJjb2lucyI6OTk5OTl9"
        val legacyRes = com.kms0701.mypetworld.data.PetStorageRepository.importBackupBytes(legacy.toByteArray())
        assertTrue(legacyRes.isFailure)
    }

    @Test
    fun sleepCooldown_preventsInfiniteEnergyAndExpSpam() {
        val t0 = 10_000_000L
        var state = PetGameLogic.hatchNewPet(GameSaveState(), PetSpecies.KITTY, "모찌")
        state = state.copy(pets = state.pets.map { it.copy(energy = 30) })

        // First sleep grants +35 energy & +12 EXP
        val firstSleep = PetGameLogic.toggleSleep(state, nowMillis = t0)
        assertEquals(65, firstSleep.state.activePet!!.energy)
        assertEquals(12, firstSleep.state.activePet!!.exp)

        // Wake up immediately -> no extra free energy
        val wake = PetGameLogic.toggleSleep(firstSleep.state, nowMillis = t0 + 10_000L)
        assertEquals(65, wake.state.activePet!!.energy)

        // Sleep again 1 minute later (within 10m cooldown) -> toggles visually, zero extra energy/EXP
        val secondSleep = PetGameLogic.toggleSleep(wake.state, nowMillis = t0 + 60_000L)
        assertTrue(secondSleep.state.activePet!!.isSleeping)
        assertEquals(65, secondSleep.state.activePet!!.energy)
        assertEquals(12, secondSleep.state.activePet!!.exp)
    }

    @Test
    fun emergencyCure_enforces12HourCooldown() {
        val t0 = 50_000_000L
        var state = PetGameLogic.hatchNewPet(GameSaveState(coins = 0, medicineCount = 0), PetSpecies.PUPPY, "초코")
        state = state.copy(pets = state.pets.map { it.copy(isSick = true, hunger = 10) })

        // First free emergency cure succeeds
        val firstCure = PetGameLogic.curePet(state, nowMillis = t0)
        assertFalse(firstCure.state.activePet!!.isSick)

        // Pet gets sick again 2 hours later with 0 coins & 0 medicine -> blocked by 12h cooldown
        val sickAgain = firstCure.state.copy(
            coins = 0,
            pets = firstCure.state.pets.map { it.copy(isSick = true) }
        )
        val blockedCure = PetGameLogic.curePet(sickAgain, nowMillis = t0 + 2L * 3_600_000L)
        assertTrue(blockedCure.state.activePet!!.isSick)

        // After 12 hours -> free emergency cure succeeds again
        val allowedCure = PetGameLogic.curePet(sickAgain, nowMillis = t0 + 12L * 3_600_000L)
        assertFalse(allowedCure.state.activePet!!.isSick)
    }

    @Test
    fun restoredState_withResetClock_skipsOldOfflineDecayBomb() {
        val nowMillis = 200_000_000L
        val restoredState = PetGameLogic.hatchNewPet(GameSaveState(), PetSpecies.BUNNY, "루비")
            .copy(lastSavedAtMillis = nowMillis)

        // Immediately checking offline elapsed time after restore -> zero decay, not sick
        val (afterCheck, banner) = PetGameLogic.applyOfflineElapsedTime(restoredState, nowMillis + 5_000L)
        assertEquals(restoredState.activePet!!.hunger, afterCheck.activePet!!.hunger)
        assertFalse(afterCheck.activePet!!.isSick)
        assertEquals(null, banner)
    }

    @Test
    fun petTapMotions_has24DistinctAnimationsWithValidTransforms() {
        val motions = com.kms0701.mypetworld.model.PetTapMotion.entries
        assertEquals(24, motions.size)
        assertEquals(24, motions.map { it.displayName }.toSet().size)

        motions.forEach { motion ->
            listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { p ->
                val tr = com.kms0701.mypetworld.model.PetMotionEvaluator.evaluate(motion, p)
                assertTrue(tr.offsetX.isFinite())
                assertTrue(tr.offsetY.isFinite())
                assertTrue(tr.rotationZ.isFinite())
                assertTrue(tr.scaleX in 0.5f..1.6f)
                assertTrue(tr.scaleY in 0.5f..1.6f)
            }
        }
    }

    @Test
    fun tapConstraints_preventSpamAndRespectPetState() {
        val t0 = 100_000_000L
        var state = PetGameLogic.hatchNewPet(GameSaveState(), PetSpecies.PUPPY, "초코")

        // First tap grants EXP & coins and costs 2 energy
        val firstTap = PetGameLogic.petAffection(state, nowMillis = t0)
        assertEquals(10, firstTap.state.activePet!!.exp)
        assertEquals(88, firstTap.state.activePet!!.energy)

        // Rapid second tap 3s later (within 15s cooldown) -> zero extra EXP/coins
        val spamTap = PetGameLogic.petAffection(firstTap.state, nowMillis = t0 + 3_000L)
        assertEquals(10, spamTap.state.activePet!!.exp)
        assertEquals(firstTap.state.coins, spamTap.state.coins)

        // After 15s cooldown -> reward succeeds again
        val nextTap = PetGameLogic.petAffection(firstTap.state, nowMillis = t0 + 16_000L)
        assertTrue(nextTap.state.activePet!!.exp > 10)

        // Sick or sleeping or exhausted (<15 energy) blocks tap reward
        val sickState = state.copy(pets = state.pets.map { it.copy(isSick = true) })
        assertEquals(sickState, PetGameLogic.petAffection(sickState, nowMillis = t0 + 30_000L).state)

        val tiredState = state.copy(pets = state.pets.map { it.copy(energy = 10) })
        assertEquals(tiredState, PetGameLogic.petAffection(tiredState, nowMillis = t0 + 30_000L).state)

        // Full hunger (>=98) blocks feed spam; clean (>=95) blocks bath spam
        val fullState = state.copy(pets = state.pets.map { it.copy(hunger = 99, cleanliness = 96) })
        assertEquals(fullState, PetGameLogic.feedPet(fullState, "basic_kibble").state)
        assertEquals(fullState, PetGameLogic.bathePet(fullState).state)
    }

    @Test
    fun miniGameReward_enforcesCapsAndBlocksDuplicateSession() {
        val initial = PetGameLogic.hatchNewPet(GameSaveState(coins = 100), PetSpecies.FOX, "여울")

        // Excessive coins/EXP are clamped to per-run cap
        val first = PetGameLogic.awardMiniGameReward(
            state = initial,
            coinsEarned = 9999,
            expEarned = 9999,
            sessionId = "FRUIT_12345"
        )
        assertTrue(first.coinsEarned <= PetGameLogic.MINI_GAME_MAX_COINS_PER_RUN + 60)

        // Claiming a second distinct session succeeds, then replaying the older session is still blocked
        val second = PetGameLogic.awardMiniGameReward(
            state = first.state,
            coinsEarned = 50,
            expEarned = 20,
            sessionId = "DODGE_67890"
        )
        assertTrue(second.coinsEarned >= 50)

        val replayOld = PetGameLogic.awardMiniGameReward(
            state = second.state,
            coinsEarned = 100,
            expEarned = 50,
            sessionId = "FRUIT_12345"
        )
        assertEquals(second.state, replayOld.state)
        assertEquals(0, replayOld.coinsEarned)
    }

    @Test
    fun petStatGrowthAndAchievements_unlockAndClaimCorrectly() {
        var state = PetGameLogic.hatchNewPet(GameSaveState(coins = 100), PetSpecies.PUPPY, "초코")

        // Play all 4 mini-games and verify each grows its corresponding pet stat (+5 in early 0..29 tier)
        state = PetGameLogic.awardMiniGameReward(
            state, coinsEarned = 40, expEarned = 20, memoryCleared = true,
            gameKind = com.kms0701.mypetworld.model.MiniGameKind.MEMORY, sessionId = "m1"
        ).state
        assertEquals(10, state.activePet!!.intelligence)
        assertEquals(1, state.memoryClears)

        state = PetGameLogic.awardMiniGameReward(
            state, coinsEarned = 50, expEarned = 25, numberGuessWon = true, numberBestRound = 5,
            gameKind = com.kms0701.mypetworld.model.MiniGameKind.NUMBER_GUESS, sessionId = "n1"
        ).state
        assertEquals(10, state.activePet!!.focus)
        assertEquals(5, state.bestNumberRound)

        state = PetGameLogic.awardMiniGameReward(
            state, coinsEarned = 60, expEarned = 30, fruitScore = 400,
            gameKind = com.kms0701.mypetworld.model.MiniGameKind.FRUIT_CATCH, sessionId = "f1"
        ).state
        assertEquals(10, state.activePet!!.agility)
        assertEquals(400, state.bestFruitScore)

        state = PetGameLogic.awardMiniGameReward(
            state, coinsEarned = 70, expEarned = 35, dodgeScore = 700,
            gameKind = com.kms0701.mypetworld.model.MiniGameKind.OBSTACLE_DODGE, sessionId = "d1"
        ).state
        assertEquals(10, state.activePet!!.stamina)
        assertEquals(700, state.bestDodgeScore)
        assertEquals(4, state.totalMiniGamesPlayed)

        // Verify mid (30..69 -> +3), late (70..99 -> +2), and MAX (100 -> +15 mastery coins) curve
        val midState = state.copy(pets = state.pets.map { it.copy(intelligence = 40) })
        val afterMid = PetGameLogic.awardMiniGameReward(
            midState, coinsEarned = 20, expEarned = 10,
            gameKind = com.kms0701.mypetworld.model.MiniGameKind.MEMORY, sessionId = "m_mid"
        ).state
        assertEquals(43, afterMid.activePet!!.intelligence)

        val lateState = state.copy(pets = state.pets.map { it.copy(intelligence = 80) })
        val afterLate = PetGameLogic.awardMiniGameReward(
            lateState, coinsEarned = 20, expEarned = 10,
            gameKind = com.kms0701.mypetworld.model.MiniGameKind.MEMORY, sessionId = "m_late"
        ).state
        assertEquals(82, afterLate.activePet!!.intelligence)

        val maxState = state.copy(pets = state.pets.map { it.copy(intelligence = 100) })
        val maxRes = PetGameLogic.awardMiniGameReward(
            maxState, coinsEarned = 20, expEarned = 10,
            gameKind = com.kms0701.mypetworld.model.MiniGameKind.MEMORY, sessionId = "m_max"
        )
        assertEquals(100, maxRes.state.activePet!!.intelligence)
        assertTrue(maxRes.coinsEarned >= 35) // 20 base + 15 MAX mastery bonus

        // Verify stat assist bonuses stay capped at 12-15% even at stat = 100
        val maxedPet = state.activePet!!.copy(intelligence = 100, focus = 100, agility = 100, stamina = 100)
        assertEquals(15, maxedPet.memoryPreviewBonusPercent)
        assertEquals(15, maxedPet.numberRewardBonusPercent)
        assertEquals(12, maxedPet.fruitBasketBonusPercent)
        assertEquals(12, maxedPet.dodgeJumpBonusPercent)

        // Claim unlocked fruit master achievement once; second claim is blocked
        val coinsBefore = state.coins
        val claimRes = PetGameLogic.claimAchievement(state, "ach_fruit_master")
        assertEquals(coinsBefore + 120, claimRes.state.coins)
        assertTrue("ach_fruit_master" in claimRes.state.claimedAchievementIds)

        val doubleClaim = PetGameLogic.claimAchievement(claimRes.state, "ach_fruit_master")
        assertEquals(claimRes.state, doubleClaim.state)
    }
}
