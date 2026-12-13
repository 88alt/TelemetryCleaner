package com.eynnzerr.telemetrycleaner.data.preferences

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.eynnzerr.telemetrycleaner.data.DetectedPackage
import com.eynnzerr.telemetrycleaner.data.PackageState
import com.eynnzerr.telemetrycleaner.data.PermissionProtection
import com.eynnzerr.telemetrycleaner.data.ScanChange
import com.eynnzerr.telemetrycleaner.data.ScanSnapshot
import org.json.JSONArray
import org.json.JSONObject

/** Membership is independent of the service toggle and the temporary batch selection. */
internal val manualRemovals = stringSetPreferencesKey("manual_removals")

/** Identifies a package even when Android later reuses a numeric user ID. */
internal fun removalKey(serial: Long, name: String) = "$serial:$name"

/** Each space has its own acknowledgement cursor, including for absent components. */
private fun baseline(key: String) = stringPreferencesKey("scan:$key")

/** Forget history and background intent together when removing a custom entry. */
internal fun MutablePreferences.forgetPackage(name: String) {
    this[manualRemovals] = this[manualRemovals].orEmpty().filterNot { it.endsWith(":$name") }.toSet()
    asMap().keys.filter { it.name.startsWith("scan:") && it.name.endsWith(":$name") }.forEach { remove(it) }
}

/** A verified manual change is expected. An automatic removal is itself evidence of a reinstall. */
internal fun MutablePreferences.recordAction(key: String, state: PackageState, automatic: Boolean) {
    if (!automatic) {
        val previous = this[manualRemovals].orEmpty()
        this[manualRemovals] = if (state == PackageState.RESTORABLE) previous + key else previous - key
    }
    this[baseline(key)] = JSONObject().put("state", state.name).put("cleaned", automatic).toString()
}

/** Keep the permission set unknown when Android omitted declarations. */
private fun DetectedPackage.observation(state: PackageState): JSONObject {
    val sensitive = permissions?.filter {
        it.protection == PermissionProtection.DANGEROUS || it.protection == PermissionProtection.PRIVILEGED
    }?.map { it.name }?.sorted()
    return JSONObject().put("state", state.name)
        .put("version", versionName).put("code", versionCode)
        .put("permissions", sensitive?.let { JSONArray(it) })
}

/** Reads the previously saved sensitive permission names, preserving a missing observation. */
private fun JSONObject.permissions(): Set<String>? = optJSONArray("permissions")?.let { array ->
    (0 until array.length()).mapTo(mutableSetOf()) { array.getString(it) }
}

/** Compares each readable record with its acknowledged value, including after process death. */
internal fun MutablePreferences.compareScan(snapshot: ScanSnapshot): List<ScanChange> = buildList {
    val absent = setOf(PackageState.NOT_FOUND, PackageState.RESTORABLE)
    for (user in snapshot.users) {
        val serial = user.serialNumber ?: continue
        for (pkg in snapshot.packages) {
            val state = pkg.users[user.id] ?: continue
            if (state == PackageState.UNKNOWN) continue
            val key = baseline(removalKey(serial, pkg.entry.packageName))
            val now = pkg.observation(state)
            val previous = this@compareScan[key]
            if (previous == null) {
                this@compareScan[key] = now.toString()
                continue
            }
            val last = JSONObject(previous)
            val before = PackageState.valueOf(last.getString("state"))
            val cleaned = last.optBoolean("cleaned")
            val bothAbsent = before in absent && state in absent
            val changedState = before != state && !bothAbsent
            // Incomplete permission/version reads must not erase a usable baseline.
            for (field in listOf("version", "code", "permissions")) {
                if (!now.has(field) && last.has(field) && state == before) now.put(field, last.get(field))
            }
            val added = last.permissions()?.let { old -> now.permissions().orEmpty() - old }.orEmpty()
            val versionField = listOf("version", "code").firstOrNull {
                last.has(it) && now.has(it) && last.getString(it) != now.getString(it)
            }
            if (cleaned || changedState || (!bothAbsent && (versionField != null || added.isNotEmpty()))) {
                add(ScanChange(
                    pkg.entry, user, before, state,
                    versionField?.let(last::getString), versionField?.let(now::getString),
                    added, cleaned, previous, now.toString(),
                ))
            } else {
                this@compareScan[key] = now.toString()
            }
        }
    }
}

/** Acknowledge only the displayed package/space pairs. */
internal fun MutablePreferences.acknowledgeScan(changes: List<ScanChange>) {
    for (change in changes) {
        val key = baseline(removalKey(requireNotNull(change.user.serialNumber), change.entry.packageName))
        if (this[key] == change.previous) this[key] = change.observation
    }
}
