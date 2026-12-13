package com.example

import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GlassStatusBadge
import com.example.ui.HistoryTabScreen
import com.example.ui.LiquidGlassBottomBar
import com.example.ui.LiquidMeshBackground
import com.example.ui.PrefixesTabScreen
import com.example.ui.SystemTabScreen
import com.example.ui.theme.ChanDauSoTheme
import com.example.ui.theme.LiquidGlassColors

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
    )
    setContent {
      ChanDauSoTheme {
        CallBlockerApp()
      }
    }
  }
}

@Composable
fun CallBlockerApp(viewModel: CallBlockerViewModel = viewModel()) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  val roleLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      viewModel.refreshSystemStatuses()
    }

  val batterySettingsLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      viewModel.refreshSystemStatuses()
    }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshSystemStatuses()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(uiState.feedbackMessage) {
    val msg = uiState.feedbackMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearFeedback()
    }
  }

  val requestCallScreeningRole: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = context.getSystemService(RoleManager::class.java)
      if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
        val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
        roleLauncher.launch(intent)
      }
    }
  }

  val requestIgnoreBatteryOptimizations: () -> Unit = {
    val directIntent =
      Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
        data = Uri.parse("package:${context.packageName}")
      }
    runCatching { batterySettingsLauncher.launch(directIntent) }
      .onFailure {
        val fallbackIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        runCatching { batterySettingsLauncher.launch(fallbackIntent) }
      }
  }

  val openAppInfo: () -> Unit = {
    val intent =
      Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
      }
    runCatching { context.startActivity(intent) }
  }

  LiquidMeshBackground {
    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      snackbarHost = {
        SnackbarHost(hostState = snackbarHostState) { data ->
          Snackbar(
            snackbarData = data,
            containerColor = LiquidGlassColors.DeepRoyalNavy,
            contentColor = LiquidGlassColors.TextPrimary,
            actionColor = LiquidGlassColors.AccentCyan,
          )
        }
      },
      bottomBar = {
        LiquidGlassBottomBar(
          selectedTab = uiState.selectedTab,
          onTabSelected = viewModel::selectTab,
        )
      },
    ) { innerPadding ->
      Box(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
          val enabledCount = uiState.blockedPrefixes.count { it.isEnabled }
          TopGlassHeader(
            enabledPrefixCount = enabledCount,
            totalPrefixCount = uiState.blockedPrefixes.size,
            isRoleHeld = uiState.isCallScreeningRoleHeld,
          )

          AnimatedContent(
            targetState = uiState.selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "tab_content",
            modifier = Modifier.weight(1f).fillMaxWidth(),
          ) { tab ->
            when (tab) {
              BlockerTab.PREFIXES ->
                PrefixesTabScreen(
                  uiState = uiState,
                  onPrefixInputChanged = viewModel::onPrefixInputChanged,
                  onAddPrefix = viewModel::addPrefixFromInput,
                  onQuickAddPrefix = { viewModel.addPrefix(it) },
                  onTogglePrefix = viewModel::togglePrefix,
                  onRemovePrefix = viewModel::removePrefix,
                  onTestNumberChanged = viewModel::onTestNumberInputChanged,
                  onRequestCallScreeningRole = requestCallScreeningRole,
                  bottomContentPadding = innerPadding,
                )
              BlockerTab.HISTORY ->
                HistoryTabScreen(
                  uiState = uiState,
                  onClearHistory = viewModel::clearHistory,
                  bottomContentPadding = innerPadding,
                )
              BlockerTab.SYSTEM ->
                SystemTabScreen(
                  uiState = uiState,
                  onRequestCallScreeningRole = requestCallScreeningRole,
                  onRequestIgnoreBatteryOptimizations = requestIgnoreBatteryOptimizations,
                  onOpenAppInfo = openAppInfo,
                  bottomContentPadding = innerPadding,
                )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TopGlassHeader(
  enabledPrefixCount: Int,
  totalPrefixCount: Int,
  isRoleHeld: Boolean,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(
        text = "Chặn Đầu Số",
        style = MaterialTheme.typography.headlineMedium,
        color = LiquidGlassColors.TextPrimary,
      )
      Text(
        text = "$enabledPrefixCount/$totalPrefixCount đầu số đang bật chặn",
        style = MaterialTheme.typography.bodyMedium,
        color = LiquidGlassColors.TextSecondary,
      )
      Text(
        text = stringResource(R.string.developer_credit),
        style = MaterialTheme.typography.labelSmall,
        color = LiquidGlassColors.AccentCyan.copy(alpha = 0.9f),
      )
    }

    GlassStatusBadge(
      text = if (isRoleHeld) "Đã bảo vệ" else "Chưa cấp quyền",
      color =
        if (isRoleHeld) LiquidGlassColors.StatusSuccess else LiquidGlassColors.StatusWarning,
    )
  }
}
