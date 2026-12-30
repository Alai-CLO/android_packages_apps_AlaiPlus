/*
 * Copyright (C) 2026 Alai CLO
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.settings.fragments.miscellaneous

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.preference.Preference
import androidx.preference.TwoStatePreference
import com.android.internal.logging.nano.MetricsProto.MetricsEvent
import com.android.settings.R
import com.android.settings.SettingsPreferenceFragment
import com.android.settings.search.BaseSearchIndexProvider
import com.android.settingslib.search.SearchIndexable

@SearchIndexable
class ParallelSpaceSettings : SettingsPreferenceFragment() {

    private var enabledPref: TwoStatePreference? = null
    private var passwordPref: Preference? = null
    private var openPref: Preference? = null
    private var deletePref: Preference? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        addPreferencesFromResource(R.xml.parallel_space_settings)

        enabledPref = findPreference(SETTING_ENABLED)
        passwordPref = findPreference(KEY_PASSWORD)
        openPref = findPreference(KEY_OPEN)
        deletePref = findPreference(KEY_DELETE)

        passwordPref?.setOnPreferenceClickListener {
            launchParallelSpaceAction(ACTION_SET_PASSWORD)
            true
        }
        openPref?.setOnPreferenceClickListener {
            launchParallelSpaceAction(ACTION_OPEN_SPACE)
            true
        }
        deletePref?.setOnPreferenceClickListener {
            launchParallelSpaceAction(ACTION_DELETE_SPACE)
            true
        }
    }

    override fun onResume() {
        super.onResume()
        syncEnabledSwitch()
        updatePasswordSummary()
    }

    private fun syncEnabledSwitch() {
        val enabled = Settings.Secure.getInt(
            requireContext().contentResolver,
            SETTING_ENABLED,
            0,
        ) == 1
        enabledPref?.let { pref ->
            if (pref.isChecked != enabled) pref.isChecked = enabled
        }
    }

    private fun updatePasswordSummary() {
        val hasPwd = Settings.Secure.getInt(
            requireContext().contentResolver,
            SETTING_HAS_PASSWORD,
            0,
        ) == 1
        passwordPref?.setSummary(
            if (hasPwd) R.string.parallel_space_password_set_summary
            else R.string.parallel_space_password_unset_summary
        )
    }

    private fun launchParallelSpaceAction(action: String) {
        val intent = Intent(action).apply {
            setPackage(PARALLEL_SPACE_PACKAGE)
        }
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                R.string.parallel_space_launcher_missing,
                Toast.LENGTH_SHORT,
            ).show()
        } catch (_: SecurityException) {
            Toast.makeText(
                requireContext(),
                R.string.parallel_space_launcher_missing,
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    override fun getMetricsCategory(): Int = MetricsEvent.LUNARIS

    companion object {
        private const val PARALLEL_SPACE_PACKAGE = "com.alai.parallelspace"
        private const val ACTION_OPEN_SPACE =
            "com.alai.action.PARALLEL_SPACE_OPEN"
        private const val ACTION_SET_PASSWORD =
            "com.alai.action.PARALLEL_SPACE_SET_PASSWORD"
        private const val ACTION_DELETE_SPACE =
            "com.alai.action.PARALLEL_SPACE_DELETE"

        private const val SETTING_ENABLED = "parallel_space_enabled"
        private const val SETTING_HAS_PASSWORD = "parallel_space_has_password"
        private const val KEY_PASSWORD = "parallel_space_password"
        private const val KEY_OPEN = "parallel_space_open"
        private const val KEY_DELETE = "parallel_space_delete"

        @JvmField
        val SEARCH_INDEX_DATA_PROVIDER =
            BaseSearchIndexProvider(R.xml.parallel_space_settings)
    }
}
