package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.TasbihDatabase
import com.example.data.ai.DailyNameCompanion
import com.example.data.ai.GeneratedPlaylistDraft
import com.example.data.ai.ScannedDhikrDraft
import com.example.data.ai.TasbihAiRepository
import com.example.data.ai.WeeklySpiritualInsight
import com.example.data.dao.DhikrDailyStat
import com.example.data.dao.DhikrTypeStat
import com.example.data.model.AllahName
import com.example.data.model.AsmaUlHusnaRepository
import com.example.data.model.DhikrItem
import com.example.data.model.DhikrPlaylist
import com.example.data.model.DhikrPlaylistSerializer
import com.example.data.model.DhikrPlaylistStep
import com.example.data.repository.StreakInfo
import com.example.data.repository.TasbihRepository
import com.example.data.prayer.CalculationMethod
import com.example.data.prayer.CityLocation
import com.example.data.prayer.CityLocations
import com.example.data.prayer.CompassSensorManager
import com.example.data.prayer.JuristicMethod
import com.example.data.prayer.PrayerCalculator
import com.example.data.prayer.PrayerTimesResult
import com.example.data.backup.BackupManager
import com.example.data.backup.RestoreResult
import com.example.widget.TasbihAppWidgetProvider
import com.example.notifications.DhikrReminderManager
import com.example.notifications.ReminderSetting
import com.example.ui.components.BeadDesign
import com.example.ui.components.BeadMaterial
import com.example.ui.components.BeadTension
import com.example.ui.theme.AppThemeStyle
import com.example.util.AudioHapticManager
import com.example.util.HapticIntensity
import com.example.util.SoundEffectType
import com.example.util.TasbihPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val VM_AI_TAG = "TasbihViewModelAI"

sealed interface AiPanelState<out T> {
    data object Idle : AiPanelState<Nothing>
    data object Loading : AiPanelState<Nothing>
    data class Success<T>(val data: T) : AiPanelState<T>
    data class Error(val message: String) : AiPanelState<Nothing>
}

sealed interface AiReflectionState {
    data object Idle : AiReflectionState
    data object Loading : AiReflectionState
    data class Streaming(val text: String) : AiReflectionState
    data class Success(val text: String) : AiReflectionState
    data class Error(val message: String) : AiReflectionState
}

data class MonthDayStat(
    val dayOfMonth: Int,
    val dateString: String,
    val count: Int,
    val isToday: Boolean,
    val isFuture: Boolean
)

data class MilestoneBanner(
    val id: Long,
    val title: String,
    val subtitle: String,
    val isMajor: Boolean = false
)

enum class SalahSetStage(
    val stepIndex: Int,
    val transliteration: String,
    val arabicText: String,
    val translation: String,
    val target: Int
) {
    SUBHANALLAH(
        stepIndex = 1,
        transliteration = "SubhanAllah",
        arabicText = "سُبْحَانَ اللَّهِ",
        translation = "Glory be to Allah",
        target = 33
    ),
    ALHAMDULILLAH(
        stepIndex = 2,
        transliteration = "Alhamdulillah",
        arabicText = "الْحَمْدُ لِلَّهِ",
        translation = "All praise is due to Allah",
        target = 33
    ),
    ALLAHU_AKBAR(
        stepIndex = 3,
        transliteration = "Allahu Akbar",
        arabicText = "اللَّهُ أَكْبَرُ",
        translation = "Allah is the Greatest",
        target = 33
    ),
    TAHLIL_SEAL(
        stepIndex = 4,
        transliteration = "La ilaha illallah wahdahu la shareeka lah, lahul mulku wa lahul hamdu wa Huwa 'ala kulli shay'in qadeer",
        arabicText = "لَا إِلٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
        translation = "There is no deity except Allah alone without partner, to Him belongs sovereignty and all praise, and He is over all things capable",
        target = 1
    )
}

class TasbihViewModel(application: Application) : AndroidViewModel(application) {

    val preferences = TasbihPreferences(application.applicationContext)
    val audioHapticManager = AudioHapticManager(application.applicationContext)
    val reminderManager = DhikrReminderManager(application.applicationContext)

    private val database = TasbihDatabase.getDatabase(application.applicationContext, viewModelScope)
    private val repository = TasbihRepository(
        database.dhikrDao(),
        database.dhikrLogDao(),
        database.dhikrPlaylistDao()
    )

