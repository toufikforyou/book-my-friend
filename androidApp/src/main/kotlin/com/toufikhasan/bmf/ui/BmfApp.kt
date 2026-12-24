package com.toufikhasan.bmf.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.toufikhasan.bmf.AppViewModel
import com.toufikhasan.bmf.R
import com.toufikhasan.bmf.catalog.Catalog
import com.toufikhasan.bmf.model.ReaderTheme
import com.toufikhasan.bmf.text.Strings
import com.toufikhasan.bmf.ui.detail.DetailScreen
import com.toufikhasan.bmf.ui.explore.ExploreScreen
import com.toufikhasan.bmf.ui.home.HomeScreen
import com.toufikhasan.bmf.ui.library.LibraryScreen
import com.toufikhasan.bmf.ui.onboarding.WelcomeScreen
import com.toufikhasan.bmf.ui.reader.ReaderScreen
import com.toufikhasan.bmf.ui.theme.BmfTheme
import com.toufikhasan.bmf.ui.theme.isDark
import com.toufikhasan.bmf.ui.you.YouScreen

private enum class Tab(@param:DrawableRes val icon: Int) {
    HOME(R.drawable.ic_home),
    EXPLORE(R.drawable.ic_search),
    LIBRARY(R.drawable.ic_library),
    YOU(R.drawable.ic_person),
}

private data class Route(val detailId: String?, val readerId: String?)

private fun Tab.label(strings: Strings): String = when (this) {
    Tab.HOME -> strings.navHome
    Tab.EXPLORE -> strings.navExplore
    Tab.LIBRARY -> strings.navLibrary
    Tab.YOU -> strings.navYou
}

@Composable
fun BmfApp(model: AppViewModel) {
    val settings = model.state.settings
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    var readerId by rememberSaveable { mutableStateOf<String?>(null) }

    val onboarded = model.state.onboarded
    val dark = isDark(settings.themeMode)
    val lightStatusIcons = dark || !onboarded || readerId != null || detailId != null || tab == Tab.HOME
    val lightNavigationIcons = when {
        !onboarded -> true
        readerId != null -> settings.readerTheme == ReaderTheme.NIGHT
        else -> dark
    }
    SystemBarIcons(lightStatusIcons, lightNavigationIcons)

    BmfTheme(settings.themeMode) {
        if (!onboarded) {
            WelcomeScreen(model)
            return@BmfTheme
        }

        BackHandler(enabled = tab != Tab.HOME && detailId == null && readerId == null) { tab = Tab.HOME }
        BackHandler(enabled = detailId != null && readerId == null) { detailId = null }
        BackHandler(enabled = readerId != null) { readerId = null }

        val holder = rememberSaveableStateHolder()
        AnimatedContent(
            targetState = Route(detailId, readerId),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "route",
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .semantics { testTagsAsResourceId = true },
        ) { route ->
            val reading = route.readerId?.let(Catalog::find)
            val detail = route.detailId?.let(Catalog::find)
            when {
                reading != null -> ReaderScreen(model, reading, onClose = { readerId = null })
                detail != null -> DetailScreen(
                    model = model,
                    book = detail,
                    onBack = { detailId = null },
                    onRead = { readerId = detail.id },
                )
                else -> holder.SaveableStateProvider("tabs") {
                    TabScaffold(
                        model = model,
                        tab = tab,
                        onTab = { tab = it },
                        onOpen = { detailId = it },
                        onRead = { readerId = it },
                    )
                }
            }
        }
    }
}

@Composable
private fun TabScaffold(
    model: AppViewModel,
    tab: Tab,
    onTab: (Tab) -> Unit,
    onOpen: (String) -> Unit,
    onRead: (String) -> Unit,
) {
    val strings = model.strings
    val holder = rememberSaveableStateHolder()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                Tab.entries.forEach { entry ->
                    NavigationBarItem(
                        selected = entry == tab,
                        onClick = { onTab(entry) },
                        icon = { Icon(painterResource(entry.icon), contentDescription = null) },
                        label = { Text(entry.label(strings), style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    )
                }
            }
        },
    ) { insets ->
        Box(Modifier.padding(bottom = insets.calculateBottomPadding())) {
            holder.SaveableStateProvider(tab.name) {
                when (tab) {
                    Tab.HOME -> HomeScreen(model, onOpen = onOpen, onRead = onRead)
                    Tab.EXPLORE -> ExploreScreen(model, onOpen = onOpen)
                    Tab.LIBRARY -> LibraryScreen(
                        model = model,
                        onOpen = onOpen,
                        onRead = onRead,
                        onBrowse = { onTab(Tab.EXPLORE) },
                    )
                    Tab.YOU -> YouScreen(model)
                }
            }
        }
    }
}

@Composable
private fun SystemBarIcons(lightStatus: Boolean, lightNavigation: Boolean) {
    val window = LocalActivity.current?.window ?: return
    SideEffect {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !lightStatus
            isAppearanceLightNavigationBars = !lightNavigation
        }
    }
}
