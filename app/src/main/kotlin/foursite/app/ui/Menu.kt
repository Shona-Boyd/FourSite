package foursite.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import foursite.app.ThemeChoice
import androidx.compose.ui.semantics.heading
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import foursite.app.R
import foursite.app.Settings

/**
 * The accessibility choices as the screens use them (FR-19): the player's [Settings], with the
 * phone's text size and animation setting already taken into account.
 */
@Immutable
data class UiSettings(
    val largeLetters: Boolean = false,
    val groupSymbols: Boolean = false,
    val motion: Boolean = true,
    val hideTimer: Boolean = false,
    val vibration: Boolean = true,
)

val LocalUiSettings = staticCompositionLocalOf { UiSettings() }

/** What the menu button in each screen's header opens. Null where a screen has no menu. */
class MenuActions(val puzzleId: String, val onAccessibility: () -> Unit)

val LocalMenu = staticCompositionLocalOf<MenuActions?> { null }

/** Shapes that mark solved groups when symbols are on, by the order the groups were solved. */
internal val GROUP_SYMBOLS = listOf("\u25CF", "\u25B2", "\u25A0", "\u25C6")

internal fun groupSymbolFor(slot: Int): String = GROUP_SYMBOLS[slot % GROUP_SYMBOLS.size]

/** The menu button at the top right of each screen: Accessibility and Send feedback. */
@Composable
internal fun MenuButton(actions: MenuActions) {
    var open by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val sendFeedback = rememberFeedbackAction(actions.puzzleId) { message = it }
    val ink = MaterialTheme.colorScheme.onBackground
    val label = stringResource(R.string.menu_button)
    Box {
        IconButton(
            onClick = { open = true },
            modifier = Modifier.size(48.dp).semantics { contentDescription = label },
        ) {
            Canvas(modifier = Modifier.size(22.dp)) {
                val stroke = 2.5.dp.toPx()
                listOf(0.2f, 0.5f, 0.8f).forEachIndexed { i, y ->
                    // Hand-drawn feel: each line a little shorter or longer than the last.
                    val end = size.width * listOf(1f, 0.82f, 0.94f)[i]
                    drawLine(ink, Offset(0f, size.height * y), Offset(end, size.height * y), stroke, StrokeCap.Round)
                }
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_accessibility), fontWeight = FontWeight.Bold) },
                onClick = {
                    open = false
                    actions.onAccessibility()
                },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feedback_button), fontWeight = FontWeight.Bold) },
                onClick = {
                    open = false
                    sendFeedback()
                },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
    message?.let { FeedbackMessage(it) { message = null } }
}

/**
 * The Accessibility page (FR-19): six switches that change how the game looks and feels. A first
 * draft for the owner's markup. TalkBack and text size are the phone's own settings, so the page
 * says FourSite follows them rather than offering its own.
 */
@Composable
internal fun AccessibilityScreen(
    settings: Settings,
    largeLetters: Boolean,
    phoneMotionOff: Boolean,
    onChange: ((Settings) -> Settings) -> Unit,
    onDone: () -> Unit,
) {
    Page {
        Header(title = stringResource(R.string.a11y_title), greeting = stringResource(R.string.a11y_greeting))
        Text(
            text = stringResource(R.string.a11y_phone_note),
            style = MaterialTheme.typography.bodyMedium,
            color = LocalGameColors.current.muted,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        ThemeCard(choice = settings.theme, onPick = { picked -> onChange { it.copy(theme = picked) } })
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SettingRow(
                title = stringResource(R.string.a11y_large_title),
                detail = stringResource(R.string.a11y_large_detail),
                checked = largeLetters,
                onChange = { on -> onChange { it.copy(largeLetters = on) } },
            )
            SettingRow(
                title = stringResource(R.string.a11y_contrast_title),
                detail = stringResource(R.string.a11y_contrast_detail),
                checked = settings.highContrast,
                onChange = { on -> onChange { it.copy(highContrast = on) } },
            )
            SettingRow(
                title = stringResource(R.string.a11y_symbols_title),
                detail = stringResource(R.string.a11y_symbols_detail, GROUP_SYMBOLS.joinToString(" ")),
                checked = settings.groupSymbols,
                onChange = { on -> onChange { it.copy(groupSymbols = on) } },
            )
            SettingRow(
                title = stringResource(R.string.a11y_motion_title),
                detail = stringResource(
                    if (phoneMotionOff) R.string.a11y_motion_detail_phone else R.string.a11y_motion_detail,
                ),
                checked = settings.reduceMotion || phoneMotionOff,
                enabled = !phoneMotionOff,
                onChange = { on -> onChange { it.copy(reduceMotion = on) } },
            )
            SettingRow(
                title = stringResource(R.string.a11y_timer_title),
                detail = stringResource(R.string.a11y_timer_detail),
                checked = settings.hideTimer,
                onChange = { on -> onChange { it.copy(hideTimer = on) } },
            )
            SettingRow(
                title = stringResource(R.string.a11y_vibration_title),
                detail = stringResource(R.string.a11y_vibration_detail),
                checked = settings.vibration,
                onChange = { on -> onChange { it.copy(vibration = on) } },
            )
        }
        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            shape = RoundedCornerShape(50),
        ) {
            Text(
                text = stringResource(R.string.a11y_done),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

/** Light, dark, or whatever the phone uses (FR-20). Three radio rows, each a full-width target. */
@Composable
private fun ThemeCard(choice: ThemeChoice, onPick: (ThemeChoice) -> Unit) {
    val colors = LocalGameColors.current
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 1.dp, shape = shape)
            .background(colors.cellFill, shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(R.string.a11y_theme_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.a11y_theme_detail),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted,
        )
        Column(modifier = Modifier.selectableGroup().padding(top = 4.dp)) {
            listOf(
                ThemeChoice.SYSTEM to R.string.a11y_theme_system,
                ThemeChoice.LIGHT to R.string.a11y_theme_light,
                ThemeChoice.DARK to R.string.a11y_theme_dark,
            ).forEach { (option, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .selectable(selected = choice == option, role = Role.RadioButton, onClick = { onPick(option) }),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RadioButton(
                        selected = choice == option,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = MaterialTheme.colorScheme.primary,
                            unselectedColor = colors.muted,
                        ),
                    )
                    Text(text = stringResource(label), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

/** One choice on a card: its name, a line on what it does, and a switch. The whole card toggles. */
@Composable
private fun SettingRow(
    title: String,
    detail: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    val colors = LocalGameColors.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 1.dp, shape = shape)
            .background(colors.cellFill, shape)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Text(text = detail, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
        }
        // The card handles the tap, so the switch itself only shows the state.
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                uncheckedTrackColor = colors.selected,
                uncheckedThumbColor = colors.muted,
                uncheckedBorderColor = colors.muted,
            ),
        )
    }
}
