package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.MacroSessionState
import com.example.ui.MainViewModel
import com.example.ui.MainViewModelFactory
import com.example.ui.NoticeKind
import com.example.ui.UiNotice
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MacroControlScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShizukuScreen
import com.example.ui.theme.CapaAutomaticoTheme
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.LocalRgbStyle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite

private object Routes {
  const val HOME = "home"
  const val MACROS = "macros"
  const val SHIZUKU = "shizuku"
  const val SETTINGS = "settings"
  const val ABOUT = "about"
}

private data class NavDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val topLevelDestinations =
  listOf(
    NavDestination(Routes.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(Routes.MACROS, R.string.nav_macros, Icons.Filled.Tune, Icons.Outlined.Tune, "nav_macros"),
    NavDestination(Routes.SHIZUKU, R.string.nav_shizuku, Icons.Filled.Bolt, Icons.Outlined.Bolt, "nav_shizuku"),
    NavDestination(
      Routes.SETTINGS,
      R.string.nav_settings,
      Icons.Filled.Settings,
      Icons.Outlined.Settings,
      "nav_settings",
    ),
  )

class MainActivity : ComponentActivity() {
  private val viewModel: MainViewModel by viewModels { MainViewModelFactory(application) }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )

    setContent {
      val prefs by viewModel.preferences.collectAsStateWithLifecycle()

      LaunchedEffect(prefs.keepScreenOn) {
        if (prefs.keepScreenOn) {
          window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
          window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
      }

      CapaAutomaticoTheme(
        rgbMode = prefs.rgbMode,
        glowIntensity = prefs.glowIntensity,
        animationSpeed = prefs.animationSpeed,
        languageMode = prefs.languageMode,
      ) {
        CapaAutomaticoApp(viewModel = viewModel)
      }
    }
  }

  override fun onStart() {
    super.onStart()
    viewModel.shizukuController.registerListeners()
    viewModel.refreshShizuku()
  }

  override fun onStop() {
    viewModel.shizukuController.unregisterListeners()
    super.onStop()
  }
}