    val allDhikrs: StateFlow<List<DhikrItem>> = repository.allDhikrs
        .map { list -> list.distinctBy { it.transliteration.trim().lowercase() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPlaylists: StateFlow<List<DhikrPlaylist>> = repository.allPlaylists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyTotals: StateFlow<List<DhikrDailyStat>> = repository.dailyTotals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val typeStats: StateFlow<List<DhikrTypeStat>> = repository.typeStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayTotal: StateFlow<Int> = repository.getTodayTotal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val lifetimeTotal: StateFlow<Int> = repository.lifetimeTotal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val streakInfo: StateFlow<StreakInfo> = repository.calculateStreakFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StreakInfo())

    // Guided Playlist Runner (supports built-in After-Salah Set + user custom playlists)
    private val _activePlaylist = MutableStateFlow<DhikrPlaylist?>(null)
    val activePlaylist: StateFlow<DhikrPlaylist?> = _activePlaylist.asStateFlow()

    private val _activePlaylistSteps = MutableStateFlow<List<DhikrPlaylistStep>>(emptyList())
    val activePlaylistSteps: StateFlow<List<DhikrPlaylistStep>> = _activePlaylistSteps.asStateFlow()

    private val _activePlaylistStepIndex = MutableStateFlow(0)
    val activePlaylistStepIndex: StateFlow<Int> = _activePlaylistStepIndex.asStateFlow()

    // Legacy After-Salah Tasbih flags kept synced for full compatibility
    private val _isSalahSetMode = MutableStateFlow(preferences.isSalahSetMode)
    val isSalahSetMode: StateFlow<Boolean> = _isSalahSetMode.asStateFlow()

    private val _salahSetStage = MutableStateFlow(SalahSetStage.SUBHANALLAH)
    val salahSetStage: StateFlow<SalahSetStage> = _salahSetStage.asStateFlow()

    // Active Dhikr & Counter State
    private val _selectedDhikr = MutableStateFlow<DhikrItem?>(null)
    val selectedDhikr: StateFlow<DhikrItem?> = _selectedDhikr.asStateFlow()

    private val _currentCount = MutableStateFlow(0)
    val currentCount: StateFlow<Int> = _currentCount.asStateFlow()

    private val _lapsCompleted = MutableStateFlow(0)
    val lapsCompleted: StateFlow<Int> = _lapsCompleted.asStateFlow()

    private val _targetCount = MutableStateFlow(preferences.savedTargetCount)
    val targetCount: StateFlow<Int> = _targetCount.asStateFlow()

    // Preferences & Themes
    private val _appThemeStyle = MutableStateFlow(preferences.appThemeStyle)
    val appThemeStyle: StateFlow<AppThemeStyle> = _appThemeStyle.asStateFlow()

    private val _isNightMode = MutableStateFlow(preferences.appThemeStyle.isDark)
    val isNightMode: StateFlow<Boolean> = _isNightMode.asStateFlow()

    private val _beadMaterial = MutableStateFlow(preferences.beadMaterial)
    val beadMaterial: StateFlow<BeadMaterial> = _beadMaterial.asStateFlow()

    private val _beadDesign = MutableStateFlow(preferences.beadDesign)
    val beadDesign: StateFlow<BeadDesign> = _beadDesign.asStateFlow()

    private val _soundType = MutableStateFlow(preferences.soundType)
    val soundType: StateFlow<SoundEffectType> = _soundType.asStateFlow()

    private val _hapticIntensity = MutableStateFlow(preferences.hapticIntensity)
    val hapticIntensity: StateFlow<HapticIntensity> = _hapticIntensity.asStateFlow()

    // Bead String Tension & Sensitivity Control
    private val _beadTension = MutableStateFlow(preferences.beadTension)
    val beadTension: StateFlow<BeadTension> = _beadTension.asStateFlow()

    private val _singleBeadLock = MutableStateFlow(preferences.singleBeadLock)
    val singleBeadLock: StateFlow<Boolean> = _singleBeadLock.asStateFlow()

    // Keep screen awake during dhikr recitation
    private val _keepScreenAwake = MutableStateFlow(preferences.keepScreenAwake)
    val keepScreenAwake: StateFlow<Boolean> = _keepScreenAwake.asStateFlow()

    // Daily Target Goal, Chimes, Focus Mode & Bead Noor Ripple
    private val _dailyGoalTarget = MutableStateFlow(preferences.dailyGoalTarget)
    val dailyGoalTarget: StateFlow<Int> = _dailyGoalTarget.asStateFlow()

    private val _milestoneChimeEnabled = MutableStateFlow(preferences.milestoneChimeEnabled)
    val milestoneChimeEnabled: StateFlow<Boolean> = _milestoneChimeEnabled.asStateFlow()

    private val _isFocusMode = MutableStateFlow(preferences.isFocusMode)
    val isFocusMode: StateFlow<Boolean> = _isFocusMode.asStateFlow()

    private val _noorRippleEnabled = MutableStateFlow(preferences.noorRippleEnabled)
    val noorRippleEnabled: StateFlow<Boolean> = _noorRippleEnabled.asStateFlow()

    private val _beadPullSequence = MutableStateFlow(0)
    val beadPullSequence: StateFlow<Int> = _beadPullSequence.asStateFlow()

    private val _milestoneBanner = MutableStateFlow<MilestoneBanner?>(null)
    val milestoneBanner: StateFlow<MilestoneBanner?> = _milestoneBanner.asStateFlow()

    private var milestoneDismissJob: Job? = null
    private var lastCelebratedGoalDate: String? = null

    private val aiRepository by lazy { TasbihAiRepository() }

    val allAllahNames: List<AllahName> = AsmaUlHusnaRepository.allNames
    private val _nameOfTheDay = MutableStateFlow(AsmaUlHusnaRepository.nameOfTheDay())
    val nameOfTheDay: StateFlow<AllahName> = _nameOfTheDay.asStateFlow()

    private val _inspectedAllahName = MutableStateFlow(_nameOfTheDay.value)
    val inspectedAllahName: StateFlow<AllahName> = _inspectedAllahName.asStateFlow()

    private val _learnedAllahNames = MutableStateFlow(preferences.learnedAllahNames)
    val learnedAllahNames: StateFlow<Set<Int>> = _learnedAllahNames.asStateFlow()

    private val _nameCompanionState = MutableStateFlow<AiPanelState<DailyNameCompanion>>(AiPanelState.Idle)
    val nameCompanionState: StateFlow<AiPanelState<DailyNameCompanion>> = _nameCompanionState.asStateFlow()

    private val _playlistGeneratorState = MutableStateFlow<AiPanelState<GeneratedPlaylistDraft>>(AiPanelState.Idle)
    val playlistGeneratorState: StateFlow<AiPanelState<GeneratedPlaylistDraft>> = _playlistGeneratorState.asStateFlow()

    private val _scanDhikrState = MutableStateFlow<AiPanelState<ScannedDhikrDraft>>(AiPanelState.Idle)
    val scanDhikrState: StateFlow<AiPanelState<ScannedDhikrDraft>> = _scanDhikrState.asStateFlow()

    private val _reflectionState = MutableStateFlow<AiReflectionState>(AiReflectionState.Idle)
    val reflectionState: StateFlow<AiReflectionState> = _reflectionState.asStateFlow()

    private val _weeklyInsightState = MutableStateFlow<AiPanelState<WeeklySpiritualInsight>>(AiPanelState.Idle)
    val weeklyInsightState: StateFlow<AiPanelState<WeeklySpiritualInsight>> = _weeklyInsightState.asStateFlow()

    private var nameCompanionJob: Job? = null
    private var playlistGenJob: Job? = null
    private var scanJob: Job? = null
    private var reflectionJob: Job? = null
    private var insightJob: Job? = null

    // Reminders (persisted cleanly via TasbihPreferences)
    private val _reminders = MutableStateFlow(
        listOf(
            ReminderSetting(
                id = 4,
                title = "99 Names • Name of the Day",
                subtitle = "Today: ${_nameOfTheDay.value.transliteration} — ${_nameOfTheDay.value.meaning}",
                defaultHour = 8,
                defaultMinute = 0,
                isEnabled = preferences.isReminderEnabled(4, false),
                hour = preferences.getReminderHour(4, 8),
                minute = preferences.getReminderMinute(4, 0),
                isDailyAllahName = true
            ),
            ReminderSetting(
                id = 1,
                title = "Morning Adhkar",
                subtitle = "Start your morning with SubhanAllah & Alhamdulillah",
                defaultHour = 6,
                defaultMinute = 30,
                isEnabled = preferences.isReminderEnabled(1, true),
                hour = preferences.getReminderHour(1, 6),
                minute = preferences.getReminderMinute(1, 30)
            ),
            ReminderSetting(
                id = 2,
                title = "Evening Adhkar",
                subtitle = "Protect your evening with Astaghfirullah & Ayatul Kursi",
                defaultHour = 18,
                defaultMinute = 0,
                isEnabled = preferences.isReminderEnabled(2, true),
                hour = preferences.getReminderHour(2, 18),
                minute = preferences.getReminderMinute(2, 0)
            ),
            ReminderSetting(
                id = 3,
                title = "Sleep Adhkar",
                subtitle = "Recite Ayat al-Kursi, Three Quls & bedtime tasbih before sleep",
                defaultHour = 21,
                defaultMinute = 30,
                isEnabled = preferences.isReminderEnabled(3, false),
                hour = preferences.getReminderHour(3, 21),
                minute = preferences.getReminderMinute(3, 30)
            )
        )
    )
    val reminders: StateFlow<List<ReminderSetting>> = _reminders.asStateFlow()

    // Active Monthly Calendar Navigation
    private val _currentCalendarMonth = MutableStateFlow(Calendar.getInstance())
    val currentCalendarMonth: StateFlow<Calendar> = _currentCalendarMonth.asStateFlow()

    // Offline Prayer Times & Qibla Compass
    val compassSensorManager = CompassSensorManager(application.applicationContext)
    val azimuthDegrees: StateFlow<Float> = compassSensorManager.azimuthDegrees

    private val _selectedCity = MutableStateFlow(
        CityLocations.findCity(preferences.selectedCityName)
            ?: CityLocation(preferences.selectedCityName, preferences.selectedCityCountry, preferences.selectedLatitude, preferences.selectedLongitude)
    )
    val selectedCity: StateFlow<CityLocation> = _selectedCity.asStateFlow()

    private val _calculationMethod = MutableStateFlow(
        try {
            CalculationMethod.valueOf(preferences.selectedCalculationMethod)
        } catch (_: Exception) {
            CalculationMethod.UMM_AL_QURA
        }
    )
    val calculationMethod: StateFlow<CalculationMethod> = _calculationMethod.asStateFlow()

    private val _juristicMethod = MutableStateFlow(
        try {
            JuristicMethod.valueOf(preferences.selectedAsrJuristic)
        } catch (_: Exception) {
            JuristicMethod.STANDARD
        }
    )
    val juristicMethod: StateFlow<JuristicMethod> = _juristicMethod.asStateFlow()

    private val _prayerTimesResult = MutableStateFlow(
        PrayerCalculator.calculate(
            calendar = Calendar.getInstance(),
            latitude = preferences.selectedLatitude,
            longitude = preferences.selectedLongitude,
            method = try { CalculationMethod.valueOf(preferences.selectedCalculationMethod) } catch (_: Exception) { CalculationMethod.UMM_AL_QURA },
            juristic = try { JuristicMethod.valueOf(preferences.selectedAsrJuristic) } catch (_: Exception) { JuristicMethod.STANDARD }
        )
    )
    val prayerTimesResult: StateFlow<PrayerTimesResult> = _prayerTimesResult.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultAdhkarPopulated()
            // Restore previously selected Dhikr
            val savedId = preferences.selectedDhikrId
            allDhikrs.collect { list ->
                if (_selectedDhikr.value == null && list.isNotEmpty()) {
                    val matching = list.find { it.id == savedId } ?: list.first()
                    _selectedDhikr.value = matching
                    _targetCount.value = if (preferences.savedTargetCount > 0) preferences.savedTargetCount else matching.defaultTarget
                }
            }
        }
        viewModelScope.launch {
            todayTotal.collect { count ->
                preferences.widgetTodayCount = count
                try {
                    TasbihAppWidgetProvider.updateAllWidgets(application)
                } catch (_: Exception) {}
            }
        }
        viewModelScope.launch {
            streakInfo.collect { streak ->
                preferences.widgetStreakDays = streak.currentStreak
                try {
                    TasbihAppWidgetProvider.updateAllWidgets(application)
                } catch (_: Exception) {}
            }
        }
    }

    fun startPlaylist(playlist: DhikrPlaylist) {
        val steps = playlist.steps()
        if (steps.isEmpty()) return
        _activePlaylist.value = playlist
        _activePlaylistSteps.value = steps
        _activePlaylistStepIndex.value = 0
        _currentCount.value = 0
        _lapsCompleted.value = 0
        _targetCount.value = steps[0].targetCount

        val isSalah = playlist.id == 1L
        _isSalahSetMode.value = isSalah
        preferences.isSalahSetMode = isSalah
        if (isSalah) {
            _salahSetStage.value = SalahSetStage.SUBHANALLAH
        }
        applyPlaylistStepDhikr(steps[0])
    }

    private fun applyPlaylistStepDhikr(step: DhikrPlaylistStep) {
        val matching = allDhikrs.value.find { it.id == step.dhikrId }
            ?: DhikrItem(
                id = step.dhikrId,
                arabicText = step.arabicText,
                transliteration = step.transliteration,
                englishTranslation = step.englishTranslation,
                category = _activePlaylist.value?.name ?: "Playlist",
                defaultTarget = step.targetCount
            )
        _selectedDhikr.value = matching
    }

    fun exitPlaylistMode() {
        _activePlaylist.value = null
        _activePlaylistSteps.value = emptyList()
        _activePlaylistStepIndex.value = 0
        _isSalahSetMode.value = false
        preferences.isSalahSetMode = false
        _salahSetStage.value = SalahSetStage.SUBHANALLAH
        _currentCount.value = 0
        val savedId = preferences.selectedDhikrId
        val matching = allDhikrs.value.find { it.id == savedId } ?: allDhikrs.value.firstOrNull()
        _selectedDhikr.value = matching
        _targetCount.value = matching?.defaultTarget ?: 33
    }

    fun startSalahSetMode() {
        val salahPlaylist = allPlaylists.value.find { it.id == 1L } ?: DhikrPlaylist(
            id = 1L,
            name = "After-Salah Tasbih Set",
            subtitle = "Prophetic 100 Praises Chain • Sunnah",
            isBuiltIn = true,
            orderIndex = 1,
            stepsJson = DhikrPlaylistSerializer.stepsToJson(
                SalahSetStage.entries.map {
                    DhikrPlaylistStep(
                        dhikrId = when (it) {
                            SalahSetStage.SUBHANALLAH -> 1L
                            SalahSetStage.ALHAMDULILLAH -> 2L
                            SalahSetStage.ALLAHU_AKBAR -> 3L
                            SalahSetStage.TAHLIL_SEAL -> 5L
                        },
                        arabicText = it.arabicText,
                        transliteration = it.transliteration,
                        englishTranslation = it.translation,
                        targetCount = it.target
                    )
                }
            )
        )
        startPlaylist(salahPlaylist)
    }

    fun exitSalahSetMode() {
        exitPlaylistMode()
    }

    fun selectDhikr(dhikr: DhikrItem) {
        _activePlaylist.value = null
        _activePlaylistSteps.value = emptyList()
        _activePlaylistStepIndex.value = 0
        _isSalahSetMode.value = false
        preferences.isSalahSetMode = false
        _selectedDhikr.value = dhikr
        _targetCount.value = dhikr.defaultTarget
        _currentCount.value = 0
        _lapsCompleted.value = 0
        preferences.selectedDhikrId = dhikr.id
        preferences.savedTargetCount = dhikr.defaultTarget
    }

    fun selectNextDhikr() {
        val playlistSteps = _activePlaylistSteps.value
        if (_activePlaylist.value != null && playlistSteps.isNotEmpty()) {
            val nextIdx = _activePlaylistStepIndex.value + 1
            if (nextIdx < playlistSteps.size) {
                _activePlaylistStepIndex.value = nextIdx
                _currentCount.value = 0
                _targetCount.value = playlistSteps[nextIdx].targetCount
                if (_isSalahSetMode.value && nextIdx in SalahSetStage.entries.indices) {
                    _salahSetStage.value = SalahSetStage.entries[nextIdx]
                }
                applyPlaylistStepDhikr(playlistSteps[nextIdx])
            } else {
                exitPlaylistMode()
            }
            return
        }
        val list = allDhikrs.value
        if (list.isEmpty()) return
        val currentId = _selectedDhikr.value?.id
        val currentIndex = list.indexOfFirst { it.id == currentId }
        val nextIndex = if (currentIndex >= 0 && currentIndex < list.size - 1) currentIndex + 1 else 0
        selectDhikr(list[nextIndex])
    }

    fun selectPreviousDhikr() {
        val playlistSteps = _activePlaylistSteps.value
        if (_activePlaylist.value != null && playlistSteps.isNotEmpty()) {
            val prevIdx = _activePlaylistStepIndex.value - 1
            if (prevIdx >= 0) {
                _activePlaylistStepIndex.value = prevIdx
                _currentCount.value = 0
                _targetCount.value = playlistSteps[prevIdx].targetCount
                if (_isSalahSetMode.value && prevIdx in SalahSetStage.entries.indices) {
                    _salahSetStage.value = SalahSetStage.entries[prevIdx]
                }
                applyPlaylistStepDhikr(playlistSteps[prevIdx])
            }
            return
        }
        val list = allDhikrs.value
        if (list.isEmpty()) return
        val currentId = _selectedDhikr.value?.id
        val currentIndex = list.indexOfFirst { it.id == currentId }
        val prevIndex = if (currentIndex > 0) currentIndex - 1 else list.size - 1
        selectDhikr(list[prevIndex])
    }

    private fun emitMilestoneBanner(title: String, subtitle: String, isMajor: Boolean = false) {
        milestoneDismissJob?.cancel()
        val id = System.currentTimeMillis()
        _milestoneBanner.value = MilestoneBanner(
            id = id,
            title = title,
            subtitle = subtitle,
            isMajor = isMajor
        )
        milestoneDismissJob = viewModelScope.launch {
            delay(2700)
            if (_milestoneBanner.value?.id == id) {
                _milestoneBanner.value = null
            }
        }
    }

    private fun checkDailyGoalThreshold(): Boolean {
        val goal = _dailyGoalTarget.value
        val today = repository.getTodayDateString()
        val currentToday = todayTotal.value
        if (goal > 0 && currentToday < goal && currentToday + 1 >= goal && lastCelebratedGoalDate != today) {
            lastCelebratedGoalDate = today
            if (_milestoneChimeEnabled.value) {
                audioHapticManager.playMilestoneChime()
            }
            audioHapticManager.triggerTargetReachedHaptic()
            emitMilestoneBanner(
                title = "Daily Goal Reached ($goal/$goal)",
                subtitle = "MashaAllah! Consistent daily remembrance illuminates the heart.",
                isMajor = true
            )
            return true
        }
        return false
    }

    fun onBeadPulled() {
        _beadPullSequence.value = _beadPullSequence.value + 1

        val activePl = _activePlaylist.value
        val playlistSteps = _activePlaylistSteps.value
        if (activePl != null && playlistSteps.isNotEmpty()) {
            audioHapticManager.playBeadSound(_soundType.value)
            audioHapticManager.triggerBeadHaptic(_hapticIntensity.value)

            val stepIdx = _activePlaylistStepIndex.value.coerceIn(0, playlistSteps.lastIndex)
            val step = playlistSteps[stepIdx]
            val dhikrToRecord = allDhikrs.value.find { it.id == step.dhikrId }
                ?: DhikrItem(
                    id = step.dhikrId,
                    arabicText = step.arabicText,
                    transliteration = step.transliteration,
                    englishTranslation = step.englishTranslation,
                    category = activePl.name,
                    defaultTarget = step.targetCount
                )

            val goalReachedNow = checkDailyGoalThreshold()
            viewModelScope.launch {
                repository.recordDhikrCount(dhikrToRecord, 1)
            }

            val newCount = _currentCount.value + 1
            if (newCount >= step.targetCount) {
                audioHapticManager.triggerTargetReachedHaptic()
                if (stepIdx < playlistSteps.lastIndex) {
                    val nextIdx = stepIdx + 1
                    val nextStep = playlistSteps[nextIdx]
                    _activePlaylistStepIndex.value = nextIdx
                    _currentCount.value = 0
                    _targetCount.value = nextStep.targetCount
                    if (_isSalahSetMode.value && nextIdx in SalahSetStage.entries.indices) {
                        _salahSetStage.value = SalahSetStage.entries[nextIdx]
                    }
                    applyPlaylistStepDhikr(nextStep)
                    if (!goalReachedNow) {
                        if (_milestoneChimeEnabled.value) audioHapticManager.playLapChime()
                        emitMilestoneBanner(
                            title = "Step ${stepIdx + 1} Complete",
                            subtitle = "Continuing to ${nextStep.transliteration} (${nextStep.targetCount}×)"
                        )
                    }
                } else {
                    _lapsCompleted.value += 1
                    _activePlaylistStepIndex.value = 0
                    val firstStep = playlistSteps[0]
                    _currentCount.value = 0
                    _targetCount.value = firstStep.targetCount
                    if (_isSalahSetMode.value) {
                        _salahSetStage.value = SalahSetStage.SUBHANALLAH
                    }
                    applyPlaylistStepDhikr(firstStep)
                    if (!goalReachedNow) {
                        if (_milestoneChimeEnabled.value) audioHapticManager.playMilestoneChime()
                        emitMilestoneBanner(
                            title = "${activePl.name} Complete!",
                            subtitle = "TaqabbalAllah • ${activePl.totalCount()} praises recorded",
                            isMajor = true
                        )
                    }
                }
            } else {
                _currentCount.value = newCount
            }
            return
        }

        val dhikr = _selectedDhikr.value ?: allDhikrs.value.firstOrNull() ?: return
        if (_selectedDhikr.value == null) {
            _selectedDhikr.value = dhikr
            _targetCount.value = dhikr.defaultTarget
        }

        // Play feedback
        audioHapticManager.playBeadSound(_soundType.value)
        audioHapticManager.triggerBeadHaptic(_hapticIntensity.value)

        val goalReachedNow = checkDailyGoalThreshold()
        val newCount = _currentCount.value + 1
        val target = _targetCount.value

        if (target > 0 && newCount >= target) {
            _currentCount.value = 0
            _lapsCompleted.value += 1
            audioHapticManager.triggerTargetReachedHaptic()
            if (!goalReachedNow) {
                if (_milestoneChimeEnabled.value) audioHapticManager.playLapChime()
                emitMilestoneBanner(
                    title = "Lap ${_lapsCompleted.value} Complete • MashaAllah",
                    subtitle = "$target ${dhikr.transliteration} finished"
                )
            }
        } else {
            _currentCount.value = newCount
        }

        // Record in database
        viewModelScope.launch {
            repository.recordDhikrCount(dhikr, 1)
        }
    }

    fun undoLastBead() {
        val activePl = _activePlaylist.value
        val playlistSteps = _activePlaylistSteps.value
        if (activePl != null && playlistSteps.isNotEmpty()) {
            if (_currentCount.value > 0) {
                _currentCount.value -= 1
            } else {
                val curIdx = _activePlaylistStepIndex.value
                if (curIdx > 0) {
                    val prevIdx = curIdx - 1
                    val prevStep = playlistSteps[prevIdx]
                    _activePlaylistStepIndex.value = prevIdx
                    _currentCount.value = (prevStep.targetCount - 1).coerceAtLeast(0)
                    _targetCount.value = prevStep.targetCount
                    if (_isSalahSetMode.value && prevIdx in SalahSetStage.entries.indices) {
                        _salahSetStage.value = SalahSetStage.entries[prevIdx]
                    }
                    applyPlaylistStepDhikr(prevStep)
                } else if (_lapsCompleted.value > 0) {
                    val lastIdx = playlistSteps.lastIndex
                    val lastStep = playlistSteps[lastIdx]
                    _lapsCompleted.value -= 1
                    _activePlaylistStepIndex.value = lastIdx
                    _currentCount.value = (lastStep.targetCount - 1).coerceAtLeast(0)
                    _targetCount.value = lastStep.targetCount
                    if (_isSalahSetMode.value && lastIdx in SalahSetStage.entries.indices) {
                        _salahSetStage.value = SalahSetStage.entries[lastIdx]
                    }
                    applyPlaylistStepDhikr(lastStep)
                }
            }
            return
        }

        if (_currentCount.value > 0) {
            _currentCount.value -= 1
        } else if (_lapsCompleted.value > 0 && _targetCount.value > 0) {
            _lapsCompleted.value -= 1
            _currentCount.value = _targetCount.value - 1
        }
    }

    fun resetCounter() {
        val playlistSteps = _activePlaylistSteps.value
        if (_activePlaylist.value != null && playlistSteps.isNotEmpty()) {
            _activePlaylistStepIndex.value = 0
            _currentCount.value = 0
            _targetCount.value = playlistSteps[0].targetCount
            if (_isSalahSetMode.value) {
                _salahSetStage.value = SalahSetStage.SUBHANALLAH
            }
            applyPlaylistStepDhikr(playlistSteps[0])
        } else {
            _currentCount.value = 0
        }
        _lapsCompleted.value = 0
    }

    fun setTargetCount(target: Int) {
        _targetCount.value = target
        _currentCount.value = 0
        preferences.savedTargetCount = target
    }

    fun setDailyGoalTarget(goal: Int) {
        val sanitized = goal.coerceIn(10, 10000)
        _dailyGoalTarget.value = sanitized
        preferences.dailyGoalTarget = sanitized
    }

    fun setMilestoneChimeEnabled(enabled: Boolean) {
        _milestoneChimeEnabled.value = enabled
        preferences.milestoneChimeEnabled = enabled
        if (enabled) {
            audioHapticManager.playLapChime()
        }
    }

    fun setFocusMode(enabled: Boolean) {
        _isFocusMode.value = enabled
        preferences.isFocusMode = enabled
    }

    fun setNoorRippleEnabled(enabled: Boolean) {
        _noorRippleEnabled.value = enabled
        preferences.noorRippleEnabled = enabled
    }

    fun createCustomPlaylist(
        name: String,
        subtitle: String,
        steps: List<DhikrPlaylistStep>
    ) {
        if (name.isBlank() || steps.isEmpty()) return
        viewModelScope.launch {
            val totalBeads = steps.sumOf { it.targetCount.coerceAtLeast(1) }
            val resolvedSubtitle = subtitle.ifBlank {
                "${steps.size} steps • $totalBeads beads"
            }
            val playlist = DhikrPlaylist(
                name = name.trim(),
                subtitle = resolvedSubtitle,
                stepsJson = DhikrPlaylistSerializer.stepsToJson(steps),
                isBuiltIn = false,
                orderIndex = (allPlaylists.value.maxOfOrNull { it.orderIndex } ?: 3) + 1
            )
            repository.savePlaylist(playlist)
        }
    }

    fun deletePlaylist(playlist: DhikrPlaylist) {
        viewModelScope.launch {
            if (_activePlaylist.value?.id == playlist.id) {
                exitPlaylistMode()
            }
            repository.deletePlaylist(playlist)
        }
    }

    fun setNightMode(enabled: Boolean) {
        val nextTheme = if (enabled) preferences.lastDarkTheme else preferences.lastLightTheme
        setThemeStyle(nextTheme)
    }

    fun setThemeStyle(style: AppThemeStyle) {
        _appThemeStyle.value = style
        _isNightMode.value = style.isDark
        preferences.appThemeStyle = style
    }

    fun setBeadMaterial(material: BeadMaterial) {
        _beadMaterial.value = material
        preferences.beadMaterial = material
    }

    fun setBeadDesign(design: BeadDesign) {
        _beadDesign.value = design
        preferences.beadDesign = design
    }

    fun setSoundType(type: SoundEffectType) {
        _soundType.value = type
        preferences.soundType = type
        if (type != SoundEffectType.MUTE) {
            audioHapticManager.playBeadSound(type)
        }
    }

    fun setHapticIntensity(intensity: HapticIntensity) {
        _hapticIntensity.value = intensity
        preferences.hapticIntensity = intensity
        audioHapticManager.triggerBeadHaptic(intensity)
    }

    fun setBeadTension(tension: BeadTension) {
        _beadTension.value = tension
        preferences.beadTension = tension
    }

    fun setSingleBeadLock(enabled: Boolean) {
        _singleBeadLock.value = enabled
        preferences.singleBeadLock = enabled
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        _keepScreenAwake.value = enabled
        preferences.keepScreenAwake = enabled
    }

    fun addCustomDhikr(
        arabic: String,
        transliteration: String,
        translation: String,
        target: Int,
        category: String
    ) {
        viewModelScope.launch {
            val newItem = DhikrItem(
                arabicText = arabic.ifBlank { transliteration },
                transliteration = transliteration,
                englishTranslation = translation,
                category = category.ifBlank { "Custom" },
                defaultTarget = if (target > 0) target else 33,
                isCustom = true
            )
            repository.addCustomDhikr(newItem)
        }
    }

    fun deleteDhikr(item: DhikrItem) {
        viewModelScope.launch {
            repository.deleteDhikr(item)
            if (_selectedDhikr.value?.id == item.id) {
                _selectedDhikr.value = allDhikrs.value.firstOrNull { it.id != item.id }
            }
        }
    }

    fun toggleReminder(reminderId: Int, isEnabled: Boolean) {
        preferences.setReminderEnabled(reminderId, isEnabled)
        val updated = _reminders.value.map {
            if (it.id == reminderId) it.copy(isEnabled = isEnabled) else it
        }
        _reminders.value = updated
        val reminder = updated.find { it.id == reminderId } ?: return
        if (isEnabled) {
            reminderManager.scheduleReminder(reminder)
        } else {
            reminderManager.cancelReminder(reminderId)
        }
    }

    fun updateReminderTime(reminderId: Int, hour: Int, minute: Int) {
        preferences.setReminderTime(reminderId, hour, minute)
        val updated = _reminders.value.map {
            if (it.id == reminderId) it.copy(hour = hour, minute = minute) else it
        }
        _reminders.value = updated
        val reminder = updated.find { it.id == reminderId } ?: return
        if (reminder.isEnabled) {
            reminderManager.scheduleReminder(reminder)
        }
    }

    // =========================================================================
    // Gemini 4 Hydrogen AI Features & 99 Names of Allah Daily Companion
    // =========================================================================

    fun inspectAllahName(name: AllahName) {
        if (_inspectedAllahName.value.number != name.number) {
            _inspectedAllahName.value = name
            _nameCompanionState.value = AiPanelState.Idle
        }
    }

    fun loadDailyNameCompanion(
        name: AllahName = _inspectedAllahName.value,
        forceRefresh: Boolean = false
    ) {
        val current = _nameCompanionState.value
        if (!forceRefresh && current is AiPanelState.Success && current.data.nameNumber == name.number) {
            return
        }
        nameCompanionJob?.cancel()
        nameCompanionJob = viewModelScope.launch {
            _inspectedAllahName.value = name
            _nameCompanionState.value = AiPanelState.Loading
            try {
                val result = aiRepository.generateDailyNameCompanion(name)
                _nameCompanionState.value = AiPanelState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_AI_TAG, "Name companion timed out", e)
                _nameCompanionState.value = AiPanelState.Error(
                    "Connection timed out while fetching deeper reflection. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_AI_TAG, "Failed to generate Name of the Day companion", e)
                _nameCompanionState.value = AiPanelState.Error(
                    e.localizedMessage ?: "Unable to connect to Gemini AI right now."
                )
            }
        }
    }

    fun reciteAllahNameOnBeads(
        name: AllahName,
        customArabic: String? = null,
        customTranslit: String? = null,
        customMeaning: String? = null,
        customCount: Int? = null
    ) {
        val base = name.toDhikrItem()
        val item = base.copy(
            arabicText = customArabic?.takeIf { it.isNotBlank() } ?: base.arabicText,
            transliteration = customTranslit?.takeIf { it.isNotBlank() } ?: base.transliteration,
            englishTranslation = customMeaning?.takeIf { it.isNotBlank() } ?: base.englishTranslation,
            defaultTarget = customCount?.takeIf { it > 0 } ?: base.defaultTarget
        )
        markAllahNameStudied(name.number)
        selectDhikr(item)
    }

    fun reciteAllahNameDuaOnBeads(
        name: AllahName,
        customArabic: String? = null,
        customTranslit: String? = null,
        customMeaning: String? = null,
        customSource: String? = null,
        customCount: Int? = null
    ) {
        val base = name.duaToDhikrItem()
        val item = base.copy(
            arabicText = customArabic?.takeIf { it.isNotBlank() } ?: base.arabicText,
            transliteration = customTranslit?.takeIf { it.isNotBlank() } ?: base.transliteration,
            englishTranslation = customMeaning?.takeIf { it.isNotBlank() } ?: base.englishTranslation,
            reference = customSource?.takeIf { it.isNotBlank() } ?: base.reference,
            defaultTarget = customCount?.takeIf { it > 0 } ?: base.defaultTarget
        )
        markAllahNameStudied(name.number)
        selectDhikr(item)
    }

    fun toggleAllahNameStudied(nameNumber: Int) {
        val current = _learnedAllahNames.value
        val updated = if (nameNumber in current) current - nameNumber else current + nameNumber
        _learnedAllahNames.value = updated
        preferences.learnedAllahNames = updated
    }

    fun markAllahNameStudied(nameNumber: Int) {
        val current = _learnedAllahNames.value
        if (nameNumber !in current) {
            val updated = current + nameNumber
            _learnedAllahNames.value = updated
            preferences.learnedAllahNames = updated
        }
    }

    fun generateGuidedPlaylist(intention: String) {
        if (intention.isBlank()) return
        playlistGenJob?.cancel()
        playlistGenJob = viewModelScope.launch {
            _playlistGeneratorState.value = AiPanelState.Loading
            try {
                val draft = aiRepository.generateGuidedPlaylist(intention.trim())
                if (draft.steps.isEmpty()) {
                    _playlistGeneratorState.value = AiPanelState.Error("No steps returned for this intention. Try rephrasing.")
                } else {
                    _playlistGeneratorState.value = AiPanelState.Success(draft)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_AI_TAG, "Playlist generation timed out", e)
                _playlistGeneratorState.value = AiPanelState.Error("Request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_AI_TAG, "Playlist generation failed", e)
                _playlistGeneratorState.value = AiPanelState.Error(
                    e.localizedMessage ?: "Failed to build playlist right now."
                )
            }
        }
    }

    fun clearPlaylistGeneratorState() {
        playlistGenJob?.cancel()
        _playlistGeneratorState.value = AiPanelState.Idle
    }

    fun launchGeneratedPlaylist(draft: GeneratedPlaylistDraft, saveToLibrary: Boolean) {
        viewModelScope.launch {
            val playlist = DhikrPlaylist(
                id = if (saveToLibrary) 0L else 9500L,
                name = draft.title,
                subtitle = draft.subtitle,
                stepsJson = DhikrPlaylistSerializer.stepsToJson(draft.steps),
                isBuiltIn = false,
                orderIndex = (allPlaylists.value.maxOfOrNull { it.orderIndex } ?: 4) + 1
            )
            val finalPlaylist = if (saveToLibrary) {
                val newId = repository.savePlaylist(playlist)
                playlist.copy(id = newId)
            } else {
                playlist
            }
            startPlaylist(finalPlaylist)
        }
    }

    fun scanDhikrFromUri(uri: Uri) {
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            _scanDhikrState.value = AiPanelState.Loading
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    decodeScaledBitmap(uri, maxDimension = 1024)
                }
                if (bitmap == null) {
                    _scanDhikrState.value = AiPanelState.Error("Could not decode the selected image.")
                    return@launch
                }
                val draft = aiRepository.extractDhikrFromImage(bitmap)
                _scanDhikrState.value = AiPanelState.Success(draft)
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_AI_TAG, "Image scan timed out", e)
                _scanDhikrState.value = AiPanelState.Error("Image scan timed out. Please try a clearer or smaller image.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_AI_TAG, "Photo-to-Dhikr scan failed", e)
                _scanDhikrState.value = AiPanelState.Error(
                    e.localizedMessage ?: "Failed to read dhikr from photo."
                )
            }
        }
    }

    private fun decodeScaledBitmap(uri: Uri, maxDimension: Int): Bitmap? {
        val resolver = getApplication<Application>().contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDimension || bounds.outHeight / sampleSize > maxDimension) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }

    fun clearScanDhikrState() {
        scanJob?.cancel()
        _scanDhikrState.value = AiPanelState.Idle
    }

    fun saveScannedDhikr(draft: ScannedDhikrDraft, startReciting: Boolean) {
        viewModelScope.launch {
            val item = DhikrItem(
                arabicText = draft.arabicText.ifBlank { draft.transliteration },
                transliteration = draft.transliteration,
                englishTranslation = draft.englishTranslation,
                category = draft.category.ifBlank { "Custom" },
                defaultTarget = draft.suggestedTarget.coerceIn(1, 1000),
                virtues = draft.sourceNote,
                reference = "Scanned to Library",
                isCustom = true
            )
            val id = repository.addCustomDhikr(item)
            if (startReciting) {
                selectDhikr(item.copy(id = id))
            }
        }
    }

    fun reflectOnDhikr(
        title: String,
        arabic: String,
        translation: String,
        reference: String = ""
    ) {
        reflectionJob?.cancel()
        reflectionJob = viewModelScope.launch {
            _reflectionState.value = AiReflectionState.Loading
            try {
                val full = aiRepository.streamDhikrReflection(
                    title = title,
                    arabic = arabic,
                    translation = translation,
                    reference = reference,
                    onChunk = { accumulated ->
                        if (accumulated.isNotBlank()) {
                            _reflectionState.value = AiReflectionState.Streaming(accumulated)
                        }
                    }
                )
                if (full.isNotBlank()) {
                    _reflectionState.value = AiReflectionState.Success(full)
                } else {
                    _reflectionState.value = AiReflectionState.Error("No reflection returned. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_AI_TAG, "Reflection timed out", e)
                _reflectionState.value = AiReflectionState.Error("Reflection timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_AI_TAG, "Reflection failed", e)
                _reflectionState.value = AiReflectionState.Error(
                    e.localizedMessage ?: "Unable to load reflection right now."
                )
            }
        }
    }

    fun clearReflection() {
        reflectionJob?.cancel()
        _reflectionState.value = AiReflectionState.Idle
    }

    fun generateWeeklyInsight() {
        insightJob?.cancel()
        insightJob = viewModelScope.launch {
            _weeklyInsightState.value = AiPanelState.Loading
            try {
                val stats7 = dailyTotals.value.takeLast(7).joinToString(", ") { "${it.dateString}: ${it.totalCount}" }
                    .ifBlank { "No logged days in the last 7 days yet" }
                val topDhikrs = typeStats.value.take(4).joinToString(", ") { "${it.dhikrTitle} (${it.totalCount})" }
                    .ifBlank { "None recorded yet" }
                val insight = aiRepository.generateWeeklyInsight(
                    todayTotal = todayTotal.value,
                    dailyGoal = dailyGoalTarget.value,
                    currentStreak = streakInfo.value.currentStreak,
                    longestStreak = streakInfo.value.longestStreak,
                    lifetimeTotal = lifetimeTotal.value,
                    recentSevenDaysSummary = stats7,
                    topDhikrsSummary = topDhikrs
                )
                _weeklyInsightState.value = AiPanelState.Success(insight)
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_AI_TAG, "Weekly insight timed out", e)
                _weeklyInsightState.value = AiPanelState.Error("Insight generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_AI_TAG, "Weekly insight failed", e)
                _weeklyInsightState.value = AiPanelState.Error(
                    e.localizedMessage ?: "Failed to generate weekly reflection."
                )
            }
        }
    }

    fun changeCalendarMonth(monthDelta: Int) {
        val newCal = Calendar.getInstance().apply {
            time = _currentCalendarMonth.value.time
            add(Calendar.MONTH, monthDelta)
        }
        _currentCalendarMonth.value = newCal
    }

    fun getMonthDays(dailyStats: List<DhikrDailyStat>, calMonth: Calendar): List<MonthDayStat> {
        val statMap = dailyStats.associate { it.dateString to it.totalCount }
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdf.format(Calendar.getInstance().time)

        val cal = Calendar.getInstance().apply {
            time = calMonth.time
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val now = Calendar.getInstance()

        val list = mutableListOf<MonthDayStat>()
        for (day in 1..daysInMonth) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val dateStr = sdf.format(cal.time)
            val count = statMap[dateStr] ?: 0
            val isToday = dateStr == todayStr
            val isFuture = cal.after(now) && !isToday

            list.add(
                MonthDayStat(
                    dayOfMonth = day,
                    dateString = dateStr,
                    count = count,
                    isToday = isToday,
                    isFuture = isFuture
                )
            )
        }
        return list
    }

    // Prayer Times & Qibla Actions
    fun setCity(city: CityLocation) {
        _selectedCity.value = city
        preferences.selectedCityName = city.name
        preferences.selectedCityCountry = city.country
        preferences.selectedLatitude = city.latitude
        preferences.selectedLongitude = city.longitude
        refreshPrayerTimes()
    }

    fun setCalculationMethod(method: CalculationMethod) {
        _calculationMethod.value = method
        preferences.selectedCalculationMethod = method.name
        refreshPrayerTimes()
    }

    fun setJuristicMethod(juristic: JuristicMethod) {
        _juristicMethod.value = juristic
        preferences.selectedAsrJuristic = juristic.name
        refreshPrayerTimes()
    }

    fun refreshPrayerTimes() {
        val result = PrayerCalculator.calculate(
            calendar = Calendar.getInstance(),
            latitude = _selectedCity.value.latitude,
            longitude = _selectedCity.value.longitude,
            method = _calculationMethod.value,
            juristic = _juristicMethod.value
        )
        _prayerTimesResult.value = result
        compassSensorManager.setQiblaBearing(result.qiblaBearing)
    }

    // Backup & Data Export / Restore
    fun exportBackupJson(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val dhikrs = repository.getAllDhikrsSnapshot().filter { it.isCustom }
            val logs = repository.getAllLogsSnapshot()
            val playlists = repository.getCustomPlaylistsSnapshot()
            val json = BackupManager.createBackupJson(dhikrs, logs, playlists)
            onResult(json)
        }
    }

    fun exportHistoryCsv(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val logs = repository.getAllLogsSnapshot()
            val csv = BackupManager.createHistoryCsv(logs)
            onResult(csv)
        }
    }

    fun restoreBackupJson(jsonString: String, onComplete: (RestoreResult) -> Unit) {
        viewModelScope.launch {
            val result = BackupManager.parseBackupJson(jsonString)
            if (result.success) {
                repository.restoreData(
                    items = result.restoredDhikrs,
                    logs = result.restoredLogs,
                    playlists = result.restoredPlaylists
                )
            }
            onComplete(result)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioHapticManager.destroy()
        compassSensorManager.stopListening()
    }
}
