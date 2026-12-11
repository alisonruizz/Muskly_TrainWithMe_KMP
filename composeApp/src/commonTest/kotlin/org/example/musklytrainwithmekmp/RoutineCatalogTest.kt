package org.example.musklytrainwithmekmp

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RoutineCatalogTest {
    @Test
    fun recommendationsFollowTheUserPurpose() {
        val expected = mapOf(
            "Upper Body Focus" to "routine1",
            "Full Body Fitness" to "routine2",
            "Lower Body Focus" to "routine3",
            "Lose Weight" to "routine4",
        )
        expected.forEach { (purpose, routineId) ->
        val profile = UserProfile(edad = 25, experiencia = "Intermediate", pesoCorporal = 70.0, proposito = purpose)
            assertEquals(routineId, RoutineCatalog.recommended(profile).id)
        }
    }

    @Test
    fun routineGenerationUsesExperienceAndDoesNotSerializeExerciseWeight() {
        val template = RoutineCatalog.routines.first()
        val novice = RoutineCatalog.create(template, "Beginner").dias.first().ejercicios.first()
        val intermediate = RoutineCatalog.create(template, "Intermediate").dias.first().ejercicios.first()
        val experienced = RoutineCatalog.create(template, "Advanced").dias.first().ejercicios.first()

        assertEquals(2 to 10, novice.series to novice.repeticiones)
        assertEquals(3 to 8, intermediate.series to intermediate.repeticiones)
        assertEquals(3 to 12, experienced.series to experienced.repeticiones)

        val json = Json.encodeToString(RoutineCatalog.create(template, "Beginner"))
        assertTrue("\"grupoMuscular\"" in json)
        assertTrue("\"repeticiones\"" in json)
        assertFalse("\"weight\"" in json)
        assertFalse("\"peso\"" in json)
    }
}
