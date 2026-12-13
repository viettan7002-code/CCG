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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BlockedCallLog
import com.example.BlockedPrefix
import com.example.CallBlockerUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LiquidGlassColors

private val suggestedPrefixes = listOf("024", "0288", "059", "1900", "+855")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrefixesTabScreen(
  uiState: CallBlockerUiState,
  onPrefixInputChanged: (String) -> Unit,
  onAddPrefix: () -> Unit,
  onQuickAddPrefix: (String) -> Unit,
  onTogglePrefix: (String, Boolean) -> Unit,
  onRemovePrefix: (String) -> Unit,
  onTestNumberChanged: (String) -> Unit,
  onRequestCallScreeningRole: () -> Unit,
  bottomContentPadding: PaddingValues,
) {
  val enabledCount = uiState.blockedPrefixes.count { it.isEnabled }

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
                    "Hệ điều hành CHỈ gọi bộ lọc khi bạn chọn Chặn Đầu Số làm ứng dụng ID người gọi & chống làm phiền mặc định.",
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
                text = "Tự động chuẩn hóa +84 / 84 về 0 & hỗ trợ đầu số quốc tế (+...).",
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
            text = "Hỗ trợ 024, 0288, 1900, +8424 hoặc đầu số quốc tế như +855.",
            style = MaterialTheme.typography.bodyMedium,
            color = LiquidGlassColors.TextSecondary,
          )

          LiquidGlassInputField(
            value = uiState.prefixInput,
            onValueChange = onPrefixInputChanged,
            placeholder = "Nhập đầu số (vd: 024, 0288, +855...)",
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
              val alreadyAdded = uiState.blockedPrefixes.any { it.prefix == sample }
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
          text = "Danh sách đầu số ($enabledCount/${uiState.blockedPrefixes.size} đang bật)",
          style = MaterialTheme.typography.titleMedium,
          color = LiquidGlassColors.TextPrimary,
        )
        if (uiState.blockedPrefixes.isNotEmpty()) {
          GlassStatusBadge(
            text = if (enabledCount > 0) "Đang lọc" else "Tất cả đang tắt",
            color =
              if (enabledCount > 0) LiquidGlassColors.AccentCyan
              else LiquidGlassColors.StatusWarning,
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
      items(items = uiState.blockedPrefixes, key = { it.prefix }) { item ->
        BlockedPrefixRow(
          item = item,
          onToggle = { enabled -> onTogglePrefix(item.prefix, enabled) },
          onRemove = { onRemovePrefix(item.prefix) },
        )
      }
    }

    item(key = "rule_tester_card") {
      RuleTesterCard(
        uiState = uiState,
        onTestNumberChanged = onTestNumberChanged,
      )
    }
  }
}

