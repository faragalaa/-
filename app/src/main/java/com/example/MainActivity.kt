package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatsListScreen
import com.example.ui.screens.LiveRoundsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StatusScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.FaragChatTheme
import com.example.ui.viewmodel.FaragViewModel

enum class MainTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
) {
    CHATS(R.string.nav_chats, Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chats"),
    ROUNDS(R.string.nav_rounds, Icons.Rounded.LiveTv, Icons.Outlined.LiveTv, "nav_rounds"),
    STATUS(R.string.nav_status, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_status"),
    VAULT(R.string.nav_vault, Icons.Rounded.Lock, Icons.Outlined.Lock, "nav_vault"),
    PROFILE(R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.PersonOutline, "nav_profile"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: FaragViewModel = viewModel()
            val prefs by viewModel.prefs.collectAsStateWithLifecycle()

            FaragChatTheme(
                darkTheme = prefs.darkMode,
                isRtl = prefs.isRtl,
            ) {
                FaragChatApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun FaragChatApp(viewModel: FaragViewModel) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val visibleChats by viewModel.visibleChats.collectAsStateWithLifecycle()
    val hiddenChats by viewModel.vaultHiddenChats.collectAsStateWithLifecycle()
    val liveRounds by viewModel.liveRounds.collectAsStateWithLifecycle()
    val statuses by viewModel.statuses.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarkedMessages.collectAsStateWithLifecycle()
    val drafts by viewModel.drafts.collectAsStateWithLifecycle()
    val sentCount by viewModel.sentMessagesCount.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.CHATS) }
    var activeChatId by rememberSaveable { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onAppBackgrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (!prefs.isLoggedIn) {
        AuthScreen(
            prefs = prefs,
            onContinue = { name, user, bio, avatarKey, customUri ->
                viewModel.saveProfile(name, user, bio, avatarKey, customUri)
            },
        )
        return
    }

    val totalUnread = visibleChats.sumOf { it.unreadCount }
    val activeRoundsCount = liveRounds.count { it.isActive && it.timeRemainingSec > 0 }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 700.dp

        // Compact phone full-screen chat detail route
        if (!isWideScreen && activeChatId != null) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
            ) { _ ->
                ChatDetailScreen(
                    chatId = activeChatId!!,
                    viewModel = viewModel,
                    prefs = prefs,
                    onBack = { activeChatId = null },
                )
            }
            return@BoxWithConstraints
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.tag),
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        totalUnread = totalUnread,
                                        activeRoundsCount = activeRoundsCount,
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(innerPadding),
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.tag),
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        totalUnread = totalUnread,
                                        activeRoundsCount = activeRoundsCount,
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(targetState = currentTab, label = "tabCrossfade") { tab ->
                        when (tab) {
                            MainTab.CHATS -> {
                                if (isWideScreen) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        Box(modifier = Modifier.width(360.dp).fillMaxHeight()) {
                                            ChatsListScreen(
                                                chats = visibleChats,
                                                drafts = drafts,
                                                prefs = prefs,
                                                searchQuery = searchQuery,
                                                onSearchChange = viewModel::updateSearchQuery,
                                                onChatClick = { activeChatId = it.id },
                                                onTogglePin = viewModel::toggleChatPin,
                                                onMoveToVault = viewModel::toggleChatVaultHidden,
                                                onToggleDarkMode = viewModel::toggleDarkMode,
                                                onFlushDrafts = viewModel::flushDraftQueue,
                                                onSendSingleDraft = viewModel::sendSingleDraft,
                                                onUpdateDraft = viewModel::updateDraft,
                                                onDeleteDraft = viewModel::deleteDraft,
                                                onDismissPwaBanner = viewModel::dismissPwaBanner,
                                                onCreateChat = viewModel::createChat,
                                            )
                                        }
                                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                            val detailId = activeChatId ?: visibleChats.firstOrNull()?.id
                                            if (detailId != null) {
                                                ChatDetailScreen(
                                                    chatId = detailId,
                                                    viewModel = viewModel,
                                                    prefs = prefs,
                                                    onBack = { activeChatId = null },
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    ChatsListScreen(
                                        chats = visibleChats,
                                        drafts = drafts,
                                        prefs = prefs,
                                        searchQuery = searchQuery,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onChatClick = { activeChatId = it.id },
                                        onTogglePin = viewModel::toggleChatPin,
                                        onMoveToVault = viewModel::toggleChatVaultHidden,
                                        onToggleDarkMode = viewModel::toggleDarkMode,
                                        onFlushDrafts = viewModel::flushDraftQueue,
                                        onSendSingleDraft = viewModel::sendSingleDraft,
                                        onUpdateDraft = viewModel::updateDraft,
                                        onDeleteDraft = viewModel::deleteDraft,
                                        onDismissPwaBanner = viewModel::dismissPwaBanner,
                                        onCreateChat = viewModel::createChat,
                                    )
                                }
                            }
                            MainTab.ROUNDS -> AdaptiveCenteredPane(isWideScreen) {
                                LiveRoundsScreen(
                                    rounds = liveRounds,
                                    chats = visibleChats,
                                    onVote = viewModel::voteRound,
                                    onSendGift = viewModel::sendRoundGift,
                                    onToggleSlowMode = viewModel::toggleRoundSlowMode,
                                    onEndRound = viewModel::endRoundEarly,
                                    onRestartRound = viewModel::restartRound,
                                    onShareToChat = viewModel::shareRoundToChat,
                                    onShareToStory = viewModel::shareRoundWinnerToStory,
                                    onCreateRound = viewModel::createLiveRound,
                                )
                            }
                            MainTab.STATUS -> AdaptiveCenteredPane(isWideScreen) {
                                StatusScreen(
                                    statuses = statuses,
                                    bookmarks = bookmarks,
                                    sentMessagesCount = sentCount,
                                    prefs = prefs,
                                    onMarkViewed = viewModel::markStatusViewed,
                                    onPostStatus = { viewModel.postStatus(it) },
                                    onCreateReplayStory = viewModel::createReplayStoryFromStats,
                                    onToggleBookmark = viewModel::toggleBookmarkMessage,
                                )
                            }
                            MainTab.VAULT -> AdaptiveCenteredPane(isWideScreen) {
                                VaultScreen(
                                    isUnlocked = isVaultUnlocked,
                                    hiddenChats = hiddenChats,
                                    prefs = prefs,
                                    onUnlockAttempt = viewModel::unlockVault,
                                    onLock = viewModel::lockVault,
                                    onOpenHiddenChat = { activeChatId = it.id },
                                    onUnhideChat = viewModel::toggleChatVaultHidden,
                                    onToggleAutoLock = viewModel::toggleVaultAutoLock,
                                    onToggleDisguise = viewModel::toggleDisguiseMode,
                                    onToggleFocusMode = viewModel::toggleFocusMode,
                                    onSelectAutoDelete = viewModel::setDefaultAutoDelete,
                                    onToggleVibeMeter = viewModel::toggleVibeMeterOptIn,
                                )
                            }
                            MainTab.PROFILE -> AdaptiveCenteredPane(isWideScreen) {
                                ProfileScreen(
                                    prefs = prefs,
                                    sentCount = sentCount,
                                    bookmarksCount = bookmarks.size,
                                    onUpdateProfile = viewModel::saveProfile,
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onToggleRtl = viewModel::toggleRtl,
                                    onToggleOfflineMode = viewModel::toggleOfflineMode,
                                    onChangeVaultPin = viewModel::updateVaultPin,
                                    onSignOutToSetup = viewModel::signOutToSetup,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: MainTab,
    selected: Boolean,
    totalUnread: Int,
    activeRoundsCount: Int,
) {
    BadgedBox(
        badge = {
            when {
                tab == MainTab.CHATS && totalUnread > 0 -> {
                    Badge { Text(totalUnread.toString()) }
                }
                tab == MainTab.ROUNDS && activeRoundsCount > 0 -> {
                    Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                        Text(activeRoundsCount.toString())
                    }
                }
            }
        },
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = stringResource(tab.labelRes),
        )
    }
}

@Composable
private fun AdaptiveCenteredPane(
    isWideScreen: Boolean,
    content: @Composable () -> Unit,
) {
    if (isWideScreen) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxHeight()) {
                content()
            }
        }
    } else {
        content()
    }
}
