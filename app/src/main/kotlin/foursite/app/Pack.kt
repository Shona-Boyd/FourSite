package foursite.app

import foursite.core.PackProgress
import java.io.File

/** One row on the pack screen. */
data class PackEntry(val index: Int, val title: String, val status: PuzzleStatus) {
    val number: Int get() = index + 1
}

/** Where the player stands on one puzzle. */
sealed interface PuzzleStatus {
    /** The puzzle before it isn't finished yet. */
    data object Locked : PuzzleStatus
    data object New : PuzzleStatus
    data object InProgress : PuzzleStatus
    data class Finished(val bestScore: Int) : PuzzleStatus
}

/** Where pack progress is kept between visits (FR-11). It stays on the phone and goes nowhere else. */
interface ProgressStore {
    fun read(): PackProgress
    fun write(progress: PackProgress)

    /** Keeps progress in a file in the app's private storage. A write never leaves half a file. */
    class InFile(private val file: File) : ProgressStore {
        override fun read(): PackProgress = try {
            if (file.exists()) PackProgress.fromJson(file.readText()) else PackProgress()
        } catch (e: Exception) {
            PackProgress()
        }

        @Synchronized
        override fun write(progress: PackProgress) {
            file.parentFile?.mkdirs()
            val temp = File(file.parentFile, "${file.name}.tmp")
            temp.writeText(progress.toJson())
            if (!temp.renameTo(file)) {
                file.delete()
                temp.renameTo(file)
            }
        }
    }

    /** For tests, and the start of a session before anything is saved. */
    class InMemory(private var saved: PackProgress = PackProgress()) : ProgressStore {
        override fun read(): PackProgress = saved

        override fun write(progress: PackProgress) {
            saved = progress
        }
    }
}
