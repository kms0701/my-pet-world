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
}
