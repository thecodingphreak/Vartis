package com.vartis.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.vartis.app.domain.model.LiveSearchId
import com.vartis.app.ui.components.NavIcon
import com.vartis.app.ui.components.SimulatedBadge
import com.vartis.app.ui.components.VartisDivider
import com.vartis.app.ui.components.VartisIcons
import com.vartis.app.ui.components.VartisMark
import com.vartis.app.domain.model.WatchStatus
import com.vartis.app.ui.navigation.Destination
import com.vartis.app.ui.navigation.rememberNavigator
import com.vartis.app.ui.screens.AboutScreen
import com.vartis.app.ui.screens.ConfirmationScreen
import com.vartis.app.ui.screens.CreateWatchScreen
import com.vartis.app.ui.screens.HomeScreen
import com.vartis.app.ui.screens.MyWatchesScreen
import com.vartis.app.ui.screens.NotificationsScreen
import com.vartis.app.ui.screens.SettingsScreen
import com.vartis.app.ui.screens.WatchCreatedScreen
import com.vartis.app.ui.screens.WatchDetailScreen
import com.vartis.app.ui.screens.appVersion
import com.vartis.app.ui.theme.VartisBackground
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisEmeraldTint
import com.vartis.app.ui.theme.VartisOnEmerald
import com.vartis.app.ui.theme.VartisTextPrimary
import com.vartis.app.ui.theme.VartisTextSecondary
import com.vartis.app.ui.theme.VartisTextTertiary
import com.vartis.app.ui.viewmodel.VartisUiState
import com.vartis.app.ui.viewmodel.VartisViewModel
import kotlinx.coroutines.launch

