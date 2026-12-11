package org.example.musklytrainwithmekmp

import java.io.File

object AndroidUserDataContext {
    lateinit var filesDirectory: File
}

actual object UserDataFile {
    private val file: File
        get() = File(AndroidUserDataContext.filesDirectory, "user_data.json")

    actual suspend fun read(): String? = file.takeIf(File::exists)?.readText()

    actual suspend fun write(json: String) {
        val target = file
        val temporary = File(target.parentFile, "user_data.json.tmp")
        temporary.writeText(json)
        if (!temporary.renameTo(target)) {
            target.writeText(json)
            temporary.delete()
        }
    }
}
