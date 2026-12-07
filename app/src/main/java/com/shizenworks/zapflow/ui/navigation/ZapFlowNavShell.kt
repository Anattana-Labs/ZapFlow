package com.shizenworks.zapflow.ui.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import com.shizenworks.zapflow.di.AppContainer
import com.shizenworks.zapflow.ui.editor.EditorScreen
import com.shizenworks.zapflow.ui.editor.EditorViewModel
import com.shizenworks.zapflow.ui.library.LibraryScreen
import com.shizenworks.zapflow.ui.library.LibraryViewModel
import com.shizenworks.zapflow.ui.runner.RunScreen
import com.shizenworks.zapflow.ui.runner.RunViewModel
import com.shizenworks.zapflow.ui.settings.SettingsScreen
import com.shizenworks.zapflow.ui.settings.SettingsViewModel
import com.shizenworks.zapflow.ui.theme.GlasmioText
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.IosPageHorizontalPadding
import io.github.neoruaa.glasmio.core.IosTextStyle
import io.github.neoruaa.glasmio.core.IosTextVariant
import io.github.neoruaa.glasmio.glass.GlasmioBackdropProvider
import io.github.neoruaa.glasmio.glass.LocalBlurBackdrop
import io.github.neoruaa.glasmio.glass.LocalGlassBackdrop
import io.github.neoruaa.glasmio.glass.rememberSharedGlassBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberCanvasBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.scaffold.GlasmioFloatingSearch
import io.github.neoruaa.glasmio.scaffold.GlasmioHeaderAction
import io.github.neoruaa.glasmio.scaffold.GlasmioHeaderGroup
import io.github.neoruaa.glasmio.scaffold.GlasmioHeaderScrollState
import io.github.neoruaa.glasmio.scaffold.GlasmioHeaderSpec
import io.github.neoruaa.glasmio.scaffold.GlasmioNavigationBarWithTrailingItem
import io.github.neoruaa.glasmio.scaffold.GlasmioNavigationOperation
import io.github.neoruaa.glasmio.scaffold.GlasmioNavigationScaffold
import io.github.neoruaa.glasmio.scaffold.GlasmioPageBody
import io.github.neoruaa.glasmio.scaffold.GlasmioPageTitle
import io.github.neoruaa.glasmio.scaffold.glasmioHorizontalContentPadding
import io.github.neoruaa.glasmio.scaffold.glasmioHorizontalEdgeToEdge
import io.github.neoruaa.glasmio.scaffold.glasmioNavigationScrollHint
import io.github.neoruaa.glasmio.scaffold.navigation.GlasmioDecoratedNavDisplay
import io.github.neoruaa.glasmio.scaffold.navigation.GlasmioNavHeaderMotion
import io.github.neoruaa.glasmio.scaffold.navigation.iosPopTransitionSpec
import io.github.neoruaa.glasmio.scaffold.navigation.iosPredictivePopTransitionSpec
import io.github.neoruaa.glasmio.scaffold.navigation.iosTransitionSpec
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioHeaderCollapse
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioHeaderCollapseState
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioHeaderScrollEdgeState
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioNavigationScrollState
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioSearchTransition
import io.github.neoruaa.glasmio.ui.CompactBottomControlSize
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioListRow
import io.github.neoruaa.glasmio.ui.GlasmioTabItem
import io.github.neoruaa.glasmio.ui.NavigationBarSurfaceHeight

private const val TabLibrary = "Shortcuts"
private const val TabSettings = "Settings"
private const val TabSearch = "Search"
private const val EditorRoutePrefix = "Editor:"
private const val RunRoutePrefix = "Run:"
private val topLevelTabs = listOf(TabLibrary, TabSettings, TabSearch)

private fun rootTabTransition(): ContentTransform = fadeIn() togetherWith fadeOut()

