package foursite.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import foursite.app.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import foursite.app.Feedback
import foursite.app.GameViewModel
import foursite.app.R
import foursite.app.ScreenState
import foursite.core.GameState
import foursite.core.Phase

@Composable
fun GameScreen(viewModel: GameViewModel, settings: Settings, onChangeSettings: ((Settings) -> Settings) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showingAccessibility by rememberSaveable { mutableStateOf(false) }
    val fontScale = LocalDensity.current.fontScale
    val phoneMotionOff = phoneAnimationsOff()
    val largeLetters = settings.largeLettersFor(fontScale)
    val ui = UiSettings(
        largeLetters = largeLetters,
        groupSymbols = settings.groupSymbols,
        motion = !(settings.reduceMotion || phoneMotionOff),
        hideTimer = settings.hideTimer,
        vibration = settings.vibration,
    )
    val puzzleId = (state as? ScreenState.Playing)?.puzzle?.id.orEmpty()
    val menu = MenuActions(puzzleId = puzzleId, onAccessibility = { showingAccessibility = true })
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onPause() }
        LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onResume() }
        // Back from a puzzle goes to the pack, with the puzzle saved where it stands.
        BackHandler(enabled = state is ScreenState.Playing) { viewModel.onBackToPack() }
        // Back from the Accessibility page goes to the screen it was opened from.
        BackHandler(enabled = showingAccessibility) { showingAccessibility = false }
        CompositionLocalProvider(LocalUiSettings provides ui, LocalMenu provides menu) {
            (state as? ScreenState.Playing)?.let { Buzz(it.game, enabled = ui.vibration) }
            if (showingAccessibility) {
                CompositionLocalProvider(LocalMenu provides null) {
                    AccessibilityScreen(
                        settings = settings,
                        largeLetters = largeLetters,
                        phoneMotionOff = phoneMotionOff,
                        onChange = onChangeSettings,
                        onDone = { showingAccessibility = false },
                    )
                }
            } else {
                Screen(state, viewModel)
            }
        }
    }
}

@Composable
private fun Screen(state: ScreenState, viewModel: GameViewModel) {
    when (state) {
        is ScreenState.Pack -> PackScreen(state = state, onOpen = viewModel::onOpenPuzzle)
        ScreenState.Loading -> Centered {
            CircularProgressIndicator()
            Text(stringResource(R.string.loading), modifier = Modifier.padding(top = 16.dp))
        }
        ScreenState.Failed -> Centered {
            Text(stringResource(R.string.load_failed), style = MaterialTheme.typography.bodyLarge)
        }
        is ScreenState.Playing -> if (state.game.phase == Phase.FINISHED) {
            Results(
                state = state,
                onNextPuzzle = viewModel::onNextPuzzle,
                onPlayAgain = viewModel::onPlayAgain,
                onAllPuzzles = viewModel::onBackToPack,
            )
        } else {
            Playing(
                state = state,
                onTap = viewModel::onTap,
                onDragStart = viewModel::onDragStart,
                onDrag = viewModel::onDrag,
                onDragEnd = viewModel::onDragEnd,
                onToggleWordList = viewModel::onToggleWordList,
                onAllPuzzles = viewModel::onBackToPack,
                sort = SortActions(
                    onPick = viewModel::onPickWord,
                    onCheck = viewModel::onCheckGroup,
                    onShuffle = viewModel::onShuffle,
                    onHint = viewModel::onSortHint,
                    onClear = viewModel::onClearPicks,
                ),
            )
        }
    }
}

