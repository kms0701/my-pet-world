package com.kms0701.mypetworld.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kms0701.mypetworld.model.GameSaveState
import com.kms0701.mypetworld.model.PetSpecies
import com.kms0701.mypetworld.model.PetState
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.petWorldDataStore by preferencesDataStore(name = "my_pet_world_prefs")

class PetStorageRepository(private val context: Context) {

    private val saveJsonKey = stringPreferencesKey("game_save_json_v1")

    suspend fun loadState(): GameSaveState {
        val prefs = context.petWorldDataStore.data.first()
        val raw = prefs[saveJsonKey] ?: return GameSaveState()
        return runCatching { decodeState(raw) }.getOrElse { GameSaveState() }
    }

    suspend fun saveState(state: GameSaveState) {
        val stamped = state.copy(lastSavedAtMillis = System.currentTimeMillis())
        val encoded = encodeState(stamped)
        context.petWorldDataStore.edit { prefs ->
            prefs[saveJsonKey] = encoded
        }
    }

    companion object {
        fun encodeState(state: GameSaveState): String {
            val root = JSONObject()
            root.put("activePetId", state.activePetId ?: JSONObject.NULL)
            root.put("coins", state.coins)
            root.put("selectedRoomId", state.selectedRoomId)
            root.put("soundEnabled", state.soundEnabled)
            root.put("bestFruitScore", state.bestFruitScore)
            root.put("bestDodgeScore", state.bestDodgeScore)
            root.put("bestMemoryMoves", state.bestMemoryMoves)
            root.put("numberGuessWins", state.numberGuessWins)
            root.put("expBoostCharges", state.expBoostCharges)
            root.put("medicineCount", state.medicineCount)
            root.put("careStreak", state.careStreak)
            root.put("missionFeedCount", state.missionFeedCount)
            root.put("missionPetCount", state.missionPetCount)
            root.put("missionGameCount", state.missionGameCount)
            root.put("claimedMissionIds", JSONArray(state.claimedMissionIds.toList()))
            root.put("lastSavedAtMillis", state.lastSavedAtMillis)

            val petsArr = JSONArray()
            state.pets.forEach { pet ->
                val obj = JSONObject()
                obj.put("id", pet.id)
                obj.put("species", pet.species.name)
                obj.put("name", pet.name)
                obj.put("level", pet.level)
                obj.put("exp", pet.exp)
                obj.put("hunger", pet.hunger)
                obj.put("cleanliness", pet.cleanliness)
                obj.put("energy", pet.energy)
                obj.put("happiness", pet.happiness)
                obj.put("isSleeping", pet.isSleeping)
                obj.put("isSick", pet.isSick)
                obj.put("equippedHatId", pet.equippedHatId ?: JSONObject.NULL)
                obj.put("equippedFaceId", pet.equippedFaceId ?: JSONObject.NULL)
                obj.put("equippedNeckId", pet.equippedNeckId ?: JSONObject.NULL)
                petsArr.put(obj)
            }
            root.put("pets", petsArr)

            val foodObj = JSONObject()
            state.foodInventory.forEach { (k, v) -> foodObj.put(k, v) }
            root.put("foodInventory", foodObj)

            root.put("ownedAccessories", JSONArray(state.ownedAccessories.toList()))
            root.put("ownedRooms", JSONArray(state.ownedRooms.toList()))
            root.put("unlockedCodex", JSONArray(state.unlockedCodex.toList()))

            return root.toString()
        }

        fun decodeState(raw: String): GameSaveState {
            val root = JSONObject(raw)
            val pets = mutableListOf<PetState>()
            val petsArr = root.optJSONArray("pets") ?: JSONArray()
            for (i in 0 until petsArr.length()) {
                val obj = petsArr.getJSONObject(i)
                val species = runCatching {
                    PetSpecies.valueOf(obj.getString("species"))
                }.getOrDefault(PetSpecies.PUPPY)
                pets += PetState(
                    id = obj.getString("id"),
                    species = species,
                    name = obj.optString("name", species.defaultName),
                    level = obj.optInt("level", 1),
                    exp = obj.optInt("exp", 0),
                    hunger = obj.optInt("hunger", 80),
                    cleanliness = obj.optInt("cleanliness", 85),
                    energy = obj.optInt("energy", 85),
                    happiness = obj.optInt("happiness", 80),
                    isSleeping = obj.optBoolean("isSleeping", false),
                    isSick = obj.optBoolean("isSick", false),
                    equippedHatId = obj.optNullableString("equippedHatId"),
                    equippedFaceId = obj.optNullableString("equippedFaceId"),
                    equippedNeckId = obj.optNullableString("equippedNeckId")
                )
            }

            val foodMap = mutableMapOf<String, Int>()
            val foodObj = root.optJSONObject("foodInventory")
            if (foodObj != null) {
                val keys = foodObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    foodMap[key] = foodObj.optInt(key, 0)
                }
            }

            return GameSaveState(
                pets = pets,
                activePetId = root.optNullableString("activePetId"),
                coins = root.optInt("coins", 150),
                foodInventory = foodMap,
                ownedAccessories = root.optStringSet("ownedAccessories"),
                ownedRooms = root.optStringSet("ownedRooms").ifEmpty { setOf("sunny_room") },
                selectedRoomId = root.optString("selectedRoomId", "sunny_room"),
                unlockedCodex = root.optStringSet("unlockedCodex"),
                soundEnabled = root.optBoolean("soundEnabled", true),
                bestFruitScore = root.optInt("bestFruitScore", 0),
                bestDodgeScore = root.optInt("bestDodgeScore", 0),
                bestMemoryMoves = root.optInt("bestMemoryMoves", 0),
                numberGuessWins = root.optInt("numberGuessWins", 0),
                expBoostCharges = root.optInt("expBoostCharges", 0),
                medicineCount = root.optInt("medicineCount", 1),
                careStreak = root.optInt("careStreak", 0),
                missionFeedCount = root.optInt("missionFeedCount", 0),
                missionPetCount = root.optInt("missionPetCount", 0),
                missionGameCount = root.optInt("missionGameCount", 0),
                claimedMissionIds = root.optStringSet("claimedMissionIds"),
                lastSavedAtMillis = root.optLong("lastSavedAtMillis", 0L)
            )
        }

        private const val BACKUP_PREFIX = "MPW1:"

        fun exportSaveCode(state: GameSaveState): String {
            val json = encodeState(state)
            val encoded = java.util.Base64.getEncoder().encodeToString(json.toByteArray(Charsets.UTF_8))
            return BACKUP_PREFIX + encoded
        }

        fun importSaveCode(code: String): Result<GameSaveState> = runCatching {
            val trimmed = code.trim()
            require(trimmed.startsWith(BACKUP_PREFIX)) { "올바른 세이브 코드 형식이 아닙니다." }
            val payload = trimmed.removePrefix(BACKUP_PREFIX)
            val json = String(java.util.Base64.getDecoder().decode(payload), Charsets.UTF_8)
            val decoded = decodeState(json)
            require(decoded.pets.isNotEmpty()) { "복원할 펫 데이터가 없습니다." }
            decoded
        }

        private fun JSONObject.optNullableString(key: String): String? {
            if (!has(key) || isNull(key)) return null
            return optString(key).takeIf { it.isNotBlank() && it != "null" }
        }

        private fun JSONObject.optStringSet(key: String): Set<String> {
            val arr = optJSONArray(key) ?: return emptySet()
            val set = mutableSetOf<String>()
            for (i in 0 until arr.length()) {
                set += arr.getString(i)
            }
            return set
        }
    }
}
