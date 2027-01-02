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

    /**
     * Executes a read-modify-write state transition inside a single atomic DataStore transaction,
     * guaranteeing coins, EXP, and claimed session IDs commit together.
     */
    suspend fun <T> updateStateTransaction(transform: (GameSaveState) -> Pair<GameSaveState, T>): T {
        var resultPayload: T? = null
        context.petWorldDataStore.edit { prefs ->
            val current = prefs[saveJsonKey]?.let { raw ->
                runCatching { decodeState(raw) }.getOrElse { GameSaveState() }
            } ?: GameSaveState()
            val (nextState, payload) = transform(current)
            resultPayload = payload
            if (nextState != current) {
                val stamped = nextState.copy(lastSavedAtMillis = System.currentTimeMillis())
                prefs[saveJsonKey] = encodeState(stamped)
            }
        }
        @Suppress("UNCHECKED_CAST")
        return resultPayload as T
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
            root.put("memoryClears", state.memoryClears)
            root.put("numberGuessWins", state.numberGuessWins)
            root.put("bestNumberRound", state.bestNumberRound)
            root.put("totalMiniGamesPlayed", state.totalMiniGamesPlayed)
            root.put("totalMiniGameCoinsEarned", state.totalMiniGameCoinsEarned)
            root.put("totalMiniGameExpEarned", state.totalMiniGameExpEarned)
            root.put("claimedAchievementIds", JSONArray(state.claimedAchievementIds.toList()))
            root.put("expBoostCharges", state.expBoostCharges)
            root.put("medicineCount", state.medicineCount)
            root.put("careStreak", state.careStreak)
            root.put("missionFeedCount", state.missionFeedCount)
            root.put("missionPetCount", state.missionPetCount)
            root.put("missionGameCount", state.missionGameCount)
            root.put("claimedMissionIds", JSONArray(state.claimedMissionIds.toList()))
            root.put("lastPetRewardMillis", state.lastPetRewardMillis)
            root.put("lastSleepRewardMillis", state.lastSleepRewardMillis)
            root.put("lastEmergencyCureMillis", state.lastEmergencyCureMillis)
            root.put("claimedMiniGameSessionIds", JSONArray(state.claimedMiniGameSessionIds))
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
                obj.put("intelligence", pet.intelligence)
                obj.put("focus", pet.focus)
                obj.put("agility", pet.agility)
                obj.put("stamina", pet.stamina)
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
                    intelligence = obj.optInt("intelligence", 5),
                    focus = obj.optInt("focus", 5),
                    agility = obj.optInt("agility", 5),
                    stamina = obj.optInt("stamina", 5),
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
                memoryClears = root.optInt("memoryClears", 0),
                numberGuessWins = root.optInt("numberGuessWins", 0),
                bestNumberRound = root.optInt("bestNumberRound", 0),
                totalMiniGamesPlayed = root.optInt("totalMiniGamesPlayed", 0),
                totalMiniGameCoinsEarned = root.optInt("totalMiniGameCoinsEarned", 0),
                totalMiniGameExpEarned = root.optInt("totalMiniGameExpEarned", 0),
                claimedAchievementIds = root.optStringSet("claimedAchievementIds"),
                expBoostCharges = root.optInt("expBoostCharges", 0),
                medicineCount = root.optInt("medicineCount", 1),
                careStreak = root.optInt("careStreak", 0),
                missionFeedCount = root.optInt("missionFeedCount", 0),
                missionPetCount = root.optInt("missionPetCount", 0),
                missionGameCount = root.optInt("missionGameCount", 0),
                claimedMissionIds = root.optStringSet("claimedMissionIds"),
                lastPetRewardMillis = root.optLong("lastPetRewardMillis", 0L),
                lastSleepRewardMillis = root.optLong("lastSleepRewardMillis", 0L),
                lastEmergencyCureMillis = root.optLong("lastEmergencyCureMillis", 0L),
                claimedMiniGameSessionIds = root.optStringList("claimedMiniGameSessionIds").ifEmpty {
                    listOfNotNull(root.optNullableString("lastMiniGameSessionId"))
                },
                lastSavedAtMillis = root.optLong("lastSavedAtMillis", 0L)
            )
        }

        private const val BACKUP_MAGIC = "MPW2"
        private const val CURRENT_KEY_VERSION = 1
        private val INTEGRITY_KEYS = mapOf(
            1 to "MyPetWorld#v1.4#OfflineIntegritySalt!2026"
        )

        fun exportBackupBytes(state: GameSaveState): ByteArray {
            val jsonBytes = encodeState(state).toByteArray(Charsets.UTF_8)
            val compressed = gzipCompress(jsonBytes)
            val payloadB64 = java.util.Base64.getEncoder().encodeToString(compressed)
            val key = INTEGRITY_KEYS.getValue(CURRENT_KEY_VERSION)
            val sig = computeHmacSha256(compressed, key)
            return "$BACKUP_MAGIC|k$CURRENT_KEY_VERSION|$payloadB64|$sig".toByteArray(Charsets.UTF_8)
        }

        fun importBackupBytes(
            bytes: ByteArray,
            nowMillis: Long = System.currentTimeMillis()
        ): Result<GameSaveState> = runCatching {
            val text = String(bytes, Charsets.UTF_8).trim()
            val parts = text.split("|")
            require(parts.isNotEmpty() && parts[0] == BACKUP_MAGIC) {
                "⚠️ 올바른 나만의 펫 월드 백업 파일(.mpw)이 아닙니다."
            }

            // Support versioned MPW2|k1|<payload>|<sig> and v1.4 MPW2|<payload>|<sig>
            val (keyVersion, payloadB64, actualSig) = when (parts.size) {
                4 -> {
                    val ver = parts[1].removePrefix("k").toIntOrNull()
                        ?: error("⚠️ 지원하지 않는 백업 키 버전입니다.")
                    Triple(ver, parts[2], parts[3])
                }
                3 -> Triple(1, parts[1], parts[2])
                else -> error("⚠️ 백업 파일 형식이 손상되었습니다.")
            }

            val key = INTEGRITY_KEYS[keyVersion]
                ?: error("⚠️ 지원하지 않는 백업 키 버전입니다. (k$keyVersion)")
            val compressed = java.util.Base64.getDecoder().decode(payloadB64)
            val expectedSig = computeHmacSha256(compressed, key)
            require(java.security.MessageDigest.isEqual(
                expectedSig.toByteArray(Charsets.UTF_8),
                actualSig.toByteArray(Charsets.UTF_8)
            )) { "⚠️ 백업 파일이 변조되었거나 손상되어 복원할 수 없습니다." }

            val json = String(gzipDecompress(compressed), Charsets.UTF_8)
            val decoded = decodeState(json)
            require(decoded.pets.isNotEmpty()) { "⚠️ 복원할 펫 데이터가 비어 있습니다." }

            // Reset clock anchor to restore time so old backups never trigger an offline neglect bomb
            decoded.copy(lastSavedAtMillis = nowMillis)
        }

        private fun computeHmacSha256(data: ByteArray, key: String): String {
            val mac = javax.crypto.Mac.getInstance("HmacSHA256")
            val keySpec = javax.crypto.spec.SecretKeySpec(key.toByteArray(Charsets.UTF_8), "HmacSHA256")
            mac.init(keySpec)
            return mac.doFinal(data).joinToString("") { "%02x".format(it) }
        }

        private fun gzipCompress(input: ByteArray): ByteArray {
            val bos = java.io.ByteArrayOutputStream()
            java.util.zip.GZIPOutputStream(bos).use { it.write(input) }
            return bos.toByteArray()
        }

        private fun gzipDecompress(input: ByteArray): ByteArray {
            return java.util.zip.GZIPInputStream(java.io.ByteArrayInputStream(input)).use { it.readBytes() }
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

        private fun JSONObject.optStringList(key: String): List<String> {
            val arr = optJSONArray(key) ?: return emptyList()
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                list += arr.getString(i)
            }
            return list
        }
    }
}
