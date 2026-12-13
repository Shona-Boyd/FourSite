package wordpuzzle.tools

import wordpuzzle.core.AuthoredPuzzle
import wordpuzzle.core.BuildFailure
import wordpuzzle.core.BuiltPuzzle
import wordpuzzle.core.ContentRules
import wordpuzzle.core.GridBuilder
import wordpuzzle.core.PuzzleJson
import wordpuzzle.core.Violation
import java.io.File
import kotlin.system.exitProcess

private const val USAGE = """
Usage:
  puzzle build <authored.json> <output folder> [--seed <number>]
      Places the words in a grid, checks the result, and writes <id>.json to the output folder.
  puzzle check <file or folder>
      Checks every puzzle file against the content rules. Exits with 1 if any rule is broken.
  puzzle show <built.json>
      Prints the grid, then each word with where it starts and which way it runs.
"""

fun main(args: Array<String>) {
    val code = when (args.firstOrNull()) {
        "build" -> build(args.drop(1))
        "check" -> check(args.drop(1))
        "show" -> show(args.drop(1))
        else -> {
            println(USAGE.trimIndent())
            if (args.isEmpty()) 0 else 2
        }
    }
    exitProcess(code)
}

private fun build(args: List<String>): Int {
    val positional = args.filterIndexed { i, arg -> !arg.startsWith("--") && args.getOrNull(i - 1) != "--seed" }
    if (positional.size != 2) return usageError()
    val input = File(positional[0])
    val outDir = File(positional[1])
    val authored = PuzzleJson.readAuthored(input.readText())
    val seed = args.indexOf("--seed").takeIf { it >= 0 }?.let { args.getOrNull(it + 1)?.toLongOrNull() }
        ?: stableSeed(authored)
    return try {
        val built = GridBuilder().build(authored, seed)
        outDir.mkdirs()
        val out = File(outDir, "${built.id}.json")
        out.writeText(PuzzleJson.write(built))
        println(render(built))
        println("Wrote ${out.path} (seed $seed).")
        0
    } catch (e: BuildFailure) {
        System.err.println(e.message)
        1
    }
}

private fun check(args: List<String>): Int {
    val root = File(args.singleOrNull() ?: return usageError())
    val files = if (root.isDirectory) root.walkTopDown().filter { it.isFile && it.extension == "json" }.sorted().toList() else listOf(root)
    var broken = 0
    val wordsById = mutableMapOf<String, Set<String>>()
    for (file in files) {
        val (id, words, problems) = when (val puzzle = parse(file)) {
            is BuiltPuzzle -> Triple(puzzle.id, puzzle.groups.flatMap { it.words }, ContentRules.check(puzzle))
            is AuthoredPuzzle -> Triple(puzzle.id, puzzle.words, ContentRules.check(puzzle))
            else -> Triple(file.nameWithoutExtension, emptyList(), listOf(Violation("FORMAT", "Not a puzzle file.")))
        }
        wordsById[id] = wordsById.getOrDefault(id, emptySet()) + words.map { it.uppercase() }
        if (problems.isEmpty()) {
            println("OK      ${file.path}")
        } else {
            broken++
            println("BROKEN  ${file.path}")
            problems.forEach { println("        $it") }
        }
    }
    // Words that show up in more than one puzzle are worth a second look: they can make
    // puzzles feel repetitive, or hint that two categories overlap.
    wordsById.flatMap { (id, words) -> words.map { it to id } }
        .groupBy({ it.first }, { it.second })
        .filterValues { it.size > 1 }
        .forEach { (word, ids) -> println("NOTE    $word is used in ${ids.sorted().joinToString(", ")}") }
    println("${files.size} file(s) checked, $broken with broken rules.")
    return if (broken == 0) 0 else 1
}

private fun show(args: List<String>): Int {
    val file = File(args.singleOrNull() ?: return usageError())
    println(render(PuzzleJson.readBuilt(file.readText())))
    return 0
}

private fun parse(file: File): Any? {
    val text = file.readText()
    return runCatching { PuzzleJson.readBuilt(text) }.getOrNull()
        ?: runCatching { PuzzleJson.readAuthored(text) }.getOrNull()
}

/** The same puzzle id always gives the same seed, so rebuilding a puzzle doesn't move its words. */
internal fun stableSeed(puzzle: AuthoredPuzzle): Long = puzzle.id.hashCode().toLong()

internal fun render(puzzle: BuiltPuzzle): String = buildString {
    appendLine(puzzle.title)
    puzzle.rows.forEach { appendLine("  " + it.toList().joinToString(" ")) }
    appendLine()
    puzzle.groups.sortedBy { it.tier }.forEach { group ->
        appendLine("  Tier ${group.tier}: ${group.category}")
        group.words.forEach { word ->
            val p = puzzle.placements.first { it.word == word.uppercase() }
            appendLine("    ${word.padEnd(10)} row ${p.start.row + 1}, column ${p.start.col + 1}, ${p.direction.name.lowercase()}")
        }
    }
}

private fun usageError(): Int {
    System.err.println(USAGE.trimIndent())
    return 2
}
