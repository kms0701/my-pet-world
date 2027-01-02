package com.kms0701.mypetworld.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kms0701.mypetworld.audio.SoundEffect
import com.kms0701.mypetworld.audio.SoundEffectPlayer
import com.kms0701.mypetworld.data.ActionResult
import com.kms0701.mypetworld.data.PetGameLogic
import com.kms0701.mypetworld.data.PetStorageRepository
import com.kms0701.mypetworld.model.CareEffectType
import com.kms0701.mypetworld.model.GameSaveState
import com.kms0701.mypetworld.model.LevelUpEvent
import com.kms0701.mypetworld.model.PetSpecies
import com.kms0701.mypetworld.model.PetTapMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PetWorldViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PetStorageRepository(application.applicationContext)
    private val soundPlayer = SoundEffectPlayer()

    private val _state = MutableStateFlow(GameSaveState())
    val state: StateFlow<GameSaveState> = _state.asStateFlow()

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    private val _activeEffect = MutableStateFlow(CareEffectType.NONE)
    val activeEffect: StateFlow<CareEffectType> = _activeEffect.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _levelUpEvent = MutableStateFlow<LevelUpEvent?>(null)
    val levelUpEvent: StateFlow<LevelUpEvent?> = _levelUpEvent.asStateFlow()

    private val _currentTapMotion = MutableStateFlow<PetTapMotion?>(null)
    val currentTapMotion: StateFlow<PetTapMotion?> = _currentTapMotion.asStateFlow()

    private val _tapMotionTrigger = MutableStateFlow(0)
    val tapMotionTrigger: StateFlow<Int> = _tapMotionTrigger.asStateFlow()

    private val motionDeck = ArrayDeque<PetTapMotion>()

    private var effectClearJob: Job? = null
    private var bannerClearJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = repository.loadState()
            val (afterOffline, offlineBanner) = PetGameLogic.applyOfflineElapsedTime(
                loaded,
                System.currentTimeMillis()
            )
            _state.value = afterOffline
            soundPlayer.enabled = afterOffline.soundEnabled
            _isLoaded.value = true
            if (afterOffline != loaded) {
                repository.saveState(afterOffline)
            }
            if (offlineBanner != null) {
                showBanner(offlineBanner)
            }
            startPeriodicTicker()
        }
    }

    private fun startPeriodicTicker() {
        viewModelScope.launch {
            while (true) {
                delay(45_000L)
                if (_state.value.activePet != null) {
                    val ticked = PetGameLogic.applyPeriodicTick(_state.value)
                    commitState(ticked)
                }
            }
        }
    }

    fun playSound(effect: SoundEffect) {
        soundPlayer.play(effect)
    }

    fun toggleSound() {
        val nextEnabled = !_state.value.soundEnabled
        soundPlayer.enabled = nextEnabled
        commitState(_state.value.copy(soundEnabled = nextEnabled))
        if (nextEnabled) {
            soundPlayer.play(SoundEffect.TAP)
        }
    }

    fun hatchPet(species: PetSpecies, name: String) {
        val updated = PetGameLogic.hatchNewPet(_state.value, species, name)
        commitState(updated)
        showBanner("🎉 ${updated.activePet?.name ?: species.defaultName}이(가) 가족이 되었어요!")
    }

    fun selectPet(petId: String) {
        playSound(SoundEffect.TAP)
        commitState(PetGameLogic.selectActivePet(_state.value, petId))
    }

    fun renameActivePet(newName: String) {
        playSound(SoundEffect.TAP)
        commitState(PetGameLogic.renameActivePet(_state.value, newName))
        showBanner("✏️ 이름을 변경했어요!")
    }

    fun feedPet(foodId: String) {
        val result = PetGameLogic.feedPet(_state.value, foodId)
        if (result.state == _state.value) {
            playSound(SoundEffect.TAP)
            if (result.message.isNotBlank()) showBanner(result.message)
        } else {
            handleActionResult(result, CareEffectType.EATING, SoundEffect.EAT)
        }
    }

    fun bathePet() {
        val result = PetGameLogic.bathePet(_state.value)
        if (result.state == _state.value) {
            playSound(SoundEffect.TAP)
            if (result.message.isNotBlank()) showBanner(result.message)
        } else {
            handleActionResult(result, CareEffectType.BATHING, SoundEffect.BATH)
        }
    }

    fun toggleSleep() {
        val result = PetGameLogic.toggleSleep(_state.value)
        val effect = if (result.state.activePet?.isSleeping == true) {
            CareEffectType.SLEEPING
        } else {
            CareEffectType.NONE
        }
        handleActionResult(result, effect, SoundEffect.SLEEP)
    }

    private var motionBusyUntilMillis: Long = 0L

    fun petAffection() {
        val now = System.currentTimeMillis()
        val result = PetGameLogic.petAffection(_state.value, now)
        if (result.state == _state.value) {
            playSound(SoundEffect.TAP)
            if (result.message.isNotBlank()) showBanner(result.message)
        } else {
            handleActionResult(result, CareEffectType.PETTING, SoundEffect.PET_HEART)
        }
    }

    fun onPetCharacterTapped() {
        val pet = _state.value.activePet ?: return
        val now = System.currentTimeMillis()

        // Ignore rapid spam taps while current motion is still playing
        if (now < motionBusyUntilMillis) return

        // Respect pet condition: no acrobatic motions while sick, sleeping, or exhausted
        if (pet.isSick || pet.isSleeping || pet.energy < 15) {
            val res = PetGameLogic.petAffection(_state.value, now)
            playSound(SoundEffect.TAP)
            if (res.message.isNotBlank()) showBanner(res.message)
            return
        }

        if (motionDeck.isEmpty()) {
            motionDeck.addAll(PetTapMotion.entries.shuffled())
        }
        val nextMotion = motionDeck.removeFirst()
        motionBusyUntilMillis = now + nextMotion.durationMs
        _currentTapMotion.value = nextMotion
        _tapMotionTrigger.value = _tapMotionTrigger.value + 1

        val result = PetGameLogic.petAffection(_state.value, now)
        if (result.state == _state.value) {
            // Reward is on 15s cooldown: still play the cute motion, but no EXP/coin spam
            playSound(SoundEffect.TAP)
            showBanner("${nextMotion.emoji} ${nextMotion.displayName} (${result.message})")
        } else {
            val labeled = result.copy(message = "${nextMotion.emoji} ${nextMotion.displayName} · EXP 획득!")
            handleActionResult(labeled, CareEffectType.PETTING, SoundEffect.PET_HEART)
        }
    }

    fun claimMission(missionId: String) {
        val result = PetGameLogic.claimMission(_state.value, missionId)
        handleActionResult(result, CareEffectType.LEVEL_UP, SoundEffect.GAME_WIN)
    }

    fun resetMissions() {
        val result = PetGameLogic.resetMissions(_state.value)
        commitState(result.state)
        playSound(SoundEffect.TAP)
        showBanner(result.message)
    }

    fun buyExpBoost() {
        val result = PetGameLogic.buyExpBoost(_state.value)
        val changed = result.state != _state.value
        commitState(result.state)
        playSound(if (changed) SoundEffect.COIN else SoundEffect.GAME_FAIL)
        if (result.message.isNotBlank()) showBanner(result.message)
    }

    fun buyMedicine() {
        val result = PetGameLogic.buyMedicine(_state.value)
        val changed = result.state != _state.value
        commitState(result.state)
        playSound(if (changed) SoundEffect.COIN else SoundEffect.GAME_FAIL)
        if (result.message.isNotBlank()) showBanner(result.message)
    }

    fun curePet() {
        val result = PetGameLogic.curePet(_state.value)
        handleActionResult(result, CareEffectType.PETTING, SoundEffect.BATH)
    }

    fun exportBackupBytes(): ByteArray {
        return PetStorageRepository.exportBackupBytes(_state.value)
    }

    fun importBackupBytes(bytes: ByteArray): Pair<Boolean, String> {
        val parsed = PetStorageRepository.importBackupBytes(bytes)
        return parsed.fold(
            onSuccess = { restored ->
                commitState(restored)
                soundPlayer.enabled = restored.soundEnabled
                playSound(SoundEffect.LEVEL_UP)
                showBanner("✅ 백업 파일에서 데이터를 안전하게 복원했어요!")
                true to "복원 완료! (${restored.pets.size}마리 펫 · 🪙 ${restored.coins})"
            },
            onFailure = { err ->
                playSound(SoundEffect.GAME_FAIL)
                false to (err.message ?: "⚠️ 백업 파일을 읽을 수 없습니다.")
            }
        )
    }

    fun awardMiniGameReward(
        coinsEarned: Int,
        expEarned: Int,
        fruitScore: Int? = null,
        dodgeScore: Int? = null,
        memoryMoves: Int? = null,
        numberGuessWon: Boolean = false,
        sessionId: String? = null
    ) {
        viewModelScope.launch {
            val result = repository.updateStateTransaction { current ->
                val action = PetGameLogic.awardMiniGameReward(
                    state = current,
                    coinsEarned = coinsEarned,
                    expEarned = expEarned,
                    fruitScore = fruitScore,
                    dodgeScore = dodgeScore,
                    memoryMoves = memoryMoves,
                    numberGuessWon = numberGuessWon,
                    sessionId = sessionId
                )
                action.state to action
            }
            if (result.state != _state.value) {
                _state.value = result.state
                if (result.leveledUp) {
                    playSound(SoundEffect.LEVEL_UP)
                    triggerEffect(CareEffectType.LEVEL_UP)
                    if (result.levelUpEvent != null) {
                        _levelUpEvent.value = result.levelUpEvent
                    }
                    showBanner("🎉 레벨 업! Lv.${result.state.activePet?.level} 달성!")
                } else {
                    playSound(SoundEffect.GAME_WIN)
                    triggerEffect(CareEffectType.LEVEL_UP)
                    if (result.message.isNotBlank()) showBanner(result.message)
                }
            }
        }
    }

    fun buyFood(foodId: String) {
        val result = PetGameLogic.buyFood(_state.value, foodId)
        val changed = result.state != _state.value
        commitState(result.state)
        playSound(if (changed) SoundEffect.COIN else SoundEffect.GAME_FAIL)
        if (result.message.isNotBlank()) showBanner(result.message)
    }

    fun buyOrToggleAccessory(accessoryId: String) {
        val result = PetGameLogic.buyOrToggleAccessory(_state.value, accessoryId)
        val changed = result.state != _state.value
        commitState(result.state)
        playSound(if (changed) SoundEffect.COIN else SoundEffect.GAME_FAIL)
        if (result.message.isNotBlank()) showBanner(result.message)
    }

    fun buyOrSelectRoom(roomId: String) {
        val result = PetGameLogic.buyOrSelectRoom(_state.value, roomId)
        val changed = result.state != _state.value
        commitState(result.state)
        playSound(if (changed) SoundEffect.COIN else SoundEffect.GAME_FAIL)
        if (result.message.isNotBlank()) showBanner(result.message)
    }

    fun dismissLevelUpEvent() {
        _levelUpEvent.value = null
    }

    private fun handleActionResult(
        result: ActionResult,
        effect: CareEffectType,
        sound: SoundEffect
    ) {
        commitState(result.state)
        if (result.leveledUp) {
            playSound(SoundEffect.LEVEL_UP)
            triggerEffect(CareEffectType.LEVEL_UP)
            if (result.levelUpEvent != null) {
                _levelUpEvent.value = result.levelUpEvent
            }
            showBanner("🎉 레벨 업! Lv.${result.state.activePet?.level} 달성!")
        } else {
            playSound(sound)
            if (effect != CareEffectType.NONE) {
                triggerEffect(effect)
            }
            if (result.message.isNotBlank()) {
                showBanner(result.message)
            }
        }
    }

    private fun triggerEffect(effect: CareEffectType) {
        _activeEffect.value = effect
        effectClearJob?.cancel()
        effectClearJob = viewModelScope.launch {
            delay(1700L)
            _activeEffect.value = CareEffectType.NONE
        }
    }

    private fun showBanner(message: String) {
        _statusBanner.value = message
        bannerClearJob?.cancel()
        bannerClearJob = viewModelScope.launch {
            delay(2600L)
            _statusBanner.value = null
        }
    }

    private fun commitState(newState: GameSaveState) {
        _state.value = newState
        viewModelScope.launch {
            repository.saveState(newState)
        }
    }
}