@Composable
fun ZapFlowNavShell(container: AppContainer) {
    val layoutDirection = LocalLayoutDirection.current
    val density = LocalDensity.current.density
    val colors = GlasmioTheme.colors

    val libraryViewModel = remember(container) { LibraryViewModel(container.shortcutRepository) }
    val settingsViewModel = remember(container) { SettingsViewModel(container.settingsRepository) }
    val shortcuts by libraryViewModel.shortcuts.collectAsState()
    val isRefreshing by libraryViewModel.isRefreshing.collectAsState()
    val userSettings by settingsViewModel.settings.collectAsState()
    val baseHaptics = LocalHapticFeedback.current
    val effectiveHaptics = remember(baseHaptics, userSettings.hapticsEnabled) {
        if (userSettings.hapticsEnabled) baseHaptics
        else object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {}
        }
    }

    var selectedTab by rememberSaveable { mutableStateOf(TabLibrary) }
    var searchReturnTab by rememberSaveable { mutableStateOf(TabLibrary) }
    val tabStacks = remember {
        topLevelTabs.associateWith { tab -> mutableStateListOf(tab) }
    }
    val activeStack = tabStacks.getValue(selectedTab)
    val currentKey by rememberUpdatedState(activeStack.last())

    var searchQuery by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    var searchSourceBounds by remember { mutableStateOf<Rect?>(null) }
    val searchTransition = rememberGlasmioSearchTransition(currentKey == TabSearch)

    val libraryGridState = rememberLazyGridState()
    val settingsListState = rememberLazyListState()
    val detailListState = rememberLazyListState()

    val activeListState = when (currentKey) {
        TabSettings -> settingsListState
        else -> detailListState
    }

    val libraryCollapse = rememberGlasmioHeaderCollapseState(libraryGridState)
    val libraryScrollEdge = rememberGlasmioHeaderScrollEdgeState(libraryGridState)
    val settingsCollapse = rememberGlasmioHeaderCollapseState(settingsListState)
    val settingsScrollEdge = rememberGlasmioHeaderScrollEdgeState(settingsListState)
    val detailCollapse = rememberGlasmioHeaderCollapseState(detailListState)
    val detailScrollEdge = rememberGlasmioHeaderScrollEdgeState(detailListState)

    val libraryHeaderScroll = remember { GlasmioHeaderScrollState({ libraryCollapse.value }, { libraryScrollEdge.value }) }
    val settingsHeaderScroll = remember { GlasmioHeaderScrollState({ settingsCollapse.value }, { settingsScrollEdge.value }) }
    val detailHeaderScroll = remember { GlasmioHeaderScrollState({ detailCollapse.value }, { detailScrollEdge.value }) }

    val navigationScrollState = rememberGlasmioNavigationScrollState(
        scrollState = activeListState,
        enabled = currentKey != TabSearch && currentKey in topLevelTabs,
    )
    val navigationBackdrop = rememberLayerBackdrop()
    val pageGlassBackdrop = rememberCanvasBackdrop(colors.groupedBackground)
    val bottomBackdrop = rememberSharedGlassBackdrop(navigationBackdrop, navigationBackdrop)
    val headerMotion = remember {
        GlasmioNavHeaderMotion(currentKey) { from, to, pop ->
            if (from in topLevelTabs && to in topLevelTabs) GlasmioNavigationOperation.Tab
            else if (pop) GlasmioNavigationOperation.Pop else GlasmioNavigationOperation.Push
        }
    }

    val pushRoute: (String) -> Unit = { route ->
        if (selectedTab == TabSearch) selectedTab = searchReturnTab
        val stack = tabStacks.getValue(selectedTab)
        if (stack.last() != route) stack.add(route)
    }

    val navigateBack: () -> Unit = {
        val stack = tabStacks.getValue(selectedTab)
        if (stack.size > 1) {
            stack.removeAt(stack.lastIndex)
        } else if (selectedTab == TabSearch) {
            selectedTab = searchReturnTab
        } else {
            selectedTab = TabLibrary
        }
    }

    val selectTab: (String) -> Unit = { tab ->
        if (tab in topLevelTabs) {
            if (tab == selectedTab) {
                val stack = tabStacks.getValue(tab)
                if (stack.size > 1) stack.subList(1, stack.size).clear()
            } else {
                if (tab == TabSearch) searchReturnTab = selectedTab
                selectedTab = tab
            }
        }
    }

    val onCreateShortcut: () -> Unit = {
        libraryViewModel.createNewShortcut { created ->
            pushRoute("$EditorRoutePrefix${created.id}")
        }
    }

    CompositionLocalProvider(LocalHapticFeedback provides effectiveHaptics) {
    Box(Modifier.fillMaxSize()) {
        GlasmioFloatingSearch(
            active = currentKey == TabSearch,
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            onSearch = {},
            onDismiss = navigateBack,
            placeholder = "Search Shortcuts",
            cancelLabel = "Cancel",
            backdrop = navigationBackdrop,
            transition = searchTransition,
            sourceBoundsInWindow = searchSourceBounds,
            results = { padding ->
                val term = searchQuery.text.trim()
                val matches = remember(shortcuts, term) {
                    if (term.isEmpty()) shortcuts
                    else shortcuts.filter { it.name.contains(term, ignoreCase = true) }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .glasmioHorizontalEdgeToEdge()
                        .consumeWindowInsets(padding),
                    contentPadding = glasmioHorizontalContentPadding(padding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (matches.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 56.dp, horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SfIcon(SfSymbol.Search, null, size = 30.dp, tint = colors.tertiaryContent)
                                GlasmioText("No Matching Shortcuts", style = GlasmioTheme.textStyles.title2)
                                GlasmioText(
                                    "Try another shortcut name.",
                                    style = GlasmioTheme.textStyles.subheadline,
                                    color = colors.secondaryContent,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    } else {
                        item {
                            GlasmioGroupedList {
                                matches.forEachIndexed { idx, shortcut ->
                                    GlasmioListRow(
                                        title = shortcut.name,
                                        subtitle = "${shortcut.actions.size} actions",
                                        systemName = shortcut.iconName,
                                        showTopSeparator = idx > 0,
                                        showDisclosure = true,
                                        onClick = { pushRoute("$EditorRoutePrefix${shortcut.id}") },
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) {
            GlasmioNavigationScaffold(
                contentBackdrop = navigationBackdrop,
                motion = headerMotion,
                header = { entryKey ->
                    val route = entryKey as String
                    val isRoot = route in topLevelTabs
                    GlasmioHeaderSpec(
                        title = when {
                            route == TabLibrary -> "All Shortcuts"
                            route == TabSettings -> "Settings"
                            route.startsWith(EditorRoutePrefix) -> "Edit Shortcut"
                            route.startsWith(RunRoutePrefix) -> "Run Shortcut"
                            else -> route
                        },
                        leading = if (isRoot) emptyList() else listOf(
                            GlasmioHeaderGroup(
                                "navigation",
                                listOf(
                                    GlasmioHeaderAction(
                                        key = "navigation.back",
                                        visualKey = "chevron.backward",
                                        contentDescription = "Back",
                                        onClick = navigateBack,
                                    ) { SfIcon(SfSymbol.ChevronBack, null, mirrored = true) }
                                ),
                            )
                        ),
                        trailing = if (route == TabLibrary) listOf(
                            GlasmioHeaderGroup(
                                "primary",
                                listOf(
                                    GlasmioHeaderAction(
                                        key = "shortcut.add",
                                        visualKey = "plus",
                                        contentDescription = "New Shortcut",
                                        onClick = onCreateShortcut,
                                    ) { SfIcon("plus", null) }
                                ),
                            )
                        ) else emptyList(),
                        scrollState = when {
                            route == TabLibrary -> libraryHeaderScroll
                            route == TabSettings -> settingsHeaderScroll
                            else -> detailHeaderScroll
                        },
                    )
                },
            ) { headerPadding ->
                val retainedKeys = remember { topLevelTabs.toSet() }
                val entryProvider: (String) -> NavEntry<String> = { entryKey ->
                    NavEntry(key = entryKey, contentKey = entryKey) {
                        val isRoot = entryKey in topLevelTabs
                        val navigationInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                        val bottomBarOffset = if (isRoot) NavigationBarSurfaceHeight + 8.dp else 0.dp
                        val bodyPadding = PaddingValues(
                            start = IosPageHorizontalPadding,
                            top = headerPadding.calculateTopPadding(),
                            end = IosPageHorizontalPadding,
                            bottom = navigationInset + bottomBarOffset + 24.dp,
                        )
                        val scrollStateForBar = when {
                            entryKey == TabLibrary -> libraryGridState
                            entryKey == TabSettings -> settingsListState
                            else -> detailListState
                        }
                        val scrollEdge = when {
                            entryKey == TabLibrary -> libraryScrollEdge
                            entryKey == TabSettings -> settingsScrollEdge
                            else -> detailScrollEdge
                        }

                        CompositionLocalProvider(
                            LocalGlassBackdrop provides pageGlassBackdrop,
                            LocalBlurBackdrop provides navigationBackdrop,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(
                                        if (currentKey == entryKey && isRoot) {
                                            Modifier.nestedScroll(navigationScrollState.nestedScrollConnection)
                                        } else Modifier
                                    ),
                            ) {
                                GlasmioPageBody(
                                            contentPadding = bodyPadding,
                                            scrollBarState = scrollStateForBar,
                                            backgroundColor = colors.groupedBackground,
                                            topBarBlurProgress = { scrollEdge.value },
                                        ) { padding ->
                                            when {
                                                entryKey == TabLibrary -> {
                                                    LibraryScreen(
                                                        shortcuts = shortcuts,
                                                        isRefreshing = isRefreshing,
                                                        gridState = libraryGridState,
                                                        contentPadding = padding,
                                                        collapseProgress = libraryCollapse,
                                                        onRefresh = libraryViewModel::refresh,
                                                        onCreateShortcut = onCreateShortcut,
                                                        onRunShortcut = { shortcut ->
                                                            pushRoute("$RunRoutePrefix${shortcut.id}")
                                                        },
                                                        onEditShortcut = { shortcut ->
                                                            pushRoute("$EditorRoutePrefix${shortcut.id}")
                                                        },
                                                        onDuplicateShortcut = libraryViewModel::duplicate,
                                                        onDeleteShortcut = { shortcut -> libraryViewModel.delete(shortcut.id) },
                                                    )
                                                }
                                                entryKey.startsWith(EditorRoutePrefix) -> {
                                                    val shortcutId = entryKey.removePrefix(EditorRoutePrefix)
                                                    val editorViewModel = remember(shortcutId) {
                                                        EditorViewModel(shortcutId, container.shortcutRepository)
                                                    }
                                                    val editedShortcut by editorViewModel.shortcut.collectAsState()
                                                    EditorScreen(
                                                        shortcut = editedShortcut,
                                                        registry = container.actionRegistry,
                                                        listState = detailListState,
                                                        contentPadding = padding,
                                                        collapseProgress = detailCollapse,
                                                        onNameChange = editorViewModel::updateName,
                                                        onIconChange = editorViewModel::updateIcon,
                                                        onColorChange = editorViewModel::updateColor,
                                                        onReorderActions = editorViewModel::reorderTopLevel,
                                                        onUpdateBlock = editorViewModel::updateBlock,
                                                        onDeleteBlock = editorViewModel::deleteBlock,
                                                        onAddAction = editorViewModel::addAction,
                                                        onRun = { shortcut -> pushRoute("$RunRoutePrefix${shortcut.id}") },
                                                    )
                                                }
                                                entryKey.startsWith(RunRoutePrefix) -> {
                                                    val shortcutId = entryKey.removePrefix(RunRoutePrefix)
                                                    val runRunViewModel = remember(shortcutId) {
                                                        RunViewModel(
                                                            shortcutId = shortcutId,
                                                            appContext = container.appContext,
                                                            repository = container.shortcutRepository,
                                                            engine = container.workflowEngine,
                                                        )
                                                    }
                                                    val runState by runRunViewModel.uiState.collectAsState()
                                                    RunScreen(
                                                        uiState = runState,
                                                        listState = detailListState,
                                                        contentPadding = padding,
                                                        collapseProgress = detailCollapse,
                                                        onRunAgain = runRunViewModel::startRun,
                                                        onDismissError = runRunViewModel::dismissError,
                                                    )
                                                }
                                                else -> {
                                                    SettingsScreen(
                                                        settings = userSettings,
                                                        actionCount = container.actionRegistry.allDefinitions().size,
                                                        listState = settingsListState,
                                                        contentPadding = padding,
                                                        collapseProgress = settingsCollapse,
                                                        onThemeModeChange = settingsViewModel::setThemeMode,
                                                        onReduceTransparencyChange = settingsViewModel::setReduceTransparency,
                                                        onHapticsChange = settingsViewModel::setHapticsEnabled,
                                                    )
                                                }
                                            }
                                        }
                                        GlasmioPageTitle(entryKey)
                            }
                        }
                    }
                }

                val tabEntries = topLevelTabs.associateWith { tab ->
                    key(tab) {
                        rememberDecoratedNavEntries(
                            backStack = tabStacks.getValue(tab),
                            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
                            entryProvider = entryProvider,
                        )
                    }
                }
                val selectedEntries = tabEntries.getValue(selectedTab)
                val activeEntries = when (selectedTab) {
                    TabLibrary -> selectedEntries
                    TabSearch -> listOf(tabEntries.getValue(searchReturnTab).last()) + selectedEntries
                    else -> listOf(tabEntries.getValue(TabLibrary).last()) + selectedEntries
                }

                GlasmioDecoratedNavDisplay(
                    motion = headerMotion,
                    entries = activeEntries,
                    modifier = Modifier.fillMaxSize(),
                    retainedTabKeys = retainedKeys,
                    onBack = navigateBack,
                    transitionSpec = {
                        if (initialState.key in topLevelTabs && targetState.key in topLevelTabs) rootTabTransition()
                        else iosTransitionSpec<String>(layoutDirection, density).invoke(this)
                    },
                    popTransitionSpec = {
                        if (initialState.key in topLevelTabs && targetState.key in topLevelTabs) rootTabTransition()
                        else iosPopTransitionSpec<String>(layoutDirection, density).invoke(this)
                    },
                    predictivePopTransitionSpec = { swipeEdge ->
                        if (initialState.key in topLevelTabs && targetState.key in topLevelTabs) rootTabTransition()
                        else iosPredictivePopTransitionSpec<String>(layoutDirection, density).invoke(this, swipeEdge)
                    },
                )
            }
        }

        val showBottomBar by remember {
            derivedStateOf {
                val key = currentKey
                key in topLevelTabs && (key != TabSearch || searchTransition.progressState.value > 0f)
            }
        }
        val tabItems = remember {
            listOf(
                GlasmioTabItem(TabLibrary, "Library", SfSymbol.Layers),
                GlasmioTabItem(TabSettings, "Settings", SfSymbol.Gearshape),
            )
        }
        val trailingSearchItem = remember {
            GlasmioTabItem(TabSearch, "Search", SfSymbol.Search)
        }
        if (showBottomBar) {
            GlasmioBackdropProvider(bottomBackdrop) {
                GlasmioNavigationBarWithTrailingItem(
                    items = tabItems,
                    trailingItem = trailingSearchItem,
                    selectedKey = selectedTab,
                    onSelected = selectTab,
                    onReselect = selectTab,
                    onExpand = navigationScrollState::expand,
                    compactProgress = navigationScrollState.compactProgress,
                    compactSize = CompactBottomControlSize,
                    detachTrailingItem = true,
                    backdrop = bottomBackdrop,
                    onItemBoundsChanged = { key: String, bounds: Rect ->
                        if (key == TabSearch) searchSourceBounds = bounds
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .graphicsLayer {
                            val searchMorph = searchTransition.progressState.value.coerceIn(0f, 1f)
                            alpha = 1f - searchMorph
                            val scale = 1f - 0.08f * searchMorph
                            scaleX = scale
                            scaleY = scale
                            transformOrigin = TransformOrigin(
                                if (layoutDirection == LayoutDirection.Rtl) 0f else 1f,
                                1f,
                            )
                        }
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 8.dp)
                        .glasmioNavigationScrollHint(navigationScrollState.scrollHintProgress)
                        .navigationBarsPadding(),
                )
            }
        }
    }
    }
}
