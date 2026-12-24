package com.toufikhasan.bmf

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.toufikhasan.bmf.model.AppState
import com.toufikhasan.bmf.store.AppStore
import com.toufikhasan.bmf.store.SystemClock
import com.toufikhasan.bmf.text.Strings

class AppViewModel(application: Application) : AndroidViewModel(application) {
    val store = AppStore(PreferencesStorage(application), SystemClock())

    var state: AppState by mutableStateOf(store.state)
        private set

    val strings: Strings get() = Strings.of(state.settings.language)

    init {
        store.observe { state = it }
    }

    fun <T> read(query: AppStore.() -> T): T = state.let { store.query() }
}