@Composable
fun VartisApp(viewModel: VartisViewModel, modifier: Modifier = Modifier) {
    val flow by viewModel.uiState.collectAsState()
    val library by viewModel.library.collectAsState()
    val navigator = rememberNavigator()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val current = navigator.current

    fun openDrawer() = scope.launch { drawerState.open() }
    fun openUrl(url: String) = runCatching { uriHandler.openUri(url) }

    fun openAlert(alertId: String) {
        val alert = library.alerts.firstOrNull { it.id == alertId } ?: return
        viewModel.onAlertRead(alertId)
        if (library.watch(alert.watchId) != null) navigator.push(Destination.WatchDetail(alert.watchId.value))
    }

    fun leaveCreateFlow() {
        viewModel.onEditRequest()
        navigator.popTo(Destination.Home)
    }

    // Keep navigation in step with the create flow: a request that has been
    // understood (or needs clarifying) opens the conversation screen. Also
    // reconciles a restored back stack with the restored flow state, so a
    // screen is never shown without the state it needs.
    LaunchedEffect(flow::class, current) {
        when (flow) {
            is VartisUiState.Clarifying ->
                when (current) {
                    Destination.Home -> navigator.push(Destination.CreateWatch)
                    Destination.ReviewWatch -> navigator.resetTo(Destination.Home, Destination.CreateWatch)
                    else -> Unit
                }

            is VartisUiState.Confirming ->
                if (current == Destination.Home) navigator.push(Destination.CreateWatch)

            is VartisUiState.Home ->
                if (current == Destination.CreateWatch || current == Destination.ReviewWatch) navigator.popTo(Destination.Home)

            is VartisUiState.LiveSearchReady ->
                if (current == Destination.CreateWatch) navigator.push(Destination.ReviewWatch)
        }
    }

    // ---- System back
    BackHandler(enabled = drawerState.isOpen || navigator.canPop) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            current == Destination.CreateWatch -> leaveCreateFlow()
            current == Destination.ReviewWatch && flow is VartisUiState.LiveSearchReady -> {
                viewModel.onStartOver()
                navigator.resetTo(Destination.Home)
            }
            else -> navigator.pop()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = current.isTopLevel || drawerState.isOpen,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        drawerContent = {
            VartisDrawer(
                current = current,
                activeWatchCount = library.watches.count { it.status == WatchStatus.WAITING || it.status == WatchStatus.FOUND },
                unreadCount = library.unreadCount,
                onSelect = { destination ->
                    scope.launch { drawerState.close() }
                    navigator.openTopLevel(destination)
                },
            )
        },
    ) {
        Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            AnimatedContent(
                targetState = current,
                modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                transitionSpec = {
                    val forward = navigator.isForward
                    val bothTopLevel = initialState.isTopLevel && targetState.isTopLevel
                    if (bothTopLevel) {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(120))
                    } else {
                        (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { if (forward) it / 5 else -it / 5 }) togetherWith
                                (fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { if (forward) -it / 8 else it / 8 })
                    }
                },
                contentKey = { it.route },
                label = "vartis-nav",
            ) { destination ->
                when (destination) {
                    Destination.Home -> {
                        // While Home animates out, keep showing the request that was submitted.
                        val home = when (val state = flow) {
                            is VartisUiState.Home -> state
                            is VartisUiState.Clarifying -> VartisUiState.Home(rawInput = state.intent.rawExpression, isSubmitting = true)
                            is VartisUiState.Confirming -> VartisUiState.Home(rawInput = state.intent.rawExpression, isSubmitting = true)
                            is VartisUiState.LiveSearchReady -> VartisUiState.Home()
                        }
                        HomeScreen(
                            state = home,
                            library = library,
                            onInputChange = viewModel::onRawInputChanged,
                            onContinue = viewModel::onContinueFromHome,
                            onOpenDrawer = { openDrawer() },
                            onOpenNotifications = { navigator.openTopLevel(Destination.Notifications) },
                            onOpenWatches = { navigator.openTopLevel(Destination.MyWatches) },
                            onOpenWatch = { navigator.push(Destination.WatchDetail(it)) },
                            onOpenAlert = { openAlert(it) },
                            onOpenUrl = { openUrl(it) },
                        )
                    }

                    Destination.CreateWatch -> CreateWatchScreen(
                        state = flow,
                        onBack = { leaveCreateFlow() },
                        onAnswerChange = viewModel::onAnswerChanged,
                        onSendAnswer = viewModel::onContinueClarification,
                        onEditAttribute = viewModel::onEditAttribute,
                        onReview = { navigator.push(Destination.ReviewWatch) },
                    )

                    Destination.ReviewWatch -> when (val state = flow) {
                        is VartisUiState.Confirming -> ConfirmationScreen(
                            state = state,
                            settings = library.settings,
                            onBack = { navigator.pop() },
                            onDeadlineChange = viewModel::onDeadlineChanged,
                            onConfirm = viewModel::onConfirmLiveSearch,
                        )

                        is VartisUiState.LiveSearchReady -> WatchCreatedScreen(
                            watch = library.watch(state.watchId),
                            settings = library.settings,
                            onViewWatch = {
                                navigator.resetTo(Destination.Home, Destination.MyWatches, Destination.WatchDetail(state.watchId.value))
                                viewModel.onStartOver()
                            },
                            onDone = {
                                navigator.resetTo(Destination.Home)
                                viewModel.onStartOver()
                            },
                        )

                        else -> Box(Modifier.fillMaxSize())
                    }

                    Destination.MyWatches -> MyWatchesScreen(
                        library = library,
                        onOpenDrawer = { openDrawer() },
                        onOpenWatch = { navigator.push(Destination.WatchDetail(it)) },
                        onNewWatch = { navigator.openTopLevel(Destination.Home) },
                    )

                    is Destination.WatchDetail -> {
                        val id = LiveSearchId(destination.watchId)
                        WatchDetailScreen(
                            watch = library.watch(id),
                            isLoading = library.isLoading,
                            alerts = library.alerts.filter { it.watchId == id },
                            isChecking = id in library.checkingIds,
                            settings = library.settings,
                            onBack = { navigator.pop() },
                            onTogglePause = { viewModel.onTogglePause(id) },
                            onMarkCompleted = { viewModel.onMarkCompleted(id) },
                            onDelete = {
                                navigator.pop()
                                viewModel.onDeleteWatch(id)
                            },
                            onCheckNow = { viewModel.onCheckNow(id) },
                            onOpenUrl = { openUrl(it) },
                        )
                    }

                    Destination.Notifications -> NotificationsScreen(
                        library = library,
                        onOpenDrawer = { openDrawer() },
                        onOpenAlert = { openAlert(it.id) },
                        onOpenUrl = { openUrl(it) },
                        onMarkAllRead = viewModel::onMarkAllRead,
                    )

                    Destination.Settings -> SettingsScreen(
                        settings = library.settings,
                        onOpenDrawer = { openDrawer() },
                        onSettingsChange = viewModel::onSettingsChanged,
                        onOpenAbout = { navigator.push(Destination.About) },
                    )

                    Destination.About -> {
                        // Reached from the drawer (menu) or from Settings (back).
                        val fromSettings = navigator.backStack.dropLast(1).lastOrNull() == Destination.Settings
                        AboutScreen(
                            navIcon = if (fromSettings) NavIcon.Back else NavIcon.Menu,
                            onNavClick = { if (fromSettings) navigator.pop() else openDrawer() },
                        )
                    }
                }
            }
        }
    }
}

