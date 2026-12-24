package com.toufikhasan.bmf.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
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
import com.toufikhasan.bmf.R
import com.toufikhasan.bmf.art.BookArt
import com.toufikhasan.bmf.model.Book
import com.toufikhasan.bmf.store.AppStore
import com.toufikhasan.bmf.ui.components.ArtworkView
import com.toufikhasan.bmf.ui.components.FactLine
import com.toufikhasan.bmf.ui.components.IconAction
import com.toufikhasan.bmf.ui.components.PillButton
import com.toufikhasan.bmf.ui.components.statusBarStrip
import com.toufikhasan.bmf.ui.components.trimToLines
import com.toufikhasan.bmf.ui.theme.toColor

@Composable
fun DetailScreen(model: AppViewModel, book: Book, onBack: () -> Unit, onRead: () -> Unit) {
    val strings = model.strings
    val progress = model.read { progress(book.id) }
    val saved = model.read { isSaved(book.id) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarStrip(book.palette.base.toColor())
            .verticalScroll(rememberScrollState())
            .testTag("detail"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
                .background(book.palette.base.toColor()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = 600.dp)) {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconAction(R.drawable.ic_arrow_back, strings.back, onBack, tint = Color.White)
                    IconAction(
                        icon = if (saved) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border,
                        label = if (saved) strings.removeBook else strings.saveBook,
                        onClick = { model.store.toggleSaved(book.id) },
                        tint = Color.White,
                        modifier = Modifier.testTag("save"),
                    )
                }
                Column(
                    Modifier.padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val titleStyle = if (book.title.length > 22) {
                        MaterialTheme.typography.displayMedium
                    } else {
                        MaterialTheme.typography.displayLarge
                    }
                    Text(
                        book.title,
                        color = Color.White,
                        style = titleStyle,
                        modifier = Modifier.trimToLines(titleStyle),
                    )
                    Text(book.author, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                }
                ArtworkView(BookArt.hero(book), Modifier.fillMaxWidth())
            }
        }
        Column(
            Modifier
                .widthIn(max = 600.dp)
                .navigationBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PillButton(
                text = when {
                    progress >= AppStore.FINISHED -> strings.readAgain
                    progress > 0 -> strings.keepReading
                    else -> strings.startReading
                },
                trailing = if (progress > 0 && progress < AppStore.FINISHED) strings.percent(progress) else null,
                onClick = onRead,
                background = book.palette.base.toColor(),
                content = Color.White,
                modifier = Modifier.testTag("read"),
            )
            FactLine(
                listOf(strings.category(book.category), strings.sampleNote, strings.minutes(book.readingMinutes)),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                strings.aboutBook,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 6.dp),
            )
            Text(
                book.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}
