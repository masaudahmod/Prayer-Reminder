package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PrayerType
import com.example.ui.AmalViewModel
import com.example.ui.PrayerViewModel
import com.example.ui.QuranViewModel
import com.example.ui.components.LocationPickerSheet
import com.example.ui.components.QuranMiniPlayer
import com.example.ui.screens.AmalTab
import com.example.ui.screens.CalendarTab
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuranTab
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.theme.NamajerShomoyTheme
import com.example.ui.theme.extendedColors
import kotlinx.coroutines.flow.merge

/**
 * Final 5-tab navigation:
 * 1. আজকের সময় (Home)
 * 2. কুরআন (Quran)
 * 3. ক্যালেন্ডার (Calendar & Ramadan schedule)
 * 4. আমল (Tasbih, Dua & 99 Names)
 * 5. সেটিংস (Settings & Qibla Compass)
 */
enum class AppTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    TODAY(
        route = "today",
        labelRes = R.string.nav_today,
        selectedIcon = Icons.Rounded.Schedule,
        unselectedIcon = Icons.Outlined.Schedule,
    ),
    QURAN(
        route = "quran",
        labelRes = R.string.nav_quran,
        selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
    ),
    CALENDAR(
        route = "calendar",
        labelRes = R.string.nav_calendar,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
    ),
    AMAL(
        route = "amal",
        labelRes = R.string.nav_amal,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
    ),
    SETTINGS(
        route = "settings",
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
    ),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prayerViewModel: PrayerViewModel = viewModel()
            val quranViewModel: QuranViewModel = viewModel()
            val amalViewModel: AmalViewModel = viewModel()
            val uiState by prayerViewModel.uiState.collectAsStateWithLifecycle()

            NamajerShomoyTheme(themeMode = uiState.settings.themeMode) {
                PrayerAppShell(
                    prayerViewModel = prayerViewModel,
                    quranViewModel = quranViewModel,
                    amalViewModel = amalViewModel,
                )
            }
        }
    }
}

