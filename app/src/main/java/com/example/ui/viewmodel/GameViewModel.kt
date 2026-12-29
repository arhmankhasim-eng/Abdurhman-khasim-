package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AnimeAudioEngine
import com.example.audio.SfxType
import com.example.ui.components.ControlButtonStyle
import com.example.ui.i18n.AppLanguage
import com.example.data.local.AnimaDatabase
import com.example.data.model.ARHMAN_CHARACTER_ID
import com.example.data.model.CharacterEntity
import com.example.data.model.DistrictId
import com.example.data.model.MissionEntity
import com.example.data.model.NavTab
import com.example.data.model.PlayerStateEntity
import com.example.data.model.STARTER_CHARACTER_ID
import com.example.data.model.TechniqueCategory
import com.example.data.model.TimeOfDay
import com.example.data.model.WeatherMode
import com.example.data.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GameUiState(
    val isLoading: Boolean = true,
    val characters: List<CharacterEntity> = emptyList(),
    val missions: List<MissionEntity> = emptyList(),
    val playerState: PlayerStateEntity = PlayerStateEntity(),
    val currentTab: NavTab = NavTab.HOME,
    val activeMissionId: String? = null,
    val selectedSkillCharacterId: String = STARTER_CHARACTER_ID,
    val showDirectorSheet: Boolean = false,
    val showTutorial: Boolean = false,
    val showControlsSheet: Boolean = false,
    val buttonStyle: ControlButtonStyle = ControlButtonStyle.NEON_CIRCLE,
    val buttonScale: Float = 1.0f,
    val buttonOpacity: Float = 0.92f,
    val swapControls: Boolean = false,
    val soundEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.AR,
    val recentlyRescuedHero: CharacterEntity? = null,
    val toastMessage: String? = null
) {
    val activeCharacter: CharacterEntity?
        get() = characters.firstOrNull { it.id == playerState.activeCharacterId }
            ?: characters.firstOrNull { it.isUnlocked }
            ?: characters.firstOrNull()

    val arhmanCharacter: CharacterEntity?
        get() = characters.firstOrNull { it.id == ARHMAN_CHARACTER_ID }

    val activeMission: MissionEntity?
        get() = missions.firstOrNull { it.id == activeMissionId }
            ?: missions.firstOrNull { !it.isCompleted }

    val activeDistrict: DistrictId
        get() = DistrictId.entries.firstOrNull { it.id == playerState.activeDistrictId }
            ?: DistrictId.CENTRAL_NEON

    val weatherMode: WeatherMode
        get() = WeatherMode.entries.firstOrNull { it.id == playerState.weatherMode }
            ?: WeatherMode.CLEAR

    val timeOfDay: TimeOfDay
        get() = TimeOfDay.entries.firstOrNull { it.id == playerState.timeOfDay }
            ?: TimeOfDay.SUNSET

    val unlockedCount: Int get() = characters.count { it.isUnlocked || playerState.directorModeEnabled }
    val completedMissionsCount: Int get() = missions.count { it.isCompleted }
}

