package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.CallBlockerUiState
import com.example.R
import com.example.ui.theme.LiquidGlassColors

@Composable
fun SystemTabScreen(
  uiState: CallBlockerUiState,
  onRequestCallScreeningRole: () -> Unit,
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
        if (uiState.isCallScreeningRoleHeld) LiquidGlassColors.StatusSuccess
        else LiquidGlassColors.StatusWarning,
      modifier = Modifier.fillMaxWidth().testTag("system_role_checklist_card"),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector =
              if (uiState.isCallScreeningRoleHeld) Icons.Rounded.VerifiedUser
              else Icons.Rounded.WarningAmber,
            contentDescription = "Trạng thái quyền sàng lọc cuộc gọi",
            tint =
              if (uiState.isCallScreeningRoleHeld) LiquidGlassColors.StatusSuccess
              else LiquidGlassColors.StatusWarning,
            modifier = Modifier.size(28.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Điều kiện chặn cuộc gọi hiệu quả",
              style = MaterialTheme.typography.titleMedium,
              color = LiquidGlassColors.TextPrimary,
            )
            Text(
              text =
                if (uiState.isCallScreeningRoleHeld)
                  "Đã đặt làm ứng dụng ID người gọi & chống làm phiền mặc định."
                else "Chưa được đặt làm ứng dụng Sàng lọc cuộc gọi mặc định — cuộc gọi đến sẽ không đi qua bộ lọc.",
              style = MaterialTheme.typography.bodyMedium,
              color = LiquidGlassColors.TextSecondary,
            )
          }
        }

        Text(
          text =
            "• Trên máy Oppo/Realme (ColorOS), Xiaomi (HyperOS), Vivo: hãy vào Thông tin ứng dụng > Quản lý pin & Tự khởi chạy (Auto-start) để cho phép chạy nền, tránh hệ thống cắt kết nối CallScreeningService khi khóa màn hình.",
          style = MaterialTheme.typography.bodyMedium,
          color = LiquidGlassColors.TextSecondary,
        )

        if (!uiState.isCallScreeningRoleHeld && uiState.isCallScreeningRoleAvailable) {
          LiquidPrimaryButton(
            text = "Cấp quyền Sàng lọc cuộc gọi ngay",
            icon = Icons.Rounded.Security,
            containerColor = LiquidGlassColors.StatusWarning,
            contentColor = LiquidGlassColors.DeepIndigoBase,
            onClick = onRequestCallScreeningRole,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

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
            "Mở trực tiếp màn hình Thông tin ứng dụng của hệ thống Android (Mục Pin / Battery) để xem chính xác % pin tiêu thụ thực tế và bật Tự khởi chạy.",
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
