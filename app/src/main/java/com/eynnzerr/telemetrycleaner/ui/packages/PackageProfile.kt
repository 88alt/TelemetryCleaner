package com.eynnzerr.telemetrycleaner.ui.packages

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.eynnzerr.telemetrycleaner.R
import com.eynnzerr.telemetrycleaner.data.PackageEntry
import com.eynnzerr.telemetrycleaner.ui.components.PackageInfoCard
import com.eynnzerr.telemetrycleaner.ui.components.PackageNameText
import com.eynnzerr.telemetrycleaner.ui.components.StatusBadge
import com.eynnzerr.telemetrycleaner.ui.components.StatusTone

/** Offline summary of published observations, distinct from the phone's current permission grants. */
private data class Profile(
    /** Observed purpose and data fields. */
    @param:StringRes val behavior: Int,
    /** Reported consequences of changing the package state. */
    @param:StringRes val impact: Int,
    /** Kind of supporting evidence. */
    @param:StringRes val evidence: Int,
    /** Relative path to a maintained analysis or community report. */
    val source: String,
)

/** Cross-device field reports shared by all catalogue profiles. */
private const val FEEDBACK = "blob/main/docs/user-feedback.md"

/** Per-package sources keep evidence about similarly named OEM implementations separate. */
private val profiles = mapOf(
    "com.mobiletools.systemhelper" to Profile(R.string.profile_helper, R.string.impact_helper, R.string.profile_apk, "blob/main/docs/reports/oppo-telemetry-components.md"),
    "com.oppo.ctautoregist" to Profile(R.string.profile_cta, R.string.impact_cta, R.string.profile_community, "discussions/67"),
    "com.coloros.regservice" to Profile(R.string.profile_color_dm, R.string.impact_dm, R.string.profile_community, "issues/21"),
    "com.oplus.olc" to Profile(R.string.profile_olc, R.string.impact_olc, R.string.profile_static, "discussions/104"),
    "com.oplus.uxdesign" to Profile(R.string.profile_ux, R.string.impact_ux, R.string.profile_capture, "issues/78"),
    "com.xiaomi.registration" to Profile(R.string.profile_xm_cta, R.string.impact_xm, R.string.profile_static, "issues/26"),
    "com.miui.dmregservice" to Profile(R.string.profile_xm_dm, R.string.impact_xm, R.string.profile_community, "issues/31"),
    "com.xiaomi.security.onetrack" to Profile(R.string.profile_onetrack, R.string.impact_xm, R.string.profile_community, FEEDBACK),
    "com.miui.misightservice" to Profile(R.string.profile_misight, R.string.impact_xm, R.string.profile_community, "issues/31"),
    "com.miui.analytics" to Profile(R.string.profile_analytics, R.string.impact_analytics, R.string.profile_community, "discussions/54"),
    "com.vivo.devicereg" to Profile(R.string.profile_vivo, R.string.impact_vivo, R.string.profile_apk, "blob/main/docs/reports/vivo-telemetry-components.md"),
    "com.huawei.android.UEInfoCheck" to Profile(R.string.profile_hw_ue, R.string.impact_hw, R.string.profile_static, "blob/main/docs/reports/huawei-telemetry-components.md"),
    "com.huawei.android.AutoRegSms" to Profile(R.string.profile_hw_sms, R.string.impact_hw, R.string.profile_static, "blob/main/docs/reports/huawei-telemetry-components.md"),
    "com.huawei.regservice" to Profile(R.string.profile_hw_dm, R.string.impact_hw, R.string.profile_static, "blob/main/docs/reports/huawei-telemetry-components.md"),
    "com.hihonor.android.UEInfoCheck" to Profile(R.string.profile_honor_ue, R.string.impact_hw, R.string.profile_static, "discussions/55#discussioncomment-19922055"),
    "com.hihonor.android.AutoRegSms" to Profile(R.string.profile_honor_sms, R.string.impact_hw, R.string.profile_static, "discussions/55#discussioncomment-19922055"),
    "com.hihonor.regservice" to Profile(R.string.profile_honor_dm, R.string.impact_hw, R.string.profile_static, "discussions/55#discussioncomment-19922055"),
    "com.meizu.regservice" to Profile(R.string.profile_flyme, R.string.impact_unknown, R.string.profile_lead, "blob/main/README.md"),
    "cn.nubia.register" to Profile(R.string.profile_nubia, R.string.impact_unknown, R.string.profile_lead, "blob/main/README.md"),
    "com.motorola.regservice" to Profile(R.string.profile_moto, R.string.impact_moto, R.string.profile_lead, "issues/59"),
)

/** Only entries with a reviewed summary expose a profile tab. */
internal fun PackageEntry.hasProfile(): Boolean = packageName in profiles

/** Shares one offline profile between the live detail pager and the directory. */
@Composable
internal fun PackageProfile(entry: PackageEntry, modifier: Modifier = Modifier) {
    val profile = profiles.getValue(entry.packageName)
    Column(
        modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PackageInfoCard(color = MaterialTheme.colorScheme.secondaryContainer) {
            Text(entry.displayName, style = MaterialTheme.typography.titleLarge)
            PackageNameText(entry.packageName)
            if (entry.detectionOnly) StatusBadge(stringResource(R.string.detect_only), StatusTone.PRIMARY)
        }
        ProfileSection(R.string.profile_behavior, profile.behavior)
        ProfileSection(R.string.profile_impact, profile.impact)
        PackageInfoCard {
            Text(stringResource(R.string.profile_evidence), color = MaterialTheme.colorScheme.primary)
            Text(stringResource(profile.evidence), style = MaterialTheme.typography.bodyMedium)
            val context = LocalContext.current
            /** Open a source only on demand so viewing a profile makes no network request. */
            fun open(path: String) {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, ("https://github.com/Eynnzerr/TelemetryCleaner/" + path).toUri()))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, R.string.settings_open_link_failed, Toast.LENGTH_SHORT).show()
                }
            }
            FilledTonalButton(onClick = { open(profile.source) }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Text(stringResource(R.string.profile_report))
            }
            if (profile.source != FEEDBACK) {
                TextButton(onClick = { open(FEEDBACK) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.profile_feedback))
                }
            }
        }
    }
}

/** Renders one labeled finding using the same surface as the package directory. */
@Composable
private fun ProfileSection(@StringRes title: Int, @StringRes body: Int) {
    PackageInfoCard {
        Text(stringResource(title), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Text(stringResource(body), style = MaterialTheme.typography.bodyMedium)
    }
}
