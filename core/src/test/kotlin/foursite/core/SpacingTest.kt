package foursite.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SpacingTest {
    private fun at(word: String, row: Int, col: Int, direction: Direction) = Placement(word, Cell(row, col), direction)

    @Test
    fun `words that touch end to end on the same row are too close`() {
        // SPONGE runs east to column 6, and MAP runs west from column 9 to column 7.
        val sponge = at("SPONGE", 0, 1, Direction.EAST)
        val map = at("MAP", 0, 9, Direction.WEST)
        assertFalse(Spacing.fits(map, listOf(sponge)))
        assertFalse(Spacing.fits(sponge, listOf(map)))
    }

    @Test
    fun `one empty square between words on the same row is enough`() {
        val sponge = at("SPONGE", 0, 0, Direction.EAST)
        val map = at("MAP", 0, 9, Direction.WEST)
        assertTrue(Spacing.fits(map, listOf(sponge)))
    }

    @Test
    fun `words can't overlap along the same line`() {
        val cheese = at("CHEESE", 2, 0, Direction.EAST)
        val see = at("SEE", 2, 5, Direction.WEST)
        assertEquals(listOf("overlaps CHEESE on the same line"), Spacing.problems(see, listOf(cheese)))
    }

    @Test
    fun `words can cross at an angle`() {
        val piano = at("PIANO", 2, 0, Direction.EAST)
        val map = at("MAP", 0, 2, Direction.SOUTH) // shares the A at row 2, column 2
        assertTrue(Spacing.fits(map, listOf(piano)))
    }

    @Test
    fun `a word can't start right after another word ends, even at an angle`() {
        val cup = at("CUP", 0, 0, Direction.EAST)
        val pan = at("PAN", 0, 3, Direction.SOUTH)
        assertFalse(Spacing.fits(cup, listOf(pan)))
        assertFalse(Spacing.fits(pan, listOf(cup)))
    }

    @Test
    fun `the content rules catch words that are too close`() {
        val rows = listOf("ASPONGEPAMAA") + List(11) { "A".repeat(12) }
        val crowded = TestPuzzles.built.copy(
            rows = rows,
            placements = listOf(at("SPONGE", 0, 1, Direction.EAST), at("MAP", 0, 9, Direction.WEST)),
        )
        val spacing = ContentRules.check(crowded).filter { it.rule == "CR-9" }
        assertEquals(1, spacing.size, spacing.toString())
    }

    @Test
    fun `built puzzles keep their spacing across many seeds`() {
        (1L..25L).forEach { seed ->
            val built = GridBuilder().build(TestPuzzles.authored, seed)
            assertEquals(GridBuilder.DEFAULT_SIZE, built.grid.size)
            assertEquals(emptyList(), ContentRules.check(built).filter { it.rule == "CR-9" }, "seed $seed")
        }
    }
}
