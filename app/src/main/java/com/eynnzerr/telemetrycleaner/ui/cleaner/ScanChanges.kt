package com.eynnzerr.telemetrycleaner.ui.cleaner

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eynnzerr.telemetrycleaner.R
import com.eynnzerr.telemetrycleaner.data.PackageState
import com.eynnzerr.telemetrycleaner.data.ScanChange
import com.eynnzerr.telemetrycleaner.ui.components.CleanerModalSheet
import com.eynnzerr.telemetrycleaner.ui.components.CleanerSheetLayout
import com.eynnzerr.telemetrycleaner.ui.components.PackageInfoCard
import com.eynnzerr.telemetrycleaner.ui.components.SheetHeader
import com.eynnzerr.telemetrycleaner.ui.components.displayName
import com.eynnzerr.telemetrycleaner.ui.components.segmentedItemShape

/** Summarize each changed package/space once while keeping all evidence in the detail sheet. */
@StringRes
private fun ScanChange.summary(): Int = when {
    cleaned && after != PackageState.INSTALLED -> R.string.change_handled
    before == PackageState.NOT_FOUND -> R.string.change_new
    before == PackageState.RESTORABLE && after == PackageState.INSTALLED -> R.string.change_reinstalled
    before != after -> R.string.change_switched
    addedPermissions.isNotEmpty() -> R.string.change_permissions
    else -> R.string.change_version
}

/** Describes a recorded package state without requiring an active package record. */
@StringRes
private fun PackageState.label(): Int = when (this) {
    PackageState.INSTALLED -> R.string.status_installed
    PackageState.RESTORABLE -> R.string.status_restorable
    PackageState.DISABLED -> R.string.status_disabled
    PackageState.HIDDEN -> R.string.status_hidden
    PackageState.NOT_FOUND -> R.string.status_not_found
    PackageState.UNKNOWN -> R.string.status_unknown
}

/** Shows pending changes until the user explicitly advances the baseline. */
@Composable
internal fun ScanChangesCard(
    changes: List<ScanChange>,
    enabled: Boolean,
    acknowledge: (List<ScanChange>) -> Unit,
    openDetails: (String) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    PackageInfoCard(
        modifier = Modifier.padding(bottom = 10.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
    ) {
        Text(stringResource(R.string.changes_count, changes.size), style = MaterialTheme.typography.titleMedium)
        val counts = changes.groupingBy { it.summary() }.eachCount().map { (label, count) ->
            stringResource(R.string.change_count_line, stringResource(label), count)
        }
        Text(counts.joinToString("  ·  "), style = MaterialTheme.typography.bodyMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
            TextButton(enabled = enabled, onClick = { acknowledge(changes) }) { Text(stringResource(R.string.changes_ignore)) }
            FilledTonalButton(enabled = enabled, onClick = { expanded = true }) { Text(stringResource(R.string.changes_review)) }
        }
    }
    if (expanded) {
        CleanerModalSheet(onDismiss = { expanded = false }) {
            CleanerSheetLayout(Modifier.verticalScroll(rememberScrollState())) {
                SheetHeader(R.string.changes_title) { expanded = false }
                Text(stringResource(R.string.change_heading_info), style = MaterialTheme.typography.bodyMedium)
                changes.forEachIndexed { index, change ->
                    PackageInfoCard(
                        modifier = Modifier.clickable {
                            expanded = false
                            openDetails(change.entry.packageName)
                        },
                        shape = segmentedItemShape(index, changes.size),
                    ) {
                        Text(change.entry.displayName, style = MaterialTheme.typography.titleMedium)
                        val summary = change.summary()
                        Text(
                            change.user.displayName() + " · " + stringResource(summary),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                        )
                        if (change.before != change.after) {
                            Text(stringResource(change.before.label()) + " → " + stringResource(change.after.label()))
                        }
                        if (change.oldVersion != null) Text(change.oldVersion + " → " + change.newVersion)
                        if (change.addedPermissions.isNotEmpty()) {
                            if (summary != R.string.change_permissions) {
                                Text(stringResource(R.string.change_permissions), style = MaterialTheme.typography.labelLarge)
                            }
                            Text(change.addedPermissions.joinToString("\n"), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                FilledTonalButton(modifier = Modifier.fillMaxWidth(), enabled = enabled, onClick = {
                    expanded = false
                    acknowledge(changes)
                }) { Text(stringResource(R.string.changes_seen)) }
            }
        }
    }
}
