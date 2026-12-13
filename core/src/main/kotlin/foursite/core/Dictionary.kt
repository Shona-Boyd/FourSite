package foursite.core

/**
 * The real words a player may find that aren't hidden in the puzzle (ADR 0010). It holds upper-case
 * words of [MIN_LENGTH] letters or more. The app bundles a filtered public-domain list; tests use a
 * small one.
 */
class Dictionary(words: Collection<String>) {
    private val words: Set<String> = words.map { it.trim().uppercase() }.filter { it.length >= MIN_LENGTH }.toSet()

    val size: Int get() = words.size

    operator fun contains(word: String): Boolean = word.uppercase() in words

    companion object {
        /** Shorter words turn up by chance all over a grid, so they don't count. */
        const val MIN_LENGTH = 4

        val Empty = Dictionary(emptyList())

        /** Reads one word per line. Blank lines are skipped. */
        fun parse(text: String): Dictionary = Dictionary(text.lineSequence().filter { it.isNotBlank() }.toList())
    }
}
