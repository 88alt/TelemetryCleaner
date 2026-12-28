package com.eynnzerr.telemetrycleaner.data

import android.content.Context
import android.content.pm.PackageManager
import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Local information for manual comparison with the published release. */
internal data class DistributionDetails(val fingerprints: String?, val license: String?)

/** Reads each field independently so a missing certificate never hides the license. */
internal suspend fun readDistributionDetails(context: Context): DistributionDetails = withContext(Dispatchers.IO) {
    val fingerprints = try {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        // Show the current APK signers only, excluding any older certificates in the rotation history.
        info.signingInfo?.apkContentsSigners?.takeIf { it.isNotEmpty() }?.joinToString("\n") { signer ->
            MessageDigest.getInstance("SHA-256").digest(signer.toByteArray()).toHexString()
        }
    } catch (_: PackageManager.NameNotFoundException) {
        null
    } catch (_: SecurityException) {
        null
    }
    val license = try {
        context.assets.open("LICENSE").bufferedReader().use { it.readText() }
    } catch (_: IOException) {
        null
    }
    DistributionDetails(fingerprints, license)
}
