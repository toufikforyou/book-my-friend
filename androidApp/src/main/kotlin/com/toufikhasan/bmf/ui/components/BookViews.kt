package com.toufikhasan.bmf.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.toufikhasan.bmf.art.BookArt
import com.toufikhasan.bmf.model.Book
import com.toufikhasan.bmf.text.Strings
import com.toufikhasan.bmf.ui.theme.toColor

private val spineInsets = listOf(14 to 28, 0 to 0, 10 to 14, 22 to 30, 4 to 18, 16 to 6, 8 to 34)

@Composable
fun BookCover(book: Book, modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(10.dp))
            .background(book.palette.base.toColor())
            .clearAndSetSemantics {},
    ) {
        val titleScale = if (book.title.length > 22) 0.105f else 0.135f
        val titleSize = with(LocalDensity.current) { (maxWidth * titleScale).toSp() }
        ArtworkView(BookArt.cover(book), Modifier.fillMaxSize())
        Text(
            text = book.title,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = titleSize, lineHeight = titleSize * 1.1f),
            modifier = Modifier.padding(horizontal = maxWidth * 0.08f, vertical = maxWidth * 0.09f),
        )
    }
}

@Composable
fun BookCoverTile(book: Book, strings: Strings, onClick: () -> Unit, modifier: Modifier = Modifier) {
    BookCover(
        book,
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = strings.coverLabel(book.title, book.author) },
    )
}

@Composable
fun SpineStack(
    books: List<Book>,
    strings: Strings,
    onOpen: (Book) -> Unit,
    modifier: Modifier = Modifier,
    trailing: (Book) -> String? = { null },
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        books.forEachIndexed { index, book ->
            val (start, end) = spineInsets[index % spineInsets.size]
            BookSpine(
                book = book,
                trailing = trailing(book),
                label = strings.coverLabel(book.title, book.author),
                onClick = { onOpen(book) },
                modifier = Modifier.padding(start = start.dp, end = end.dp),
            )
        }
    }
}

@Composable
private fun BookSpine(
    book: Book,
    trailing: String?,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = book.palette.accent.toColor()
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(book.palette.base.toColor())
            .clickable(role = Role.Button, onClickLabel = null, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = label },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(16.dp))
        Box(Modifier.width(7.dp).fillMaxHeight().background(accent))
        Text(
            text = book.spineTitle,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .clearAndSetSemantics {},
        )
        if (trailing == null) {
            Box(Modifier.size(12.dp).background(accent, CircleShape))
        } else {
            Text(trailing, color = Color.White, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.width(16.dp))
    }
}
