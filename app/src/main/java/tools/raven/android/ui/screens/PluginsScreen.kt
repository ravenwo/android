package tools.raven.android.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tools.raven.android.data.PluginSummary
import tools.raven.android.ui.EmptyCard
import tools.raven.android.ui.FailureCard
import tools.raven.android.ui.GlassPalette
import tools.raven.android.ui.Load
import tools.raven.android.ui.LoadingCard
import tools.raven.android.ui.PluginCard
import tools.raven.android.ui.ScreenTitle
import tools.raven.android.ui.UiState

/** The bundled plugin catalog with a search field. */
@Composable
fun PluginsScreen(state: UiState, palette: GlassPalette, onRefresh: () -> Unit, modifier: Modifier = Modifier) {
    var query by rememberSaveable { mutableStateOf("") }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { ScreenTitle("Plugins", palette, refreshing = state.refreshing, onRefresh = onRefresh) }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search plugins", color = palette.muted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.muted) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = palette.muted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
            )
        }
        when (val plugins = state.plugins) {
            Load.Loading -> item { LoadingCard("Loading the plugin catalog…", palette) }
            is Load.Failed -> item {
                FailureCard("The plugin catalog could not load.", plugins.message, palette, onRetry = onRefresh)
            }
            is Load.Loaded -> {
                val needle = query.trim().lowercase()
                val matches: List<PluginSummary> = if (needle.isEmpty()) {
                    plugins.value
                } else {
                    plugins.value.filter { plugin ->
                        plugin.displayName.lowercase().contains(needle) ||
                            plugin.id.lowercase().contains(needle) ||
                            plugin.description.lowercase().contains(needle)
                    }
                }
                item {
                    Text(
                        text = if (needle.isEmpty()) {
                            "${plugins.value.size} bundled plugins"
                        } else {
                            "${matches.size} of ${plugins.value.size} plugins"
                        },
                        color = palette.muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )
                }
                if (matches.isEmpty()) {
                    item { EmptyCard("No plugins match \u201C$query\u201D.", palette) }
                } else {
                    items(matches, key = { it.id }) { plugin ->
                        PluginCard(plugin, palette)
                    }
                }
            }
        }
    }
}
