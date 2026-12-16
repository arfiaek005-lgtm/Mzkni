package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
  object Home : Screen("home", "Home", Icons.Default.Home)
  object Library : Screen("library", "Library", Icons.Default.LibraryMusic)
  object Player : Screen("player", "Player", Icons.Default.PlayCircle)
  object Sound : Screen("sound", "Sound", Icons.Default.Equalizer)
}

@Composable
fun BottomNavBar(currentRoute: String, onNavigate: (String) -> Unit) {
  val items = listOf(Screen.Home, Screen.Library, Screen.Player, Screen.Sound)

  NavigationBar(
    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
    contentColor = MaterialTheme.colorScheme.primary
  ) {
    items.forEach { screen ->
      NavigationBarItem(
        icon = { Icon(screen.icon, contentDescription = screen.title) },
        label = { Text(screen.title) },
        selected = currentRoute == screen.route,
        onClick = { onNavigate(screen.route) },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = MaterialTheme.colorScheme.primary,
          unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
          selectedTextColor = MaterialTheme.colorScheme.primary,
          unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
          indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        )
      )
    }
  }
}
