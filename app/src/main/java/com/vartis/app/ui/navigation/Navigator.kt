package com.vartis.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** Every screen in the app, encodable as a string route so the stack survives recreation. */
sealed class Destination(val route: String) {
    data object Home : Destination("home")
    data object MyWatches : Destination("watches")
    data object Notifications : Destination("notifications")
    data object Settings : Destination("settings")
    data object About : Destination("about")
    data object CreateWatch : Destination("create")
    data object ReviewWatch : Destination("review")
    data class WatchDetail(val watchId: String) : Destination("watch/$watchId")

    /** Drawer destinations get the menu button and drawer swipe gesture. */
    val isTopLevel: Boolean get() = this in topLevel

    companion object {
        val topLevel: List<Destination> get() = listOf(Home, MyWatches, Notifications, Settings, About)

        fun fromRoute(route: String): Destination = when {
            route.startsWith("watch/") -> WatchDetail(route.removePrefix("watch/"))
            else -> (topLevel + listOf(CreateWatch, ReviewWatch)).firstOrNull { it.route == route } ?: Home
        }
    }
}

/**
 * A minimal back stack. Vartis' graph is small and flat, so this replaces
 * a navigation library: Home is always the root, drawer destinations sit
 * one level above it, and system back pops.
 */
class Navigator(initial: List<Destination>) {
    var backStack: List<Destination> by mutableStateOf(initial)
        private set

    /** Direction of the most recent change, used to pick the transition. */
    var isForward: Boolean by mutableStateOf(true)
        private set

    val current: Destination get() = backStack.last()
    val canPop: Boolean get() = backStack.size > 1

    fun push(destination: Destination) {
        if (current == destination) return
        isForward = true
        backStack = backStack + destination
    }

    fun pop(): Boolean {
        if (!canPop) return false
        isForward = false
        backStack = backStack.dropLast(1)
        return true
    }

    /** Switch drawer destination: always keep Home underneath so back returns there. */
    fun openTopLevel(destination: Destination) {
        if (current == destination) return
        isForward = true
        backStack = if (destination == Destination.Home) listOf(Destination.Home) else listOf(Destination.Home, destination)
    }

    fun popTo(destination: Destination) {
        val index = backStack.lastIndexOf(destination)
        if (index < 0 || index == backStack.lastIndex) return
        isForward = false
        backStack = backStack.take(index + 1)
    }

    fun resetTo(vararg stack: Destination) {
        isForward = stack.size >= backStack.size
        backStack = stack.toList().ifEmpty { listOf(Destination.Home) }
    }
}

@Composable
fun rememberNavigator(): Navigator = rememberSaveable(
    saver = listSaver(
        save = { nav -> nav.backStack.map { it.route } },
        restore = { routes -> Navigator(routes.map(Destination::fromRoute)) },
    ),
) { Navigator(listOf(Destination.Home)) }
