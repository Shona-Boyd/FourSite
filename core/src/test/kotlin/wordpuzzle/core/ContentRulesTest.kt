package wordpuzzle.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ContentRulesTest {
    private val good = TestPuzzles.authored

    private fun rulesBroken(puzzle: AuthoredPuzzle) = ContentRules.check(puzzle).map { it.rule }.toSet()

    @Test
    fun `a good puzzle passes`() {
        assertEquals(emptyList(), ContentRules.check(good))
    }

    @Test
    fun `CR-1 needs four groups`() {
        assertTrue("CR-1" in rulesBroken(good.copy(groups = good.groups.dropLast(1))))
    }

    @Test
    fun `CR-1 needs four words per group`() {
        val groups = good.groups.toMutableList().apply { this[0] = this[0].copy(words = this[0].words.dropLast(1)) }
        assertTrue("CR-1" in rulesBroken(good.copy(groups = groups)))
    }

    @Test
    fun `CR-1 rejects a repeated word, ignoring case`() {
        val groups = good.groups.toMutableList().apply { this[1] = this[1].copy(words = listOf("piano", "CUP", "PAN", "CHEESE")) }
        assertTrue("CR-1" in rulesBroken(good.copy(groups = groups)))
    }

    @Test
    fun `CR-2 rejects short, long, and non-letter words`() {
        val groups = good.groups.toMutableList().apply { this[1] = this[1].copy(words = listOf("OX", "CUPBOARDED", "PAN-AM", "CHEESE")) }
        val violations = ContentRules.check(good.copy(groups = groups)).filter { it.rule == "CR-2" }
        assertEquals(3, violations.size)
    }

    @Test
    fun `CR-3 rejects a word inside another word, forward or backward`() {
        val forward = good.groups.toMutableList().apply { this[1] = this[1].copy(words = listOf("SPONGE", "CUP", "HIP", "CHEESE")) }
        assertTrue("CR-3" in rulesBroken(good.copy(groups = forward)))
        val backward = good.groups.toMutableList().apply { this[1] = this[1].copy(words = listOf("SPONGE", "CUP", "PIH", "CHEESE")) }
        assertTrue("CR-3" in rulesBroken(good.copy(groups = backward)))
    }

    @Test
    fun `CR-7 needs one group per tier`() {
        val groups = good.groups.map { it.copy(tier = 1) }
        assertTrue("CR-7" in rulesBroken(good.copy(groups = groups)))
    }

    @Test
    fun `reports every problem, not only the first`() {
        val groups = listOf(Group("", 1, listOf("OX")))
        assertTrue(ContentRules.check(good.copy(title = "", groups = groups)).size >= 4)
    }

    @Test
    fun `CR-4 catches a word that appears twice in a built grid`() {
        val built = TestPuzzles.built
        // Write MAP a second time, away from its real placement.
        val mapCells = built.placements.first { it.word == "MAP" }.cells.toSet()
        val rows = built.rows.map { it.toCharArray() }.toMutableList()
        val spot = (0 until 10).flatMap { r -> (0..7).map { c -> Cell(r, c) } }
            .first { start -> (0..2).none { Cell(start.row, start.col + it) in mapCells } }
        "MAP".forEachIndexed { i, ch -> rows[spot.row][spot.col + i] = ch }
        val broken = built.copy(rows = rows.map { String(it) })
        assertTrue(ContentRules.check(broken).any { it.rule == "CR-4" && "MAP" in it.message })
    }
}