@Composable
private fun PrayerAppShell(
    prayerViewModel: PrayerViewModel,
    quranViewModel: QuranViewModel,
    amalViewModel: AmalViewModel,
) {
    val context = LocalContext.current
    val uiState by prayerViewModel.uiState.collectAsStateWithLifecycle()
    val quranUiState by quranViewModel.uiState.collectAsStateWithLifecycle()
    val tasbihState by amalViewModel.tasbihState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppTab.TODAY) }
    var pendingNotificationPrayer by remember { mutableStateOf<PrayerType?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        merge(
            prayerViewModel.messages,
            quranViewModel.messages,
            amalViewModel.messages,
        ).collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(currentTab) {
        if (currentTab == AppTab.QURAN) {
            quranViewModel.ensureSurahListLoaded()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            prayerViewModel.detectGpsLocation()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val target = pendingNotificationPrayer
        pendingNotificationPrayer = null
        if (target != null && granted) {
            prayerViewModel.toggleNotification(target, true)
        }
    }

    val triggerGpsWithPermission: () -> Unit = {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            prayerViewModel.detectGpsLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    val handleNotificationToggle: (PrayerType, Boolean) -> Unit = { prayer, enable ->
        if (!enable) {
            prayerViewModel.toggleNotification(prayer, false)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                prayerViewModel.toggleNotification(prayer, true)
            } else {
                pendingNotificationPrayer = prayer
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            prayerViewModel.toggleNotification(prayer, true)
        }
    }

    if (currentTab != AppTab.TODAY && !(currentTab == AppTab.QURAN && quranUiState.selectedSurahSummary != null)) {
        BackHandler { currentTab = AppTab.TODAY }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val maxContentWidth = if (maxWidth >= 600.dp) 520.dp else maxWidth

            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = maxContentWidth)
                    .align(Alignment.TopCenter),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        QuranMiniPlayer(
                            audioState = quranUiState.audioState,
                            digitFormat = uiState.settings.digitFormat,
                            onTogglePlayPause = quranViewModel::toggleAudioPlayPause,
                            onNext = quranViewModel::playNextAudioAyah,
                            onClose = quranViewModel::closeAudioPlayer,
                        )
                        HorizontalDivider(color = MaterialTheme.extendedColors.cardBorder)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                val label = stringResource(tab.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            ),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.extendedColors.emeraldSoft,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Crossfade(
                    targetState = currentTab,
                    animationSpec = tween(180),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    label = "tab_crossfade",
                ) { tab ->
                    when (tab) {
                        AppTab.TODAY -> HomeScreen(
                            uiState = uiState,
                            onOpenLocationPicker = prayerViewModel::openLocationSheet,
                            onTriggerGps = triggerGpsWithPermission,
                            onToggleNotification = handleNotificationToggle,
                        )

                        AppTab.QURAN -> {
                            if (quranUiState.selectedSurahSummary != null) {
                                SurahReaderScreen(
                                    uiState = quranUiState,
                                    digitFormat = uiState.settings.digitFormat,
                                    onBack = quranViewModel::closeReader,
                                    onRetry = quranViewModel::retryOpenCurrentSurah,
                                    onSetReadingMode = quranViewModel::setReadingMode,
                                    onSetArabicFontSize = quranViewModel::setArabicFontSize,
                                    onSetBanglaFontSize = quranViewModel::setBanglaFontSize,
                                    onBookmarkAyah = quranViewModel::bookmarkAyah,
                                    onPlayAyah = quranViewModel::playSingleAyah,
                                    onPlayFullSurah = quranViewModel::playFullSurah,
                                    onToggleAudioPlayPause = quranViewModel::toggleAudioPlayPause,
                                    onCopiedMessage = quranViewModel::notifyCopied,
                                    onClearInitialScroll = quranViewModel::clearInitialScrollAyah,
                                )
                            } else {
                                QuranTab(
                                    uiState = quranUiState,
                                    digitFormat = uiState.settings.digitFormat,
                                    onSearchChange = quranViewModel::updateSearchQuery,
                                    onRetryList = { quranViewModel.loadSurahList(forceRefresh = true) },
                                    onSelectSurah = { surah -> quranViewModel.openSurah(surah) },
                                    onOpenLastRead = quranViewModel::openLastReadBookmark,
                                )
                            }
                        }

                        AppTab.CALENDAR -> CalendarTab(settings = uiState.settings)

                        AppTab.AMAL -> AmalTab(
                            tasbihState = tasbihState,
                            digitFormat = uiState.settings.digitFormat,
                            onIncrementTasbih = amalViewModel::incrementTasbih,
                            onSelectDhikr = amalViewModel::selectDhikr,
                            onSetTarget = amalViewModel::setTarget,
                            onResetTasbih = amalViewModel::resetCurrentCount,
                            onNotify = amalViewModel::notifyMessage,
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            onOpenLocationPicker = prayerViewModel::openLocationSheet,
                            onTriggerGps = triggerGpsWithPermission,
                            onSelectMadhab = prayerViewModel::setMadhab,
                            onSelectMethod = prayerViewModel::setMethod,
                            onAdjustMinutes = prayerViewModel::adjustPrayerMinutes,
                            onSelectDigitFormat = prayerViewModel::setDigitFormat,
                            onSelectThemeMode = prayerViewModel::setThemeMode,
                            onResetDefaults = prayerViewModel::resetAllDefaults,
                        )
                    }
                }
            }
        }
    }

    if (uiState.showLocationSheet) {
        LocationPickerSheet(
            currentLocationBn = uiState.settings.locationNameBn,
            isLocating = uiState.isLocating,
            onSelectDistrict = prayerViewModel::selectDistrict,
            onRequestGps = triggerGpsWithPermission,
            onDismiss = prayerViewModel::closeLocationSheet,
        )
    }
}
