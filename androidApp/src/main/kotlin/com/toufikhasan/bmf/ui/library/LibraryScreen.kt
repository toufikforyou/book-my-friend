package com.toufikhasan.bmf.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.toufikhasan.bmf.AppViewModel
import com.toufikhasan.bmf.R
import com.toufikhasan.bmf.catalog.Catalog
import com.toufikhasan.bmf.model.Book
import com.toufikhasan.bmf.model.Highlight
import com.toufikhasan.bmf.text.Strings
import com.toufikhasan.bmf.ui.components.EmptyMessage
import com.toufikhasan.bmf.ui.components.IconAction
import com.toufikhasan.bmf.ui.components.SpineStack
import com.toufikhasan.bmf.ui.theme.readingFont
import com.toufikhasan.bmf.ui.theme.toColor

private enum class Shelf { READING, SAVED, FINISHED, HIGHLIGHTS }

private fun Shelf.label(strings: Strings): String = when (this) {
    Shelf.READING -> strings.reading
    Shelf.SAVED -> strings.saved
    Shelf.FINISHED -> strings.finished
    Shelf.HIGHLIGHTS -> strings.highlights
}

@Composable
fun LibraryScreen(
    model: AppViewModel,
    onOpen: (String) -> Unit,
    onRead: (String) -> Unit,
    onBrowse: () -> Unit,
) {
    val strings = model.strings
    var shelf by rememberSaveable { mutableStateOf(Shelf.READING) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().testTag("library"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                strings.navLibrary,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            ShelfTabs(shelf, strings, onSelect = { shelf = it })
            Box(Modifier.padding(horizontal = 24.dp)) {
                when (shelf) {
                    Shelf.READING -> Books(
                        books = model.read { readingBooks() },
                        empty = strings.emptyReading,
                        strings = strings,
                        onOpen = onRead,
                        onBrowse = onBrowse,
                        trailing = { book -> strings.percent(model.read { progress(book.id) }) },
                    )
                    Shelf.SAVED -> Books(model.read { savedBooks() }, strings.emptySaved, strings, onOpen, onBrowse)
                    Shelf.FINISHED -> Books(model.read { finishedBooks() }, strings.emptyFinished, strings, onOpen, onBrowse)
                    Shelf.HIGHLIGHTS -> Highlights(
                        highlights = model.state.highlights,
                        strings = strings,
                        onRead = onRead,
                        onRemove = model.store::removeHighlight,
                        onBrowse = onBrowse,
                    )
                }
            }
        }
    }
}

@Composable
private fun ShelfTabs(selected: Shelf, strings: Strings, onSelect: (Shelf) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Shelf.entries.forEach { shelf ->
            val isSelected = shelf == selected
            Column(
                Modifier
                    .width(IntrinsicSize.Max)
                    .clip(RoundedCornerShape(8.dp))
                    .selectable(isSelected, role = Role.Tab) { onSelect(shelf) }
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val color = if (isSelected) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(shelf.label(strings), style = MaterialTheme.typography.titleSmall, color = color)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                            RoundedCornerShape(2.dp),
                        ),
                )
            }
        }
    }
}

@Composable
private fun Books(
    books: List<Book>,
    empty: String,
    strings: Strings,
    onOpen: (String) -> Unit,
    onBrowse: () -> Unit,
    trailing: (Book) -> String? = { null },
) {
    if (books.isEmpty()) {
        EmptyMessage(empty, strings.browseBooks, onBrowse)
    } else {
        SpineStack(books, strings, onOpen = { onOpen(it.id) }, trailing = trailing)
    }
}

@Composable
private fun Highlights(
    highlights: List<Highlight>,
    strings: Strings,
    onRead: (String) -> Unit,
    onRemove: (String) -> Unit,
    onBrowse: () -> Unit,
) {
    if (highlights.isEmpty()) {
        EmptyMessage(strings.emptyHighlights, strings.browseBooks, onBrowse)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        highlights.forEach { highlight ->
            val book = Catalog.find(highlight.bookId) ?: return@forEach
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { onRead(book.id) },
            ) {
                Box(Modifier.width(8.dp).fillMaxHeight().background(book.palette.base.toColor()))
                Column(Modifier.weight(1f).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        highlight.quote,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = readingFont(book)),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        book.spineTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconAction(
                    icon = R.drawable.ic_close,
                    label = strings.remove,
                    onClick = { onRemove(highlight.id) },
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
