package foursite.app

import android.content.res.AssetManager
import foursite.core.BuiltPuzzle
import foursite.core.ContentRules
import foursite.core.PuzzleJson

/**
 * The puzzles bundled into the app at build time (WP-9). It reads them with the same [PuzzleJson]
 * code as the puzzle tool, and checks them against the same content rules before play.
 */
class PuzzleLibrary(private val assets: AssetManager) {
    fun names(): List<String> = assets.list(FOLDER).orEmpty().filter { it.endsWith(".json") }.sorted()

    fun load(name: String): BuiltPuzzle {
        val text = assets.open("$FOLDER/$name").bufferedReader().use { it.readText() }
        val puzzle = PuzzleJson.readBuilt(text)
        val problems = ContentRules.check(puzzle)
        require(problems.isEmpty()) { "$name breaks the content rules: ${problems.joinToString { it.message }}" }
        return puzzle
    }

    private companion object {
        const val FOLDER = "puzzles"
    }
}
