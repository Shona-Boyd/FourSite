package foursite.core

object TestPuzzles {
    val authored = AuthoredPuzzle(
        id = "test-001",
        title = "Test puzzle",
        groups = listOf(
            Group("Things with keys", listOf("PIANO", "MAP", "FLORIDA", "ANSWER")),
            Group("___ cake", listOf("SPONGE", "CUP", "PAN", "CHEESE")),
            Group("Things you can draw", listOf("BATH", "SWORD", "BREATH", "BLANK")),
            Group("Hidden body parts", listOf("CHINA", "LEGEND", "ARMADA", "SHIPYARD")),
        ),
    )

    val built: BuiltPuzzle by lazy { GridBuilder().build(authored, seed = 42) }
}
