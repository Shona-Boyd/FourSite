package wordpuzzle.core

import kotlinx.serialization.json.Json

/** Reads and writes puzzle files. The app and the puzzle tool share this so they agree on the format. */
object PuzzleJson {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = false
        encodeDefaults = true
    }

    fun readAuthored(text: String): AuthoredPuzzle = json.decodeFromString(AuthoredPuzzle.serializer(), text)

    fun readBuilt(text: String): BuiltPuzzle = json.decodeFromString(BuiltPuzzle.serializer(), text)

    fun write(puzzle: BuiltPuzzle): String = json.encodeToString(BuiltPuzzle.serializer(), puzzle) + "\n"
}
