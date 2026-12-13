package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BlockedCallLog
import com.example.CallBlockerUiState
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LiquidGlassColors

private val suggestedPrefixes = listOf("024", "0288", "059", "1900", "028")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrefixesTabScreen(
  uiState: CallBlockerUiState,
  onPrefixInputChanged: (String) -> Unit,
  onAddPrefix: () -> Unit,
  onQuickAddPrefix: (String) -> Unit,
  onRemovePrefix: (String) -> Unit,
  onRequestCallScreeningRole: () -> Unit,
  bottomContentPadding: PaddingValues,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding =
      PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = 12.dp,
        bottom = bottomContentPadding.calculateBottomPadding() + 16.dp,
      ),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item(key = "role_banner") {
      if (!uiState.isCallScreeningRoleHeld) {
        LiquidGlassCard(
          accentGlow = LiquidGlassColors.StatusWarning,
          modifier = Modifier.fillMaxWidth().testTag("role_warning_banner"),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier.size(44.dp)
                    .clip(CircleShape)
                    .background(LiquidGlassColors.StatusWarning.copy(alpha = 0.18f))
                    .border(
                      1.dp,
                      LiquidGlassColors.StatusWarning.copy(alpha = 0.5f),
                      CircleShape,
                    ),
              ) {
                Icon(
                  imageVector = Icons.Rounded.WarningAmber,
                  contentDescription = "Chưa cấp quyền sàng lọc cuộc gọi",
                  tint = LiquidGlassColors.StatusWarning,
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Chưa bật quyền Chặn cuộc gọi",
                  style = MaterialTheme.typography.titleMedium,
                  color = LiquidGlassColors.TextPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text =
                    "Cần đặt Chặn Đầu Số làm ứng dụng ID người gọi & chống làm phiền mặc định để chặn trước khi đổ chuông.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = LiquidGlassColors.TextSecondary,
                )
              }
            }

            LiquidPrimaryButton(
              text =
                if (uiState.isCallScreeningRoleAvailable) "Cấp quyền Sàng lọc cuộc gọi"
                else "Thiết bị không hỗ trợ RoleManager",
              icon = Icons.Rounded.Security,
              containerColor = LiquidGlassColors.StatusWarning,
              contentColor = LiquidGlassColors.DeepIndigoBase,
              enabled = uiState.isCallScreeningRoleAvailable,
              onClick = onRequestCallScreeningRole,
              modifier = Modifier.fillMaxWidth().testTag("grant_role_button"),
            )
          }
        }
      } else {
        LiquidGlassCard(
          accentGlow = LiquidGlassColors.StatusSuccess,
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
          modifier = Modifier.fillMaxWidth().testTag("role_active_banner"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.VerifiedUser,
              contentDescription = "Đang bảo vệ cuộc gọi",
              tint = LiquidGlassColors.StatusSuccess,
              modifier = Modifier.size(26.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Bảo vệ thời gian thực đang bật",
                style = MaterialTheme.typography.titleMedium,
                color = LiquidGlassColors.TextPrimary,
              )
              Text(
                text = "Tự động quy đổi +84 / 84 về 0 trước khi khớp đầu số.",
                style = MaterialTheme.typography.bodyMedium,
                color = LiquidGlassColors.TextSecondary,
              )
            }
            GlassStatusBadge(text = "Hoạt động", color = LiquidGlassColors.StatusSuccess)
          }
        }
      }
    }

    item(key = "add_prefix_card") {
      LiquidGlassCard(
        accentGlow = LiquidGlassColors.AccentCyan,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = "Thêm đầu số cần chặn",
            style = MaterialTheme.typography.titleMedium,
            color = LiquidGlassColors.TextPrimary,
          )
          Text(
            text = "Ví dụ: 024, 0288, 059 hoặc +8424 (hệ thống tự chuẩn hóa về 0).",
            style = MaterialTheme.typography.bodyMedium,
            color = LiquidGlassColors.TextSecondary,
          )

          LiquidGlassInputField(
            value = uiState.prefixInput,
            onValueChange = onPrefixInputChanged,
            placeholder = "Nhập đầu số (vd: 024, 0288...)",
            onSubmit = onAddPrefix,
            isError = uiState.inputError != null,
            modifier = Modifier.testTag("prefix_input_field"),
          )

          AnimatedVisibility(
            visible = uiState.inputError != null,
            enter = fadeIn(),
            exit = fadeOut(),
          ) {
            Text(
              text = uiState.inputError.orEmpty(),
              style = MaterialTheme.typography.bodyMedium,
              color = LiquidGlassColors.StatusDanger,
            )
          }

          LiquidPrimaryButton(
            text = "Thêm vào danh sách chặn",
            icon = Icons.Rounded.Add,
            onClick = onAddPrefix,
            modifier = Modifier.fillMaxWidth().testTag("add_prefix_button"),
          )

          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Gợi ý nhanh:",
            style = MaterialTheme.typography.labelSmall,
            color = LiquidGlassColors.TextMuted,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            suggestedPrefixes.forEach { sample ->
              val alreadyAdded = uiState.blockedPrefixes.contains(sample)
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier.clip(RoundedCornerShape(14.dp))
                    .background(
                      if (alreadyAdded) LiquidGlassColors.StatusSuccess.copy(alpha = 0.14f)
                      else LiquidGlassColors.GlassFillSubtle
                    )
                    .border(
                      width = 1.dp,
                      color =
                        if (alreadyAdded) LiquidGlassColors.StatusSuccess.copy(alpha = 0.45f)
                        else LiquidGlassColors.GlassBorderTop.copy(alpha = 0.35f),
                      shape = RoundedCornerShape(14.dp),
                    )
                    .clickable(enabled = !alreadyAdded) { onQuickAddPrefix(sample) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("quick_prefix_$sample"),
              ) {
                Text(
                  text = if (alreadyAdded) "✓ $sample" else "+ $sample",
                  fontFamily = JetBrainsMonoFontFamily,
                  style = MaterialTheme.typography.labelLarge,
                  color =
                    if (alreadyAdded) LiquidGlassColors.StatusSuccess
                    else LiquidGlassColors.TextPrimary,
                )
              }
            }
          }
        }
      }
    }

    item(key = "active_prefixes_header") {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Đầu số đang chặn (${uiState.blockedPrefixes.size})",
          style = MaterialTheme.typography.titleMedium,
          color = LiquidGlassColors.TextPrimary,
        )
        if (uiState.blockedPrefixes.isNotEmpty()) {
          GlassStatusBadge(
            text = "Khớp theo tiền tố",
            color = LiquidGlassColors.AccentCyan,
          )
        }
      }
    }

    if (uiState.blockedPrefixes.isEmpty()) {
      item(key = "empty_prefixes") {
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth().testTag("empty_prefixes_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Block,
              contentDescription = "Chưa có đầu số nào",
              tint = LiquidGlassColors.AccentCyan.copy(alpha = 0.8f),
              modifier = Modifier.size(36.dp),
            )
            Text(
              text = "Chưa có đầu số nào được chặn",
              style = MaterialTheme.typography.titleMedium,
              color = LiquidGlassColors.TextPrimary,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Nhập đầu số ở trên hoặc chạm vào gợi ý nhanh để bắt đầu lọc cuộc gọi rác.",
              style = MaterialTheme.typography.bodyMedium,
              color = LiquidGlassColors.TextSecondary,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    } else {
      items(items = uiState.blockedPrefixes, key = { it }) { prefix ->
        LiquidGlassCard(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          modifier = Modifier.fillMaxWidth().testTag("prefix_item_$prefix"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier.size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                      Brush.linearGradient(
                        listOf(
                          LiquidGlassColors.AccentCyan.copy(alpha = 0.25f),
                          LiquidGlassColors.AccentViolet.copy(alpha = 0.25f),
                        )
                      )
                    )
                    .border(
                      1.dp,
                      LiquidGlassColors.GlassBorderTop,
                      RoundedCornerShape(14.dp),
                    ),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PhoneDisabled,
                  contentDescription = null,
                  tint = LiquidGlassColors.AccentCyan,
                  modifier = Modifier.size(20.dp),
                )
              }

              Column {
                Text(
                  text = "$prefix*",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                  style = MaterialTheme.typography.titleLarge,
                  color = LiquidGlassColors.TextPrimary,
                )
                Text(
                  text = "Chặn mọi số bắt đầu bằng $prefix",
                  style = MaterialTheme.typography.bodyMedium,
                  color = LiquidGlassColors.TextSecondary,
                )
              }
            }

            IconButton(
              onClick = { onRemovePrefix(prefix) },
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("delete_prefix_$prefix"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Xóa đầu số $prefix",
                tint = LiquidGlassColors.StatusDanger,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun HistoryTabScreen(
  uiState: CallBlockerUiState,
  onClearHistory: (resetCounter: Boolean) -> Unit,
  bottomContentPadding: PaddingValues,
) {
  var showClearDialog by remember { mutableStateOf(false) }

  if (showClearDialog) {
    AlertDialog(
      onDismissRequest = { showClearDialog = false },
      containerColor = LiquidGlassColors.DeepRoyalNavy,
      titleContentColor = LiquidGlassColors.TextPrimary,
      textContentColor = LiquidGlassColors.TextSecondary,
      title = { Text("Xóa lịch sử chặn?") },
      text = {
        Text(
          "Bạn muốn chỉ xóa danh sách nhật ký cuộc gọi hay đặt lại cả tổng bộ đếm đã chặn?"
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            onClearHistory(false)
            showClearDialog = false
          }
        ) {
          Text("Chỉ xóa nhật ký", color = LiquidGlassColors.AccentCyan)
        }
      },
      dismissButton = {
        Row {
          TextButton(
            onClick = {
              onClearHistory(true)
              showClearDialog = false
            }
          ) {
            Text("Đặt lại tất cả", color = LiquidGlassColors.StatusDanger)
          }
          TextButton(onClick = { showClearDialog = false }) {
            Text("Hủy", color = LiquidGlassColors.TextSecondary)
          }
        }
      },
    )
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding =
      PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = 12.dp,
        bottom = bottomContentPadding.calculateBottomPadding() + 16.dp,
      ),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item(key = "counter_hero") {
      LiquidGlassCard(
        accentGlow = LiquidGlassColors.AccentViolet,
        modifier = Modifier.fillMaxWidth().testTag("total_counter_card"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          GlassStatusBadge(
            text = "THỐNG KÊ CHẶN CUỘC GỌI",
            color = LiquidGlassColors.AccentCyan,
          )
          Text(
            text = uiState.totalBlockedCount.toString(),
            style = MaterialTheme.typography.displayLarge,
            color = LiquidGlassColors.TextPrimary,
            modifier = Modifier.testTag("total_blocked_count_text"),
          )
          Text(
            text = "Tổng số cuộc gọi rác đã chặn tự động",
            style = MaterialTheme.typography.bodyMedium,
            color = LiquidGlassColors.TextSecondary,
            textAlign = TextAlign.Center,
          )

          if (uiState.blockedLogs.isNotEmpty() || uiState.totalBlockedCount > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            LiquidGlassOutlineButton(
              text = "Xóa lịch sử",
              icon = Icons.Rounded.DeleteOutline,
              accentColor = LiquidGlassColors.StatusDanger,
              onClick = { showClearDialog = true },
              modifier = Modifier.testTag("clear_history_button"),
            )
          }
        }
      }
    }

    item(key = "logs_header") {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Nhật ký gần đây (${uiState.blockedLogs.size})",
          style = MaterialTheme.typography.titleMedium,
          color = LiquidGlassColors.TextPrimary,
        )
        Text(
          text = "dd/MM/yyyy HH:mm:ss",
          fontFamily = JetBrainsMonoFontFamily,
          style = MaterialTheme.typography.labelSmall,
          color = LiquidGlassColors.TextMuted,
        )
      }
    }

    if (uiState.blockedLogs.isEmpty()) {
      item(key = "empty_logs") {
        LiquidGlassCard(modifier = Modifier.fillMaxWidth().testTag("empty_logs_card")) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.History,
              contentDescription = "Chưa có nhật ký cuộc gọi bị chặn",
              tint = LiquidGlassColors.AccentViolet,
              modifier = Modifier.size(36.dp),
            )
            Text(
              text = "Chưa có cuộc gọi nào bị chặn",
              style = MaterialTheme.typography.titleMedium,
              color = LiquidGlassColors.TextPrimary,
              textAlign = TextAlign.Center,
            )
            Text(
              text =
                "Khi có cuộc gọi đến khớp đầu số chặn, số điện thoại, đầu số khớp và thời điểm sẽ được ghi lại tại đây.",
              style = MaterialTheme.typography.bodyMedium,
              color = LiquidGlassColors.TextSecondary,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    } else {
      items(items = uiState.blockedLogs, key = { it.id }) { log ->
        BlockedCallLogRow(log = log)
      }
    }
  }
}

@Composable
private fun BlockedCallLogRow(log: BlockedCallLog) {
  LiquidGlassCard(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    modifier = Modifier.fillMaxWidth().testTag("log_item_${log.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = log.rawNumber,
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.titleMedium,
          color = LiquidGlassColors.TextPrimary,
        )
        if (log.normalizedNumber != log.rawNumber) {
          Text(
            text = "Chuẩn hóa: ${log.normalizedNumber}",
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.labelSmall,
            color = LiquidGlassColors.TextMuted,
          )
        }
        Text(
          text = log.timestamp,
          fontFamily = JetBrainsMonoFontFamily,
          style = MaterialTheme.typography.labelSmall,
          color = LiquidGlassColors.TextSecondary,
        )
      }

      Spacer(modifier = Modifier.width(12.dp))
      GlassStatusBadge(
        text = "Khớp ${log.matchedPrefix}",
        color = LiquidGlassColors.StatusDanger,
      )
    }
  }
}

