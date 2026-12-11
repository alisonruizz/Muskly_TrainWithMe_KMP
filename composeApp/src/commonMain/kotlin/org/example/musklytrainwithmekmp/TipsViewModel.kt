package org.example.musklytrainwithmekmp

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Tip(val category: String, val short: String, val details: String)

class TipsViewModel {
    private val _expandedIndex = MutableStateFlow<String?>(null)
    val expandedIndex: StateFlow<String?> = _expandedIndex.asStateFlow()

    private val allTips = listOf(
        Tip("Training", "Warm up first", "Spend 5 to 10 minutes warming up before intense exercise."),
        Tip("Training", "Increase gradually", "Add weight, reps, or time in small steps as you get stronger."),
        Tip("Training", "Train consistently", "A sustainable schedule is more effective than occasional hard sessions."),
        Tip("Training", "Use good form", "Control each rep and choose a load that lets you maintain good technique."),
        Tip("Training", "Train your whole body", "Balance pushing, pulling, lower-body, and core exercises over the week."),
        Tip("Training", "Track your progress", "Record exercises and reps so you can see your progress over time."),
        Tip("Technique", "Breathe steadily", "Breathe out during the hardest part of a rep and in as you return."),
        Tip("Technique", "Brace your core", "Gently tighten your midsection to support your trunk during lifts."),
        Tip("Technique", "Use a comfortable range", "Move through a range of motion you can control without sharp pain."),
        Tip("Technique", "Set up equipment", "Adjust benches and machines to fit your body before starting."),
        Tip("Technique", "Stop for sharp pain", "Stop the movement if you feel sudden or sharp pain."),
        Tip("Recovery", "Make time to recover", "Rest days help your body adapt to training."),
        Tip("Recovery", "Prioritize sleep", "A regular sleep schedule supports recovery and energy."),
        Tip("Recovery", "Stay hydrated", "Drink water throughout the day and around your workouts."),
        Tip("Recovery", "Eat balanced meals", "Include a mix of protein, carbohydrates, and fruits or vegetables."),
    )

    private val _categoriesWithTips = MutableStateFlow(allTips.groupBy { it.category }.toList())
    val categoriesWithTips: StateFlow<List<Pair<String, List<Tip>>>> = _categoriesWithTips.asStateFlow()

    fun toggleExpanded(index: String) {
        _expandedIndex.value = if (_expandedIndex.value == index) null else index
    }

    fun refreshTips() {
        _categoriesWithTips.value = allTips.groupBy { it.category }.toList()
    }
}
