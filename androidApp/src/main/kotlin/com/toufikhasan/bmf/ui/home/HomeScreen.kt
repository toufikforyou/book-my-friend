package com.toufikhasan.bmf.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.toufikhasan.bmf.AppViewModel
import com.toufikhasan.bmf.art.BookArt
import com.toufikhasan.bmf.model.Book
import com.toufikhasan.bmf.store.AppStore
import com.toufikhasan.bmf.text.Strings
import com.toufikhasan.bmf.ui.components.ArtworkView
import com.toufikhasan.bmf.ui.components.PillButton
import com.toufikhasan.bmf.ui.components.SpineStack
import com.toufikhasan.bmf.ui.components.statusBarStrip
import com.toufikhasan.bmf.ui.components.trimToLines
import com.toufikhasan.bmf.ui.theme.toColor

@Composable
fun HomeScreen(model: AppViewModel, onOpen: (String) -> Unit, onRead: (String) -> Unit) {
    val strings = model.strings
    val hero = model.read { heroBook() }
    val shelf = model.read { shelfBooks() }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarStrip(hero.palette.base.toColor())
            .verticalScroll(rememberScrollState())
            .testTag("home"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Hero(
            book = hero,
            progress = model.read { progress(hero.id) },
            greeting = strings.greeting(model.read { dayPart() }, model.state.readerName),
            strings = strings,
            onOpen = { onOpen(hero.id) },
            onRead = { onRead(hero.id) },
        )
        Column(Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(horizontal = 24.dp, vertical = 22.dp)) {
            Text(
                strings.yourShelf,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(12.dp))
            SpineStack(shelf, strings, onOpen = { onOpen(it.id) })
        }
    }
}

@Composable
private fun Hero(
    book: Book,
    progress: Double,
    greeting: String,
    strings: Strings,
    onOpen: () -> Unit,
    onRead: () -> Unit,
) {
    val action = when {
        progress >= AppStore.FINISHED -> strings.readAgain
        progress > 0 -> strings.keepReading
        else -> strings.startReading
    }
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
            .background(book.palette.base.toColor()),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(Modifier.widthIn(max = 600.dp)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = strings.aboutBook, onClick = onOpen)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 24.dp, end = 24.dp, top = 18.dp),
            ) {
                Text(greeting, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                Text(
                    book.spineTitle,
                    color = Color.White,
                    style = MaterialTheme.typography.displayLarge,
                    modifier = Modifier.testTag("hero-title").trimToLines(MaterialTheme.typography.displayLarge),
                )
                Spacer(Modifier.height(6.dp))
                Text(book.author, color = Color.White, style = MaterialTheme.typography.bodyLarge)
            }
            Box(contentAlignment = Alignment.BottomCenter) {
                ArtworkView(BookArt.hero(book), Modifier.fillMaxWidth())
                PillButton(
                    text = action,
                    trailing = if (progress > 0 && progress < AppStore.FINISHED) {
                        strings.percent(progress)
                    } else {
                        strings.minutes(book.readingMinutes)
                    },
                    onClick = onRead,
                    background = Color.White,
                    content = book.palette.deep.toColor(),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp).testTag("hero-read"),
                )
            }
        }
    }
}