@Composable
fun SystemTabScreen(
  uiState: CallBlockerUiState,
  onRequestIgnoreBatteryOptimizations: () -> Unit,
  onOpenAppInfo: () -> Unit,
  bottomContentPadding: PaddingValues,
) {
  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(
          start = 16.dp,
          end = 16.dp,
          top = 12.dp,
          bottom = bottomContentPadding.calculateBottomPadding() + 16.dp,
        ),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    LiquidGlassCard(
      accentGlow =
        if (uiState.isIgnoringBatteryOptimizations) LiquidGlassColors.StatusSuccess
        else LiquidGlassColors.StatusWarning,
      modifier = Modifier.fillMaxWidth().testTag("battery_status_card"),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector =
              if (uiState.isIgnoringBatteryOptimizations) Icons.Rounded.CheckCircle
              else Icons.Rounded.BatterySaver,
            contentDescription = "Trạng thái tối ưu hóa pin",
            tint =
              if (uiState.isIgnoringBatteryOptimizations) LiquidGlassColors.StatusSuccess
              else LiquidGlassColors.StatusWarning,
            modifier = Modifier.size(30.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Tối ưu hóa pin hệ thống",
              style = MaterialTheme.typography.titleMedium,
              color = LiquidGlassColors.TextPrimary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text =
                if (uiState.isIgnoringBatteryOptimizations)
                  "Đã bỏ qua tối ưu hóa pin (Không bị giới hạn nền)"
                else "Đang áp dụng giới hạn pin mặc định của Android",
              style = MaterialTheme.typography.bodyMedium,
              color = LiquidGlassColors.TextSecondary,
            )
          }
        }

        GlassStatusBadge(
          text =
            if (uiState.isIgnoringBatteryOptimizations) "Trạng thái: Không hạn chế"
            else "Trạng thái: Đang tối ưu hóa",
          color =
            if (uiState.isIgnoringBatteryOptimizations) LiquidGlassColors.StatusSuccess
            else LiquidGlassColors.StatusWarning,
        )

        if (!uiState.isIgnoringBatteryOptimizations) {
          LiquidPrimaryButton(
            text = "Yêu cầu bỏ qua tối ưu hóa pin",
            icon = Icons.Rounded.BatterySaver,
            onClick = onRequestIgnoreBatteryOptimizations,
            modifier = Modifier.fillMaxWidth().testTag("request_battery_opt_button"),
          )
        } else {
          LiquidGlassOutlineButton(
            text = "Kiểm tra lại cài đặt tối ưu hóa pin",
            icon = Icons.Rounded.BatterySaver,
            accentColor = LiquidGlassColors.StatusSuccess,
            onClick = onRequestIgnoreBatteryOptimizations,
            modifier = Modifier.fillMaxWidth().testTag("recheck_battery_opt_button"),
          )
        }
      }
    }

    LiquidGlassCard(
      accentGlow = LiquidGlassColors.AccentCyan,
      modifier = Modifier.fillMaxWidth().testTag("architecture_info_card"),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Memory,
            contentDescription = "Kiến trúc tiết kiệm pin Android 14",
            tint = LiquidGlassColors.AccentCyan,
          )
          Text(
            text = "Kiến trúc 0% pin nền trên Android 14",
            style = MaterialTheme.typography.titleMedium,
            color = LiquidGlassColors.TextPrimary,
          )
        }
        Text(
          text =
            "Ứng dụng sử dụng dịch vụ hệ thống CallScreeningService do Android Telecom quản lý trực tiếp. Tiến trình không chạy ngầm liên tục, không giữ wakelock và không dùng Foreground Service — hệ điều hành chỉ đánh thức dịch vụ trong vài mili-giây khi có cuộc gọi đến để đối chiếu đầu số.",
          style = MaterialTheme.typography.bodyMedium,
          color = LiquidGlassColors.TextSecondary,
        )
        Text(
          text =
            "Nhờ vậy, mức tiêu thụ pin thực tế gần như bằng 0% suốt cả ngày trong khi vẫn phản hồi tức thì trước khi chuông kịp reo.",
          style = MaterialTheme.typography.bodyMedium,
          color = LiquidGlassColors.TextSecondary,
        )
      }
    }

    LiquidGlassCard(
      accentGlow = LiquidGlassColors.AccentViolet,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Thông số sử dụng pin thực tế (%)",
          style = MaterialTheme.typography.titleMedium,
          color = LiquidGlassColors.TextPrimary,
        )
        Text(
          text =
            "Mở trực tiếp màn hình Thông tin ứng dụng của hệ thống Android (Mục Pin / Battery) để xem chính xác % pin tiêu thụ thực tế.",
          style = MaterialTheme.typography.bodyMedium,
          color = LiquidGlassColors.TextSecondary,
        )
        LiquidGlassOutlineButton(
          text = "Mở Thông tin ứng dụng (Xem % Pin)",
          icon = Icons.Rounded.OpenInNew,
          accentColor = LiquidGlassColors.AccentCyan,
          onClick = onOpenAppInfo,
          modifier = Modifier.fillMaxWidth().testTag("open_app_info_button"),
        )
      }
    }

    LiquidGlassCard(
      contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
      modifier = Modifier.fillMaxWidth().testTag("developer_credit_card"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.developer_credit),
          style = MaterialTheme.typography.labelLarge,
          color = LiquidGlassColors.AccentCyan,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}
