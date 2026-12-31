/*
 * Copyright (C) 2024-2026 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.settings.fragments.statusbar

import android.app.AlertDialog
import android.os.Bundle
import android.provider.Settings
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import com.android.settings.R

class DynamicIslandSettings : LunarisBarPreferenceFragment() {
    private var page = "main"
    private var selectedFeature = "notification"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page = arguments?.getString("page") ?: "main"
        selectedFeature = savedInstanceState?.getString("selected_feature") ?: "notification"
        addPreferencesFromResource(when (page) {
            "appearance" -> R.xml.lunaris_bar_appearance
            "media" -> R.xml.lunaris_bar_media
            "features" -> R.xml.lunaris_bar_features
            "feature_style" -> R.xml.lunaris_bar_feature_style
            else -> R.xml.dynamic_island_settings
        })
        requireActivity().title = preferenceScreen.title
        refreshPreferences()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("selected_feature", selectedFeature)
        super.onSaveInstanceState(outState)
    }

    override fun refreshPreferences() {
        val options = when (page) {
            "appearance" -> lunarisBarAppearanceOptions
            "media" -> lunarisBarMediaOptions
            "features" -> lunarisBarFeatureOptions
            "main" -> listOf(LunarisBarOption("status_bar_show_dynamic_island", system = true))
            else -> emptyList()
        }
        for (option in options) {
            val preference = findPreference<Preference>(option.key) ?: continue
            preference.isVisible = editor.available(option)
            bindOption(preference, option.copy(default = editor.defaultValue(option)), editor.read(option)) {
                val saved = changed(editor.set(option, it))
                if (saved && option.key == "status_bar_show_dynamic_island" && it != 0) {
                    Settings.Secure.putIntForUser(
                        requireContext().contentResolver,
                        "ax_dynamic_bar_enabled",
                        0,
                        editor.userId,
                    )
                }
                saved
            }
        }
        when (page) {
            "appearance" -> {
                findPreference<ListPreference>("eye_shape")?.let { pref ->
                    pref.entries = alaiCapsuleEyeKeys.map { label("eye_$it") }.toTypedArray()
                    pref.entryValues = alaiCapsuleEyeKeys.toTypedArray()
                    val current = editor.config.text("eye_shape", "auto")
                    pref.value = if (current in alaiCapsuleEyeKeys) current else "auto"
                    pref.summary = pref.entry
                    pref.setOnPreferenceChangeListener { _, next ->
                        changed(editor.put("eye_shape" to next.toString()))
                    }
                }
                val styleIndex = editor.config.integer("capsule_style", 0, 0, 4)
                findPreference<Preference>("capsule_blur")?.isVisible = styleIndex == 0 || styleIndex == 3
                findPreference<Preference>("ios_idle")?.isVisible = styleIndex == 4
                findPreference<Preference>("one_cards")?.isVisible = styleIndex == 1
                findPreference<Preference>("one_grey")?.isVisible = styleIndex == 1
                findPreference<Preference>("origin_glow")?.isVisible = styleIndex == 2
            }
            "media" -> {
                val styleIndex = editor.config.integer("capsule_style", 0, 0, 4)
                findPreference<Preference>("equalizer")?.isVisible =
                    styleIndex != 1 && editor.available(lunarisBarMediaOptions.first { it.key == "equalizer" })
            }
            "main" -> findPreference<Preference>("reset_all")?.setOnPreferenceClickListener {
                showDialog(AlertDialog.Builder(requireContext())
                    .setTitle(R.string.lunaris_bar_reset_all)
                    .setMessage(R.string.lunaris_bar_reset_all_message)
                    .setPositiveButton(R.string.lunaris_bar_reset) { _, _ -> changed(editor.resetAll()) }
                    .setNegativeButton(R.string.lunaris_bar_cancel, null))
                true
            }
            "feature_style" -> buildFeatureStyle()
        }
    }

    private fun colorGroup(): PreferenceGroup = requireNotNull(findPreference<PreferenceGroup>("colors")).also { it.removeAll() }

    private fun configColor(key: String, legacy: String, fallback: Int): Int =
        editor.config.integer(key, editor.config.integer(legacy, fallback, Int.MIN_VALUE, Int.MAX_VALUE), Int.MIN_VALUE, Int.MAX_VALUE)

    private fun buildFeatureStyle() {
        val features = listOf("charging", "unlock", "bluetooth", "hotspot", "vpn", "ringer", "call",
            "notification", "ongoing", "timer", "recording", "nowplaying", "alarm", "stopwatch",
            "screenrecord", "flashlight", "livescore", "privacy", "screenshare",
            "weather", "weatheralert", "calendar", "steps", "recentapps")
        val selected = requireNotNull(findPreference<ListPreference>("selected_feature"))
        selected.entries = features.map(::label).toTypedArray()
        selected.entryValues = features.toTypedArray()
        selected.value = selectedFeature
        selected.summary = selected.entry
        selected.setOnPreferenceChangeListener { _, value -> selectedFeature = value.toString(); scheduleRefresh(); true }
        val parent = requireNotNull(findPreference<PreferenceGroup>("style"))
        parent.removeAll()
        val prefix = "feature_$selectedFeature"
        val hasProgress = selectedFeature in listOf("charging", "bluetooth", "notification", "ongoing", "timer")
        val isInfo = selectedFeature in listOf("weather", "weatheralert", "calendar", "steps")
        val shapes = buildList {
            add("mini_shape")
            if (editor.config.integer("${prefix}_right_content", 0, 0, 3) == 1) add("right_shape")
            if (selectedFeature != "flashlight") add("card_icon_shape")
            if (selectedFeature != "unlock") add("card_button_shape")
        }
        for (shape in shapes) option(parent, LunarisBarOption("${prefix}_$shape", "choice", choices = listOf("inherit") + lunarisBarShapeNames))
        option(parent, LunarisBarOption("${prefix}_left_content", "choice", choices = listOf("app_icon", "none")))
        option(parent, LunarisBarOption("${prefix}_right_content", "choice",
            choices = if (hasProgress) listOf("text", "app_icon", "progress", "none")
                else if (isInfo) listOf("text", "none") else listOf("text", "app_icon", "none"),
            values = if (hasProgress) emptyList() else if (isInfo) listOf(0, 3) else listOf(0, 1, 3)))
        option(parent, LunarisBarOption("${prefix}_haptics", default = 1))
        if (selectedFeature == "bluetooth") option(parent, LunarisBarOption("feature_bluetooth_show_battery", default = 1))
        val parts = buildList {
            add("")
            if (editor.config.integer("${prefix}_left_content", 0, 0, 2) != 2) add("left_")
            if (editor.config.integer("${prefix}_right_content", 0, 0, 3) != 3) add("right_")
            if (hasProgress) {
                add("progress_")
                add("track_")
            }
        }
        val colors = colorGroup()
        for (suffix in listOf("day", "night")) {
            val theme = category(colors, suffix, if (suffix == "day") "light" else "dark")
            for (part in parts) {
                val inherits = part in listOf("", "left_", "right_")
                val palette = "${prefix}_${part}palette"
                val default = when (part) { "progress_" -> 5; "track_" -> 2; else -> 0 }
                option(theme, LunarisBarOption("${palette}_$suffix", "choice",
                    editor.config.integer(palette, default, 0, if (inherits) 21 else 20),
                    choices = (if (inherits) listOf("inherit") else emptyList()) + lunarisBarPalettes))
                val roles = if (part in listOf("progress_", "track_")) listOf("background") else listOf("background", "foreground")
                for (role in roles) {
                    val key = "${prefix}_${part}${role}_$suffix"
                    val fallback = paletteColor(if (part == "progress_") 5 else if (part == "track_") 2 else 4, role == "foreground")
                    color(theme, key, key, configColor(key, "${prefix}_${part}$role", fallback), fallback) {
                        changed(editor.put(key to it, "${palette}_$suffix" to if (inherits) 7 else 6))
                    }
                }
            }
        }
    }
}
