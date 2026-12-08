package com.gitinclo.vibepitch.data.repository

/**
 * Summary counts returned after deleting all authenticated user-owned documents
 * from Cloud Firestore.
 */
data class UserDataDeletionReport(
    val businessProfileDeleted: Int = 0,
    val prospectsDeleted: Int = 0,
    val leadsDeleted: Int = 0,
    val playbookTasksDeleted: Int = 0
) {
    val totalDeleted: Int
        get() = businessProfileDeleted + prospectsDeleted + leadsDeleted + playbookTasksDeleted
}
