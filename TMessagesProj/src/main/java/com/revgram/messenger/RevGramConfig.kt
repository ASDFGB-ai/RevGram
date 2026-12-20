/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */

package com.revgram.messenger

import android.content.Context
import android.content.SharedPreferences
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.BuildConfig
import org.telegram.ui.ActionBar.Theme

object RevGramConfig {
    const val APP_NAME = "RevGram"
    const val UPSTREAM_URL = "https://github.com/DrKLO/Telegram"
    const val GITHUB_URL = "https://github.com/ASDFGB-ai/RevGram"

    val VERSION: String
        get() = BuildConfig.REVGRAM_VERSION

    val BASE_VERSION: String
        get() = BuildConfig.BUILD_VERSION_STRING

    private const val PREFS_NAME = "revgram_config"
    private const val KEY_USE_REVGRAM_FONT = "use_revgram_font"
    private const val KEY_USE_PIXEL_BRAND = "use_pixel_brand"
    private const val KEY_OBSIDIAN_BORDERS = "obsidian_borders"
    private const val KEY_UNBOUNDED_HEADERS = "unbounded_headers"
    private const val KEY_MONO_COUNTERS_TIME = "mono_counters_time"
    private const val KEY_USE_REVGRAM_ICONS = "use_revgram_icons"
    private const val KEY_APP_ICON_VARIANT = "app_icon_variant"

    private const val KEY_SAVE_DELETED = "ayu_save_deleted"
    private const val KEY_SAVE_EDITS = "ayu_save_edits"
    private const val KEY_GHOST_ENABLED = "ayu_ghost_enabled"
    private const val KEY_GHOST_DONT_READ_MSGS = "ayu_ghost_dont_read_msgs"
    private const val KEY_GHOST_DONT_READ_CONTENT = "ayu_ghost_dont_read_content"
    private const val KEY_GHOST_DONT_TYPING = "ayu_ghost_dont_typing"
    private const val KEY_GHOST_DONT_ONLINE = "ayu_ghost_dont_online"

    private const val KEY_PRIVACY_NO_DEL = "privacy_no_del"
    private const val KEY_PRIVACY_NO_EDIT = "privacy_no_edit"
    private const val KEY_PRIVACY_TOKEN = "privacy_auth_token"
    private const val KEY_PRIVACY_SERVER_URL = "privacy_server_url"
    const val DEFAULT_PRIVACY_SERVER_URL = "https://revrp.org/api/revgram"

    private const val KEY_HIDE_STORIES = "tweak_hide_stories"
    private const val KEY_HIDE_PHONE = "tweak_hide_phone"
    private const val KEY_DISABLE_ROUNDING = "tweak_disable_rounding"
    private const val KEY_CENTER_TITLE = "tweak_center_title"
    private const val KEY_CONFIRM_CALLS = "tweak_confirm_calls"
    private const val KEY_DISABLE_CAMERA = "tweak_disable_camera"
    private const val KEY_DISABLE_PROXIMITY = "tweak_disable_proximity"
    private const val KEY_HQ_PHOTO = "tweak_hq_photo"

    @Volatile private var initialized = false

    @Volatile private var cachedUseRevGramFont = true
    @Volatile private var cachedUsePixelBrand = false
    @Volatile private var cachedObsidianBorders = true
    @Volatile private var cachedUnboundedHeaders = true
    @Volatile private var cachedMonoCountersAndTime = true
    @Volatile private var cachedUseRevGramIcons = true
    @Volatile private var cachedAppIconVariant = RevGramAppIconManager.ICON_MONO

    @Volatile private var cachedSaveDeletedMessages = true
    @Volatile private var cachedSaveEditHistory = true
    @Volatile private var cachedGhostModeEnabled = false
    @Volatile private var cachedGhostDontReadMessages = true
    @Volatile private var cachedGhostDontReadContents = true
    @Volatile private var cachedGhostDontSendTyping = true
    @Volatile private var cachedGhostDontSendOnline = true

    @Volatile private var cachedPrivacyNoDel = false
    @Volatile private var cachedPrivacyNoEdit = false
    @Volatile private var cachedPrivacyToken = ""
    @Volatile private var cachedPrivacyServerUrl = DEFAULT_PRIVACY_SERVER_URL

