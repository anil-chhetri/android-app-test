package com.example.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.InfoCategory
import com.example.domain.model.SystemInfoItem
import com.example.domain.model.SystemInfoSection
import com.example.domain.model.TelemetrySummary
import com.example.ui.theme.StatusNegative
import com.example.ui.theme.StatusNegativeContainerDark
import com.example.ui.theme.StatusNegativeContainerLight
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.StatusPositiveContainerDark
import com.example.ui.theme.StatusPositiveContainerLight
import com.example.util.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemInfoScreen(
  uiState: MainUiState,
  onCategorySelected: (InfoCategory?) -> Unit,
  onRefreshClick: () -> Unit,
  onCloseClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      SystemInfoTopBar(
        summary = uiState.summary,
        lastUpdatedTime = uiState.lastUpdatedTime,
        selectedCategory = uiState.selectedCategory,
        onCategorySelected = onCategorySelected,
      )
    },
    bottomBar = {
      BottomActionBar(
        isRefreshing = uiState.isRefreshing,
        onRefreshClick = onRefreshClick,
        onCloseClick = onCloseClick,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefreshClick,
        modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
      ) {
        when {
          uiState.isLoading && uiState.sections.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              CircularProgressIndicator(modifier = Modifier.testTag("initial_loading_indicator"))
            }
          }
          uiState.visibleSections.isEmpty() -> {
            EmptyDiagnosticsView()
          }
          else -> {
            DiagnosticsList(
              summary = uiState.summary,
              sections = uiState.visibleSections,
              showSummaryCard = uiState.selectedCategory == null,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SystemInfoTopBar(
  summary: TelemetrySummary?,
  lastUpdatedTime: String,
  selectedCategory: InfoCategory?,
  onCategorySelected: (InfoCategory?) -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    tonalElevation = 2.dp,
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(top = 12.dp, bottom = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp).padding(horizontal = 16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (summary != null) {
              Text(
                text =
                  stringResource(
                    R.string.subtitle_device_summary,
                    summary.deviceModel,
                    summary.androidVersion,
                  ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          if (summary != null) {
            StatusBadgePill(
              isOnline = summary.isOnline,
              lastUpdatedTime = lastUpdatedTime,
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(end = 8.dp),
        ) {
          item {
            CategoryChip(
              label = stringResource(R.string.filter_all),
              selected = selectedCategory == null,
              onClick = { onCategorySelected(null) },
              tag = "category_chip_all",
            )
          }
          items(InfoCategory.entries) { category ->
            CategoryChip(
              label = stringResource(category.titleRes()),
              selected = selectedCategory == category,
              onClick = {
                onCategorySelected(if (selectedCategory == category) null else category)
              },
              tag = "category_chip_${category.name.lowercase()}",
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StatusBadgePill(
  isOnline: Boolean,
  lastUpdatedTime: String,
) {
  val isDark = isSystemInDarkTheme()
  val bg =
    when {
      isOnline && isDark -> StatusPositiveContainerDark
      isOnline -> StatusPositiveContainerLight
      isDark -> StatusNegativeContainerDark
      else -> StatusNegativeContainerLight
    }
  val dotColor = if (isOnline) StatusPositive else StatusNegative
  val label = stringResource(if (isOnline) R.string.status_online else R.string.status_offline)

  Column(horizontalAlignment = Alignment.End) {
    Surface(
      color = bg,
      shape = RoundedCornerShape(999.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(dotColor))
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
    if (lastUpdatedTime.isNotEmpty()) {
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = stringResource(R.string.last_updated_format, lastUpdatedTime),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun CategoryChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    modifier = Modifier.heightIn(min = 36.dp).testTag(tag),
    label = {
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        maxLines = 1,
      )
    },
    colors =
      FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
      ),
  )
}

@Composable
private fun DiagnosticsList(
  summary: TelemetrySummary?,
  sections: List<SystemInfoSection>,
  showSummaryCard: Boolean,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize().testTag("info_list"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    if (showSummaryCard && summary != null) {
      item(key = "telemetry_overview") {
        TelemetryOverviewGrid(summary = summary)
      }
    }
    items(
      items = sections,
      key = { it.category.name },
    ) { section ->
      SystemInfoSectionCard(section = section)
    }
    item(key = "bottom_spacer") {
      Spacer(modifier = Modifier.height(4.dp))
    }
  }
}

@Composable
private fun TelemetryOverviewGrid(summary: TelemetrySummary) {
  val gradient =
    Brush.linearGradient(
      colors =
        listOf(
          MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    )
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().background(gradient).padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MetricTile(
          icon = Icons.Rounded.Memory,
          label = stringResource(R.string.summary_ram_label),
          value = summary.ramFreeFormatted,
          progress = summary.ramUsageFraction,
          modifier = Modifier.weight(1f),
        )
        MetricTile(
          icon = Icons.Rounded.Storage,
          label = stringResource(R.string.summary_storage_label),
          value = summary.storageFreeFormatted,
          progress = summary.storageUsageFraction,
          modifier = Modifier.weight(1f),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MetricTile(
          icon =
            if (summary.isCharging) Icons.Rounded.BatteryChargingFull
            else Icons.Rounded.BatteryStd,
          label = stringResource(R.string.summary_battery_label),
          value = summary.batteryPercent?.let { "$it%" } ?: stringResource(R.string.value_unknown),
          progress = (summary.batteryPercent ?: 0) / 100f,
          modifier = Modifier.weight(1f),
        )
        MetricTile(
          icon = if (summary.isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
          label = stringResource(R.string.summary_network_label),
          value = summary.networkType,
          progress = null,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun MetricTile(
  icon: ImageVector,
  label: String,
  value: String,
  progress: Float?,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (progress != null) {
        LinearProgressIndicator(
          progress = { progress.coerceIn(0f, 1f) },
          modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)),
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
          strokeCap = StrokeCap.Round,
        )
      }
    }
  }
}

@Composable
private fun SystemInfoSectionCard(section: SystemInfoSection) {
  val categoryTitle = stringResource(section.category.titleRes())
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Icon(
            imageVector = section.category.icon(),
            contentDescription = stringResource(R.string.cd_category_icon, categoryTitle),
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(6.dp).size(18.dp),
          )
        }
        Text(
          text = categoryTitle,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
      ) {
        Text(
          text = section.items.size.toString(),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
    }

    ElevatedCard(
      modifier = Modifier.fillMaxWidth().testTag("section_card_${section.category.name.lowercase()}"),
      shape = MaterialTheme.shapes.medium,
    ) {
      Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLowest)) {
        section.items.forEachIndexed { index, item ->
          SystemInfoItemRow(item = item)
          if (index < section.items.lastIndex) {
            HorizontalDivider(
              modifier = Modifier.padding(horizontal = 16.dp),
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SystemInfoItemRow(item: SystemInfoItem) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = stringResource(item.key.labelRes()),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(0.46f).padding(end = 12.dp),
    )

    Box(
      modifier = Modifier.weight(0.54f),
      contentAlignment = Alignment.CenterEnd,
    ) {
      if (item.isAvailable != null) {
        SensorAvailabilityBadge(isAvailable = item.isAvailable)
      } else {
        val isUnknown = item.value == Constants.UNKNOWN_VALUE
        Text(
          text = item.value,
          style = MaterialTheme.typography.labelMedium,
          color =
            if (isUnknown) {
              MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
            } else {
              MaterialTheme.colorScheme.onSurface
            },
          textAlign = TextAlign.End,
        )
      }
    }
  }
}

@Composable
private fun SensorAvailabilityBadge(isAvailable: Boolean) {
  val isDark = isSystemInDarkTheme()
  val bg =
    when {
      isAvailable && isDark -> StatusPositiveContainerDark
      isAvailable -> StatusPositiveContainerLight
      isDark -> StatusNegativeContainerDark
      else -> StatusNegativeContainerLight
    }
  val textColor = if (isAvailable) StatusPositive else StatusNegative
  val label = stringResource(if (isAvailable) R.string.value_yes else R.string.value_no)

  Surface(
    color = bg,
    shape = RoundedCornerShape(999.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = textColor,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun EmptyDiagnosticsView() {
  Column(
    modifier = Modifier.fillMaxSize().padding(32.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
      imageVector = Icons.Rounded.Dns,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(48.dp),
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = stringResource(R.string.empty_state_title),
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = stringResource(R.string.empty_state_subtitle),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun BottomActionBar(
  isRefreshing: Boolean,
  onRefreshClick: () -> Unit,
  onCloseClick: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    tonalElevation = 4.dp,
    shadowElevation = 8.dp,
  ) {
    Box(
      modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        modifier =
          Modifier.fillMaxWidth().widthIn(max = 840.dp).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = onRefreshClick,
          enabled = !isRefreshing,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("refresh_button"),
          shape = MaterialTheme.shapes.small,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
          AnimatedVisibility(visible = isRefreshing, enter = fadeIn(), exit = fadeOut()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp).testTag("refresh_spinner"),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
              )
              Spacer(modifier = Modifier.width(8.dp))
            }
          }
          if (!isRefreshing) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.cd_refresh_icon),
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
          }
          Text(
            text =
              stringResource(if (isRefreshing) R.string.btn_refreshing else R.string.btn_refresh),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
          )
        }

        OutlinedButton(
          onClick = onCloseClick,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("close_button"),
          shape = MaterialTheme.shapes.small,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_close_icon),
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.btn_close),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
          )
        }
      }
    }
  }
}
