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

    const val TITLE_MODE_REVGRAM = 0
    const val TITLE_MODE_TELEGRAM = 1
    const val TITLE_MODE_FIRST_NAME = 2
    const val TITLE_MODE_USERNAME = 3
    const val TITLE_MODE_HIDDEN = 4

    const val FOLDER_COUNTER_ALL = 0
    const val FOLDER_COUNTER_UNMUTED = 1
    const val FOLDER_COUNTER_OFF = 2

    const val DIVIDER_LINE = 0
    const val DIVIDER_FULL = 1
    const val DIVIDER_NONE = 2

    const val GLASS_STROKE_HIGHLIGHTS = 0
    const val GLASS_STROKE_THIN = 1
    const val GLASS_STROKE_OFF = 2

    const val DOUBLE_TAP_NONE = 0
    const val DOUBLE_TAP_REACTION = 1
    const val DOUBLE_TAP_REPLY = 2
    const val DOUBLE_TAP_COPY = 3
    const val DOUBLE_TAP_FORWARD = 4
    const val DOUBLE_TAP_EDIT = 5
    const val DOUBLE_TAP_DELETE = 6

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

    private const val KEY_AVATAR_CORNERS = "ui_avatar_corners"
    private const val KEY_HIDE_DIVIDERS = "ui_hide_dividers"
    private const val KEY_SQUIRCLE_FAB = "ui_squircle_fab"
    private const val KEY_HIDE_FAB = "ui_hide_fab"
    private const val KEY_HIDE_SEARCH_BAR = "ui_hide_search_bar"
    private const val KEY_CHAT_LIST_TITLE_MODE = "ui_chat_list_title_mode"
    private const val KEY_HIDE_ALL_CHATS_TAB = "ui_hide_all_chats_tab"
    private const val KEY_HIDE_FOLDER_COUNTERS = "ui_hide_folder_counters"

    private const val KEY_SINGLE_CORNER_RADIUS = "ui_single_corner_radius"
    private const val KEY_FORCE_SNOW = "ui_force_snow"
    private const val KEY_SHOW_SENDER_AVATARS = "ui_show_sender_avatars"
    private const val KEY_FOLDER_COUNTER_MODE = "ui_folder_counter_mode"
    private const val KEY_USE_SYSTEM_FONTS = "ui_use_system_fonts"
    private const val KEY_PER_CHAT_THEMES = "ui_per_chat_themes"
    private const val KEY_SECTION_RADIUS = "ui_section_radius"
    private const val KEY_SEPARATE_HEADERS = "ui_separate_headers"
    private const val KEY_DIVIDER_TYPE = "ui_divider_type"
    private const val KEY_GLASS_STROKE_MODE = "ui_glass_stroke_mode"
    private const val KEY_GLASS_MESSAGE_MENU = "ui_glass_message_menu"
    private const val KEY_FORCE_BLUR = "ui_force_blur"
    private const val KEY_MD3_ENABLED = "ui_md3_enabled"
    private const val KEY_MD3_SWITCHES = "ui_md3_switches"
    private const val KEY_MD3_SLIDERS = "ui_md3_sliders"
    private const val KEY_MD3_LOADERS = "ui_md3_loaders"
    private const val KEY_MD3_CHAT_HEADER = "ui_md3_chat_header"
    private const val KEY_MD3_BOTTOM_BAR = "ui_md3_bottom_bar"
    private const val KEY_MD3_PROFILE_BUTTONS = "ui_md3_profile_buttons"
    private const val KEY_MD3_PLAYER = "ui_md3_player"

    private const val KEY_DOUBLE_TAP_IN = "chat_double_tap_in"
    private const val KEY_DOUBLE_TAP_OUT = "chat_double_tap_out"
    private const val KEY_STICKER_SIZE = "chat_sticker_size"
    private const val KEY_HIDE_TIME_ON_STICKERS = "chat_hide_time_on_stickers"
    private const val KEY_HIDE_KEYBOARD_ON_SCROLL = "chat_hide_keyboard_on_scroll"
    private const val KEY_HIDE_GIFT_BUTTON = "chat_hide_gift_button"
    private const val KEY_SCREENSHOT_SHARE_PROMPT = "rg_screenshot_share_prompt"
    private const val KEY_SHARE_IMG_WATERMARK = "share_img_watermark"
    private const val KEY_SHARE_IMG_AUTHORS = "share_img_authors"
    private const val KEY_SHARE_IMG_TIME = "share_img_time"
    private const val KEY_SHARE_IMG_THEME_INDEX = "share_img_theme_idx"
    private const val KEY_SHARE_IMG_DARK_MODE = "share_img_dark_mode"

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

    @Volatile private var cachedAvatarCorners = 28
    @Volatile private var cachedHideDividers = false
    @Volatile private var cachedSquircleFab = false
    @Volatile private var cachedHideFab = false
    @Volatile private var cachedHideSearchBar = false
    @Volatile private var cachedChatListTitleMode = TITLE_MODE_REVGRAM
    @Volatile private var cachedHideAllChatsTab = false
    @Volatile private var cachedSingleCornerRadius = false
    @Volatile private var cachedForceSnow = false
    @Volatile private var cachedShowSenderAvatars = false
    @Volatile private var cachedFolderCounterMode = FOLDER_COUNTER_ALL
    @Volatile private var cachedUseSystemFonts = false
    @Volatile private var cachedPerChatThemes = true
    @Volatile private var cachedSectionRadius = 20
    @Volatile private var cachedSeparateHeaders = false
    @Volatile private var cachedDividerType = DIVIDER_LINE
    @Volatile private var cachedGlassStrokeMode = GLASS_STROKE_HIGHLIGHTS
    @Volatile private var cachedGlassMessageMenu = true
    @Volatile private var cachedForceBlur = false
    @Volatile private var cachedMd3Enabled = true
    @Volatile private var cachedMd3Switches = true
    @Volatile private var cachedMd3Sliders = true
    @Volatile private var cachedMd3Loaders = true
    @Volatile private var cachedMd3ChatHeader = true
    @Volatile private var cachedMd3BottomBar = true
    @Volatile private var cachedMd3ProfileButtons = true
    @Volatile private var cachedMd3Player = true

    @Volatile private var cachedDoubleTapIn = DOUBLE_TAP_REACTION
    @Volatile private var cachedDoubleTapOut = DOUBLE_TAP_REACTION
    @Volatile private var cachedStickerSize = 100
    @Volatile private var cachedHideTimeOnStickers = false
    @Volatile private var cachedHideKeyboardOnScroll = false
    @Volatile private var cachedHideGiftButton = false
    @Volatile private var cachedScreenshotSharePrompt = true
    @Volatile private var cachedShareImgWatermark = true
    @Volatile private var cachedShareImgAuthors = true
    @Volatile private var cachedShareImgTime = true
    @Volatile private var cachedShareImgThemeIndex = 0
    @Volatile private var cachedShareImgDarkMode = -1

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

            cachedAvatarCorners = p.getInt(KEY_AVATAR_CORNERS, 28).coerceIn(0, 28)
            cachedHideDividers = p.getBoolean(KEY_HIDE_DIVIDERS, false)
            cachedSquircleFab = p.getBoolean(KEY_SQUIRCLE_FAB, false)
            cachedHideFab = p.getBoolean(KEY_HIDE_FAB, false)
            cachedHideSearchBar = p.getBoolean(KEY_HIDE_SEARCH_BAR, false)
            cachedChatListTitleMode = p.getInt(KEY_CHAT_LIST_TITLE_MODE, TITLE_MODE_REVGRAM).coerceIn(0, 4)
            cachedHideAllChatsTab = p.getBoolean(KEY_HIDE_ALL_CHATS_TAB, false)

            cachedSingleCornerRadius = p.getBoolean(KEY_SINGLE_CORNER_RADIUS, false)
            cachedForceSnow = p.getBoolean(KEY_FORCE_SNOW, false)
            cachedShowSenderAvatars = p.getBoolean(KEY_SHOW_SENDER_AVATARS, false)
            cachedFolderCounterMode = if (p.contains(KEY_FOLDER_COUNTER_MODE)) {
                p.getInt(KEY_FOLDER_COUNTER_MODE, FOLDER_COUNTER_ALL).coerceIn(0, 2)
            } else if (p.getBoolean(KEY_HIDE_FOLDER_COUNTERS, false)) {
                FOLDER_COUNTER_OFF
            } else {
                FOLDER_COUNTER_ALL
            }
            cachedUseSystemFonts = p.getBoolean(KEY_USE_SYSTEM_FONTS, false)
            cachedPerChatThemes = p.getBoolean(KEY_PER_CHAT_THEMES, true)
            cachedSectionRadius = p.getInt(KEY_SECTION_RADIUS, 20).coerceIn(0, 24)
            cachedSeparateHeaders = p.getBoolean(KEY_SEPARATE_HEADERS, false)
            cachedDividerType = if (p.contains(KEY_DIVIDER_TYPE)) {
                p.getInt(KEY_DIVIDER_TYPE, DIVIDER_LINE).coerceIn(0, 2)
            } else if (p.getBoolean(KEY_HIDE_DIVIDERS, false)) {
                DIVIDER_NONE
            } else {
                DIVIDER_LINE
            }
            cachedGlassStrokeMode = p.getInt(KEY_GLASS_STROKE_MODE, GLASS_STROKE_HIGHLIGHTS).coerceIn(0, 2)
            cachedGlassMessageMenu = p.getBoolean(KEY_GLASS_MESSAGE_MENU, true)
            cachedForceBlur = p.getBoolean(KEY_FORCE_BLUR, false)
            cachedMd3Enabled = p.getBoolean(KEY_MD3_ENABLED, true)
            cachedMd3Switches = p.getBoolean(KEY_MD3_SWITCHES, true)
            cachedMd3Sliders = p.getBoolean(KEY_MD3_SLIDERS, true)
            cachedMd3Loaders = p.getBoolean(KEY_MD3_LOADERS, true)
            cachedMd3ChatHeader = p.getBoolean(KEY_MD3_CHAT_HEADER, true)
            cachedMd3BottomBar = p.getBoolean(KEY_MD3_BOTTOM_BAR, true)
            cachedMd3ProfileButtons = p.getBoolean(KEY_MD3_PROFILE_BUTTONS, true)
            cachedMd3Player = p.getBoolean(KEY_MD3_PLAYER, true)

            cachedDoubleTapIn = p.getInt(KEY_DOUBLE_TAP_IN, DOUBLE_TAP_REACTION).coerceIn(0, 6)
            cachedDoubleTapOut = p.getInt(KEY_DOUBLE_TAP_OUT, DOUBLE_TAP_REACTION).coerceIn(0, 6)
            cachedStickerSize = p.getInt(KEY_STICKER_SIZE, 100).coerceIn(50, 100)
            cachedHideTimeOnStickers = p.getBoolean(KEY_HIDE_TIME_ON_STICKERS, false)
            cachedHideKeyboardOnScroll = p.getBoolean(KEY_HIDE_KEYBOARD_ON_SCROLL, false)
            cachedHideGiftButton = p.getBoolean(KEY_HIDE_GIFT_BUTTON, false)
            cachedScreenshotSharePrompt = p.getBoolean(KEY_SCREENSHOT_SHARE_PROMPT, true)
            cachedShareImgWatermark = p.getBoolean(KEY_SHARE_IMG_WATERMARK, true)
            cachedShareImgAuthors = p.getBoolean(KEY_SHARE_IMG_AUTHORS, true)
            cachedShareImgTime = p.getBoolean(KEY_SHARE_IMG_TIME, true)
            cachedShareImgThemeIndex = p.getInt(KEY_SHARE_IMG_THEME_INDEX, 0).coerceAtLeast(0)
            cachedShareImgDarkMode = p.getInt(KEY_SHARE_IMG_DARK_MODE, -1).coerceIn(-1, 1)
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

    @JvmStatic var avatarCorners: Int
        get() { ensureLoaded(); return cachedAvatarCorners }
        set(v) {
            val clamped = v.coerceIn(0, 28)
            cachedAvatarCorners = clamped
            initialized = true
            prefs?.edit()?.putInt(KEY_AVATAR_CORNERS, clamped)?.apply()
        }

    @JvmStatic var hideDividers: Boolean
        get() { ensureLoaded(); return cachedDividerType == DIVIDER_NONE }
        set(v) { dividerType = if (v) DIVIDER_NONE else DIVIDER_LINE }

    @JvmStatic var squircleFab: Boolean
        get() { ensureLoaded(); return cachedSquircleFab }
        set(v) { cachedSquircleFab = v; initialized = true; prefs?.edit()?.putBoolean(KEY_SQUIRCLE_FAB, v)?.apply() }

    @JvmStatic var hideFab: Boolean
        get() { ensureLoaded(); return cachedHideFab }
        set(v) { cachedHideFab = v; initialized = true; prefs?.edit()?.putBoolean(KEY_HIDE_FAB, v)?.apply() }

    @JvmStatic var hideSearchBar: Boolean
        get() { ensureLoaded(); return cachedHideSearchBar }
        set(v) { cachedHideSearchBar = v; initialized = true; prefs?.edit()?.putBoolean(KEY_HIDE_SEARCH_BAR, v)?.apply() }

    @JvmStatic var chatListTitleMode: Int
        get() { ensureLoaded(); return cachedChatListTitleMode }
        set(v) {
            val clamped = v.coerceIn(0, 4)
            cachedChatListTitleMode = clamped
            initialized = true
            prefs?.edit()?.putInt(KEY_CHAT_LIST_TITLE_MODE, clamped)?.apply()
        }

    @JvmStatic var hideAllChatsTab: Boolean
        get() { ensureLoaded(); return cachedHideAllChatsTab }
        set(v) { cachedHideAllChatsTab = v; initialized = true; prefs?.edit()?.putBoolean(KEY_HIDE_ALL_CHATS_TAB, v)?.apply() }

    @JvmStatic var hideFolderCounters: Boolean
        get() { ensureLoaded(); return cachedFolderCounterMode == FOLDER_COUNTER_OFF }
        set(v) { folderCounterMode = if (v) FOLDER_COUNTER_OFF else FOLDER_COUNTER_ALL }

    @JvmStatic var singleCornerRadius: Boolean
        get() { ensureLoaded(); return cachedSingleCornerRadius }
        set(v) { cachedSingleCornerRadius = v; initialized = true; prefs?.edit()?.putBoolean(KEY_SINGLE_CORNER_RADIUS, v)?.apply() }

    @JvmStatic var forceSnow: Boolean
        get() { ensureLoaded(); return cachedForceSnow }
        set(v) { cachedForceSnow = v; initialized = true; prefs?.edit()?.putBoolean(KEY_FORCE_SNOW, v)?.apply() }

    @JvmStatic var showSenderAvatars: Boolean
        get() { ensureLoaded(); return cachedShowSenderAvatars }
        set(v) { cachedShowSenderAvatars = v; initialized = true; prefs?.edit()?.putBoolean(KEY_SHOW_SENDER_AVATARS, v)?.apply() }

    @JvmStatic var folderCounterMode: Int
        get() { ensureLoaded(); return cachedFolderCounterMode }
        set(v) {
            val clamped = v.coerceIn(0, 2)
            cachedFolderCounterMode = clamped
            initialized = true
            prefs?.edit()?.putInt(KEY_FOLDER_COUNTER_MODE, clamped)?.putBoolean(KEY_HIDE_FOLDER_COUNTERS, clamped == FOLDER_COUNTER_OFF)?.apply()
        }

    @JvmStatic var useSystemFonts: Boolean
        get() { ensureLoaded(); return cachedUseSystemFonts }
        set(v) { cachedUseSystemFonts = v; initialized = true; prefs?.edit()?.putBoolean(KEY_USE_SYSTEM_FONTS, v)?.apply() }

    @JvmStatic var perChatThemes: Boolean
        get() { ensureLoaded(); return cachedPerChatThemes }
        set(v) { cachedPerChatThemes = v; initialized = true; prefs?.edit()?.putBoolean(KEY_PER_CHAT_THEMES, v)?.apply() }

    @JvmStatic var sectionRadius: Int
        get() { ensureLoaded(); return cachedSectionRadius }
        set(v) {
            val clamped = v.coerceIn(0, 24)
            cachedSectionRadius = clamped
            initialized = true
            prefs?.edit()?.putInt(KEY_SECTION_RADIUS, clamped)?.apply()
        }

    @JvmStatic var separateHeaders: Boolean
        get() { ensureLoaded(); return cachedSeparateHeaders }
        set(v) { cachedSeparateHeaders = v; initialized = true; prefs?.edit()?.putBoolean(KEY_SEPARATE_HEADERS, v)?.apply() }

    @JvmStatic var dividerType: Int
        get() { ensureLoaded(); return cachedDividerType }
        set(v) {
            val clamped = v.coerceIn(0, 2)
            cachedDividerType = clamped
            initialized = true
            prefs?.edit()?.putInt(KEY_DIVIDER_TYPE, clamped)?.putBoolean(KEY_HIDE_DIVIDERS, clamped == DIVIDER_NONE)?.apply()
        }

    @JvmStatic var glassStrokeMode: Int
        get() { ensureLoaded(); return cachedGlassStrokeMode }
        set(v) {
            val clamped = v.coerceIn(0, 2)
            cachedGlassStrokeMode = clamped
            initialized = true
            prefs?.edit()?.putInt(KEY_GLASS_STROKE_MODE, clamped)?.apply()
        }

    @JvmStatic var glassMessageMenu: Boolean
        get() { ensureLoaded(); return cachedGlassMessageMenu }
        set(v) { cachedGlassMessageMenu = v; initialized = true; prefs?.edit()?.putBoolean(KEY_GLASS_MESSAGE_MENU, v)?.apply() }

    @JvmStatic var forceBlur: Boolean
        get() { ensureLoaded(); return cachedForceBlur }
        set(v) { cachedForceBlur = v; initialized = true; prefs?.edit()?.putBoolean(KEY_FORCE_BLUR, v)?.apply() }

    @JvmStatic var md3Enabled: Boolean
        get() { ensureLoaded(); return cachedMd3Enabled }
        set(v) { cachedMd3Enabled = v; initialized = true; prefs?.edit()?.putBoolean(KEY_MD3_ENABLED, v)?.apply() }

    @JvmStatic var md3Switches: Boolean
        get() { ensureLoaded(); return cachedMd3Switches }
        set(v) { cachedMd3Switches = v; initialized = true; prefs?.edit()?.putBoolean(KEY_MD3_SWITCHES, v)?.apply() }

    @JvmStatic var md3Sliders: Boolean
        get() { ensureLoaded(); return cachedMd3Sliders }
        set(v) { cachedMd3Sliders = v; initialized = true; prefs?.edit()?.putBoolean(KEY_MD3_SLIDERS, v)?.apply() }

    @JvmStatic var md3Loaders: Boolean
        get() { ensureLoaded(); return cachedMd3Loaders }
        set(v) { cachedMd3Loaders = v; initialized = true; prefs?.edit()?.putBoolean(KEY_MD3_LOADERS, v)?.apply() }

    @JvmStatic var md3ChatHeader: Boolean
        get() { ensureLoaded(); return cachedMd3ChatHeader }
        set(v) { cachedMd3ChatHeader = v; initialized = true; prefs?.edit()?.putBoolean(KEY_MD3_CHAT_HEADER, v)?.apply() }

    @JvmStatic var md3BottomBar: Boolean
        get() { ensureLoaded(); return cachedMd3BottomBar }
        set(v) { cachedMd3BottomBar = v; initialized = true; prefs?.edit()?.putBoolean(KEY_MD3_BOTTOM_BAR, v)?.apply() }

    @JvmStatic var md3ProfileButtons: Boolean
        get() { ensureLoaded(); return cachedMd3ProfileButtons }
        set(v) { cachedMd3ProfileButtons = v; initialized = true; prefs?.edit()?.putBoolean(KEY_MD3_PROFILE_BUTTONS, v)?.apply() }

    @JvmStatic var md3Player: Boolean
        get() { ensureLoaded(); return cachedMd3Player }
        set(v) { cachedMd3Player = v; initialized = true; prefs?.edit()?.putBoolean(KEY_MD3_PLAYER, v)?.apply() }

    @JvmStatic var doubleTapIncoming: Int
        get() { ensureLoaded(); return cachedDoubleTapIn }
        set(v) {
            val clamped = v.coerceIn(0, 6)
            cachedDoubleTapIn = clamped
            initialized = true
            prefs?.edit()?.putInt(KEY_DOUBLE_TAP_IN, clamped)?.apply()
        }

    @JvmStatic var doubleTapOutgoing: Int
        get() { ensureLoaded(); return cachedDoubleTapOut }
        set(v) {
            val clamped = v.coerceIn(0, 6)
            cachedDoubleTapOut = clamped
            initialized = true
            prefs?.edit()?.putInt(KEY_DOUBLE_TAP_OUT, clamped)?.apply()
        }

    @JvmStatic var stickerSize: Int
        get() { ensureLoaded(); return cachedStickerSize }
        set(v) {
            val clamped = v.coerceIn(50, 100)
            cachedStickerSize = clamped
            initialized = true
            prefs?.edit()?.putInt(KEY_STICKER_SIZE, clamped)?.apply()
        }

    @JvmStatic var hideTimeOnStickers: Boolean
        get() { ensureLoaded(); return cachedHideTimeOnStickers }
        set(v) { cachedHideTimeOnStickers = v; initialized = true; prefs?.edit()?.putBoolean(KEY_HIDE_TIME_ON_STICKERS, v)?.apply() }

    @JvmStatic var hideKeyboardOnScroll: Boolean
        get() { ensureLoaded(); return cachedHideKeyboardOnScroll }
        set(v) { cachedHideKeyboardOnScroll = v; initialized = true; prefs?.edit()?.putBoolean(KEY_HIDE_KEYBOARD_ON_SCROLL, v)?.apply() }

    @JvmStatic var hideGiftButton: Boolean
        get() { ensureLoaded(); return cachedHideGiftButton }
        set(v) { cachedHideGiftButton = v; initialized = true; prefs?.edit()?.putBoolean(KEY_HIDE_GIFT_BUTTON, v)?.apply() }

    @JvmStatic var screenshotSharePrompt: Boolean
        get() { ensureLoaded(); return cachedScreenshotSharePrompt }
        set(v) { cachedScreenshotSharePrompt = v; initialized = true; prefs?.edit()?.putBoolean(KEY_SCREENSHOT_SHARE_PROMPT, v)?.apply() }

    @JvmStatic var shareImageShowWatermark: Boolean
        get() { ensureLoaded(); return cachedShareImgWatermark }
        set(v) { cachedShareImgWatermark = v; initialized = true; prefs?.edit()?.putBoolean(KEY_SHARE_IMG_WATERMARK, v)?.apply() }

    @JvmStatic var shareImageShowAuthors: Boolean
        get() { ensureLoaded(); return cachedShareImgAuthors }
        set(v) { cachedShareImgAuthors = v; initialized = true; prefs?.edit()?.putBoolean(KEY_SHARE_IMG_AUTHORS, v)?.apply() }

    @JvmStatic var shareImageShowTime: Boolean
        get() { ensureLoaded(); return cachedShareImgTime }
        set(v) { cachedShareImgTime = v; initialized = true; prefs?.edit()?.putBoolean(KEY_SHARE_IMG_TIME, v)?.apply() }

    @JvmStatic var shareImageThemeIndex: Int
        get() { ensureLoaded(); return cachedShareImgThemeIndex }
        set(v) {
            val clamped = v.coerceAtLeast(0)
            cachedShareImgThemeIndex = clamped
            initialized = true
            prefs?.edit()?.putInt(KEY_SHARE_IMG_THEME_INDEX, clamped)?.apply()
        }

    @JvmStatic var shareImageDarkMode: Int
        get() { ensureLoaded(); return cachedShareImgDarkMode }
        set(v) {
            val clamped = v.coerceIn(-1, 1)
            cachedShareImgDarkMode = clamped
            initialized = true
            prefs?.edit()?.putInt(KEY_SHARE_IMG_DARK_MODE, clamped)?.apply()
        }

    @JvmStatic fun isMd3Switches(): Boolean = md3Enabled && md3Switches
    @JvmStatic fun isMd3Sliders(): Boolean = md3Enabled && md3Sliders
    @JvmStatic fun isMd3Loaders(): Boolean = md3Enabled && md3Loaders
    @JvmStatic fun isMd3ChatHeader(): Boolean = md3Enabled && md3ChatHeader
    @JvmStatic fun isMd3BottomBar(): Boolean = md3Enabled && md3BottomBar
    @JvmStatic fun isMd3ProfileButtons(): Boolean = md3Enabled && md3ProfileButtons
    @JvmStatic fun isMd3Player(): Boolean = md3Enabled && md3Player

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
