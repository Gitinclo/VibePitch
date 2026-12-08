package com.gitinclo.vibepitch.ui.features.performance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gitinclo.vibepitch.performance.HardwareTelemetryState
import com.gitinclo.vibepitch.performance.VitalsComplianceStatus
import com.gitinclo.vibepitch.ui.theme.AmberHighlight
import com.gitinclo.vibepitch.ui.theme.CoralError
import com.gitinclo.vibepitch.ui.theme.ElectricIndigo
import com.gitinclo.vibepitch.ui.theme.EmeraldConversion
import java.util.Locale

@Composable
internal fun PlayVitalsHudCard(
    telemetry: HardwareTelemetryState,
    onPerformMemoryTrim: () -> Unit
) {
    val vitals = telemetry.playVitals
    val vitalsColor = when (vitals.status) {
        VitalsComplianceStatus.COMPLIANT -> EmeraldConversion
        VitalsComplianceStatus.WATCH -> AmberHighlight
        VitalsComplianceStatus.ACTION_REQUIRED -> CoralError
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        border = BorderStroke(1.dp, vitalsColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("play_vitals_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Play Feb 2027 RAM & ROM Vitals",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = vitalsColor
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = vitalsColor.copy(alpha = 0.16f),
                    modifier = Modifier.testTag("play_vitals_status_badge")
                ) {
                    Text(
                        text = vitals.status.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = vitalsColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = String.format(
                    Locale.US,
                    "Tier: %s (%d MB RAM)\n" +
                        "FG RAM: %d MB / %d MB budget • BG Cap: %d MB\n" +
                        "Retained BG Bitmaps: %d MB (0 MB policy)\n" +
                        "Local ROM: %d KB (Cache: %d KB / %.0f MB cap)\n" +
                        "JVM Heap: %d MB / %d MB • Last Trim: %s",
                    vitals.ramTier.label,
                    vitals.totalDeviceRamMb,
                    vitals.foregroundRamMb,
                    vitals.foregroundBudgetMb,
                    vitals.backgroundBudgetMb,
                    vitals.retainedBgBitmapMb,
                    vitals.localStorageKb,
                    vitals.cacheDirKb,
                    vitals.maxLocalRomMb,
                    telemetry.ramUsedMb,
                    telemetry.ramMaxMb,
                    telemetry.lastMemoryTrimLevel
                ),
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = vitals.advisories.firstOrNull().orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("play_vitals_advisory_text")
            )

            Button(
                onClick = onPerformMemoryTrim,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricIndigo),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("trim_memory_action_button")
            ) {
                Icon(
                    imageVector = Icons.Default.CleaningServices,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Optimize & Trim Cache (Non-Blocking)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
