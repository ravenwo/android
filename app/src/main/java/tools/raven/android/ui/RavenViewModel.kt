package tools.raven.android.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tools.raven.android.data.PluginSummary
import tools.raven.android.data.RavenRepository
import tools.raven.android.data.ReleaseInfo
import tools.raven.android.data.ThemeSummary
import java.io.IOException

/** One section's load state. */
sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data class Loaded<T>(val value: T) : Load<T>
    data class Failed(val message: String) : Load<Nothing>
}

data class UiState(
    val themes: Load<List<ThemeSummary>> = Load.Loading,
    val plugins: Load<List<PluginSummary>> = Load.Loading,
    val release: Load<ReleaseInfo> = Load.Loading,
    val refreshing: Boolean = false,
)

/** Loads the theme catalog, the plugin catalog and the latest release. */
class RavenViewModel : ViewModel() {
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refreshAll()
    }

    fun refreshAll() {
        _state.value = _state.value.copy(refreshing = true)
        viewModelScope.launch {
            val themes = async { load { RavenRepository.themes() } }
            val plugins = async { load { RavenRepository.plugins() } }
            val release = async { load { RavenRepository.latestRelease() } }
            _state.value = UiState(
                themes = themes.await(),
                plugins = plugins.await(),
                release = release.await(),
                refreshing = false,
            )
        }
    }

    fun refreshThemes() {
        _state.value = _state.value.copy(themes = Load.Loading, refreshing = true)
        viewModelScope.launch {
            val themes = load { RavenRepository.themes() }
            _state.value = _state.value.copy(themes = themes, refreshing = false)
        }
    }

    fun refreshPlugins() {
        _state.value = _state.value.copy(plugins = Load.Loading, refreshing = true)
        viewModelScope.launch {
            val plugins = load { RavenRepository.plugins() }
            _state.value = _state.value.copy(plugins = plugins, refreshing = false)
        }
    }

    fun refreshRelease() {
        _state.value = _state.value.copy(release = Load.Loading, refreshing = true)
        viewModelScope.launch {
            val release = load { RavenRepository.latestRelease() }
            _state.value = _state.value.copy(release = release, refreshing = false)
        }
    }

    private suspend fun <T> load(block: suspend () -> T): Load<T> = withContext(Dispatchers.IO) {
        try {
            Load.Loaded(block())
        } catch (error: Exception) {
            Load.Failed(message(error))
        }
    }

    private fun message(error: Exception): String = when {
        error is IOException && error.message?.startsWith("HTTP") == true ->
            "The server answered with ${error.message}. Try again in a moment."
        error is IOException -> "Check your connection and try again."
        else -> error.message ?: "Something went wrong."
    }
}
