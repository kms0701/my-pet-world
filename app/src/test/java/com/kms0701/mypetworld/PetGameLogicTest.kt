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
        // Give enough EXP to reach Lv.3 (CHILD)
        val result = PetGameLogic.awardMiniGameReward(state, coinsEarned = 50, expEarned = 130)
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
        val state = PetGameLogic.hatchNewPet(GameSaveState(coins = 100), PetSpecies.PENGUIN, "핑구")
        val res = PetGameLogic.awardMiniGameReward(state, coinsEarned = 10, expEarned = 3500)
        val pet = res.state.activePet!!
        assertTrue(pet.level >= 15)
        assertEquals(GrowthStage.LEGEND, pet.growthStage)
        assertTrue("PENGUIN_LEGEND" in res.state.unlockedCodex)
        assertNotNull(res.levelUpEvent)
        assertNotNull(res.levelUpEvent!!.milestoneGiftText)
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
    fun backupImport_rejectsTamperedOrInvalidPayload() {
        val forged = "MPW2|H4sIAAAAAAAAA6tWKkktLlGyUlAqS8wpTtVRKi1OLfJMUbJSUMrJTE4tLklNUaoFAL3m6q4hAAAA|deadbeef0000"
        val res = com.kms0701.mypetworld.data.PetStorageRepository.importBackupBytes(forged.toByteArray())
        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull()?.message?.contains("변조") == true)
    }
}
