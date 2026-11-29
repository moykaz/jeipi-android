/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package config

object BuildTimeConfig {
    const val APPLICATION_ID = "com.jeipi.chat"
    const val APPLICATION_NAME = "JeiPi"
    val METADATA_HOST_REVERSED: String? = "com.jeipi"
    val OAUTH_CLIENT_URL_PATH: String? = "apps/android"
    val URL_WEBSITE: String? = "https://jeipi.com"
    val URL_LOGO: String? = null
    val URL_COPYRIGHT: String? = "https://jeipi.com/licenses.html"
    val URL_ACCEPTABLE_USE: String? = "https://jeipi.com/rules.html"
    val URL_PRIVACY: String? = "https://jeipi.com/privacy.html"
    val URL_POLICY: String? = "https://jeipi.com/terms.html"
    val SERVICES_MAPTILER_BASE_URL: String? = null
    val SERVICES_MAPTILER_APIKEY: String? = null
    val SERVICES_MAPTILER_LIGHT_MAPID: String? = null
    val SERVICES_MAPTILER_DARK_MAPID: String? = null
    val SERVICES_POSTHOG_HOST: String? = null
    val SERVICES_POSTHOG_APIKEY: String? = null
    val SERVICES_SENTRY_DSN: String? = null
    val SERVICES_SENTRY_DSN_RUST: String? = null
    val BUG_REPORT_URL: String? = null
    val BUG_REPORT_APP_NAME: String? = null
    const val PUSH_CONFIG_INCLUDE_FIREBASE: Boolean = true
    const val PUSH_CONFIG_INCLUDE_UNIFIED_PUSH: Boolean = true
    val PUSHER_APP_ID_RELEASE: String? = "com.jeipi.chat"
    val PUSHER_APP_ID_DEBUG: String? = "com.jeipi.chat.debug"
    val PUSHER_APP_ID_NIGHTLY: String? = "com.jeipi.chat.nightly"
}
