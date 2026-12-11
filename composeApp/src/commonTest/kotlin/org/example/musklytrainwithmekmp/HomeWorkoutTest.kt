package org.example.musklytrainwithmekmp

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals

class HomeWorkoutTest {
    @Test
    fun sessionProgressesBySetAndExerciseAndPersistsXpOnce() = runBlocking {
        val routine = ActiveRoutine(
            "Test Routine",
            listOf(
                RoutineDay(
                    "Day 1 - Push",
                    listOf(
                        RoutineExercise("press", "Bench Press", "Chest", series = 2, repeticiones = 8),
                        RoutineExercise("fly", "Chest Fly", "Chest", series = 1, repeticiones = 12),
                    ),
                ),
            ),
        )
        val repository = FakeUserRepository(
            UserData(
                perfil = UserProfile(edad = 30, experiencia = "Beginner", pesoCorporal = 70.0, proposito = "Full Body Fitness", nombreMascota = "Rocky"),
                rutinaActiva = routine,
            ),
        )
        val viewModel = HomeViewModel(repository)
        withTimeout(2_000) { viewModel.state.first { it.routine != null } }

        assertEquals("Rocky", viewModel.state.value.petName)
        viewModel.startWorkout()
        assertEquals(0, viewModel.state.value.currentExerciseIndex)
        assertEquals(1, viewModel.state.value.currentSet)

        viewModel.completeSet()
        assertEquals(2, viewModel.state.value.currentSet)
        viewModel.completeSet()
        assertEquals(1, viewModel.state.value.currentExerciseIndex)
        assertEquals(1, viewModel.state.value.currentSet)
        viewModel.completeSet()

        assertEquals(WorkoutSessionStatus.Completed, viewModel.state.value.sessionStatus)
        withTimeout(2_000) { repository.userData.first { it?.xp == viewModel.sessionXpReward } }
        viewModel.completeSet()
        assertEquals(viewModel.sessionXpReward, repository.userData.value?.xp)
        viewModel.finishWorkout()
        assertEquals(WorkoutSessionStatus.Idle, viewModel.state.value.sessionStatus)
    }
}

private class FakeUserRepository(initialData: UserData) : UserRepository {
    private val data = MutableStateFlow<UserData?>(initialData)
    override val userData: StateFlow<UserData?> = data

    override suspend fun load(): UserData? = data.value
    override suspend fun save(data: UserData) { this.data.value = data }
    override suspend fun updateRoutine(transform: (ActiveRoutine) -> ActiveRoutine) {
        val current = data.value ?: return
        data.value = current.copy(rutinaActiva = transform(current.rutinaActiva))
    }
    override suspend fun addXp(amount: Int) {
        val current = data.value ?: return
        data.value = current.copy(xp = current.xp + amount)
    }
}