private data class DrawerItem(val destination: Destination, val label: String, val icon: ImageVector)

private val DrawerItems = listOf(
    DrawerItem(Destination.Home, "Home", VartisIcons.Home),
    DrawerItem(Destination.MyWatches, "My Watches", VartisIcons.Eye),
    DrawerItem(Destination.Notifications, "Notifications", VartisIcons.Bell),
    DrawerItem(Destination.Settings, "Settings", VartisIcons.Settings),
    DrawerItem(Destination.About, "About Vartis", VartisIcons.Info),
)

@Composable
private fun VartisDrawer(
    current: Destination,
    activeWatchCount: Int,
    unreadCount: Int,
    onSelect: (Destination) -> Unit,
) {
    ModalDrawerSheet(
        drawerContainerColor = VartisBackground,
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        modifier = Modifier.width(304.dp),
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(24.dp))
            Row(
                Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                VartisMark(size = 42.dp)
                Column {
                    Text("Vartis", style = MaterialTheme.typography.titleLarge, color = VartisTextPrimary)
                    Text("Official announcement monitor", style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
                }
            }
            Spacer(Modifier.height(24.dp))
            VartisDivider(Modifier.padding(horizontal = 8.dp))
            Spacer(Modifier.height(16.dp))

            DrawerItems.forEach { item ->
                val selected = current == item.destination ||
                        (item.destination == Destination.MyWatches && current is Destination.WatchDetail)
                val badge = when (item.destination) {
                    Destination.MyWatches -> activeWatchCount.takeIf { it > 0 }?.toString()
                    Destination.Notifications -> unreadCount.takeIf { it > 0 }?.toString()
                    else -> null
                }
                DrawerRow(
                    label = item.label,
                    icon = item.icon,
                    selected = selected,
                    badge = badge,
                    emphasizeBadge = item.destination == Destination.Notifications,
                    onClick = { onSelect(item.destination) },
                )
                if (item.destination == Destination.Notifications) {
                    Spacer(Modifier.height(10.dp))
                    VartisDivider(Modifier.padding(horizontal = 8.dp))
                    Spacer(Modifier.height(10.dp))
                }
            }

            Spacer(Modifier.weight(1f))
            Column(Modifier.padding(horizontal = 8.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimulatedBadge(text = "PREVIEW BUILD")
                }
                Text(
                    "Monitoring and alerts are simulated. ${appVersion()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = VartisTextTertiary,
                )
            }
        }
    }
}

@Composable
private fun DrawerRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badge: String?,
    emphasizeBadge: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) VartisEmeraldTint else Color.Transparent,
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .clip(CircleShape)
                    .background(if (selected) VartisEmerald else Color.Transparent)
            )
            Icon(icon, contentDescription = null, tint = if (selected) VartisEmerald else VartisTextSecondary, modifier = Modifier.size(20.dp))
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) VartisTextPrimary else VartisTextSecondary,
                modifier = Modifier.weight(1f),
            )
            badge?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (emphasizeBadge) VartisOnEmerald else VartisTextSecondary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (emphasizeBadge) VartisEmerald else Color.Transparent)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
    }
}
