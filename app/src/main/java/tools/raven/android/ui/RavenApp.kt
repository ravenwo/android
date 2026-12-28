package tools.raven.android.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import tools.raven.android.ui.screens.AboutScreen
import tools.raven.android.ui.screens.HomeScreen
import tools.raven.android.ui.screens.PluginsScreen
import tools.raven.android.ui.screens.ThemesScreen

/** The four tabs of the app over the Liquid Background. */
@Composable
fun RavenApp(viewModel: RavenViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = rememberGlassPalette()
    var tab by rememberSaveable { mutableStateOf(0) }
    val barColor = if (palette.isDark) {
        Color(0xFF0C1A30).copy(alpha = 0.78f)
    } else {
        Color.White.copy(alpha = 0.78f)
    }
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(containerColor = barColor, tonalElevation = 0.dp) {
                val itemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = palette.accent,
                    selectedTextColor = palette.ink,
                    indicatorColor = palette.accent.copy(alpha = 0.22f),
                    unselectedIconColor = palette.muted,
                    unselectedTextColor = palette.muted,
                )
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Rounded.Download, contentDescription = null) },
                    label = { Text("Get Raven") },
                    colors = itemColors,
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                    label = { Text("Themes") },
                    colors = itemColors,
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Rounded.Extension, contentDescription = null) },
                    label = { Text("Plugins") },
                    colors = itemColors,
                )
                NavigationBarItem(
                    selected = tab == 3,
                    onClick = { tab = 3 },
                    icon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                    label = { Text("About") },
                    colors = itemColors,
                )
            }
        },
    ) { innerPadding ->
        Box(Modifier.fillMaxSize()) {
            LiquidBackground(palette = palette)
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (tab) {
                    0 -> HomeScreen(state, palette, onRefresh = viewModel::refreshAll)
                    1 -> ThemesScreen(state, palette, onRefresh = viewModel::refreshThemes)
                    2 -> PluginsScreen(state, palette, onRefresh = viewModel::refreshPlugins)
                    else -> AboutScreen(palette)
                }
            }
        }
    }
}
