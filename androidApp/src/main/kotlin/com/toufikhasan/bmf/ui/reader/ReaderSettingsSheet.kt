package com.toufikhasan.bmf.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.toufikhasan.bmf.model.ReaderTheme
import com.toufikhasan.bmf.model.Settings
import com.toufikhasan.bmf.text.Strings
import com.toufikhasan.bmf.ui.components.Stepper
import com.toufikhasan.bmf.ui.theme.toColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsSheet(
    settings: Settings,
    strings: Strings,
    onChange: (Settings) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp).testTag("settings-sheet"),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Stepper(
                title = strings.textSize,
                value = strings.number(settings.textSize),
                decreaseLabel = strings.smallerText,
                increaseLabel = strings.largerText,
                canDecrease = settings.textSize > Settings.MIN_TEXT_SIZE,
                canIncrease = settings.textSize < Settings.MAX_TEXT_SIZE,
                onDecrease = { onChange(settings.copy(textSize = settings.textSize - 1)) },
                onIncrease = { onChange(settings.copy(textSize = settings.textSize + 1)) },
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.pageColor, style = MaterialTheme.typography.titleSmall)
                Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ReaderTheme.entries.forEach { theme ->
                        val selected = theme == settings.readerTheme
                        val shape = RoundedCornerShape(16.dp)
                        Text(
                            strings.readerTheme(theme),
                            color = theme.text.toColor(),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(shape)
                                .background(theme.background.toColor())
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = shape,
                                )
                                .selectable(selected, role = Role.RadioButton) {
                                    onChange(settings.copy(readerTheme = theme))
                                }
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .padding(vertical = 16.dp),
                        )
                    }
                }
            }
        }
    }
}
