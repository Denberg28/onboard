package com.denberg28.onboard

import com.denberg28.onboard.data.ProgressLoadResult
import com.denberg28.onboard.data.ProgressStore
import com.denberg28.onboard.model.LearningTrack
import com.denberg28.onboard.model.ModuleProgress
import com.denberg28.onboard.model.UserProgress
import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests — Atomic local progress persistence and automatic corruption recovery
class ProgressStoreTest {

    @Test
    fun saveAndLoad_roundTripsMemberProgressAtomically() {
        val tempDir = Files.createTempDirectory("onboard-progress-test").toFile()
        try {
            val store = ProgressStore(tempDir)
            val initial = store.load()
            assertTrue(initial is ProgressLoadResult.Loaded)
            assertEquals(UserProgress(), (initial as ProgressLoadResult.Loaded).progress)

            val updated = UserProgress(
                selectedTrack = LearningTrack.AUTONOMOUS_ARDUPILOT,
                moduleProgress = mapOf(
                    "mod-01-club-safety-foundations" to ModuleProgress(
                        completedChecklistIds = setOf("m1-c1", "m1-c2", "m1-c3"),
                        bestQuizScorePercent = 100,
                        quizPassed = true
                    )
                ),
                bookmarkedFaqIds = setOf("faq-03-lipo-storage-voltage"),
                fieldChecklistChecked = mapOf("chk-bench-powerup" to setOf("bp-1", "bp-2"))
            )

            assertTrue(store.save(updated).isSuccess)
            val reloaded = store.load()
            assertTrue(reloaded is ProgressLoadResult.Loaded)
            assertEquals(updated, (reloaded as ProgressLoadResult.Loaded).progress)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun corruptedFile_backsUpAndRecoversCleanlyWithoutCrashing() {
        val tempDir = Files.createTempDirectory("onboard-corrupt-test").toFile()
        try {
            val corruptFile = File(tempDir, ProgressStore.PROGRESS_FILE_NAME)
            corruptFile.writeText("{ truncated corrupted json !!!", Charsets.UTF_8)

            val store = ProgressStore(tempDir)
            val result = store.load()

            assertTrue(
                "Expected RecoveredFromCorruption, got: $result",
                result is ProgressLoadResult.RecoveredFromCorruption
            )
            val recovered = result as ProgressLoadResult.RecoveredFromCorruption
            assertEquals(UserProgress(), recovered.progress)
            assertTrue(
                "Corrupt progress file should be backed up for inspection",
                File(tempDir, "${ProgressStore.PROGRESS_FILE_NAME}.corrupt.bak").exists()
            )
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun reset_restoresCleanDefaults() {
        val tempDir = Files.createTempDirectory("onboard-reset-test").toFile()
        try {
            val store = ProgressStore(tempDir)
            store.save(UserProgress(bookmarkedFaqIds = setOf("faq-01-first-day-gear")))
            val resetResult = store.reset()
            assertTrue(resetResult.isSuccess)
            val reloaded = store.load() as ProgressLoadResult.Loaded
            assertEquals(UserProgress(), reloaded.progress)
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
