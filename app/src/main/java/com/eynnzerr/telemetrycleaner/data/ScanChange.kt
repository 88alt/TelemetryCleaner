package com.eynnzerr.telemetrycleaner.data

/** One change per component and Android profile, with evidence from both scans. */
data class ScanChange(
    /** Current catalogue identity. */
    val entry: PackageEntry,
    /** Space observed in the current scan. */
    val user: AndroidUser,
    /** State at the last acknowledgement. */
    val before: PackageState,
    /** State in the latest reliable scan. */
    val after: PackageState,
    /** Human-readable previous version when it changed. */
    val oldVersion: String?,
    /** Human-readable new version when it changed. */
    val newVersion: String?,
    /** Newly requested dangerous or privileged permissions. */
    val addedPermissions: Set<String>,
    /** A reinstallation was already removed by the background service. */
    val cleaned: Boolean,
    /** Original baseline used to avoid overwriting a newer manual or automatic action. */
    internal val previous: String,
    /** Exact observation to acknowledge, independent of later refreshes. */
    internal val observation: String,
)
