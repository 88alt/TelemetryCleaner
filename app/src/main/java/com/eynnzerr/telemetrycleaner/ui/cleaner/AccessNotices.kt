package com.eynnzerr.telemetrycleaner.ui.cleaner

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eynnzerr.telemetrycleaner.R
import com.eynnzerr.telemetrycleaner.data.ChangeTarget
import com.eynnzerr.telemetrycleaner.data.DhizukuStatus
import com.eynnzerr.telemetrycleaner.data.PackageAction
import com.eynnzerr.telemetrycleaner.data.PackageDirectory
import com.eynnzerr.telemetrycleaner.ui.components.PackageInfoCard

/** Makes the startup walkthrough available before the first successful scan. */
@Composable
internal fun SetupLink(onOpen: () -> Unit) {
    TextButton(onClick = onOpen) { Text(stringResource(R.string.guide_title)) }
}

/** Explains the scope and limits of the optional bridge for the exact protected targets in a batch. */
@Composable
internal fun ProtectedNotice(
    targets: List<ChangeTarget>,
    currentUser: Int?,
    action: PackageAction,
    enhanced: Boolean,
    status: DhizukuStatus,
    failed: Boolean = false,
    onOpen: () -> Unit,
) {
    val restricted = targets.filter { it.packageName in PackageDirectory.protectedByRom }
    if (restricted.isEmpty() || action == PackageAction.RESTORE) return
    val main = restricted.any { it.userId == currentUser }
    val clone = restricted.any { it.userId != currentUser }
    val freezeOlc = action == PackageAction.DISABLE && restricted.any { it.packageName == "com.oplus.olc" }
    val ready = enhanced && status == DhizukuStatus.READY
    val explanation = when {
        freezeOlc -> R.string.guide_olc_freeze
        !main -> null
        ready && failed -> R.string.guide_fail_ready
        ready -> R.string.guide_active
        !enhanced && status != DhizukuStatus.MISSING -> R.string.guide_off
        !enhanced -> R.string.guide_rom
        status == DhizukuStatus.PERMISSION_REQUIRED -> R.string.dhizuku_status_permission_required
        status == DhizukuStatus.INACTIVE -> R.string.dhizuku_status_inactive
        status == DhizukuStatus.ERROR -> R.string.dhizuku_status_error
        else -> R.string.dhizuku_results_missing_message
    }
    PackageInfoCard(Modifier.padding(bottom = 8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
        val names = restricted.map { PackageDirectory.variants.getValue(it.packageName).displayName }.distinct()
        Text(
            stringResource(R.string.guide_protected) + " · " + names.joinToString(" / "),
            style = MaterialTheme.typography.titleSmall,
        )
        if (explanation != null) Text(stringResource(explanation), style = MaterialTheme.typography.bodyMedium)
        if (clone) Text(stringResource(R.string.guide_other_space), style = MaterialTheme.typography.bodyMedium)
        if (!ready || failed || clone || freezeOlc) {
            TextButton(onClick = onOpen) {
                Text(stringResource(if (main && !ready && !freezeOlc) R.string.guide_open_d else R.string.guide_title))
            }
        }
    }
}
