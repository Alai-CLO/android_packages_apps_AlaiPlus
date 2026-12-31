/*
 * Copyright (C) 2024-2026 Lunaris AOSP
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.lunaris.settings.fragments.statusbar

internal const val LUNARIS_BAR_ORIGINAL = -1

internal data class LunarisBarOption(
    val key: String,
    val kind: String = "switch",
    val default: Int = 0,
    val min: Int = 0,
    val max: Int = 100,
    val choices: List<String> = emptyList(),
    val system: Boolean = false,
    val values: List<Int> = emptyList(),
)

internal val lunarisBarPalettes =
    listOf(
        "surface",
        "primary_container",
        "secondary_container",
        "tertiary_container",
        "black",
        "primary",
        "custom",
        "surface_light",
        "surface_dark",
        "primary_container_light",
        "primary_container_dark",
        "secondary_container_light",
        "secondary_container_dark",
        "tertiary_container_light",
        "tertiary_container_dark",
        "primary_light",
        "primary_dark",
        "tertiary",
        "tertiary_light",
        "tertiary_dark",
        "tonal",
    )

internal val lunarisBarShapeNames =
    listOf(
        "none",
        "system",
        "circle",
        "star",
        "rounded_corner",
        "square",
        "hexagon",
        "four_corner",
        "rhombus",
        "triangle",
        "triangle_round",
        "rectangle",
        "arrow",
        "sunny",
        "very_sunny",
        "diamond",
        "pentagon",
        "semicircle",
        "arch",
        "ghost",
        "pill",
        "burst",
        "soft_burst",
        "clover8",
        "clover4",
        "flower",
        "clamshell",
        "cookie",
        "fan",
        "pixel_circle",
        "bun",
        "heart",
    )

internal val alaiCapsuleEyeKeys =
    listOf(
        "auto",
        "dot",
        "hole",
        "large",
        "huge",
        "pill",
        "long",
        "left",
        "right",
        "left_pill",
        "right_pill",
        "drop",
        "wide_drop",
        "tall",
        "notch",
        "wide",
        "none",
    )

internal val lunarisBarAppearanceOptions =
    listOf(
        LunarisBarOption(
            "capsule_style",
            "choice",
            default = 0,
            choices = listOf("style_color", "style_one", "style_origin", "style_harmony", "style_ios"),
        ),
        LunarisBarOption("capsule_blur", default = 1),
        LunarisBarOption("tap_opens_app", default = 0),
        LunarisBarOption("auto_open", default = 0),
        LunarisBarOption("ios_idle", default = 1),
        LunarisBarOption(
            "one_cards",
            "choice",
            default = 0,
            choices = listOf("one_cards_auto", "one_cards_light", "one_cards_dark"),
        ),
        LunarisBarOption("one_grey", default = 0),
        LunarisBarOption("origin_glow", default = 1),
        LunarisBarOption("eye_wide_adj", "slider", 0, -20, 40),
        LunarisBarOption("eye_high_adj", "slider", 0, -20, 40),
        LunarisBarOption("extra_width", "slider", 0, -60, 120),
        LunarisBarOption("offset_x", "slider", 0, -200, 200),
        LunarisBarOption("offset_y", "slider", 0, -24, 100),
    )

internal val lunarisBarMediaOptions =
    listOf(
        LunarisBarOption(
            "media_background",
            "choice",
            choices =
                listOf("glass_glow", "none", "cover", "blurred_cover", "waves", "gradient"),
            values = listOf(LUNARIS_BAR_ORIGINAL, 0, 1, 2, 3, 4),
        ),
        LunarisBarOption("media_mini", default = 1),
        LunarisBarOption("equalizer", default = 1),
        LunarisBarOption("rotate_artwork", default = 1),
        LunarisBarOption("media_hide_paused"),
        LunarisBarOption("media_hide_delay", "slider", 0, 0, 300),
        LunarisBarOption("status_bar_dynamic_island_lyrics", system = true),
    )

internal val lunarisBarFeatureKeys =
    listOf(
        "battery",
        "unlock",
        "bluetooth",
        "calls",
        "notifications",
        "hide_notification_content_on_lockscreen",
        "ongoing_activities",
        "hotspot",
        "vpn",
        "ringer",
        "timer",
        "audio_recording",
        "now_playing",
        "recent_apps",
        "weather",
        "weather_alerts",
        "calendar",
        "steps",
        "media_controls",
        "screen_recording",
        "alarms",
        "flashlight",
        "stopwatch",
        "live_scores",
        "lockscreen",
        "disable_in_landscape",
    )

internal val lunarisBarFeatureOptions =
    lunarisBarFeatureKeys.map {
        LunarisBarOption(
            "status_bar_dynamic_island_$it",
            default =
                if (
                    it in
                        listOf(
                            "battery",
                            "bluetooth",
                            "calls",
                            "notifications",
                            "ongoing_activities",
                            "hotspot",
                            "vpn",
                            "ringer",
                            "timer",
                            "audio_recording",
                            "media_controls",
                            "screen_recording",
                            "alarms",
                            "flashlight",
                            "stopwatch",
                            "live_scores",
                            "hide_notification_content_on_lockscreen",
                        )
                )
                    1
                else 0,
            system = true,
        )
    }
