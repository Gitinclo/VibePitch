package com.gitinclo.vibepitch.ui.features.compliance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gitinclo.vibepitch.ui.UserDataDeletionUiState
import com.gitinclo.vibepitch.ui.theme.CoralError
import com.gitinclo.vibepitch.ui.theme.EmeraldConversion

/**
 * Play Store Data Safety inventory card and two-step guarded "Delete My Data" modal
 * supporting granular erasure of Local Encrypted Guest Storage and/or Cloud Firestore account data.
 */
@Composable
fun DeleteMyDataSection(
    isGuestMode: Boolean,
    isDeviceOnline: Boolean,
    deletionState: UserDataDeletionUiState,
    onExecuteDeleteMyData: (deleteLocal: Boolean, deleteCloud: Boolean, signOutAfterCloud: Boolean) -> Unit,
    onClearDeletionStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showConfirmDialog by rememberSaveable { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ),
        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("data_safety_delete_section")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = EmeraldConversion,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Data Safety & Delete My Data",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldConversion.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "Self-Service",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldConversion,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = "• Local Device Storage: AES-256-GCM encrypted Guest Mode prospects, leads, playbook progress, and pending business drafts.\n" +
                    "• Cloud Firestore Account: Owner-isolated (/users/{uid}) agency profile, prospects, leads, and playbook tasks with field-level AES-256-GCM PII encryption.\n" +
                    "• Zero Ad-Tracking & Zero Card Storage: Payments offload to external Stripe links; no third-party ad SDKs.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            deletionState.statusMessage?.let { statusMsg ->
                Text(
                    text = statusMsg,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = EmeraldConversion,
                    modifier = Modifier.testTag("delete_my_data_status")
                )
            }

            deletionState.errorMessage?.let { errMsg ->
                Text(
                    text = errMsg,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = CoralError,
                    modifier = Modifier.testTag("delete_my_data_error")
                )
            }

            Button(
                onClick = {
                    onClearDeletionStatus()
                    showConfirmDialog = true
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralError,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_delete_my_data_button")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Delete My Data",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showConfirmDialog) {
        DeleteMyDataConfirmDialog(
            isGuestMode = isGuestMode,
            isDeviceOnline = isDeviceOnline,
            deletionState = deletionState,
            onConfirmDelete = { deleteLocal, deleteCloud, signOutAfterCloud ->
                onExecuteDeleteMyData(deleteLocal, deleteCloud, signOutAfterCloud)
            },
            onDismiss = {
                if (!deletionState.isDeleting) {
                    showConfirmDialog = false
                }
            }
        )
    }
}

@Composable
private fun DeleteMyDataConfirmDialog(
    isGuestMode: Boolean,
    isDeviceOnline: Boolean,
    deletionState: UserDataDeletionUiState,
    onConfirmDelete: (deleteLocal: Boolean, deleteCloud: Boolean, signOutAfterCloud: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var deleteLocal by rememberSaveable { mutableStateOf(true) }
    var deleteCloud by rememberSaveable { mutableStateOf(!isGuestMode) }
    var signOutAfterCloud by rememberSaveable { mutableStateOf(false) }

    val canSubmit = (deleteLocal || (!isGuestMode && deleteCloud)) && !deletionState.isDeleting

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("delete_my_data_dialog"),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = null,
                    tint = CoralError,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Permanently Delete Data",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Select which VibePitch Studio data stores to erase permanently. This action cannot be undone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(enabled = !deletionState.isDeleting) { deleteLocal = !deleteLocal }
                ) {
                    Checkbox(
                        checked = deleteLocal,
                        onCheckedChange = { deleteLocal = it },
                        enabled = !deletionState.isDeleting,
                        modifier = Modifier.testTag("delete_local_data_checkbox")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Local Encrypted Guest Storage",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Wipes on-device encrypted guest drafts, prospects, leads, and cached pitch scripts.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(enabled = !isGuestMode && !deletionState.isDeleting) {
                            deleteCloud = !deleteCloud
                            if (!deleteCloud) signOutAfterCloud = false
                        }
                ) {
                    Checkbox(
                        checked = !isGuestMode && deleteCloud,
                        onCheckedChange = {
                            deleteCloud = it
                            if (!it) signOutAfterCloud = false
                        },
                        enabled = !isGuestMode && !deletionState.isDeleting,
                        modifier = Modifier.testTag("delete_cloud_data_checkbox")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Cloud Firestore Account Data",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isGuestMode) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        Text(
                            text = when {
                                isGuestMode -> "Sign in with Google Business Account to manage cloud records."
                                !isDeviceOnline -> "Currently offline — reconnect to erase Cloud Firestore records."
                                else -> "Deletes your business profile, prospects, captured leads, and playbook tasks from Firestore."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!isGuestMode && deleteCloud) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable(enabled = !deletionState.isDeleting) {
                                signOutAfterCloud = !signOutAfterCloud
                            }
                    ) {
                        Checkbox(
                            checked = signOutAfterCloud,
                            onCheckedChange = { signOutAfterCloud = it },
                            enabled = !deletionState.isDeleting,
                            modifier = Modifier.testTag("delete_sign_out_checkbox")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sign out after cloud deletion completes",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                if (deletionState.isDeleting) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("delete_my_data_progress")
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = "Erasing selected data...",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                deletionState.statusMessage?.let { statusMsg ->
                    Text(
                        text = statusMsg,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldConversion,
                        modifier = Modifier.testTag("delete_dialog_status_message")
                    )
                }

                deletionState.errorMessage?.let { errMsg ->
                    Text(
                        text = errMsg,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = CoralError,
                        modifier = Modifier.testTag("delete_dialog_error_message")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmDelete(deleteLocal, !isGuestMode && deleteCloud, signOutAfterCloud) },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralError,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_delete_my_data_button")
            ) {
                Text("Confirm Permanent Deletion", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !deletionState.isDeleting,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cancel_delete_my_data_button")
            ) {
                Text("Close")
            }
        }
    )
}
