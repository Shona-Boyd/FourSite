package foursite.app

import foursite.core.Group
import org.junit.Assert.assertEquals
import org.junit.Test

/** FR-17: the sticker's line comes from the first, middle, or last set by when the group was solved. */
class LineSetTest {
    private val group = Group(category = "Anything", tier = 1, words = listOf("A", "B", "C", "D"))

    @Test
    fun picksTheSetBySolveOrder() {
        assertEquals(LineSet.FIRST, SortFeedback.Solved(group, slot = 0, line = 7).lineSet(4))
        assertEquals(LineSet.MIDDLE, SortFeedback.Solved(group, slot = 1, line = 7).lineSet(4))
        assertEquals(LineSet.MIDDLE, SortFeedback.Solved(group, slot = 2, line = 7).lineSet(4))
        assertEquals(LineSet.LAST, SortFeedback.Solved(group, slot = 3, line = 7).lineSet(4))
    }
}
