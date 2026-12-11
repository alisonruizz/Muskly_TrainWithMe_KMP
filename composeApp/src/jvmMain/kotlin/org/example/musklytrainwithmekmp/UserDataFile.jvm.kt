package org.example.musklytrainwithmekmp

import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

actual object UserDataFile {
    private val file: Path by lazy {
        Path.of(System.getProperty("user.home"), ".muskly_trainwithme", "user_data.json")
    }

    actual suspend fun read(): String? = if (file.exists()) file.readText() else null

    actual suspend fun write(json: String) {
        Files.createDirectories(file.parent)
        val temporary = file.resolveSibling("user_data.json.tmp")
        temporary.writeText(json)
        runCatching {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        }.getOrElse {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING)
        }
    }
}
