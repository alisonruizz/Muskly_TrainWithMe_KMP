package org.example.musklytrainwithmekmp

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val edad: Int,
    val experiencia: String,
    val pesoCorporal: Double,
    val proposito: String,
    val nombreMascota: String = "Musk",
)

@Serializable
data class RoutineExercise(
    val id: String,
    val nombre: String,
    val grupoMuscular: String,
    val series: Int,
    val repeticiones: Int,
)

@Serializable
data class RoutineDay(
    val titulo: String,
    val ejercicios: List<RoutineExercise>,
)

@Serializable
data class ActiveRoutine(
    val nombre: String,
    val dias: List<RoutineDay>,
)

@Serializable
data class UserData(
    val perfil: UserProfile,
    val rutinaActiva: ActiveRoutine,
    val xp: Int = 0,
)

expect object UserDataFile {
    suspend fun read(): String?
    suspend fun write(json: String)
}