    @Volatile private var cachedHideStories = false
    @Volatile private var cachedHidePhone = false
    @Volatile private var cachedDisableRounding = false
    @Volatile private var cachedCenterTitle = false
    @Volatile private var cachedConfirmCalls = true
    @Volatile private var cachedDisableCamera = false
    @Volatile private var cachedDisableProximity = false
    @Volatile private var cachedHqPhoto = false

    @Volatile private var themeCacheInitialized = false
    @Volatile private var oledThemeActive = false
    @Volatile private var lightThemeActive = false

    private val prefs: SharedPreferences?
        get() = runCatching {
            ApplicationLoader.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }.getOrNull()

    private fun ensureLoaded() {
        if (initialized) return
        val p = prefs ?: return
        synchronized(this) {
            if (initialized) return
            cachedUseRevGramFont = p.getBoolean(KEY_USE_REVGRAM_FONT, true)
            cachedUsePixelBrand = p.getBoolean(KEY_USE_PIXEL_BRAND, false)
            cachedObsidianBorders = p.getBoolean(KEY_OBSIDIAN_BORDERS, true)
            cachedUnboundedHeaders = p.getBoolean(KEY_UNBOUNDED_HEADERS, true)
            cachedMonoCountersAndTime = p.getBoolean(KEY_MONO_COUNTERS_TIME, true)
            cachedUseRevGramIcons = p.getBoolean(KEY_USE_REVGRAM_ICONS, true)
            cachedAppIconVariant = p.getString(KEY_APP_ICON_VARIANT, RevGramAppIconManager.ICON_MONO) ?: RevGramAppIconManager.ICON_MONO

            cachedSaveDeletedMessages = p.getBoolean(KEY_SAVE_DELETED, true)
            cachedSaveEditHistory = p.getBoolean(KEY_SAVE_EDITS, true)
            cachedGhostModeEnabled = p.getBoolean(KEY_GHOST_ENABLED, false)
            cachedGhostDontReadMessages = p.getBoolean(KEY_GHOST_DONT_READ_MSGS, true)
            cachedGhostDontReadContents = p.getBoolean(KEY_GHOST_DONT_READ_CONTENT, true)
            cachedGhostDontSendTyping = p.getBoolean(KEY_GHOST_DONT_TYPING, true)
            cachedGhostDontSendOnline = p.getBoolean(KEY_GHOST_DONT_ONLINE, true)

            cachedPrivacyNoDel = p.getBoolean(KEY_PRIVACY_NO_DEL, false)
            cachedPrivacyNoEdit = p.getBoolean(KEY_PRIVACY_NO_EDIT, false)
            cachedPrivacyToken = p.getString(KEY_PRIVACY_TOKEN, "") ?: ""
            cachedPrivacyServerUrl = p.getString(KEY_PRIVACY_SERVER_URL, DEFAULT_PRIVACY_SERVER_URL) ?: DEFAULT_PRIVACY_SERVER_URL

            cachedHideStories = p.getBoolean(KEY_HIDE_STORIES, false)
            cachedHidePhone = p.getBoolean(KEY_HIDE_PHONE, false)
            cachedDisableRounding = p.getBoolean(KEY_DISABLE_ROUNDING, false)
            cachedCenterTitle = p.getBoolean(KEY_CENTER_TITLE, false)
            cachedConfirmCalls = p.getBoolean(KEY_CONFIRM_CALLS, true)
            cachedDisableCamera = p.getBoolean(KEY_DISABLE_CAMERA, false)
            cachedDisableProximity = p.getBoolean(KEY_DISABLE_PROXIMITY, false)
            cachedHqPhoto = p.getBoolean(KEY_HQ_PHOTO, false)
            initialized = true
        }
    }

    @JvmStatic var useRevGramFont: Boolean
        get() { ensureLoaded(); return cachedUseRevGramFont }
        set(v) { cachedUseRevGramFont = v; initialized = true; prefs?.edit()?.putBoolean(KEY_USE_REVGRAM_FONT, v)?.apply() }

    @JvmStatic var usePixelBrand: Boolean
        get() { ensureLoaded(); return cachedUsePixelBrand }
        set(v) { cachedUsePixelBrand = v; initialized = true; prefs?.edit()?.putBoolean(KEY_USE_PIXEL_BRAND, v)?.apply() }

