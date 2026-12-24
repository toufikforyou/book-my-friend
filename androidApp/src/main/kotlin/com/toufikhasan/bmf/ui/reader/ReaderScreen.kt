package com.toufikhasan.bmf.ui.reader

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.toufikhasan.bmf.AppViewModel
import com.toufikhasan.bmf.R
import com.toufikhasan.bmf.model.Book
import com.toufikhasan.bmf.model.Highlight
import com.toufikhasan.bmf.model.HighlightColor
import com.toufikhasan.bmf.model.ReaderTheme
import com.toufikhasan.bmf.store.AppStore
import com.toufikhasan.bmf.text.BookText
import com.toufikhasan.bmf.text.BookTextLoader
import com.toufikhasan.bmf.text.Paragraph
import com.toufikhasan.bmf.text.Strings
import com.toufikhasan.bmf.ui.components.IconAction
import com.toufikhasan.bmf.ui.components.PillButton
import com.toufikhasan.bmf.ui.components.ProgressLine
import com.toufikhasan.bmf.ui.components.statusBarStrip
import com.toufikhasan.bmf.ui.theme.readingFont
import com.toufikhasan.bmf.ui.theme.toColor
import kotlinx.coroutines.flow.distinctUntilChanged

private data class Place(val offset: Int, val progress: Double)

private const val LEADING_ITEMS = 1

@Composable
fun ReaderScreen(model: AppViewModel, book: Book, onClose: () -> Unit) {
    val strings = model.strings
    val settings = model.state.settings
    val text = remember(book.id) { BookTextLoader.load(book) }
    val startOffset = remember(book.id) {
        if (model.store.progress(book.id) >= AppStore.FINISHED) 0 else model.store.offset(book.id)
    }
    val startParagraph = remember(book.id) { text.paragraphIndexAt(startOffset) }
    val list = rememberLazyListState(
        initialFirstVisibleItemIndex = if (startOffset == 0) 0 else startParagraph + LEADING_ITEMS,
    )
    var progress by remember(book.id) { mutableStateOf(model.store.progress(book.id)) }
    var showControls by rememberSaveable { mutableStateOf(true) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    ReadingTimer(onElapsed = model.store::recordReading)

    LaunchedEffect(book.id) {
        restorePlace(list, text, startOffset, startParagraph)
        snapshotFlow { list.place(text) }
            .distinctUntilChanged()
            .collect { place ->
                if (place != null) {
                    progress = place.progress
                    model.store.savePosition(book.id, place.offset, place.progress)
                }
            }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(settings.readerTheme.background.toColor())
            .statusBarStrip(book.palette.base.toColor()),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            state = list,
            contentPadding = PaddingValues(bottom = 140.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().testTag("reader"),
        ) {
            item(key = "header") {
                ReaderHeader(
                    book = book,
                    title = text.chapterTitle,
                    saved = model.read { isSaved(book.id) },
                    strings = strings,
                    onBack = onClose,
                    onSave = { model.store.toggleSaved(book.id) },
                )
            }
            itemsIndexed(text.paragraphs, key = { index, _ -> index }) { _, paragraph ->
                ParagraphView(
                    paragraph = paragraph,
                    style = TextStyle(
                        fontFamily = readingFont(book),
                        fontSize = settings.textSize.sp,
                        lineHeight = (settings.textSize * if (book.isBangla) 1.8f else 1.62f).sp,
                        color = settings.readerTheme.text.toColor(),
                    ),
                    highlights = model.read { highlights(book.id) },
                    theme = settings.readerTheme,
                    strings = strings,
                    onTap = { showControls = !showControls },
                    onHighlight = { color ->
                        model.store.addHighlight(book.id, paragraph.start, paragraph.end, paragraph.text, color)
                    },
                    onRemove = model.store::removeHighlight,
                )
            }
            item(key = "end") {
                Column(
                    Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 28.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        strings.endOfSample,
                        style = MaterialTheme.typography.titleSmall,
                        color = settings.readerTheme.text.toColor(),
                    )
                    PillButton(
                        text = strings.finishBook,
                        onClick = {
                            model.store.savePosition(book.id, text.body.length, 1.0)
                            onClose()
                        },
                        background = book.palette.base.toColor(),
                        content = Color.White,
                        modifier = Modifier.testTag("finish"),
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            ReaderControls(
                book = book,
                progress = progress,
                page = settings.readerTheme.background.toColor(),
                strings = strings,
                onSettings = { showSettings = true },
            )
        }
    }

    if (showSettings) {
        ReaderSettingsSheet(
            settings = settings,
            strings = strings,
            onChange = model.store::updateSettings,
            onDismiss = { showSettings = false },
        )
    }
}

@Composable
private fun ReadingTimer(onElapsed: (Int) -> Unit) {
    LifecycleResumeEffect(Unit) {
        val startedAt = SystemClock.elapsedRealtime()
        onPauseOrDispose {
            onElapsed(((SystemClock.elapsedRealtime() - startedAt) / 1000).toInt())
        }
    }
}

private suspend fun restorePlace(list: LazyListState, text: BookText, offset: Int, paragraphIndex: Int) {
    if (offset == 0) return
    val paragraph = text.paragraphs[paragraphIndex]
    val itemIndex = paragraphIndex + LEADING_ITEMS
    list.scrollToItem(itemIndex)
    val item = list.layoutInfo.visibleItemsInfo.firstOrNull { it.index == itemIndex } ?: return
    val fraction = (offset - paragraph.start).toFloat() / paragraph.text.length
    list.scrollToItem(itemIndex, (item.size * fraction).toInt())
}

private fun LazyListState.place(text: BookText): Place? {
    val info = layoutInfo
    val visible = info.visibleItemsInfo
    if (visible.isEmpty()) return null
    val top = text.offsetAt(visible.first().index, -visible.first().offset, visible.first().size)
    val last = visible.last()
    val bottom = text.offsetAt(last.index, info.viewportEndOffset - last.offset, last.size)
    val remaining = text.body.length - bottom
    val progress = if (top == 0) 0.0 else top.toDouble() / (top + remaining)
    return Place(top, progress)
}

private fun BookText.offsetAt(itemIndex: Int, pixels: Int, size: Int): Int {
    val index = itemIndex - LEADING_ITEMS
    if (index < 0) return 0
    val paragraph = paragraphs.getOrNull(index) ?: return body.length
    val fraction = (pixels.toFloat() / size.coerceAtLeast(1)).coerceIn(0f, 1f)
    return paragraph.start + (paragraph.text.length * fraction).toInt()
}

@Composable
private fun ReaderHeader(
    book: Book,
    title: String,
    saved: Boolean,
    strings: Strings,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(book.palette.base.toColor())
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 640.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconAction(
                    icon = R.drawable.ic_arrow_back,
                    label = strings.back,
                    onClick = onBack,
                    tint = Color.White,
                    modifier = Modifier.testTag("reader-back"),
                )
                IconAction(
                    icon = if (saved) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border,
                    label = if (saved) strings.removeBook else strings.saveBook,
                    onClick = onSave,
                    tint = Color.White,
                )
            }
            Text(
                title,
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 6.dp, bottom = 24.dp),
            )
        }
    }
}

