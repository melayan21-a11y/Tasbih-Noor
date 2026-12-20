package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AthkarType
import com.example.notifications.DhikrReminderReceiver
import com.example.ui.components.sacredGlassStroke
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AsmaUlHusnaScreen
import com.example.ui.screens.AthkarReaderScreen
import com.example.ui.screens.DhikrLibraryScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasbihMainScreen
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.LocalTasbihPalette
import com.example.ui.theme.TasbihTheme
import com.example.ui.viewmodel.TasbihViewModel
import com.example.util.configureAppCheck

enum class MainTab(
    val label: String,
    val testTag: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val contentDesc: String
) {
    TASBIH("Tasbih", "nav_tab_tasbih", Icons.Filled.RadioButtonChecked, Icons.Outlined.Circle, "Prayer Beads"),
    NAMES("99 Names", "nav_tab_names", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "99 Names of Allah"),
    LIBRARY("Adhkar", "nav_tab_library", Icons.AutoMirrored.Filled.MenuBook, Icons.Outlined.MenuBook, "Adhkar Sanctuary"),
    PRAYER_QIBLA("Qibla", "nav_tab_qibla", Icons.Filled.Explore, Icons.Outlined.Explore, "Qibla Compass"),
    ANALYTICS("Rhythm", "nav_tab_analytics", Icons.Filled.BarChart, Icons.Outlined.BarChart, "Spiritual Rhythm"),
    SETTINGS("Settings", "nav_tab_settings", Icons.Filled.Settings, Icons.Outlined.Settings, "Settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure Firebase App Check with launch intent before any Firebase / ViewModel calls.
        configureAppCheck(this, intent)
        val openDailyNameOnLaunch = intent?.getBooleanExtra(DhikrReminderReceiver.EXTRA_OPEN_DAILY_NAME, false) ?: false

        enableEdgeToEdge()
        setContent {
            val viewModel: TasbihViewModel = viewModel()
            val appThemeStyle by viewModel.appThemeStyle.collectAsState()
            val keepAwake by viewModel.keepScreenAwake.collectAsState()

            LaunchedEffect(keepAwake) {
                if (keepAwake) {
                    window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            TasbihTheme(themeStyle = appThemeStyle) {
                TasbihApp(
                    viewModel = viewModel,
                    initialOpenDailyName = openDailyNameOnLaunch
                )
            }
        }
    }
}

@Composable
fun TasbihApp(
    viewModel: TasbihViewModel,
    initialOpenDailyName: Boolean = false
) {
    var currentTab by remember {
        mutableStateOf(if (initialOpenDailyName) MainTab.NAMES else MainTab.TASBIH)
    }
    var activeAthkarType by remember { mutableStateOf<AthkarType?>(null) }
    var pendingDailyNameLaunch by remember { mutableStateOf(initialOpenDailyName) }
    val palette = LocalTasbihPalette.current

    BackHandler(enabled = activeAthkarType != null || currentTab != MainTab.TASBIH) {
        if (activeAthkarType != null) {
            activeAthkarType = null
        } else {
            currentTab = MainTab.TASBIH
        }
    }

    if (activeAthkarType != null) {
        AthkarReaderScreen(
            viewModel = viewModel,
            initialType = activeAthkarType ?: AthkarType.MORNING,
            onBack = { activeAthkarType = null },
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = palette.background,
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                FloatingCelestialNavDock(
                    currentTab = currentTab,
                    palette = palette,
                    onSelectTab = { currentTab = it }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    MainTab.TASBIH -> {
                        TasbihMainScreen(
                            viewModel = viewModel,
                            onNavigateToLibrary = { currentTab = MainTab.LIBRARY },
                            onNavigateToNames = { currentTab = MainTab.NAMES },
                            onOpenAthkarReader = { activeAthkarType = it },
                            openDailyNameOnLaunch = pendingDailyNameLaunch,
                            onDailyNameLaunchHandled = { pendingDailyNameLaunch = false }
                        )
                    }
                    MainTab.NAMES -> {
                        AsmaUlHusnaScreen(
                            viewModel = viewModel,
                            onReciteOnBeads = { currentTab = MainTab.TASBIH }
                        )
                    }
                    MainTab.LIBRARY -> {
                        DhikrLibraryScreen(
                            viewModel = viewModel,
                            onDhikrSelected = {
                                currentTab = MainTab.TASBIH
                            },
                            onOpenAthkarReader = { activeAthkarType = it }
                        )
                    }
                    MainTab.PRAYER_QIBLA -> {
                        QiblaScreen(viewModel = viewModel)
                    }
                    MainTab.ANALYTICS -> {
                        AnalyticsScreen(viewModel = viewModel)
                    }
                    MainTab.SETTINGS -> {
                        SettingsScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingCelestialNavDock(
    currentTab: MainTab,
    palette: AppThemeStyle,
    onSelectTab: (MainTab) -> Unit
) {
    val isNightMode = palette.isDark
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = palette.surface.copy(alpha = if (isNightMode) 0.92f else 0.96f),
            border = sacredGlassStroke(palette, emphasized = true),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("main_bottom_nav")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) {
                            if (isNightMode) palette.accent else palette.primaryContainer
                        } else Color.Transparent,
                        animationSpec = tween(220),
                        label = "nav_pill_bg"
                    )
                    val iconTint = when {
                        selected -> if (isNightMode) palette.onPrimaryColor else palette.textPrimary
                        isNightMode -> Color.White.copy(alpha = 0.68f)
                        else -> palette.textSecondary
                    }
                    val labelColor = if (isNightMode) palette.onPrimaryColor else palette.textPrimary

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = pillColor,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .animateContentSize(animationSpec = tween(220))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectTab(tab) }
                            )
                            .testTag(tab.testTag)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (selected) 11.dp else 9.dp,
                                vertical = 10.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.contentDesc,
                                tint = iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                            AnimatedVisibility(
                                visible = selected,
                                enter = fadeIn(tween(180)) + expandHorizontally(tween(200)),
                                exit = fadeOut(tween(120)) + shrinkHorizontally(tween(180))
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = labelColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
