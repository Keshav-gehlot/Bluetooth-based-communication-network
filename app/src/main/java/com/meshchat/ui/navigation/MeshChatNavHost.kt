package com.meshchat.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.meshchat.ui.components.LocalNavClearance
import com.meshchat.ui.components.liquidGlass
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.meshchat.ui.features.broadcast.BroadcastScreen
import com.meshchat.ui.features.chat.ChatScreen
import com.meshchat.ui.features.chats.ChatsScreen
import com.meshchat.ui.features.contacts.NearbyScreen
import com.meshchat.ui.features.settings.SettingsScreen
import com.meshchat.ui.features.splash.SplashScreen
import com.meshchat.ui.features.setup.SetupScreen

data class TopLevelDestination(
    val route: Any,
    val title: String,
    val icon: ImageVector
)

val topLevelDestinations = listOf(
    TopLevelDestination(Chats, "Chats", Icons.AutoMirrored.Filled.Chat),
    TopLevelDestination(Broadcast, "Group", Icons.Filled.WifiTethering),
    TopLevelDestination(Network, "Network", Icons.Filled.Group),
    TopLevelDestination(Settings, "Settings", Icons.Filled.Settings)
)

@Composable
fun MeshChatNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Determine if navigation bar should be shown
    val showNavBar = currentDestination?.let { dest ->
        !dest.hasRoute<Chat>() && !dest.hasRoute<Splash>() && !dest.hasRoute<Setup>()
    } ?: false

    val hazeState = remember { HazeState() }
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val clearance = if (showNavBar) 68.dp + navInset + 20.dp else 0.dp

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
      CompositionLocalProvider(LocalNavClearance provides clearance) {
        Box(Modifier.fillMaxSize().hazeSource(hazeState)) {
        NavHost(
            navController = navController,
            startDestination = Splash
        ) {
            composable<Splash> {
                SplashScreen(
                    onNavigateToSetup = {
                        navController.navigate(Setup) {
                            popUpTo(Splash) { inclusive = true }
                        }
                    },
                    onNavigateToChats = {
                        navController.navigate(Chats) {
                            popUpTo(Splash) { inclusive = true }
                        }
                    }
                )
            }
            composable<Setup> {
                SetupScreen(
                    onNavigateToChats = {
                        navController.navigate(Chats) {
                            popUpTo(Setup) { inclusive = true }
                        }
                    }
                )
            }
            composable<Chats> {
                ChatsScreen(
                    onNavigateToChat = { id, peerId, name ->
                        navController.navigate(Chat(id, peerId, name))
                    }
                )
            }
            composable<Chat> {
                ChatScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable<Broadcast> {
                // The composer sits at the bottom of this screen, so lift the whole page above the bar.
                Box(Modifier.padding(bottom = LocalNavClearance.current)) { BroadcastScreen() }
            }
            composable<Network> {
                NearbyScreen(
                    onNavigateToChat = { id, peerId, name ->
                        navController.navigate(Chat(id, peerId, name))
                    }
                )
            }
            composable<Settings> {
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onResetIdentity = {
                        navController.navigate(Setup) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }
        }
        }
      }
        if (showNavBar) {
            GlassNavBar(
                haze = hazeState,
                isSelected = { d -> currentDestination?.hierarchy?.any { it.hasRoute(d.route::class) } == true },
                onSelect = { d ->
                    navController.navigate(d.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = navInset + 12.dp),
            )
        }
    }
}

/** Floating pill nav bar on liquid glass; the selected destination opens into a labelled pill. */
@Composable
private fun GlassNavBar(
    haze: HazeState,
    isSelected: (TopLevelDestination) -> Boolean,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Row(
        modifier
            .shadow(20.dp, shape, ambientColor = Color.Black.copy(alpha = 0.4f), spotColor = Color.Black.copy(alpha = 0.5f))
            .liquidGlass(haze, shape, cs.surfaceContainer)
            .clip(shape)
            .selectableGroup()
            .height(68.dp)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        topLevelDestinations.forEach { d ->
            val on = isSelected(d)
            val bg by animateColorAsState(if (on) cs.primary else Color.Transparent, spring(stiffness = Spring.StiffnessMediumLow), label = "navbg")
            val fg by animateColorAsState(if (on) cs.onPrimary else cs.onSurfaceVariant, label = "navfg")
            Row(
                Modifier.clip(shape).background(bg)
                    .selectable(selected = on, role = Role.Tab, onClick = { onSelect(d) })
                    .animateContentSize(spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
                    .heightIn(min = 48.dp)
                    .padding(horizontal = if (on) 18.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(d.icon, contentDescription = if (on) null else d.title, tint = fg)
                if (on) {
                    Spacer(Modifier.width(8.dp))
                    Text(d.title, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}
