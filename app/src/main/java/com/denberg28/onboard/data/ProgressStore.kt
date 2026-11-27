package com.denberg28.onboard.data

import com.denberg28.onboard.model.UserProgress
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// Persistence — Result of loading local progress
// Distinguishes fresh installs, normal loads, and automatic corruption recovery.
sealed class ProgressLoadResult {
    data class Loaded(val progress: UserProgress) : ProgressLoadResult()
    data class RecoveredFromCorruption(val progress: UserProgress, val reason: String) : ProgressLoadResult()
}

// Persistence — Atomic local JSON progress store
// Stores member onboarding state in filesDir/onboard_progress.json.
// Writes to a temporary sibling file and atomically replaces the target to avoid half-written files.
class ProgressStore(private val storageDir: File) {

    private val progressFile = File(storageDir, PROGRESS_FILE_NAME)
    private val tempFile = File(storageDir, "$PROGRESS_FILE_NAME.tmp")
    private val corruptBackupFile = File(storageDir, "$PROGRESS_FILE_NAME.corrupt.bak")

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun load(): ProgressLoadResult {
        if (!progressFile.exists()) {
            return ProgressLoadResult.Loaded(UserProgress())
        }

        return try {
            val raw = progressFile.readText(Charsets.UTF_8)
            val decoded = json.decodeFromString<UserProgress>(raw)
            if (decoded.schemaVersion != UserProgress.CURRENT_PROGRESS_SCHEMA_VERSION) {
                backupCorruptFile()
                ProgressLoadResult.RecoveredFromCorruption(
                    progress = UserProgress(),
                    reason = "Saved progress schema v${decoded.schemaVersion} was incompatible; reset to clean defaults."
                )
            } else {
                ProgressLoadResult.Loaded(decoded)
            }
        } catch (ex: Exception) {
            backupCorruptFile()
            ProgressLoadResult.RecoveredFromCorruption(
                progress = UserProgress(),
                reason = "Local progress file was corrupted and safely reset (${ex.javaClass.simpleName})."
            )
        }
    }

    fun save(progress: UserProgress): Result<Unit> = runCatching {
        if (!storageDir.exists()) {
            storageDir.mkdirs()
        }
        val encoded = json.encodeToString(progress)
        tempFile.writeText(encoded, Charsets.UTF_8)
        try {
            Files.move(
                tempFile.toPath(),
                progressFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE
            )
        } catch (_: Exception) {
            // Fallback when filesystem does not support ATOMIC_MOVE across mount boundaries
            Files.move(
                tempFile.toPath(),
                progressFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING
            )
        }
    }

    fun reset(): Result<UserProgress> = runCatching {
        val clean = UserProgress()
        save(clean).getOrThrow()
        clean
    }

    private fun backupCorruptFile() {
        runCatching {
            if (progressFile.exists()) {
                Files.move(
                    progressFile.toPath(),
                    corruptBackupFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
                )
            }
        }
    }

    companion object {
        const val PROGRESS_FILE_NAME = "onboard_progress.json"
    }
}
