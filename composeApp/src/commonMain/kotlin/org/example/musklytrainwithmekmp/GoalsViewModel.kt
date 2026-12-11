package org.example.musklytrainwithmekmp

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.Clock
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

data class Goal(
    val id: Int,
    val description: String,
    val reward: Int,
    val completed: Boolean = false
)

class GoalsViewModel {

    // Lista inicial de retos
    private val initialGoals = listOf(
        Goal(1, "Do 50 squats", 10),
        Goal(2, "Do over 2 hours of training", 15),
        Goal(3, "Have 5 day streak", 25),
        Goal(4, "Train all the muscles in a week", 30),
        Goal(5, "Have a 14 day streak", 50),
        Goal(6, "Do 100 push-ups", 20),
        Goal(7, "Run 10 km", 40)
    )

    // Flow de la lista de retos
    private val _goals = MutableStateFlow(initialGoals)
    val goals: StateFlow<List<Goal>> = _goals

    // Flow de monedas ganadas
    private val _coins = MutableStateFlow(0)
    val coins: StateFlow<Int> = _coins
    private val _filter = MutableStateFlow("All")
    val filter: StateFlow<String> = _filter
    val visibleGoals: StateFlow<List<Goal>> get() = _visibleGoals
    private val _visibleGoals = MutableStateFlow(initialGoals)

    init {
        resetGoalsIfMonday()
    }

    fun completeGoal(goal: Goal): Int {
        val index = _goals.value.indexOfFirst { it.id == goal.id }
        if (index != -1 && !_goals.value[index].completed) {

            val updated = _goals.value.toMutableList()
            updated[index] = updated[index].copy(completed = true)
            _goals.value = updated
            updateVisibleGoals()

            _coins.value += goal.reward

            return goal.reward
        }
        return 0
    }

    private fun resetGoalsIfMonday() {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        if (today.dayOfWeek == DayOfWeek.MONDAY) {
            _goals.value = _goals.value.map { it.copy(completed = false) }
            updateVisibleGoals()
        }
    }

    fun resetAllGoals() {
        _goals.value = _goals.value.map { it.copy(completed = false) }
        updateVisibleGoals()
    }

    fun setFilter(filter: String) {
        if (filter in listOf("All", "Completed", "Pending")) {
            _filter.value = filter
            updateVisibleGoals()
        }
    }

    private fun updateVisibleGoals() {
        _visibleGoals.value = when (_filter.value) {
            "Completed" -> _goals.value.filter { it.completed }
            "Pending" -> _goals.value.filterNot { it.completed }
            else -> _goals.value
        }
    }
}