private data class LocalNavState(
    val currentTab: NavTab = NavTab.HOME,
    val activeMissionId: String? = null,
    val selectedSkillCharacterId: String = STARTER_CHARACTER_ID,
    val showDirectorSheet: Boolean = false,
    val showTutorial: Boolean = false,
    val showControlsSheet: Boolean = false,
    val buttonStyle: ControlButtonStyle = ControlButtonStyle.NEON_CIRCLE,
    val buttonScale: Float = 1.0f,
    val buttonOpacity: Float = 0.92f,
    val swapControls: Boolean = false,
    val soundEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.AR,
    val recentlyRescuedHero: CharacterEntity? = null,
    val toastMessage: String? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("gta6_anime_prefs", Context.MODE_PRIVATE)
    private val initialLang = if (prefs.getString("lang", "ar") == "en") AppLanguage.EN else AppLanguage.AR
    private val initialStyleId = prefs.getString("btn_style", ControlButtonStyle.NEON_CIRCLE.id)
    private val initialStyle = ControlButtonStyle.entries.firstOrNull { it.id == initialStyleId }
        ?: ControlButtonStyle.NEON_CIRCLE
    private val initialScale = prefs.getFloat("btn_scale", 1.0f).coerceIn(0.8f, 1.3f)
    private val initialOpacity = prefs.getFloat("btn_opacity", 0.92f).coerceIn(0.45f, 1.0f)
    private val initialSwap = prefs.getBoolean("swap_controls", false)
    private val initialSound = prefs.getBoolean("sound_enabled", true)
    val audioEngine = AnimeAudioEngine(application).apply {
        enabled = initialSound
        applyTtsLanguage(initialLang)
    }
    private val repository = GameRepository(AnimaDatabase.getInstance(application).gameDao())
    private val navState = MutableStateFlow(
        LocalNavState(
            language = initialLang,
            buttonStyle = initialStyle,
            buttonScale = initialScale,
            buttonOpacity = initialOpacity,
            swapControls = initialSwap,
            soundEnabled = initialSound
        )
    )

    val uiState: StateFlow<GameUiState> = combine(
        repository.characters,
        repository.missions,
        repository.playerState,
        navState
    ) { characters, missions, playerState, nav ->
        val resolvedPlayer = playerState ?: PlayerStateEntity()
        val resolvedSkillChar = characters.firstOrNull { it.id == nav.selectedSkillCharacterId }?.id
            ?: resolvedPlayer.activeCharacterId
        GameUiState(
            isLoading = characters.isEmpty(),
            characters = characters,
            missions = missions,
            playerState = resolvedPlayer,
            currentTab = nav.currentTab,
            activeMissionId = nav.activeMissionId,
            selectedSkillCharacterId = resolvedSkillChar,
            showDirectorSheet = nav.showDirectorSheet,
            showTutorial = nav.showTutorial,
            showControlsSheet = nav.showControlsSheet,
            buttonStyle = nav.buttonStyle,
            buttonScale = nav.buttonScale,
            buttonOpacity = nav.buttonOpacity,
            swapControls = nav.swapControls,
            soundEnabled = nav.soundEnabled,
            language = nav.language,
            recentlyRescuedHero = nav.recentlyRescuedHero,
            toastMessage = nav.toastMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: NavTab) {
        navState.value = navState.value.copy(currentTab = tab)
    }

    fun launchMission(mission: MissionEntity) {
        viewModelScope.launch {
            val district = DistrictId.entries.firstOrNull { it.id == mission.districtId }
                ?: DistrictId.CENTRAL_NEON
            repository.setActiveDistrict(district)
            navState.value = navState.value.copy(
                activeMissionId = mission.id,
                currentTab = NavTab.WORLD,
                toastMessage = "بدأت المهمة: ${mission.titleAr}"
            )
        }
    }

    fun selectDistrict(district: DistrictId) {
        viewModelScope.launch {
            repository.setActiveDistrict(district)
            audioEngine.speakWorldIntro(district.nameAr, district.nameEn, district.villainNameAr, district.villainNameEn)
            navState.value = navState.value.copy(
                activeMissionId = district.rescueMissionId,
                toastMessage = if (navState.value.language == AppLanguage.AR)
                    "${district.nameAr} — الشرير: ${district.villainNameAr}"
                else
                    "${district.nameEn} — Villain: ${district.villainNameEn}"
            )
        }
    }

    fun selectActiveCharacter(character: CharacterEntity) {
        val state = uiState.value.playerState
        if (!character.isUnlocked && !state.directorModeEnabled) {
            if (character.isPremium) {
                openDirectorSheet()
            } else {
                navState.value = navState.value.copy(
                    toastMessage = "أنقذ ${character.nameAr} في المهمات أو فعّل وضع المدير لفتحها!"
                )
            }
            return
        }
        viewModelScope.launch {
            repository.setActiveCharacter(character.id)
            navState.value = navState.value.copy(
                selectedSkillCharacterId = character.id,
                toastMessage = "تم اختيار ${character.nameAr} للعب"
            )
        }
    }

    fun selectSkillCharacter(characterId: String) {
        navState.value = navState.value.copy(selectedSkillCharacterId = characterId)
    }

    fun openSkillsFor(characterId: String) {
        navState.value = navState.value.copy(
            selectedSkillCharacterId = characterId,
            currentTab = NavTab.SKILLS
        )
    }

    fun openDirectorSheet() {
        navState.value = navState.value.copy(showDirectorSheet = true)
    }

    fun dismissDirectorSheet() {
        navState.value = navState.value.copy(showDirectorSheet = false)
    }

    fun openTutorial() {
        navState.value = navState.value.copy(showTutorial = true)
    }

    fun dismissTutorial() {
        navState.value = navState.value.copy(showTutorial = false)
    }

    fun toggleLanguage() {
        val next = if (navState.value.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
        prefs.edit().putString("lang", next.code).apply()
        audioEngine.applyTtsLanguage(next)
        navState.value = navState.value.copy(
            language = next,
            toastMessage = if (next == AppLanguage.AR) "تم التبديل إلى اللغة العربية" else "Switched to English"
        )
    }

    fun toggleSound() {
        val next = !navState.value.soundEnabled
        prefs.edit().putBoolean("sound_enabled", next).apply()
        audioEngine.enabled = next
        if (next) audioEngine.playSfx(SfxType.STRIKE)
        navState.value = navState.value.copy(
            soundEnabled = next,
            toastMessage = if (next) {
                if (navState.value.language == AppLanguage.AR) "تم تشغيل الأصوات والتأثيرات" else "Audio & Voices ON"
            } else {
                if (navState.value.language == AppLanguage.AR) "تم كتم الأصوات" else "Audio Muted"
            }
        )
    }

    fun addBattleReward(gold: Long) {
        viewModelScope.launch {
            repository.addEnvironmentReward(gold = gold, destroyedCount = 0)
            navState.value = navState.value.copy(
                toastMessage = if (navState.value.language == AppLanguage.AR)
                    "انتصار في الحلبة! +$gold ذهب"
                else
                    "Arena Victory! +$gold Gold"
            )
        }
    }

    fun openControlsSheet() {
        navState.value = navState.value.copy(showControlsSheet = true)
    }

    fun dismissControlsSheet() {
        navState.value = navState.value.copy(showControlsSheet = false)
    }

    fun updateButtonStyle(style: ControlButtonStyle) {
        prefs.edit().putString("btn_style", style.id).apply()
        navState.value = navState.value.copy(buttonStyle = style)
    }

    fun updateButtonScale(scale: Float) {
        val clamped = scale.coerceIn(0.8f, 1.3f)
        prefs.edit().putFloat("btn_scale", clamped).apply()
        navState.value = navState.value.copy(buttonScale = clamped)
    }

    fun updateButtonOpacity(opacity: Float) {
        val clamped = opacity.coerceIn(0.45f, 1.0f)
        prefs.edit().putFloat("btn_opacity", clamped).apply()
        navState.value = navState.value.copy(buttonOpacity = clamped)
    }

    fun updateSwapControls(swap: Boolean) {
        prefs.edit().putBoolean("swap_controls", swap).apply()
        navState.value = navState.value.copy(swapControls = swap)
    }

    fun verifyAndActivateDirectorMode(password: String): Boolean {
        if (password.trim() != "783144656") return false
        activateDirectorMode()
        return true
    }

    fun activateDirectorMode() {
        viewModelScope.launch {
            repository.activateDirectorMode()
            navState.value = navState.value.copy(
                showDirectorSheet = false,
                selectedSkillCharacterId = ARHMAN_CHARACTER_ID,
                toastMessage = if (navState.value.language == AppLanguage.AR)
                    "تم فتح وضع المدير! جميع شخصيات الأنمي وعبدالرحمن قاسم (قوة لا نهائية ∞) جاهزة"
                else
                    "Director Mode unlocked! All anime fighters & Abdulrahman Khasim (∞ power) ready"
            )
        }
    }

    fun toggleDirectorMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleDirectorMode(enabled)
            navState.value = navState.value.copy(
                toastMessage = if (enabled) "وضع المدير نشط — رصيد وسمات قصوى"
                else "تم إيقاف وضع المدير مؤقتاً"
            )
        }
    }

    fun upgradeStat(characterId: String, statKey: String) {
        viewModelScope.launch {
            val ok = repository.upgradeCharacterStat(characterId, statKey)
            if (!ok) {
                navState.value = navState.value.copy(
                    toastMessage = "السِمة في الحد الأقصى أو الرصيد غير كافٍ (1,500 ذهب)"
                )
            }
        }
    }

    fun maxCharacterStats(characterId: String) {
        viewModelScope.launch {
            repository.maxCharacterStats(characterId)
            navState.value = navState.value.copy(
                toastMessage = "تم رفع جميع السمات إلى الحد الأقصى (100/100)!"
            )
        }
    }

    fun updateAuraColor(characterId: String, auraColorId: String) {
        viewModelScope.launch {
            repository.updateAuraColor(characterId, auraColorId)
        }
    }

    fun equipTechnique(characterId: String, category: TechniqueCategory, techniqueId: String) {
        viewModelScope.launch {
            repository.equipTechnique(characterId, category, techniqueId)
            navState.value = navState.value.copy(toastMessage = "تم تجهيز التقنية الجديدة بنجاح!")
        }
    }

    fun completeActiveMission() {
        val mission = uiState.value.activeMission ?: return
        viewModelScope.launch {
            val rescued = repository.completeMissionAndRescue(mission.id)
            if (rescued != null) audioEngine.playRescueSuccess(rescued.nameAr)
            val nextIncomplete = uiState.value.missions.firstOrNull { !it.isCompleted && it.id != mission.id }
            navState.value = navState.value.copy(
                activeMissionId = nextIncomplete?.id,
                recentlyRescuedHero = rescued,
                toastMessage = "انتصار! تم إنقاذ ${rescued?.nameAr ?: "البطل"} وإضافته لفريقك"
            )
        }
    }

    fun dismissRescueDialog() {
        navState.value = navState.value.copy(recentlyRescuedHero = null)
    }

    fun equipRecentlyRescued() {
        val hero = navState.value.recentlyRescuedHero ?: return
        viewModelScope.launch {
            repository.setActiveCharacter(hero.id)
            navState.value = navState.value.copy(
                recentlyRescuedHero = null,
                selectedSkillCharacterId = hero.id,
                toastMessage = "أصبح ${hero.nameAr} شخصيتك النشطة الآن!"
            )
        }
    }

    fun recordPropDestroyed(goldGain: Long = 500L) {
        viewModelScope.launch {
            repository.addEnvironmentReward(gold = goldGain, destroyedCount = 1)
        }
    }

    fun cycleWeather() {
        val entries = WeatherMode.entries
        val next = entries[(entries.indexOf(uiState.value.weatherMode) + 1) % entries.size]
        viewModelScope.launch {
            repository.setEnvironmentOptions(weather = next)
        }
    }

    fun cycleTimeOfDay() {
        val entries = TimeOfDay.entries
        val next = entries[(entries.indexOf(uiState.value.timeOfDay) + 1) % entries.size]
        viewModelScope.launch {
            repository.setEnvironmentOptions(timeOfDay = next)
        }
    }

    fun toggleLowGravity() {
        viewModelScope.launch {
            repository.setEnvironmentOptions(lowGravity = !uiState.value.playerState.lowGravity)
        }
    }

    fun toggleInfiniteEnergy() {
        viewModelScope.launch {
            repository.setEnvironmentOptions(infiniteEnergy = !uiState.value.playerState.infiniteEnergy)
        }
    }

    fun clearToast() {
        navState.value = navState.value.copy(toastMessage = null)
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetProgress()
            navState.value = LocalNavState(toastMessage = "تمت إعادة ضبط التقدم إلى البداية")
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
