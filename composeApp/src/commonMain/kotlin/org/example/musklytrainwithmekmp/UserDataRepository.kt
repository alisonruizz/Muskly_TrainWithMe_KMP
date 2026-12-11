package org.example.musklytrainwithmekmp

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

interface UserRepository {
    val userData: StateFlow<UserData?>
    suspend fun load(): UserData?
    suspend fun save(data: UserData)
    suspend fun updateRoutine(transform: (ActiveRoutine) -> ActiveRoutine)
    suspend fun addXp(amount: Int)
}

class UserDataRepository : UserRepository {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        prettyPrint = true
    }
    private val _userData = MutableStateFlow<UserData?>(null)
    override val userData: StateFlow<UserData?> = _userData.asStateFlow()
    private val mutex = Mutex()

    override suspend fun load(): UserData? = mutex.withLock {
        val decoded = runCatching {
            UserDataFile.read()?.let { json.decodeFromString<UserData>(it) }
        }.getOrNull()
        val loaded = decoded?.let(::migrateLegacyValues)?.takeIf { data ->
            data.perfil.edad > 0 && data.perfil.experiencia in EXPERIENCES &&
                data.perfil.proposito in PURPOSES && data.perfil.pesoCorporal > 0.0
        }
        if (loaded != null && loaded != decoded) UserDataFile.write(json.encodeToString(loaded))
        _userData.value = loaded
        loaded
    }

    override suspend fun save(data: UserData) = mutex.withLock {
        UserDataFile.write(json.encodeToString(data))
        _userData.value = data
    }

    override suspend fun updateRoutine(transform: (ActiveRoutine) -> ActiveRoutine) = mutex.withLock {
        val current = _userData.value ?: return@withLock
        val updated = current.copy(rutinaActiva = transform(current.rutinaActiva))
        UserDataFile.write(json.encodeToString(updated))
        _userData.value = updated
    }

    override suspend fun addXp(amount: Int) = mutex.withLock {
        if (amount <= 0) return@withLock
        val current = _userData.value ?: return@withLock
        val updated = current.copy(xp = current.xp + amount)
        UserDataFile.write(json.encodeToString(updated))
        _userData.value = updated
    }

    private fun migrateLegacyValues(data: UserData): UserData {
        val experience = when (data.perfil.experiencia) {
            "Novato" -> "Beginner"
            "Intermedio" -> "Intermediate"
            "Experimentado" -> "Advanced"
            else -> data.perfil.experiencia
        }
        val purpose = when (data.perfil.proposito) {
            "Perder peso" -> "Lose Weight"
            "Entrenar cuerpo completo" -> "Full Body Fitness"
            "Mejorar tren superior" -> "Upper Body Focus"
            "Mejorar tren inferior" -> "Lower Body Focus"
            else -> data.perfil.proposito
        }
        val profile = data.perfil.copy(
            experiencia = experience,
            proposito = purpose,
            nombreMascota = data.perfil.nombreMascota.trim().ifBlank { "Musk" },
        )
        val templateId = legacyRoutineId(data.rutinaActiva.nombre)
            ?: RoutineCatalog.routines.firstOrNull { it.name == data.rutinaActiva.nombre }?.id
        val template = templateId?.let(RoutineCatalog::templateById)
        val routine = if (template == null) data.rutinaActiva else {
            val migratedDays = data.rutinaActiva.dias.mapIndexed { dayIndex, oldDay ->
                val title = template.days.getOrNull(dayIndex)?.title ?: oldDay.titulo
                val exercises = oldDay.ejercicios.map { oldExercise ->
                    oldExercise.copy(
                        nombre = LEGACY_EXERCISE_NAMES[oldExercise.nombre] ?: oldExercise.nombre,
                        grupoMuscular = LEGACY_MUSCLE_GROUPS[oldExercise.grupoMuscular] ?: oldExercise.grupoMuscular,
                    )
                }
                RoutineDay(title, exercises)
            }
            ActiveRoutine(template.name, migratedDays)
        }
        return data.copy(perfil = profile, rutinaActiva = routine)
    }

    private fun legacyRoutineId(name: String): String? = when (name) {
        "PPL + Upper/Lower" -> "routine1"
        "Upper / Lower x2" -> "routine2"
        "Enfoque Glúteo y Pierna" -> "routine3"
        "Cardio + Fuerza Full Body" -> "routine4"
        else -> null
    }

    private val LEGACY_MUSCLE_GROUPS = mapOf(
        "Pecho" to "Chest", "Espalda" to "Back", "Hombros" to "Shoulders", "Tríceps" to "Triceps",
        "Bíceps" to "Biceps", "Piernas" to "Legs", "Isquiotibiales" to "Hamstrings", "Cuádriceps" to "Quadriceps",
        "Gemelos" to "Calves", "Glúteos" to "Glutes", "Cardio" to "Cardio", "Cuerpo completo" to "Full Body", "Core" to "Core",
    )

    private val LEGACY_EXERCISE_NAMES = mapOf(
        "Press de banca plano" to "Flat Bench Press",
        "Press inclinado con mancuernas" to "Incline Dumbbell Press",
        "Press militar" to "Military Press",
        "Elevaciones laterales" to "Lateral Raises",
        "Extensión de tríceps en polea" to "Cable Triceps Pushdown",
        "Jalón al pecho" to "Lat Pulldown",
        "Remo con barra o en polea baja" to "Barbell or Low Cable Row",
        "Curl de bíceps con barra" to "Barbell Biceps Curl",
        "Curl martillo" to "Hammer Curl",
        "Sentadilla libre o en multipower" to "Barbell or Smith Machine Squat",
        "Prensa de piernas" to "Leg Press",
        "Curl femoral tumbado" to "Lying Leg Curl",
        "Extensión de cuádriceps" to "Leg Extension",
        "Elevación de talones (gemelos)" to "Standing Calf Raise",
        "Press inclinado en máquina" to "Machine Incline Press",
        "Remo con mancuerna a una mano" to "Single-Arm Dumbbell Row",
        "Press Arnold" to "Arnold Press",
        "Elevaciones laterales en polea" to "Cable Lateral Raises",
        "Fondos en paralelas" to "Parallel Bar Dips",
        "Peso muerto rumano" to "Romanian Deadlift",
        "Zancadas (lunges) con mancuernas" to "Dumbbell Lunges",
        "Hip thrust" to "Barbell Hip Thrust",
        "Curl femoral sentado" to "Seated Leg Curl",
        "Gemelos sentado" to "Seated Calf Raise",
        "Remo con barra" to "Barbell Row",
        "Press militar con mancuernas" to "Dumbbell Shoulder Press",
        "Jalón al pecho" to "Lat Pulldown",
        "Curl de bíceps con mancuernas" to "Dumbbell Biceps Curl",
        "Sentadilla libre" to "Barbell Squat",
        "Elevación de talones" to "Calf Raise",
        "Remo en polea baja" to "Low Cable Row",
        "Pájaros (deltoide posterior)" to "Rear Delt Fly",
        "Sentadilla búlgara" to "Bulgarian Split Squat",
        "Plancha abdominal" to "Plank",
        "Hip thrust con barra" to "Barbell Hip Thrust",
        "Patada de glúteo en polea" to "Cable Glute Kickback",
        "Peso muerto rumano enfocado en glúteo" to "Glute-Focused Romanian Deadlift",
        "Abducción de cadera en máquina" to "Machine Hip Abduction",
        "Hiperextensiones reversas" to "Reverse Hyperextension",
        "Extensión de tríceps" to "Triceps Extension",
        "Sentadilla libre o hack squat" to "Barbell Squat or Hack Squat",
        "Elevación de gemelos" to "Calf Raise",
        "Remo con mancuerna" to "Dumbbell Row",
        "Aperturas en máquina (peck deck)" to "Machine Chest Fly",
        "Curl de bíceps" to "Biceps Curl",
        "Puente de glúteo a una pierna" to "Single-Leg Glute Bridge",
        "Step-ups (subidas al cajón)" to "Step-Ups",
        "Abducción en polea" to "Cable Hip Abduction",
        "Abductores en máquina" to "Machine Hip Abduction",
        "Sentadilla goblet" to "Goblet Squat",
        "Press de banca con mancuernas" to "Dumbbell Bench Press",
        "Caminata inclinada o elíptica (25 min ritmo moderado)" to "Incline Walk or Elliptical: 25 min moderate pace",
        "Intervalos en bicicleta o cinta (20 min: 30s intenso / 60s suave)" to "Bike or Treadmill Intervals: 20 min, 30 sec hard / 60 sec easy",
        "Plancha frontal" to "Front Plank",
        "Elevación de piernas" to "Leg Raises",
        "Russian twists" to "Russian Twists",
        "Remo ergómetro o bicicleta estática (25 min ritmo moderado)" to "Rowing Machine or Stationary Bike: 25 min moderate pace",
        "Zancadas caminando" to "Walking Lunges",
        "Flexiones (push-ups)" to "Push-Ups",
        "Kettlebell swings" to "Kettlebell Swings",
        "Remo invertido" to "Inverted Row",
        "Cardio continuo moderado (20 min)" to "Continuous Moderate Cardio: 20 min",
    )

    companion object {
        val EXPERIENCES = listOf("Beginner", "Intermediate", "Advanced")
        val PURPOSES = listOf(
            "Lose Weight",
            "Full Body Fitness",
            "Upper Body Focus",
            "Lower Body Focus",
        )
    }
}