@Composable
private fun BlockedPrefixRow(
  item: BlockedPrefix,
  onToggle: (Boolean) -> Unit,
  onRemove: () -> Unit,
) {
  LiquidGlassCard(
    accentGlow = if (item.isEnabled) LiquidGlassColors.AccentCyan else null,
    tintColor =
      if (item.isEnabled) LiquidGlassColors.GlassFill else LiquidGlassColors.GlassFillSubtle,
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    modifier = Modifier.fillMaxWidth().testTag("prefix_item_${item.prefix}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.weight(1f).padding(end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(40.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(
                if (item.isEnabled) {
                  Brush.linearGradient(
                    listOf(
                      LiquidGlassColors.AccentCyan.copy(alpha = 0.25f),
                      LiquidGlassColors.AccentViolet.copy(alpha = 0.25f),
                    )
                  )
                } else {
                  Brush.linearGradient(
                    listOf(
                      LiquidGlassColors.GlassFillSubtle,
                      LiquidGlassColors.GlassFillSubtle,
                    )
                  )
                }
              )
              .border(
                1.dp,
                if (item.isEnabled) LiquidGlassColors.GlassBorderTop
                else LiquidGlassColors.GlassBorderBottom,
                RoundedCornerShape(14.dp),
              ),
        ) {
          Icon(
            imageVector =
              if (item.isEnabled) Icons.Rounded.PhoneDisabled
              else Icons.Rounded.PauseCircleOutline,
            contentDescription = null,
            tint =
              if (item.isEnabled) LiquidGlassColors.AccentCyan
              else LiquidGlassColors.TextMuted,
            modifier = Modifier.size(20.dp),
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${item.prefix}*",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge,
            color =
              if (item.isEnabled) LiquidGlassColors.TextPrimary
              else LiquidGlassColors.TextMuted,
          )
          Text(
            text =
              if (item.isEnabled) "Đang bật chặn mọi số bắt đầu bằng ${item.prefix}"
              else "Đang tạm tắt — cho phép cuộc gọi đi qua",
            style = MaterialTheme.typography.bodyMedium,
            color =
              if (item.isEnabled) LiquidGlassColors.TextSecondary
              else LiquidGlassColors.TextMuted,
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Switch(
          checked = item.isEnabled,
          onCheckedChange = onToggle,
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = LiquidGlassColors.DeepIndigoBase,
              checkedTrackColor = LiquidGlassColors.AccentCyan,
              uncheckedThumbColor = LiquidGlassColors.TextSecondary,
              uncheckedTrackColor = LiquidGlassColors.GlassFillElevated,
              uncheckedBorderColor = LiquidGlassColors.GlassBorderTop,
            ),
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .semantics {
                contentDescription =
                  if (item.isEnabled) "Tắt chặn đầu số ${item.prefix}"
                  else "Bật chặn đầu số ${item.prefix}"
              }
              .testTag("toggle_prefix_${item.prefix}"),
        )

        IconButton(
          onClick = onRemove,
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("delete_prefix_${item.prefix}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "Xóa đầu số ${item.prefix}",
            tint = LiquidGlassColors.StatusDanger,
          )
        }
      }
    }
  }
}

@Composable
private fun RuleTesterCard(
  uiState: CallBlockerUiState,
  onTestNumberChanged: (String) -> Unit,
) {
  LiquidGlassCard(
    accentGlow = LiquidGlassColors.AccentViolet,
    modifier = Modifier.fillMaxWidth().testTag("rule_tester_card"),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Science,
          contentDescription = null,
          tint = LiquidGlassColors.AccentViolet,
        )
        Text(
          text = "Kiểm tra nhanh quy tắc chặn",
          style = MaterialTheme.typography.titleMedium,
          color = LiquidGlassColors.TextPrimary,
        )
      }
      Text(
        text = "Nhập thử số điện thoại (vd: +842473009999 hoặc +855123456) để kiểm tra bộ lọc thực tế sẽ xử lý thế nào.",
        style = MaterialTheme.typography.bodyMedium,
        color = LiquidGlassColors.TextSecondary,
      )

      LiquidGlassInputField(
        value = uiState.testNumberInput,
        onValueChange = onTestNumberChanged,
        placeholder = "Nhập số gọi đến cần kiểm tra...",
        onSubmit = {},
        modifier = Modifier.testTag("test_number_input_field"),
      )

      val eval = uiState.testEvaluation
      if (eval != null && eval.normalizedNumber.isNotEmpty()) {
        val (badgeText, badgeColor) =
          when {
            eval.activeMatch != null ->
              "SẼ CHẶN • Khớp đầu số ${eval.activeMatch}" to LiquidGlassColors.StatusDanger
            eval.pausedMatch != null ->
              "ĐANG TẠM TẮT • Đầu số ${eval.pausedMatch} đang tắt" to
                LiquidGlassColors.StatusWarning
            else ->
              "CHO PHÉP • Không khớp đầu số đang bật nào" to LiquidGlassColors.StatusSuccess
          }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Số sau chuẩn hóa: ${eval.normalizedNumber}",
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.labelSmall,
            color = LiquidGlassColors.TextSecondary,
          )
          GlassStatusBadge(text = badgeText, color = badgeColor)
          if (eval.activeMatch != null && !uiState.isCallScreeningRoleHeld) {
            Text(
              text =
                "Lưu ý: Quy tắc đã khớp, nhưng bạn cần cấp quyền Sàng lọc cuộc gọi ở thẻ trên cùng để Android thực thi chặn cuộc gọi thật.",
              style = MaterialTheme.typography.labelSmall,
              color = LiquidGlassColors.StatusWarning,
            )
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
                "Khi có cuộc gọi đến khớp đầu số đang bật, số điện thoại, đầu số khớp và thời điểm sẽ được ghi lại tại đây.",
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
