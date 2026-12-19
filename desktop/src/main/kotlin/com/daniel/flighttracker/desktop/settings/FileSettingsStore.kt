package com.daniel.flighttracker.desktop.settings

import com.daniel.flighttracker.data.Settings
import com.daniel.flighttracker.data.SettingsCodec
import java.io.File
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.nio.file.attribute.PosixFilePermissions
import java.util.Properties

/** Saves [Settings] as a small properties file in the user's home folder. */
class FileSettingsStore(
    private val file: File = File(System.getProperty("user.home"), ".flight_tracker_desktop.properties")
) {
    fun load(): Settings {
        val props = Properties()
        try {
            if (file.exists()) file.inputStream().use { props.load(it) }
        } catch (e: IOException) {
            System.err.println("Could not read settings: ${e.message}")
            return Settings()
        }
        return SettingsCodec.decode(props.stringPropertyNames().associateWith { props.getProperty(it) })
    }

    fun save(settings: Settings) {
        val props = Properties()
        SettingsCodec.encode(settings).forEach { (key, value) -> props.setProperty(key, value) }
        try {
            file.absoluteFile.parentFile?.mkdirs()
            val temp = File(file.absolutePath + ".tmp")
            temp.outputStream().use { props.store(it, "Flight Tracker Desktop settings") }
            keepPrivate(temp)
            replace(temp, file)
        } catch (e: IOException) {
            System.err.println("Could not save settings: ${e.message}")
        }
    }

    /** The file can hold the OpenSky secret, so only its owner should be able to read it. */
    private fun keepPrivate(target: File) {
        try {
            Files.setPosixFilePermissions(target.toPath(), PosixFilePermissions.fromString("rw-------"))
        } catch (e: UnsupportedOperationException) {
            // Windows: no POSIX permissions; the user profile folder is already private.
        } catch (e: IOException) {
            // Best effort only.
        }
    }

    /** Writes via a temp file so a crash can never leave a half-written settings file. */
    private fun replace(from: File, to: File) {
        try {
            Files.move(
                from.toPath(), to.toPath(),
                StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE
            )
        } catch (e: AtomicMoveNotSupportedException) {
            Files.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }
}
