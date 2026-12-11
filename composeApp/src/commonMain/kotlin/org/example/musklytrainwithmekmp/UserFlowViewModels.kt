package org.example.musklytrainwithmekmp

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlin.random.Random

data class OnboardingForm(
    val age: String = "",
    val experience: String = "Beginner",
    val bodyWeight: String = "",
    val purpose: String = "Full Body Fitness",
    val petName: String = "Musk",
)

enum class AppStage { Loading, Onboarding, RoutineSelection, Main }
enum class WorkoutSessionStatus { Idle, Active, Completed }

data class HomeState(
    val petName: String = "Musk",
    val xp: Int = 0,
    val xpProgress: Float = 0f,
    val routine: ActiveRoutine? = null,
    val selectedDayIndex: Int = 0,
    val sessionStatus: WorkoutSessionStatus = WorkoutSessionStatus.Idle,
    val currentExerciseIndex: Int = 0,
    val currentSet: Int = 1,
    val progress: Float = 0f,
)

class HomeViewModel(private val repository: UserDataRepository? = null) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()
    val sessionXpReward = 50

    init {
        repository?.let { store ->
            scope.launch {
                store.userData.collect { data ->
                    val nextRoutine = data?.rutinaActiva
                    val routineChanged = _state.value.routine?.nombre != nextRoutine?.nombre
                    _state.value = _state.value.copy(
                        petName = data?.perfil?.nombreMascota?.trim().orEmpty().ifBlank { "Musk" },
                        xp = data?.xp ?: 0,
                        xpProgress = ((data?.xp ?: 0) % XP_PER_LEVEL).toFloat() / XP_PER_LEVEL,
                        routine = nextRoutine,
                        selectedDayIndex = if (routineChanged) 0 else _state.value.selectedDayIndex
                            .coerceIn(0, ((nextRoutine?.dias?.size ?: 1) - 1).coerceAtLeast(0)),
                        sessionStatus = if (routineChanged) WorkoutSessionStatus.Idle else _state.value.sessionStatus,
                        currentExerciseIndex = if (routineChanged) 0 else _state.value.currentExerciseIndex,
                        currentSet = if (routineChanged) 1 else _state.value.currentSet,
                        progress = if (routineChanged) 0f else _state.value.progress,
                    )
                }
            }
        }
    }

    fun selectDay(index: Int) {
        val current = _state.value
        val routine = current.routine ?: return
        if (current.sessionStatus != WorkoutSessionStatus.Idle || index !in routine.dias.indices) return
        _state.value = current.copy(selectedDayIndex = index)
    }

    fun startWorkout() {
        val current = _state.value
        val day = current.routine?.dias?.getOrNull(current.selectedDayIndex) ?: return
        if (day.ejercicios.isEmpty()) return
        _state.value = current.copy(
            sessionStatus = WorkoutSessionStatus.Active,
            currentExerciseIndex = 0,
            currentSet = 1,
            progress = 0f,
        )
    }

    fun completeSet() {
        val current = _state.value
        if (current.sessionStatus != WorkoutSessionStatus.Active) return
        val day = current.routine?.dias?.getOrNull(current.selectedDayIndex) ?: return
        val exercise = day.ejercicios.getOrNull(current.currentExerciseIndex) ?: return
        val totalSets = day.ejercicios.sumOf { it.series.coerceAtLeast(1) }
        val completedSets = day.ejercicios.take(current.currentExerciseIndex).sumOf { it.series.coerceAtLeast(1) } + current.currentSet

        if (current.currentSet < exercise.series) {
            _state.value = current.copy(currentSet = current.currentSet + 1, progress = completedSets.toFloat() / totalSets)
        } else if (current.currentExerciseIndex < day.ejercicios.lastIndex) {
            _state.value = current.copy(
                currentExerciseIndex = current.currentExerciseIndex + 1,
                currentSet = 1,
                progress = completedSets.toFloat() / totalSets,
            )
        } else {
            _state.value = current.copy(
                sessionStatus = WorkoutSessionStatus.Completed,
                progress = 1f,
                xp = current.xp + sessionXpReward,
                xpProgress = ((current.xp + sessionXpReward) % XP_PER_LEVEL).toFloat() / XP_PER_LEVEL,
            )
            scope.launch { repository?.addXp(sessionXpReward) }
        }
    }

    fun cancelWorkout() = resetWorkout()
    fun finishWorkout() = resetWorkout()

    private fun resetWorkout() {
        _state.value = _state.value.copy(
            sessionStatus = WorkoutSessionStatus.Idle,
            currentExerciseIndex = 0,
            currentSet = 1,
            progress = 0f,
        )
    }

    companion object { private const val XP_PER_LEVEL = 500 }
}

class AppViewModel(private val repository: UserDataRepository) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _stage = MutableStateFlow(AppStage.Loading)
    val stage: StateFlow<AppStage> = _stage.asStateFlow()
    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    fun initialize() {
        if (_stage.value != AppStage.Loading) return
        scope.launch {
            val data = repository.load()
            _profile.value = data?.perfil
            _stage.value = if (data?.perfil != null) AppStage.Main else AppStage.Onboarding
        }
    }

    fun onboardingCompleted(profile: UserProfile) {
        _profile.value = profile
        _stage.value = AppStage.RoutineSelection
    }

    fun routineSelected() {
        if (repository.userData.value != null) _stage.value = AppStage.Main
    }
}

