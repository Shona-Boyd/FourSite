package foursite.app

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/** FR-17: the rotating lines stay within the owner's 20 to 50, and sticker lines fit on one line. */
class RotatingLinesTest {
    private val arrays: Map<String, List<String>> = run {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/res/values/strings.xml"))
        val nodes = doc.getElementsByTagName("string-array")
        (0 until nodes.length).associate { i ->
            val array = nodes.item(i) as Element
            val items = array.getElementsByTagName("item")
            array.getAttribute("name") to (0 until items.length).map { items.item(it).textContent.replace("\\'", "'") }
        }
    }

    private val stickerSets = listOf("sort_lines_first", "sort_lines_middle", "sort_lines_last")

    @Test
    fun everySetHasLines() {
        (stickerSets + "results_headlines").forEach { name ->
            assertTrue("$name is empty", arrays[name].orEmpty().isNotEmpty())
        }
    }

    @Test
    fun thereAreTwentyToFiftyLinesInAll() {
        val total = (stickerSets + "results_headlines").sumOf { arrays[it].orEmpty().size }
        assertTrue("$total lines", total in 20..50)
    }

    @Test
    fun stickerLinesFitOnOneLine() {
        val long = stickerSets.flatMap { arrays[it].orEmpty() }.filter { it.length > MAX_STICKER_LENGTH }
        assertTrue("Too long for one line: $long", long.isEmpty())
    }

    private companion object {
        /** About what fits at 18 sp on a 360 dp wide phone, inside the sticker's padding. */
        const val MAX_STICKER_LENGTH = 26
    }
}