@Composable
private fun CapaAutomaticoApp(viewModel: MainViewModel) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
  val showTopNav = currentRoute != Routes.ABOUT

  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val profiles by viewModel.profiles.collectAsStateWithLifecycle()
  val logs by viewModel.recentLogs.collectAsStateWithLifecycle()
  val shizukuStatus by viewModel.shizukuStatus.collectAsStateWithLifecycle()
  val shizukuCheckedAt by viewModel.shizukuLastChecked.collectAsStateWithLifecycle()
  val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
  val rgb = LocalRgbStyle.current
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

  LaunchedEffect(viewModel, context) {
    viewModel.notices.collect { notice ->
      when (notice) {
        is UiNotice.Message -> {
          val text =
            when (notice.kind) {
              NoticeKind.PROFILE_SAVED -> context.getString(R.string.editor_btn_save)
              NoticeKind.PROFILE_DUPLICATED -> context.getString(R.string.cd_duplicate_profile)
              NoticeKind.TEMPLATES_RESTORED -> context.getString(R.string.macros_btn_restore)
              NoticeKind.RESET_DONE -> context.getString(R.string.settings_reset_done)
              NoticeKind.SHIZUKU_GRANTED -> context.getString(R.string.shizuku_perm_toast_granted)
              NoticeKind.SHIZUKU_DENIED -> context.getString(R.string.shizuku_perm_toast_denied)
              NoticeKind.SHIZUKU_ERROR -> context.getString(R.string.shizuku_perm_toast_error)
              NoticeKind.SHIZUKU_NOT_FOUND -> context.getString(R.string.shizuku_not_found_toast)
              NoticeKind.SESSION_ERROR_NO_PROFILE ->
                context.getString(R.string.err_no_enabled_profile)
              NoticeKind.SESSION_ERROR_SHIZUKU ->
                context.getString(R.string.err_shizuku_permission)
            }
          snackbarHostState.showSnackbar(text, duration = SnackbarDuration.Short)
        }
        is UiNotice.UndoDelete -> {
          val res =
            snackbarHostState.showSnackbar(
              message = context.getString(R.string.macros_deleted_undo, notice.profile.name),
              actionLabel = context.getString(R.string.action_undo),
              duration = SnackbarDuration.Long,
            )
          if (res == SnackbarResult.ActionPerformed) {
            viewModel.undoDelete(notice.profile)
          }
        }
      }
    }
  }

  val navigateTopLevel: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = ObsidianBg,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useRail && showTopNav) {
          NavigationBar(
            containerColor = CarbonSurface,
            tonalElevation = 0.dp,
          ) {
            topLevelDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTopLevel(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = {
                  Text(
                    text = stringResource(dest.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                  )
                },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = PureWhite,
                    selectedTextColor = rgb.primaryAccent,
                    unselectedIconColor = CoolSlate,
                    unselectedTextColor = CoolSlate,
                    indicatorColor = rgb.primaryAccent.copy(alpha = 0.20f),
                  ),
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail && showTopNav) {
          NavigationRail(
            containerColor = CarbonSurface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            topLevelDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTopLevel(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = { Text(stringResource(dest.labelRes)) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = PureWhite,
                    selectedTextColor = rgb.primaryAccent,
                    unselectedIconColor = CoolSlate,
                    unselectedTextColor = CoolSlate,
                    indicatorColor = rgb.primaryAccent.copy(alpha = 0.20f),
                  ),
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }

        Box(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          contentAlignment = Alignment.TopCenter,
        ) {
          NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
          ) {
            composable(Routes.HOME) {
              HomeScreen(
                profiles = profiles,
                shizukuStatus = shizukuStatus,
                sessionState = sessionState,
                telemetry = viewModel.deviceTelemetry,
                hapticsEnabled = prefs.hapticFeedbackEnabled,
                onStartMacro = viewModel::onStartMacroClicked,
                onStopMacro = viewModel::stopMacro,
                onDismissError = viewModel::dismissSessionError,
                onNavigateMacros = { navigateTopLevel(Routes.MACROS) },
                onNavigateShizuku = { navigateTopLevel(Routes.SHIZUKU) },
              )
            }
            composable(Routes.MACROS) {
              MacroControlScreen(
                profiles = profiles,
                recentLogs = logs,
                shizukuStatus = shizukuStatus,
                sessionState = sessionState,
                defaultDelayMs = prefs.defaultDelayMs,
                defaultTimeoutSec = prefs.defaultTimeoutSec,
                hapticsEnabled = prefs.hapticFeedbackEnabled,
                onSaveProfile = viewModel::saveProfile,
                onToggleEnabled = viewModel::toggleProfileEnabled,
                onDuplicateProfile = viewModel::duplicateProfile,
                onDeleteProfile = viewModel::deleteProfile,
                onRestoreTemplates = viewModel::restoreStarterTemplates,
              )
            }
            composable(Routes.SHIZUKU) {
              ShizukuScreen(
                status = shizukuStatus,
                lastCheckedMillis = shizukuCheckedAt,
                onRefresh = viewModel::refreshShizuku,
                onRequestPermission = viewModel::requestShizukuPermission,
                onOpenShizuku = viewModel::openShizukuApp,
              )
            }
            composable(Routes.SETTINGS) {
              SettingsScreen(
                prefs = prefs,
                onRgbModeChange = viewModel::setRgbMode,
                onGlowIntensityChange = viewModel::setGlowIntensity,
                onAnimationSpeedChange = viewModel::setAnimationSpeed,
                onLanguageChange = viewModel::setLanguageMode,
                onDefaultDelayChange = viewModel::setDefaultDelayMs,
                onDefaultTimeoutChange = viewModel::setDefaultTimeoutSec,
                onHapticsChange = viewModel::setHapticFeedback,
                onConfirmStartChange = viewModel::setConfirmBeforeStart,
                onKeepScreenOnChange = viewModel::setKeepScreenOn,
                onResetConfiguration = viewModel::resetConfiguration,
                onOpenAbout = { navController.navigate(Routes.ABOUT) },
              )
            }
            composable(Routes.ABOUT) {
              AboutScreen(
                telemetry = viewModel.deviceTelemetry,
                onBack = { navController.popBackStack() },
              )
            }
          }
        }
      }
    }
  }

  // Explicit User Authorization Confirmation Dialog before arming macro session
  val confirming = sessionState as? MacroSessionState.Confirming
  if (confirming != null) {
    AlertDialog(
      onDismissRequest = viewModel::cancelConfirmation,
      containerColor = CarbonSurface,
      titleContentColor = PureWhite,
      textContentColor = CoolSlate,
      title = { Text(stringResource(R.string.confirm_start_title)) },
      text = {
        Text(
          stringResource(
            R.string.confirm_start_body,
            confirming.profile.name,
            confirming.profile.actionDelayMs,
            confirming.profile.repeatCount,
            confirming.profile.safetyTimeoutSec,
          )
        )
      },
      dismissButton = {
        TextButton(onClick = viewModel::cancelConfirmation) {
          Text(stringResource(R.string.btn_cancel), color = CoolSlate)
        }
      },
      confirmButton = {
        Button(
          onClick = viewModel::confirmAndStartMacro,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = rgb.primaryAccent,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.testTag("confirm_arm_macro_button"),
        ) {
          Text(stringResource(R.string.confirm_btn_arm))
        }
      },
    )
  }
}
