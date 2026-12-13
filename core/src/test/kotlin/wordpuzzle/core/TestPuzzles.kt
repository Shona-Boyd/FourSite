package wordpuzzle.core

object TestPuzzles {
    val authored = AuthoredPuzzle(
        id = "test-001",
        title = "Test puzzle",
        groups = listOf(
            Group("Things with keys", 1, listOf("PIANO", "MAP", "FLORIDA", "ANSWER")),
            Group("___ cake", 2, listOf("SPONGE", "CUP", "PAN", "CHEESE")),
            Group("Things you can draw", 3, listOf("BATH", "SWORD", "BREATH", "BLANK")),
            Group("Hidden body parts", 4, listOf("CHINA", "LEGEND", "ARMADA", "SHIPYARD")),
        ),
    )

    val built: BuiltPuzzle by lazy { GridBuilder().build(authored, seed = 42) }
}
