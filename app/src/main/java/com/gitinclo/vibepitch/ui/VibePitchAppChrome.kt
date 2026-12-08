package com.gitinclo.vibepitch.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PeopleAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gitinclo.vibepitch.R
import com.gitinclo.vibepitch.data.model.BusinessAccountProfile
import com.gitinclo.vibepitch.data.model.GuestLifecycleStatus
import com.gitinclo.vibepitch.performance.HardwareTelemetryState
import com.gitinclo.vibepitch.ui.features.crm.StorageSyncStatusDotChip
import com.gitinclo.vibepitch.ui.features.performance.HardwareTelemetryTopBarBadge
import com.gitinclo.vibepitch.ui.theme.EmeraldConversion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VibePitchTopBar(
    isGuestMode: Boolean,
    isDeviceOnline: Boolean,
    businessProfile: BusinessAccountProfile?,
    activeBrandName: String,
    guestStatus: GuestLifecycleStatus,
    hardwareTelemetry: HardwareTelemetryState,
    onOpenHardwareHud: () -> Unit,
    onShowStorageExplanation: (String) -> Unit,
    onOpenComplianceDocs: () -> Unit,
    onOpenBusinessUpgrade: () -> Unit,
    onSignOutOrExitGuest: () -> Unit
) {
    TopAppBar(
        title = {
            val titlePrefix = if (!isGuestMode && !businessProfile?.agencyName.isNullOrBlank()) {
                businessProfile?.agencyName!!
            } else {
                "VibePitch Studio"
            }
            Text(
                text = "$titlePrefix • $activeBrandName",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        },
        actions = {
            HardwareTelemetryTopBarBadge(
                telemetry = hardwareTelemetry,
                onClick = onOpenHardwareHud,
                modifier = Modifier.padding(end = 4.dp)
            )

            StorageSyncStatusDotChip(
                isDeviceOnline = isDeviceOnline,
                isGuestMode = isGuestMode,
                onClick = {
                    val explanation = when {
                        !isDeviceOnline ->
                            "Offline Mode: Data is currently being saved to local device storage instead of Firestore."
                        isGuestMode ->
                            "Guest Mode: Data is saved to local device storage (upgrade anytime to sync to Firestore)."
                        else ->
                            "Online: Connected and syncing live with Cloud Firestore."
                    }
                    onShowStorageExplanation(explanation)
                },
                modifier = Modifier.padding(end = 4.dp)
            )

            IconButton(
                onClick = onOpenComplianceDocs,
                modifier = Modifier.testTag("top_bar_compliance_docs_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Docs & Compliance Hub",
                    tint = EmeraldConversion
                )
            }

            FilledTonalButton(
                onClick = onOpenBusinessUpgrade,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .padding(end = 4.dp)
                    .testTag("top_bar_business_account_button")
            ) {
                Icon(
                    imageVector = if (isGuestMode) {
                        Icons.Default.BusinessCenter
                    } else {
                        Icons.Default.Verified
                    },
                    contentDescription = null,
                    tint = if (isGuestMode) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        EmeraldConversion
                    },
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isGuestMode) {
                        "Guest Day ${guestStatus.currentDayNumber}/30"
                    } else {
                        businessProfile?.agencyName?.take(14) ?: "Business Account"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(
                onClick = onSignOutOrExitGuest,
                modifier = Modifier.testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = if (isGuestMode) {
                        stringResource(R.string.exit_guest_mode)
                    } else {
                        stringResource(R.string.sign_out)
                    }
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
internal fun VibePitchBottomNavigationBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedTab == AppTab.LIVE_DEMO,
            onClick = { onSelectTab(AppTab.LIVE_DEMO) },
            icon = { Icon(Icons.Default.Calculate, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_live_demo)) },
            modifier = Modifier.testTag("nav_tab_live_demo")
        )
        NavigationBarItem(
            selected = selectedTab == AppTab.BRAND_STUDIO,
            onClick = { onSelectTab(AppTab.BRAND_STUDIO) },
            icon = { Icon(Icons.Default.Palette, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_brand_studio)) },
            modifier = Modifier.testTag("nav_tab_brand_studio")
        )
        NavigationBarItem(
            selected = selectedTab == AppTab.CRM_LEADS,
            onClick = { onSelectTab(AppTab.CRM_LEADS) },
            icon = { Icon(Icons.Default.PeopleAlt, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_crm)) },
            modifier = Modifier.testTag("nav_tab_crm")
        )
        NavigationBarItem(
            selected = selectedTab == AppTab.PLAYBOOK,
            onClick = { onSelectTab(AppTab.PLAYBOOK) },
            icon = { Icon(Icons.Default.Checklist, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_playbook)) },
            modifier = Modifier.testTag("nav_tab_playbook")
        )
    }
}

@Composable
internal fun VibePitchNavigationRail(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationRail {
        NavigationRailItem(
            selected = selectedTab == AppTab.LIVE_DEMO,
            onClick = { onSelectTab(AppTab.LIVE_DEMO) },
            icon = { Icon(Icons.Default.Calculate, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_live_demo)) },
            modifier = Modifier.testTag("rail_tab_live_demo")
        )
        NavigationRailItem(
            selected = selectedTab == AppTab.BRAND_STUDIO,
            onClick = { onSelectTab(AppTab.BRAND_STUDIO) },
            icon = { Icon(Icons.Default.Palette, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_brand_studio)) },
            modifier = Modifier.testTag("rail_tab_brand_studio")
        )
        NavigationRailItem(
            selected = selectedTab == AppTab.CRM_LEADS,
            onClick = { onSelectTab(AppTab.CRM_LEADS) },
            icon = { Icon(Icons.Default.PeopleAlt, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_crm)) },
            modifier = Modifier.testTag("rail_tab_crm")
        )
        NavigationRailItem(
            selected = selectedTab == AppTab.PLAYBOOK,
            onClick = { onSelectTab(AppTab.PLAYBOOK) },
            icon = { Icon(Icons.Default.Checklist, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_playbook)) },
            modifier = Modifier.testTag("rail_tab_playbook")
        )
    }
}
