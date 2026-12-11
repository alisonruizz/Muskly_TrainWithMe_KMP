package org.example.musklytrainwithmekmp

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

class UserDataRepository {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        prettyPrint = true
    }
    private val _userData = MutableStateFlow<UserData?>(null)
    val userData: StateFlow<UserData?> = _userData.asStateFlow()
    private val mutex = Mutex()

    suspend fun load(): UserData? = mutex.withLock {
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

    suspend fun save(data: UserData) = mutex.withLock {
        UserDataFile.write(json.encodeToString(data))
        _userData.value = data
    }

    suspend fun updateRoutine(transform: (ActiveRoutine) -> ActiveRoutine) = mutex.withLock {
        val current = _userData.value ?: return@withLock
        val updated = current.copy(rutinaActiva = transform(current.rutinaActiva))
        UserDataFile.write(json.encodeToString(updated))
        _userData.value = updated
    }

    suspend fun addXp(amount: Int) = mutex.withLock {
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
            val migratedDays = template.days.mapIndexed { dayIndex, templateDay ->
                val oldDay = data.rutinaActiva.dias.getOrNull(dayIndex)
                val catalogExercises = templateDay.exercises.mapIndexed { exerciseIndex, (name, muscle) ->
                    val oldExercise = oldDay?.ejercicios?.getOrNull(exerciseIndex)
                    RoutineExercise(
                        id = oldExercise?.id ?: "${template.id}-$dayIndex-$exerciseIndex",
                        nombre = name,
                        grupoMuscular = muscle,
                        series = oldExercise?.series?.takeIf { it > 0 } ?: RoutineCatalog.trainingLoad(experience).first,
                        repeticiones = oldExercise?.repeticiones?.takeIf { it > 0 } ?: RoutineCatalog.trainingLoad(experience).second,
                    )
                }
                val customExercises = oldDay?.ejercicios?.drop(templateDay.exercises.size).orEmpty()
                RoutineDay(templateDay.title, catalogExercises + customExercises)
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
