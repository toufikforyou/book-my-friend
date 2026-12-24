package com.toufikhasan.bmf.ui.you

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.toufikhasan.bmf.AppViewModel
import com.toufikhasan.bmf.BuildConfig
import com.toufikhasan.bmf.catalog.Catalog
import com.toufikhasan.bmf.model.AppLanguage
import com.toufikhasan.bmf.model.Settings
import com.toufikhasan.bmf.model.ThemeMode
import com.toufikhasan.bmf.store.DayMinutes
import com.toufikhasan.bmf.text.Strings
import com.toufikhasan.bmf.ui.components.ChoiceRow
import com.toufikhasan.bmf.ui.components.Stepper
import com.toufikhasan.bmf.ui.theme.highlight

private const val GOAL_STEP = 5
private const val CHART_HEIGHT = 120

@Composable
fun YouScreen(model: AppViewModel) {
    val strings = model.strings
    val settings = model.state.settings
    var confirmClear by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).testTag("you"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.widthIn(max = 600.dp).padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                model.state.readerName.ifBlank { strings.navYou },
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            WeekCard(model, strings, settings)
            Text(
                strings.settings,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Setting(strings.yourName) {
                OutlinedTextField(
                    value = model.state.readerName,
                    onValueChange = { model.store.rename(it.trimStart().take(30)) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Setting(strings.languageLabel) {
                ChoiceRow(
                    options = AppLanguage.entries,
                    selected = settings.language,
                    label = strings::languageName,
                    onSelect = { model.store.updateSettings(settings.copy(language = it)) },
                )
            }
            Setting(strings.appearance) {
                ChoiceRow(
                    options = ThemeMode.entries,
                    selected = settings.themeMode,
                    label = strings::themeMode,
                    onSelect = { model.store.updateSettings(settings.copy(themeMode = it)) },
                )
            }
            TextButton(onClick = { confirmClear = true }) {
                Text(
                    strings.clearData,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            Text(
                strings.version(BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(strings.clearDataTitle, style = MaterialTheme.typography.titleLarge) },
            text = { Text(strings.clearDataBody, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClear = false
                        model.store.clearEverything()
                    },
                ) {
                    Text(strings.clearData, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text(strings.cancel) }
            },
        )
    }
}

@Composable
private fun Setting(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        content()
    }
}

@Composable
private fun WeekCard(model: AppViewModel, strings: Strings, settings: Settings) {
    val week = model.read { week() }
    val goal = settings.dailyGoalMinutes
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Fact(strings.today, strings.minutes(model.read { todayMinutes() }), Modifier.weight(1f))
            Fact(strings.streak, strings.days(model.read { streak() }), Modifier.weight(1f))
            Fact(strings.finished, strings.number(model.read { finishedBooks().size }), Modifier.weight(1f))
        }
        WeekChart(week, goal, strings)
        Stepper(
            title = strings.dailyGoal,
            value = strings.minutes(goal),
            decreaseLabel = strings.shorterGoal,
            increaseLabel = strings.longerGoal,
            canDecrease = goal > Settings.MIN_GOAL,
            canIncrease = goal < Settings.MAX_GOAL,
            onDecrease = { model.store.updateSettings(settings.copy(dailyGoalMinutes = goal - GOAL_STEP)) },
            onIncrease = { model.store.updateSettings(settings.copy(dailyGoalMinutes = goal + GOAL_STEP)) },
        )
    }
}

@Composable
private fun Fact(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WeekChart(week: List<DayMinutes>, goal: Int, strings: Strings) {
    val peak = maxOf(goal, week.maxOf { it.minutes })
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
        week.forEachIndexed { index, day ->
            val label = "${strings.weekday(day.weekday)}, ${strings.minutes(day.minutes)}"
            Column(
                Modifier.weight(1f).clearAndSetSemantics { contentDescription = label },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val height = (CHART_HEIGHT * day.minutes / peak).coerceAtLeast(4)
                val color = if (day.minutes == 0) {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                } else {
                    Catalog.books[index % Catalog.books.size].palette.highlight()
                }
                Box(Modifier.height(CHART_HEIGHT.dp), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(height.dp)
                            .background(color, RoundedCornerShape(5.dp)),
                    )
                }
                Text(
                    strings.weekday(day.weekday),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}