/** True when the phone's own animations are turned off, in Android's accessibility settings. */
@Composable
private fun phoneAnimationsOff(): Boolean {
    val context = LocalContext.current
    return remember {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
}

/**
 * A short buzz when a word is found or a group is solved, and a different one for a wrong group,
 * when vibration is on (FR-19). It uses Android's touch feedback, which also follows the phone's
 * own touch vibration setting, so it needs no vibration permission.
 */
@Composable
private fun Buzz(game: GameState, enabled: Boolean) {
    val haptics = LocalHapticFeedback.current
    val now = Triple(game.found.size, game.solved.size, game.mistakes)
    var last by remember(game.puzzle.id) { mutableStateOf(now) }
    LaunchedEffect(now) {
        if (now != last) {
            if (enabled) {
                haptics.performHapticFeedback(
                    if (now.third > last.third) HapticFeedbackType.Reject else HapticFeedbackType.Confirm,
                )
            }
            last = now
        }
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { content() }
}

@Composable
private fun Playing(
    state: ScreenState.Playing,
    onTap: (foursite.core.Cell) -> Unit,
    onDragStart: (foursite.core.Cell) -> Unit,
    onDrag: (foursite.core.Cell) -> Unit,
    onDragEnd: () -> Unit,
    onToggleWordList: () -> Unit,
    onAllPuzzles: () -> Unit,
    sort: SortActions,
) {
    Page {
        if (state.game.phase == Phase.SORT) {
            SortContent(state = state, actions = sort)
        } else {
            FindContent(state, onTap, onDragStart, onDrag, onDragEnd, onToggleWordList)
        }
        BottomLinks(onAllPuzzles = onAllPuzzles)
    }
}

@Composable
private fun FindContent(
    state: ScreenState.Playing,
    onTap: (foursite.core.Cell) -> Unit,
    onDragStart: (foursite.core.Cell) -> Unit,
    onDrag: (foursite.core.Cell) -> Unit,
    onDragEnd: () -> Unit,
    onToggleWordList: () -> Unit,
) {
    val game = state.game
    val total = state.puzzle.placements.size
    Header(title = state.puzzle.title, greeting = stringResource(R.string.greeting))
    val large = LocalUiSettings.current.largeLetters
    if (large) {
        Text(
            text = stringResource(R.string.grid_large_note),
            style = MaterialTheme.typography.bodyMedium,
            color = LocalGameColors.current.muted,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp))
            .background(LocalGameColors.current.cellFill, RoundedCornerShape(16.dp))
            .padding(10.dp),
    ) {
        if (large) {
            // Large letters: each letter gets a full 48 dp square, and the grid scrolls sideways.
            // Dragging moves the grid, so a word is picked by tapping its first and last letters.
            Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                WordGrid(
                    puzzle = state.puzzle,
                    found = game.found,
                    selection = state.selection,
                    onTap = onTap,
                    onDragStart = onDragStart,
                    onDrag = onDrag,
                    onDragEnd = onDragEnd,
                    large = true,
                    modifier = Modifier.width(LARGE_CELL * state.puzzle.grid.size),
                )
            }
        } else {
            WordGrid(
                puzzle = state.puzzle,
                found = game.found,
                selection = state.selection,
                onTap = onTap,
                onDragStart = onDragStart,
                onDrag = onDrag,
                onDragEnd = onDragEnd,
            )
        }
    }
    Column(
        modifier = Modifier.padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CountLine(
                    done = game.found.size,
                    doneLabel = stringResource(R.string.found_label),
                    left = total - game.found.size,
                    spoken = stringResource(R.string.found_count, game.found.size, total - game.found.size),
                )
                Score(points = game.score)
            }
            Text(
                text = state.feedback?.let { feedbackText(it) }.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = LocalGameColors.current.muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 24.dp)
                    .padding(top = 4.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        WordList(game = game, showing = state.wordListShowing, onToggle = onToggleWordList)
        FoundTray(words = game.found)
    }
}

/**
 * The paper and the scrolling column every screen sits in. The top and sides keep clear of the
 * status bar and cutouts. The bottom inset goes inside the scroll, so the last item can scroll up
 * past the button bar instead of stopping at a hard edge above it.
 */
@Composable
internal fun Page(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().paper(LocalGameColors.current, MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                .padding(start = 16.dp, end = 16.dp, top = 32.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) { content() }
        }
    }
}

/** The name tag and the menu button, a short line above the title, and the title. */
@Composable
internal fun Header(title: String, greeting: String) {
    Column(
        modifier = Modifier.padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .rotate(-3f)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            )
            Spacer(modifier = Modifier.weight(1f))
            LocalMenu.current?.let { MenuButton(it) }
        }
        Text(
            text = greeting,
            style = MaterialTheme.typography.bodyLarge,
            color = LocalGameColors.current.muted,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.semantics { heading() },
        )
    }
}

/** "7 found · 9 left" or "2 sorted · 2 left", with the numbers in bold. */
@Composable
internal fun CountLine(done: Int, doneLabel: String, left: Int, spoken: String) {
    val number = SpanStyle(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
    val text = buildAnnotatedString {
        withStyle(number) { append(done.toString()) }
        append(" ")
        append(doneLabel)
        append("  \u00B7  ")
        withStyle(number) { append(left.toString()) }
        append(" ")
        append(stringResource(R.string.left_label))
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.SemiBold,
        color = LocalGameColors.current.muted,
        modifier = Modifier.semantics { contentDescription = spoken },
    )
}

/** "87 points", flush right on the count line, so points back shows the moment it lands. */
@Composable
internal fun Score(points: Int) {
    val spoken = pluralStringResource(R.plurals.score, points, points)
    val text = buildAnnotatedString {
        withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)) { append(points.toString()) }
        append(" ")
        append(pluralStringResource(R.plurals.score_label, points))
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.SemiBold,
        color = LocalGameColors.current.muted,
        modifier = Modifier.semantics { contentDescription = spoken },
    )
}

/**
 * Peach paper with a fine dot texture and a few big, soft circles behind everything. The circles
 * sit at fixed shares of the screen, so they land in the same places on any phone.
 */
