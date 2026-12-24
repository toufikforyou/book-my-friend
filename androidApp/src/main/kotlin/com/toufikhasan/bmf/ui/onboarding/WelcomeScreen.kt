package com.toufikhasan.bmf.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.toufikhasan.bmf.AppViewModel
import com.toufikhasan.bmf.art.BookArt
import com.toufikhasan.bmf.catalog.Catalog
import com.toufikhasan.bmf.model.AppLanguage
import com.toufikhasan.bmf.ui.components.ArtworkView
import com.toufikhasan.bmf.ui.components.PillButton
import com.toufikhasan.bmf.ui.theme.toColor

@Composable
fun WelcomeScreen(model: AppViewModel) {
    val strings = model.strings
    val settings = model.state.settings
    val book = Catalog.books.first { it.id == "treasure_island" }
    var name by rememberSaveable { mutableStateOf("") }
    val finish = { model.store.completeOnboarding(name) }

    Box(Modifier.fillMaxSize().background(book.palette.deep.toColor())) {
        Column(
            Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier.fillMaxWidth().background(book.palette.base.toColor()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.widthIn(max = 600.dp)) {
                    val other = if (settings.language == AppLanguage.ENGLISH) AppLanguage.BANGLA else AppLanguage.ENGLISH
                    Column(Modifier.statusBarsPadding().padding(horizontal = 24.dp)) {
                        TextButton(
                            onClick = { model.store.updateSettings(settings.copy(language = other)) },
                            modifier = Modifier.align(Alignment.End),
                        ) {
                            Text(strings.languageName(other), color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                        Text(
                            strings.welcomeTitle,
                            color = Color.White,
                            style = MaterialTheme.typography.displayLarge,
                        )
                    }
                    ArtworkView(BookArt.hero(book), Modifier.fillMaxWidth())
                }
            }
            Column(
                Modifier
                    .widthIn(max = 600.dp)
                    .navigationBarsPadding()
                    .padding(24.dp),
            ) {
                Text(strings.welcomeBody, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(20.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(30) },
                    label = { Text(strings.yourName) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.6f),
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.85f),
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { finish() }),
                    modifier = Modifier.fillMaxWidth().testTag("name"),
                )
                Spacer(Modifier.height(16.dp))
                PillButton(
                    text = if (name.isBlank()) strings.skipForNow else strings.startReading,
                    onClick = finish,
                    background = Color.White,
                    content = book.palette.deep.toColor(),
                    modifier = Modifier.testTag("start"),
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    strings.privacyNote,
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