class OnboardingViewModel {
    private val _form = MutableStateFlow(OnboardingForm())
    val form: StateFlow<OnboardingForm> = _form.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun updateAge(value: String) { _form.value = _form.value.copy(age = value.filter(Char::isDigit)) }
    fun updateExperience(value: String) { _form.value = _form.value.copy(experience = value) }
    fun updateWeight(value: String) {
        if (value.all { it.isDigit() || it == '.' || it == ',' }) _form.value = _form.value.copy(bodyWeight = value.replace(',', '.'))
    }
    fun updatePurpose(value: String) { _form.value = _form.value.copy(purpose = value) }
    fun updatePetName(value: String) { _form.value = _form.value.copy(petName = value) }

    fun createProfile(): UserProfile? {
        val current = _form.value
        val age = current.age.toIntOrNull()
        val weight = current.bodyWeight.toDoubleOrNull()
        if (age == null || age !in 1..120) {
            _error.value = "Enter a valid age."
            return null
        }
        if (weight == null || weight <= 0.0) {
            _error.value = "Enter a valid body weight."
            return null
        }
        if (current.experience !in UserDataRepository.EXPERIENCES || current.purpose !in UserDataRepository.PURPOSES) {
            _error.value = "Choose a training experience level and gym goal."
            return null
        }
        _error.value = null
        return UserProfile(
            edad = age,
            experiencia = current.experience,
            pesoCorporal = weight,
            proposito = current.purpose,
            nombreMascota = current.petName.trim().ifBlank { "Musk" },
        )
    }
}

class RoutineSelectionViewModel(private val repository: UserDataRepository, val profile: UserProfile) {
    val routines = RoutineCatalog.routines
    val recommendedRoutines = listOf(RoutineCatalog.recommended(profile))
    val otherRoutines = routines.filterNot { candidate -> recommendedRoutines.any { it.id == candidate.id } }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    private val _completed = MutableStateFlow(false)
    val completed: StateFlow<Boolean> = _completed.asStateFlow()

    fun chooseRoutine(id: String) {
        val template = routines.firstOrNull { it.id == id } ?: return
        if (_saving.value) return
        _saving.value = true
        _error.value = null
        scope.launch {
            runCatching {
                repository.save(UserData(profile, RoutineCatalog.create(template, profile.experiencia)))
            }.onSuccess { _completed.value = true }
                .onFailure { _error.value = "Could not save user_data.json: ${it.message.orEmpty()}" }
            _saving.value = false
        }
    }
}

class TrainViewModel(private val repository: UserDataRepository) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _routine = MutableStateFlow<ActiveRoutine?>(null)
    val routine: StateFlow<ActiveRoutine?> = _routine.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    val exerciseCatalog: List<String> = RoutineCatalog.exerciseNames
    val recommendedRoutines: List<RoutineTemplate>
        get() = repository.userData.value?.perfil?.let { listOf(RoutineCatalog.recommended(it)) }.orEmpty()
    val otherRoutines: List<RoutineTemplate>
        get() = RoutineCatalog.routines.filterNot { candidate -> recommendedRoutines.any { it.id == candidate.id } }
    private val _switchingRoutine = MutableStateFlow(false)
    val switchingRoutine: StateFlow<Boolean> = _switchingRoutine.asStateFlow()
    private val _routineSwitchVersion = MutableStateFlow(0)
    val routineSwitchVersion: StateFlow<Int> = _routineSwitchVersion.asStateFlow()

    init { scope.launch { repository.userData.collect { _routine.value = it?.rutinaActiva } } }

    fun switchRoutine(routineId: String) {
        val template = RoutineCatalog.templateById(routineId) ?: return
        val profile = repository.userData.value?.perfil ?: return
        if (_switchingRoutine.value) return
        _switchingRoutine.value = true
        scope.launch {
            runCatching { repository.updateRoutine { RoutineCatalog.create(template, profile.experiencia) } }
                .onSuccess { _routineSwitchVersion.value += 1; _error.value = null }
                .onFailure { _error.value = "Could not save the selected routine: ${it.message.orEmpty()}" }
            _switchingRoutine.value = false
        }
    }

    fun removeExercise(dayIndex: Int, exerciseId: String) {
        updateRoutine { current ->
            if (dayIndex !in current.dias.indices) current
            else current.copy(dias = current.dias.mapIndexed { index, day ->
                if (index == dayIndex) day.copy(ejercicios = day.ejercicios.filterNot { it.id == exerciseId }) else day
            })
        }
    }

    fun addExercise(dayIndex: Int, exerciseName: String) {
        val cleanName = exerciseName.trim()
        if (cleanName.isBlank()) return
        val profile = repository.userData.value?.perfil ?: return
        val (sets, reps) = RoutineCatalog.trainingLoad(profile.experiencia)
        val exercise = RoutineExercise(
            id = "custom-${Random.nextLong().toULong().toString(16)}",
            nombre = cleanName,
            grupoMuscular = RoutineCatalog.muscleGroupFor(cleanName),
            series = sets,
            repeticiones = reps,
        )
        updateRoutine { current ->
            if (dayIndex !in current.dias.indices) current
            else current.copy(dias = current.dias.mapIndexed { index, day ->
                if (index == dayIndex) day.copy(ejercicios = day.ejercicios + exercise) else day
            })
        }
    }

    private fun updateRoutine(transform: (ActiveRoutine) -> ActiveRoutine) {
        scope.launch {
            runCatching { repository.updateRoutine(transform) }
                .onFailure { _error.value = "Could not save this change: ${it.message.orEmpty()}" }
        }
    }
}