private fun Modifier.paper(colors: GameColors, background: Color): Modifier = drawBehind {
    drawRect(background)
    val step = 14.dp.toPx()
    val dot = 1.dp.toPx()
    var y = step / 2
    while (y < size.height) {
        var x = step / 2
        while (x < size.width) {
            drawCircle(colors.paperDots, radius = dot, center = Offset(x, y))
            x += step
        }
        y += step
    }
    fun at(fx: Float, fy: Float) = Offset(size.width * fx, size.height * fy)
    val (first, second, third) = colors.circles
    drawCircle(first, radius = 60.dp.toPx(), center = at(0.12f, 0.06f))
    drawCircle(second, radius = 46.dp.toPx(), center = at(0.92f, 0.28f))
    drawCircle(second, radius = 13.dp.toPx(), center = at(0.82f, 0.04f), style = Stroke(width = 4.dp.toPx()))
    drawCircle(third, radius = 20.dp.toPx(), center = at(0.03f, 0.40f))
    drawCircle(second, radius = 72.dp.toPx(), center = at(0.10f, 0.95f))
    drawCircle(first, radius = 34.dp.toPx(), center = at(0.95f, 0.84f))
    drawCircle(third, radius = 16.5.dp.toPx(), center = at(0.68f, 0.98f), style = Stroke(width = 5.dp.toPx()))
}

@Composable
private fun feedbackText(feedback: Feedback): String = when (feedback) {
    is Feedback.Found -> stringResource(R.string.feedback_found, feedback.word)
    Feedback.AlreadyFound -> stringResource(R.string.feedback_already_found)
    is Feedback.ExtraFind -> if (feedback.points > 0) {
        pluralStringResource(R.plurals.feedback_extra_find, feedback.points, feedback.word, feedback.points)
    } else {
        stringResource(R.string.feedback_extra_find_full, feedback.word)
    }
    is Feedback.ExtraAlreadyFound -> stringResource(R.string.feedback_extra_already_found, feedback.word)
    Feedback.NoMatch -> stringResource(R.string.feedback_no_match)
    Feedback.NotALine -> stringResource(R.string.feedback_not_a_line)
    Feedback.FirstTap -> stringResource(R.string.feedback_first_tap)
}

/**
 * The word list (ADR 0010): the 16 hidden words in A to Z order, found ones ticked and muted. The
 * first look costs 1 point per word still hidden. After that, hiding and showing it is free.
 */
@Composable
private fun WordList(game: GameState, showing: Boolean, onToggle: () -> Unit) {
    val colors = LocalGameColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showing) {
            val words = game.puzzle.placements.map { it.word }.sorted()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.cellFill, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                words.chunked(WORD_LIST_COLUMNS).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { word ->
                            val got = word in game.found
                            val spoken = if (got) stringResource(R.string.word_list_found, word) else word
                            Text(
                                text = if (got) "\u2713 $word" else word,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (got) FontWeight.Medium else FontWeight.ExtraBold,
                                color = if (got) colors.muted else MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                modifier = Modifier.weight(1f).semantics { contentDescription = spoken },
                            )
                        }
                        repeat(WORD_LIST_COLUMNS - row.size) { Box(Modifier.weight(1f)) }
                    }
                }
            }
        }
        val label = when {
            showing -> stringResource(R.string.word_list_hide)
            game.wordListOpen -> stringResource(R.string.word_list_show)
            else -> stringResource(R.string.word_list_show_price, game.wordListPrice)
        }
        OutlinedButton(
            onClick = onToggle,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(50),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
        ) {
            Text(text = label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        val paid = game.wordListCost
        Text(
            text = if (paid == null) {
                stringResource(R.string.word_list_price_note)
            } else {
                pluralStringResource(R.plurals.word_list_paid_note, paid, paid)
            },
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private const val WORD_LIST_COLUMNS = 4

/** The side of one letter's square with large letters on: a full touch target. */
private val LARGE_CELL = 48.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoundTray(words: List<String>) {
    val colors = LocalGameColors.current
    if (words.isEmpty()) {
        Text(
            text = stringResource(R.string.tray_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted,
        )
        return
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        words.forEachIndexed { index, word ->
            val shape = RoundedCornerShape(10.dp)
            Box(
                modifier = Modifier
                    .rotate(CHIP_TILTS[index % CHIP_TILTS.size])
                    .drawBehind {
                        val offset = 2.dp.toPx()
                        drawRoundRect(
                            color = colors.loopFor(index),
                            topLeft = Offset(offset, offset),
                            size = size,
                            cornerRadius = CornerRadius(10.dp.toPx()),
                        )
                    }
                    .background(colors.chip, shape)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = word,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.onChip,
                )
            }
        }
    }
}

/** A small, fixed tilt for each found-word chip, in degrees, so the tray feels placed by hand. */
internal val CHIP_TILTS = listOf(-3f, 2f, -1.5f, 3f, -2.5f, 1.5f, -1f)