    @JvmStatic var obsidianBorders: Boolean
        get() { ensureLoaded(); return cachedObsidianBorders }
        set(v) { cachedObsidianBorders = v; initialized = true; prefs?.edit()?.putBoolean(KEY_OBSIDIAN_BORDERS, v)?.apply() }

    @JvmStatic var unboundedHeaders: Boolean
        get() { ensureLoaded(); return cachedUnboundedHeaders }
        set(v) { cachedUnboundedHeaders = v; initialized = true; prefs?.edit()?.putBoolean(KEY_UNBOUNDED_HEADERS, v)?.apply() }

    @JvmStatic var monoCountersAndTime: Boolean
        get() { ensureLoaded(); return cachedMonoCountersAndTime }
        set(v) { cachedMonoCountersAndTime = v; initialized = true; prefs?.edit()?.putBoolean(KEY_MONO_COUNTERS_TIME, v)?.apply() }

    @JvmStatic var useRevGramIcons: Boolean
        get() { ensureLoaded(); return cachedUseRevGramIcons }
        set(v) { cachedUseRevGramIcons = v; initialized = true; prefs?.edit()?.putBoolean(KEY_USE_REVGRAM_ICONS, v)?.apply() }

    @JvmStatic var appIconVariant: String
        get() { ensureLoaded(); return cachedAppIconVariant }
        set(v) { cachedAppIconVariant = v; initialized = true; prefs?.edit()?.putString(KEY_APP_ICON_VARIANT, v)?.apply() }

    @JvmStatic var saveDeletedMessages: Boolean
        get() { ensureLoaded(); return cachedSaveDeletedMessages }
        set(v) { cachedSaveDeletedMessages = v; initialized = true; prefs?.edit()?.putBoolean(KEY_SAVE_DELETED, v)?.apply() }

    @JvmStatic var saveEditHistory: Boolean
        get() { ensureLoaded(); return cachedSaveEditHistory }
        set(v) { cachedSaveEditHistory = v; initialized = true; prefs?.edit()?.putBoolean(KEY_SAVE_EDITS, v)?.apply() }

    @JvmStatic var ghostModeEnabled: Boolean
        get() { ensureLoaded(); return cachedGhostModeEnabled }
        set(v) { cachedGhostModeEnabled = v; initialized = true; prefs?.edit()?.putBoolean(KEY_GHOST_ENABLED, v)?.apply() }

    @JvmStatic var ghostDontReadMessages: Boolean
        get() { ensureLoaded(); return cachedGhostDontReadMessages }
        set(v) { cachedGhostDontReadMessages = v; initialized = true; prefs?.edit()?.putBoolean(KEY_GHOST_DONT_READ_MSGS, v)?.apply() }

    @JvmStatic var ghostDontReadContents: Boolean
        get() { ensureLoaded(); return cachedGhostDontReadContents }
        set(v) { cachedGhostDontReadContents = v; initialized = true; prefs?.edit()?.putBoolean(KEY_GHOST_DONT_READ_CONTENT, v)?.apply() }

    @JvmStatic var ghostDontSendTyping: Boolean
        get() { ensureLoaded(); return cachedGhostDontSendTyping }
        set(v) { cachedGhostDontSendTyping = v; initialized = true; prefs?.edit()?.putBoolean(KEY_GHOST_DONT_TYPING, v)?.apply() }

    @JvmStatic var ghostDontSendOnline: Boolean
        get() { ensureLoaded(); return cachedGhostDontSendOnline }
        set(v) { cachedGhostDontSendOnline = v; initialized = true; prefs?.edit()?.putBoolean(KEY_GHOST_DONT_ONLINE, v)?.apply() }

    @JvmStatic var privacyDisallowOthersSaveDeleted: Boolean
        get() { ensureLoaded(); return cachedPrivacyNoDel }
        set(v) { cachedPrivacyNoDel = v; initialized = true; prefs?.edit()?.putBoolean(KEY_PRIVACY_NO_DEL, v)?.apply() }

    @JvmStatic var privacyDisallowOthersSaveEdits: Boolean
        get() { ensureLoaded(); return cachedPrivacyNoEdit }
        set(v) { cachedPrivacyNoEdit = v; initialized = true; prefs?.edit()?.putBoolean(KEY_PRIVACY_NO_EDIT, v)?.apply() }

