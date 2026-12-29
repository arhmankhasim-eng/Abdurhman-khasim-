package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SportsMma
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.NavTab
import com.example.ui.components.ControlSettingsSheet
import com.example.ui.components.DirectorVaultSheet
import com.example.ui.components.RescueCelebrationDialog
import com.example.ui.components.TutorialGuideDialog
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.screens.BattleArenaScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.OpenWorldScreen
import com.example.ui.screens.RosterScreen
import com.example.ui.screens.SkillsScreen
import com.example.ui.theme.AnimaCityTheme
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceMagenta
import com.example.ui.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AnimaCityTheme {
                AnimaCityApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: NavTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestination(NavTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(NavTab.WORLD, Icons.Rounded.Map, Icons.Outlined.Map),
    NavDestination(NavTab.ARENA, Icons.Rounded.SportsMma, Icons.Outlined.SportsMma),
    NavDestination(NavTab.ROSTER, Icons.Rounded.Groups, Icons.Outlined.Groups),
    NavDestination(NavTab.MISSIONS, Icons.Rounded.Shield, Icons.Outlined.Shield)
)

@Composable
private fun AnimaCityApp(vm: GameViewModel = viewModel()) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearToast()
    }

    if (uiState.currentTab != NavTab.HOME) {
        BackHandler {
            if (uiState.currentTab == NavTab.SKILLS) vm.selectTab(NavTab.ROSTER)
            else vm.selectTab(NavTab.HOME)
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides uiState.language,
        LocalLayoutDirection provides uiState.language.direction
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
        ) {
            val useRail = maxWidth >= 560.dp

            val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
                Box(modifier = contentModifier) {
                    when (uiState.currentTab) {
                        NavTab.HOME -> HomeScreen(
                            uiState = uiState,
                            onPlayOpenWorld = { vm.selectTab(NavTab.WORLD) },
                            onOpenArena = { vm.selectTab(NavTab.ARENA) },
                            onLaunchMission = vm::launchMission,
                            onSelectDistrict = vm::selectDistrict,
                            onOpenDirector = vm::openDirectorSheet,
                            onOpenSkills = {
                                uiState.activeCharacter?.id?.let(vm::openSkillsFor)
                                    ?: vm.selectTab(NavTab.SKILLS)
                            },
                            onOpenRoster = { vm.selectTab(NavTab.ROSTER) },
                            onToggleLanguage = vm::toggleLanguage,
                            onOpenTutorial = vm::openTutorial,
                            onToggleSound = vm::toggleSound
                        )

                        NavTab.WORLD -> OpenWorldScreen(
                            uiState = uiState,
                            onSelectDistrict = vm::selectDistrict,
                            onCompleteMission = vm::completeActiveMission,
                            onPropDestroyed = { vm.recordPropDestroyed(500L) },
                            onCycleWeather = vm::cycleWeather,
                            onCycleTime = vm::cycleTimeOfDay,
                            onToggleLowGravity = vm::toggleLowGravity,
                            onToggleInfiniteEnergy = vm::toggleInfiniteEnergy,
                            onOpenDirector = vm::openDirectorSheet,
                            onOpenRoster = { vm.selectTab(NavTab.ROSTER) },
                            onOpenControls = vm::openControlsSheet,
                            onOpenTutorial = vm::openTutorial,
                            onTechniqueFired = { charId, techName, slot ->
                                vm.audioEngine.speakTechniqueCallout(charId, techName, slot)
                            },
                            onPropShatterSfx = { vm.audioEngine.playSfx(com.example.audio.SfxType.PROP_SHATTER) },
                            onToggleSound = vm::toggleSound
                        )

                        NavTab.ARENA -> BattleArenaScreen(
                            uiState = uiState,
                            onBattleWonReward = vm::addBattleReward,
                            onOpenTutorial = vm::openTutorial,
                            onTechniqueFired = { charId, techName, slot ->
                                vm.audioEngine.speakTechniqueCallout(charId, techName, slot)
                            },
                            onToggleSound = vm::toggleSound
                        )

                        NavTab.ROSTER -> RosterScreen(
                            uiState = uiState,
                            onSelectActive = vm::selectActiveCharacter,
                            onCustomizeSkills = vm::openSkillsFor,
                            onOpenDirector = vm::openDirectorSheet,
                            onOpenMissions = { vm.selectTab(NavTab.MISSIONS) }
                        )

                        NavTab.SKILLS -> SkillsScreen(
                            uiState = uiState,
                            onSelectCharacter = vm::selectSkillCharacter,
                            onUpgradeStat = vm::upgradeStat,
                            onMaxAllStats = vm::maxCharacterStats,
                            onChangeAura = vm::updateAuraColor,
                            onEquipTechnique = vm::equipTechnique,
                            onOpenDirector = vm::openDirectorSheet
                        )

                        NavTab.MISSIONS -> MissionsScreen(
                            uiState = uiState,
                            onLaunchMission = vm::launchMission,
                            onOpenDirector = vm::openDirectorSheet,
                            onResetProgress = vm::resetProgress
                        )
                    }
                }
            }

            if (useRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    NavigationRail(
                        containerColor = MidnightAbyss,
                        contentColor = TextPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = uiState.currentTab == dest.tab
                            val label = if (uiState.language == AppLanguage.AR) dest.tab.labelAr else dest.tab.labelEn
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = if (uiState.playerState.directorModeEnabled) SovereignGold else ViceMagenta,
                                    selectedTextColor = if (uiState.playerState.directorModeEnabled) SovereignGold else ViceMagenta,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = DeepSlate
                                ),
                                modifier = Modifier.testTag("nav_tab_${dest.tab.route}")
                            )
                        }
                    }
                    mainContent(Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = ObsidianVoid,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = DeepSlate,
                                contentColor = TextPrimary
                            )
                        }
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MidnightAbyss,
                            contentColor = TextPrimary,
                            tonalElevation = 8.dp
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = uiState.currentTab == dest.tab
                                val label = if (uiState.language == AppLanguage.AR) dest.tab.labelAr else dest.tab.labelEn
                                val activeAccent = if (uiState.playerState.directorModeEnabled) SovereignGold else ViceMagenta
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = activeAccent,
                                        selectedTextColor = activeAccent,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = DeepSlate
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${dest.tab.route}")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    mainContent(Modifier.fillMaxSize().padding(innerPadding))
                }
            }
        }

        if (uiState.showDirectorSheet) {
            DirectorVaultSheet(
                directorUnlocked = uiState.playerState.directorModeUnlocked,
                directorEnabled = uiState.playerState.directorModeEnabled,
                onUnlockWithPassword = vm::verifyAndActivateDirectorMode,
                onToggle = vm::toggleDirectorMode,
                onDismiss = vm::dismissDirectorSheet
            )
        }

        if (uiState.showControlsSheet) {
            ControlSettingsSheet(
                currentStyle = uiState.buttonStyle,
                buttonScale = uiState.buttonScale,
                buttonOpacity = uiState.buttonOpacity,
                swapControls = uiState.swapControls,
                onSelectStyle = vm::updateButtonStyle,
                onScaleChange = vm::updateButtonScale,
                onOpacityChange = vm::updateButtonOpacity,
                onSwapToggle = vm::updateSwapControls,
                onDismiss = vm::dismissControlsSheet
            )
        }

        if (uiState.showTutorial) {
            TutorialGuideDialog(
                onDismiss = vm::dismissTutorial,
                onJumpToWorld = { vm.selectTab(NavTab.WORLD) }
            )
        }

        uiState.recentlyRescuedHero?.let { rescued ->
            RescueCelebrationDialog(
                hero = rescued,
                onEquip = vm::equipRecentlyRescued,
                onDismiss = vm::dismissRescueDialog
            )
        }
    }
}