@Composable
private fun ParagraphView(
    paragraph: Paragraph,
    style: TextStyle,
    highlights: List<Highlight>,
    theme: ReaderTheme,
    strings: Strings,
    onTap: () -> Unit,
    onHighlight: (HighlightColor) -> Unit,
    onRemove: (String) -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val own = highlights.filter { it.start < paragraph.end && paragraph.start < it.end }

    Box(Modifier.widthIn(max = 640.dp)) {
        Text(
            text = paragraph.highlighted(own, theme),
            style = style,
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onLongClickLabel = strings.highlight,
                    onLongClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        showMenu = true
                    },
                    onClick = onTap,
                )
                .padding(horizontal = 28.dp, vertical = 8.dp),
        )
        DropdownMenu(showMenu, onDismissRequest = { showMenu = false }) {
            HighlightColor.entries.forEach { color ->
                DropdownMenuItem(
                    text = { Text(strings.highlightColor(color), style = MaterialTheme.typography.bodyLarge) },
                    leadingIcon = { Box(Modifier.size(22.dp).background(color.light.toColor(), CircleShape)) },
                    onClick = {
                        onHighlight(color)
                        showMenu = false
                    },
                )
            }
            if (own.isNotEmpty()) {
                DropdownMenuItem(
                    text = { Text(strings.remove, style = MaterialTheme.typography.bodyLarge) },
                    onClick = {
                        own.forEach { onRemove(it.id) }
                        showMenu = false
                    },
                )
            }
        }
    }
}

private fun Paragraph.highlighted(highlights: List<Highlight>, theme: ReaderTheme): AnnotatedString =
    buildAnnotatedString {
        append(text)
        highlights.forEach { highlight ->
            val color = if (theme == ReaderTheme.NIGHT) highlight.color.dark else highlight.color.light
            addStyle(
                SpanStyle(background = color.toColor()),
                (highlight.start - start).coerceIn(0, text.length),
                (highlight.end - start).coerceIn(0, text.length),
            )
        }
    }

@Composable
private fun ReaderControls(
    book: Book,
    progress: Double,
    page: Color,
    strings: Strings,
    onSettings: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(0f to page.copy(alpha = 0f), 0.3f to page))
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 12.dp)
            .wrapContentWidth()
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(CircleShape)
            .background(book.palette.deep.toColor())
            .padding(start = 10.dp, end = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconAction(
            icon = R.drawable.ic_text_size,
            label = strings.readingSettings,
            onClick = onSettings,
            tint = Color.White,
            modifier = Modifier.testTag("reader-settings"),
        )
        ProgressLine(
            progress = progress.toFloat(),
            track = Color.White.copy(alpha = 0.25f),
            fill = book.palette.accent.toColor(),
            modifier = Modifier.weight(1f),
        )
        Text(strings.percent(progress), color = Color.White, style = MaterialTheme.typography.labelLarge)
    }
}