    @JvmStatic var privacyAuthToken: String
        get() { ensureLoaded(); return cachedPrivacyToken }
        set(v) { cachedPrivacyToken = v; initialized = true; prefs?.edit()?.putString(KEY_PRIVACY_TOKEN, v)?.apply() }

    @JvmStatic var privacyServerUrl: String
        get() { ensureLoaded(); return cachedPrivacyServerUrl }
        set(v) { cachedPrivacyServerUrl = v; initialized = true; prefs?.edit()?.putString(KEY_PRIVACY_SERVER_URL, v)?.apply() }

    @JvmStatic var hideStories: Boolean
        get() { ensureLoaded(); return cachedHideStories }
        set(v) { cachedHideStories = v; initialized = true; prefs?.edit()?.putBoolean(KEY_HIDE_STORIES, v)?.apply() }

    @JvmStatic var hidePhoneNumber: Boolean
        get() { ensureLoaded(); return cachedHidePhone }
        set(v) { cachedHidePhone = v; initialized = true; prefs?.edit()?.putBoolean(KEY_HIDE_PHONE, v)?.apply() }

    @JvmStatic var disableNumberRounding: Boolean
        get() { ensureLoaded(); return cachedDisableRounding }
        set(v) { cachedDisableRounding = v; initialized = true; prefs?.edit()?.putBoolean(KEY_DISABLE_ROUNDING, v)?.apply() }

    @JvmStatic var centerActionBarTitle: Boolean
        get() { ensureLoaded(); return cachedCenterTitle }
        set(v) { cachedCenterTitle = v; initialized = true; prefs?.edit()?.putBoolean(KEY_CENTER_TITLE, v)?.apply() }

    @JvmStatic var confirmCalls: Boolean
        get() { ensureLoaded(); return cachedConfirmCalls }
        set(v) { cachedConfirmCalls = v; initialized = true; prefs?.edit()?.putBoolean(KEY_CONFIRM_CALLS, v)?.apply() }

    @JvmStatic var disableCameraInAttach: Boolean
        get() { ensureLoaded(); return cachedDisableCamera }
        set(v) { cachedDisableCamera = v; initialized = true; prefs?.edit()?.putBoolean(KEY_DISABLE_CAMERA, v)?.apply() }

    @JvmStatic var disableProximityEvents: Boolean
        get() { ensureLoaded(); return cachedDisableProximity }
        set(v) { cachedDisableProximity = v; initialized = true; prefs?.edit()?.putBoolean(KEY_DISABLE_PROXIMITY, v)?.apply() }

    @JvmStatic var highQualityPhoto: Boolean
        get() { ensureLoaded(); return cachedHqPhoto }
        set(v) { cachedHqPhoto = v; initialized = true; prefs?.edit()?.putBoolean(KEY_HQ_PHOTO, v)?.apply() }

    @JvmStatic fun isGhostDontReadMessages(): Boolean = ghostModeEnabled && ghostDontReadMessages
    @JvmStatic fun isGhostDontReadContents(): Boolean = ghostModeEnabled && ghostDontReadContents
    @JvmStatic fun isGhostDontSendTyping(): Boolean = ghostModeEnabled && ghostDontSendTyping
    @JvmStatic fun isGhostDontSendOnline(): Boolean = ghostModeEnabled && ghostDontSendOnline

    @JvmStatic
    fun refreshActiveThemeCache(themeName: String?) {
        oledThemeActive = themeName == "RevGram OLED"
        lightThemeActive = themeName == "RevGram Light"
        themeCacheInitialized = true
    }

    @JvmStatic
    fun isRevGramOledActive(): Boolean {
        if (themeCacheInitialized) return oledThemeActive
        return try {
            Theme.getActiveTheme()?.let { refreshActiveThemeCache(it.name) }
            oledThemeActive
        } catch (_: Throwable) {
            false
        }
    }

    @JvmStatic
    fun isRevGramLightActive(): Boolean {
        if (themeCacheInitialized) return lightThemeActive
        return try {
            Theme.getActiveTheme()?.let { refreshActiveThemeCache(it.name) }
            lightThemeActive
        } catch (_: Throwable) {
            false
        }
    }

    @JvmStatic
    fun isRevGramThemeActive(): Boolean = isRevGramOledActive() || isRevGramLightActive()
}
