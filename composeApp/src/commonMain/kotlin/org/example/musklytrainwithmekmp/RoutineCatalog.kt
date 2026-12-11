package org.example.musklytrainwithmekmp

data class RoutineTemplate(val id: String, val name: String, val days: List<TemplateDay>)
data class TemplateDay(val title: String, val exercises: List<Pair<String, String>>)

object RoutineCatalog {
    val routines = listOf(
        RoutineTemplate("routine1", "PPL + Upper/Lower", listOf(
            day("Day 1 - Push", "Flat Bench Press" to "Chest", "Incline Dumbbell Press" to "Chest", "Military Press" to "Shoulders", "Lateral Raises" to "Shoulders", "Cable Triceps Pushdown" to "Triceps"),
            day("Day 2 - Pull", "Lat Pulldown" to "Back", "Barbell or Low Cable Row" to "Back", "Face Pulls" to "Shoulders", "Barbell Biceps Curl" to "Biceps", "Hammer Curl" to "Biceps"),
            day("Day 3 - Legs", "Barbell or Smith Machine Squat" to "Legs", "Leg Press" to "Legs", "Lying Leg Curl" to "Hamstrings", "Leg Extension" to "Quadriceps", "Standing Calf Raise" to "Calves"),
            day("Day 4 - Upper", "Machine Incline Press" to "Chest", "Single-Arm Dumbbell Row" to "Back", "Arnold Press" to "Shoulders", "Cable Lateral Raises" to "Shoulders", "Parallel Bar Dips" to "Triceps"),
            day("Day 5 - Lower", "Romanian Deadlift" to "Hamstrings", "Dumbbell Lunges" to "Legs", "Barbell Hip Thrust" to "Glutes", "Seated Leg Curl" to "Hamstrings", "Seated Calf Raise" to "Calves"),
        )),
        RoutineTemplate("routine2", "Upper / Lower x2", listOf(
            day("Day 1 - Upper A", "Flat Bench Press" to "Chest", "Barbell Row" to "Back", "Dumbbell Shoulder Press" to "Shoulders", "Lat Pulldown" to "Back", "Dumbbell Biceps Curl" to "Biceps"),
            day("Day 2 - Lower A", "Barbell Squat" to "Legs", "Romanian Deadlift" to "Hamstrings", "Leg Press" to "Legs", "Lying Leg Curl" to "Hamstrings", "Calf Raise" to "Calves"),
            day("Day 3 - Upper B", "Incline Dumbbell Press" to "Chest", "Low Cable Row" to "Back", "Lateral Raises" to "Shoulders", "Rear Delt Fly" to "Shoulders", "Cable Triceps Pushdown" to "Triceps"),
            day("Day 4 - Lower B", "Barbell Hip Thrust" to "Glutes", "Bulgarian Split Squat" to "Legs", "Leg Extension" to "Quadriceps", "Seated Leg Curl" to "Hamstrings", "Plank" to "Core"),
        )),
        RoutineTemplate("routine3", "Glute and Leg Focus", listOf(
            day("Day 1 - Glutes A: Thrust and Abduction", "Barbell Hip Thrust" to "Glutes", "Cable Glute Kickback" to "Glutes", "Glute-Focused Romanian Deadlift" to "Glutes", "Machine Hip Abduction" to "Glutes", "Reverse Hyperextension" to "Glutes"),
            day("Day 2 - Upper A", "Lat Pulldown" to "Back", "Incline Dumbbell Press" to "Chest", "Low Cable Row" to "Back", "Lateral Raises" to "Shoulders", "Triceps Extension" to "Triceps"),
            day("Day 3 - Full Legs", "Barbell Squat or Hack Squat" to "Legs", "Leg Press" to "Legs", "Leg Extension" to "Quadriceps", "Lying Leg Curl" to "Hamstrings", "Calf Raise" to "Calves"),
            day("Day 4 - Upper B", "Dumbbell Shoulder Press" to "Shoulders", "Dumbbell Row" to "Back", "Machine Chest Fly" to "Chest", "Biceps Curl" to "Biceps", "Face Pulls" to "Shoulders"),
            day("Day 5 - Glutes B: Unilateral and Stretch", "Bulgarian Split Squat" to "Glutes", "Single-Leg Glute Bridge" to "Glutes", "Step-Ups" to "Glutes", "Cable Hip Abduction" to "Glutes", "Machine Hip Abduction" to "Glutes"),
        )),
        RoutineTemplate("routine4", "Cardio + Full Body Strength", listOf(
            day("Day 1 - Full Body A + Cardio", "Goblet Squat" to "Legs", "Dumbbell Bench Press" to "Chest", "Dumbbell Row" to "Back", "Lateral Raises" to "Shoulders", "Incline Walk or Elliptical: 25 min moderate pace" to "Cardio"),
            day("Day 2 - HIIT Cardio + Core", "Bike or Treadmill Intervals: 20 min, 30 sec hard / 60 sec easy" to "Cardio", "Front Plank" to "Core", "Leg Raises" to "Core", "Russian Twists" to "Core", "Mountain Climbers" to "Core"),
            day("Day 3 - Full Body B + Cardio", "Romanian Deadlift" to "Hamstrings", "Lat Pulldown" to "Back", "Dumbbell Shoulder Press" to "Shoulders", "Biceps Curl" to "Biceps", "Rowing Machine or Stationary Bike: 25 min moderate pace" to "Cardio"),
            day("Day 4 - Metabolic Circuit + Cardio", "Walking Lunges" to "Legs", "Push-Ups" to "Chest", "Kettlebell Swings" to "Full Body", "Inverted Row" to "Back", "Continuous Moderate Cardio: 20 min" to "Cardio"),
        )),
    )

    fun recommended(profile: UserProfile): RoutineTemplate = when (profile.proposito) {
        "Upper Body Focus" -> routines[0]
        "Full Body Fitness" -> routines[1]
        "Lower Body Focus" -> routines[2]
        else -> routines[3]
    }

    fun create(template: RoutineTemplate, experience: String): ActiveRoutine {
        val (sets, reps) = trainingLoad(experience)
        return ActiveRoutine(
            nombre = template.name,
            dias = template.days.mapIndexed { dayIndex, day ->
                RoutineDay(
                    titulo = day.title,
                    ejercicios = day.exercises.mapIndexed { exerciseIndex, (name, muscle) ->
                        RoutineExercise("${template.id}-$dayIndex-$exerciseIndex", name, muscle, sets, reps)
                    },
                )
            },
        )
    }

    fun trainingLoad(experience: String): Pair<Int, Int> = when (experience) {
        "Advanced" -> 3 to 12
        "Intermediate" -> 3 to 8
        else -> 2 to 10
    }

    fun muscleGroupFor(exerciseName: String): String = routines.asSequence()
        .flatMap { it.days.asSequence() }
        .flatMap { it.exercises.asSequence() }
        .firstOrNull { it.first.equals(exerciseName, ignoreCase = true) }
        ?.second ?: "Full Body"

    val exerciseNames: List<String> = routines.flatMap { it.days }.flatMap { it.exercises }.map { it.first }.distinct()

    fun templateById(id: String): RoutineTemplate? = routines.firstOrNull { it.id == id }

    private fun day(title: String, vararg exercises: Pair<String, String>) = TemplateDay(title, exercises.toList())
}
