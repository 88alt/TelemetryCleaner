@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.eynnzerr.telemetrycleaner.ui.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.eynnzerr.telemetrycleaner.R
import com.eynnzerr.telemetrycleaner.data.DistributionDetails
import com.eynnzerr.telemetrycleaner.data.readDistributionDetails

// Keep the upstream verification link independent of the build's update source.
private const val OFFICIAL_RELEASES_URL = "https://github.com/Eynnzerr/TelemetryCleaner/releases"

/** Shows the official distribution policy, the installed signers, and the bundled license offline. */
@Composable
internal fun DistributionDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val details by produceState<DistributionDetails?>(initialValue = null, key1 = context) {
        value = readDistributionDetails(context)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(R.drawable.ic_settings_license), contentDescription = null) },
        title = { Text(stringResource(R.string.settings_distribution)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.settings_distribution_description), color = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.distribution_notice))
                val local = details
                if (local == null) {
                    LinearProgressIndicator()
                } else {
                    HorizontalDivider()
                    Text(stringResource(R.string.distribution_certificate), style = MaterialTheme.typography.titleSmall)
                    SelectionContainer {
                        Text(
                            text = local.fingerprints ?: stringResource(R.string.distribution_certificate_unavailable),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                    Text(stringResource(R.string.distribution_verify))
                    HorizontalDivider()
                    SelectionContainer {
                        Text(
                            text = local.license ?: stringResource(R.string.distribution_license_unavailable),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    try {
                        uriHandler.openUri(OFFICIAL_RELEASES_URL)
                    } catch (_: IllegalArgumentException) {
                        Toast.makeText(context, R.string.settings_open_link_failed, Toast.LENGTH_SHORT).show()
                    }
                },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(R.string.update_open_releases))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.update_close))
            }
        },
    )
}
