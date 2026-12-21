/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */
package com.revgram.messenger.ui

import org.telegram.messenger.R

internal enum class Section(val title: Int, val icon: Int, val subtitle: Int) {
    APPEARANCE(R.string.RevGramAppearanceSection, R.drawable.settings_features, R.string.RevGramAppearanceInfo),
    INTERFACE(R.string.RevGramInterface, R.drawable.settings_folders, R.string.RevGramInterfaceInfo),
    CHATS(R.string.RevGramChats, R.drawable.settings_chat, R.string.RevGramChatsInfo),
    GHOST(R.string.RevGramGhostMode, R.drawable.settings_account, R.string.RevGramGhostInfo),
    HISTORY(R.string.RevGramHistory, R.drawable.settings_data, R.string.RevGramHistoryInfo),
    PRIVACY(R.string.RevGramPrivacySection, R.drawable.settings_privacy, R.string.RevGramPrivacyInfo),
    ABOUT(R.string.RevGramAboutSection, R.drawable.settings_policy, R.string.RevGramSourceCode);

    // Section links and search hits share the same adapter. Zero is reserved for decoration.
    val id = -(ordinal + 1)
}

internal enum class Group(val section: Section, val title: Int = 0, val note: Int = 0) {
    THEME(Section.APPEARANCE, R.string.Theme),
    GENERAL_APPEARANCE(Section.APPEARANCE, R.string.RevGramGeneralAppearanceGroup, R.string.RevGramPerChatThemesHint),
    SECTIONS(Section.APPEARANCE, R.string.RevGramSectionsGroup),
    BLUR(Section.APPEARANCE, R.string.RevGramBlurGroup, R.string.RevGramForceBlurHint),
    STYLE(Section.APPEARANCE, R.string.RevGramStyle, R.string.RevGramRestartNotice),
    ICON(Section.APPEARANCE, R.string.RevGramAppIconSection),
    AVATARS(Section.INTERFACE, R.string.RevGramAvatarCornersGroup, R.string.RevGramSingleCornerRadiusHint),
    CHAT_LIST(Section.INTERFACE, R.string.RevGramChatListGroup),
    FOLDERS(Section.INTERFACE, R.string.RevGramFoldersGroup),
    INTERFACE(Section.INTERFACE, R.string.RevGramOtherGroup),
    GESTURES(Section.CHATS, R.string.RevGramGesturesGroup),
    STICKERS(Section.CHATS, R.string.RevGramStickerSize, R.string.RevGramStickerSizeHint),
    CHAT_BEHAVIOR(Section.CHATS, R.string.RevGramChatBehaviorGroup),
    MEDIA(Section.CHATS, R.string.RevGramMedia),
    CALLS(Section.CHATS, R.string.RevGramCalls),
    GHOST(Section.GHOST, note = R.string.RevGramGhostHint),
    SIGNALS(Section.GHOST, R.string.RevGramGhostOptions),
    HISTORY(Section.HISTORY, note = R.string.RevGramHistoryHint),
    CLEAR(Section.HISTORY),
    SERVER(Section.PRIVACY, note = R.string.RevGramServerHint),
    PRIVACY(Section.PRIVACY, R.string.RevGramPrivacyOptions, R.string.RevGramPrivacyHint),
    ABOUT(Section.ABOUT, note = R.string.RevGramBasedOnTelegramInfo)
}

// Display order and search destinations come from the same list. IDs are local to the UI.
internal enum class Item(val group: Group, val title: Int, val keywords: String = "") {
    APPLY_OLED(Group.THEME, R.string.RevGramApplyOledTheme, "dark black amoled тёмная чёрная"),
    APPLY_LIGHT(Group.THEME, R.string.RevGramApplyLightTheme, "white светлая белая"),
    FAB_STYLE(Group.GENERAL_APPEARANCE, R.string.RevGramSquircleFab, "fab button squircle кнопка квадратная скруглённая"),
    USE_SYSTEM_FONTS(Group.GENERAL_APPEARANCE, R.string.RevGramUseSystemFonts, "system font шрифт шрифты системные"),
    USE_SYSTEM_EMOJI(Group.GENERAL_APPEARANCE, R.string.RevGramUseSystemEmoji, "system emoji эмодзи системные"),
    MD3_MASTER(Group.GENERAL_APPEARANCE, R.string.RevGramMd3Title, "material design 3 md3 m3 стиль"),
    MD3_LOADERS(Group.GENERAL_APPEARANCE, R.string.RevGramMd3Loaders, "material design 3 loader spinner индикаторы загрузки"),
    MD3_SLIDERS(Group.GENERAL_APPEARANCE, R.string.RevGramMd3Sliders, "material design 3 slider seekbar слайдер слайдера ползунок"),
    MD3_SWITCHES(Group.GENERAL_APPEARANCE, R.string.RevGramMd3Switches, "material design 3 switch toggle переключатели переключателей свитч"),
    MD3_CHAT_HEADER(Group.GENERAL_APPEARANCE, R.string.RevGramMd3ChatHeader, "material design 3 chat header заголовок чата"),
    MD3_BOTTOM_BAR(Group.GENERAL_APPEARANCE, R.string.RevGramMd3BottomBar, "material design 3 bottom bar навигация нижняя панель"),
    MD3_FAB(Group.GENERAL_APPEARANCE, R.string.RevGramMd3Fab, "material design 3 fab floating плавающая кнопка"),
    MD3_PROFILE_BUTTONS(Group.GENERAL_APPEARANCE, R.string.RevGramMd3ProfileButtons, "material design 3 profile buttons кнопки профиля"),
    MD3_PLAYER(Group.GENERAL_APPEARANCE, R.string.RevGramMd3Player, "material design 3 player плеер"),
    PER_CHAT_THEMES(Group.GENERAL_APPEARANCE, R.string.RevGramPerChatThemes, "themes chat темы чатов"),
    SECTION_RADIUS(Group.SECTIONS, R.string.RevGramSectionRadius, "sections radius corners секции скругление"),
    SEPARATE_HEADERS(Group.SECTIONS, R.string.RevGramSeparateHeaders, "headers separate заголовки отделить"),
    DIVIDER_TYPE(Group.SECTIONS, R.string.RevGramDividerType, "dividers lines разделители полосы"),
    GLASS_STROKE(Group.BLUR, R.string.RevGramGlassStroke, "glass stroke border обводка стекло блики"),
    GLASS_MESSAGE_MENU(Group.BLUR, R.string.RevGramGlassMessageMenu, "glass menu blur меню стекло матовое"),
    FORCE_BLUR(Group.BLUR, R.string.RevGramForceBlur, "blur force размытие принудительное"),
    OBSIDIAN_BORDERS(Group.STYLE, R.string.RevGramObsidianBorders, "borders контур"),
    CUSTOM_FONT(Group.STYLE, R.string.RevGramUseCustomFont, "font manrope"),
    UNBOUNDED_HEADERS(Group.STYLE, R.string.RevGramUnboundedHeaders, "font шрифт"),
    MONO_COUNTERS(Group.STYLE, R.string.RevGramMonoCounters, "font шрифт jetbrains mono"),
    PIXEL_BRAND(Group.STYLE, R.string.RevGramPixelBrand, "dotgothic"),
    REVGRAM_ICONS(Group.STYLE, R.string.RevGramUseRevGramIcons, "icons значки"),
    ICON_MONO(Group.ICON, R.string.RevGramIconMono, "icon значок"),
    ICON_ICE(Group.ICON, R.string.RevGramIconIce, "icon значок ice"),
    ICON_PIXEL(Group.ICON, R.string.RevGramIconPixel, "icon значок pixel"),
    AVATAR_CORNERS(Group.AVATARS, R.string.RevGramAvatarCorners, "avatar corners radius аватар аватары скругление квадрат"),
    SINGLE_CORNER_RADIUS(Group.AVATARS, R.string.RevGramSingleCornerRadius, "single corner forum единое закругление форумы"),
    FORCE_SNOW(Group.CHAT_LIST, R.string.RevGramForceSnow, "snow winter снег новый год"),
    CENTER_TITLE(Group.CHAT_LIST, R.string.RevGramCenterTitle, "actionbar шапка по центру"),
    HIDE_STORIES(Group.CHAT_LIST, R.string.RevGramHideStories, "stories сторис сториз"),
    HIDE_FAB(Group.CHAT_LIST, R.string.RevGramHideFab, "fab button кнопка создать"),
    HIDE_SEARCH_BAR(Group.CHAT_LIST, R.string.RevGramHideSearchBar, "search поиск строка"),
    SHOW_SENDER_AVATARS(Group.CHAT_LIST, R.string.RevGramShowSenderAvatars, "sender avatar мини аватарки отправителей"),
    CHAT_LIST_TITLE(Group.CHAT_LIST, R.string.RevGramChatListTitle, "title header name username заголовок имя юзернейм"),
    FOLDER_COUNTER_MODE(Group.FOLDERS, R.string.RevGramFolderCounterMode, "folders counters badge папки счётчики уведомлений"),
    HIDE_ALL_CHATS(Group.FOLDERS, R.string.RevGramHideAllChatsTab, "folders tabs all chats папки вкладки все чаты"),
    HIDE_PHONE(Group.INTERFACE, R.string.RevGramHidePhone, "phone номер"),
    DISABLE_ROUNDING(Group.INTERFACE, R.string.RevGramDisableRounding, "счётчики k m"),
    DOUBLE_TAP_IN(Group.GESTURES, R.string.RevGramDoubleTapIncoming, "double tap incoming reaction reply copy двойной тап входящие жесты"),
    DOUBLE_TAP_OUT(Group.GESTURES, R.string.RevGramDoubleTapOutgoing, "double tap outgoing edit delete двойной тап исходящие жесты"),
    STICKER_SIZE(Group.STICKERS, R.string.RevGramStickerSize, "sticker size размер стикер стикеры"),
    HIDE_TIME_ON_STICKERS(Group.STICKERS, R.string.RevGramHideTimeOnStickers, "sticker time скрыть время стикеры"),
    HIDE_KEYBOARD_ON_SCROLL(Group.CHAT_BEHAVIOR, R.string.RevGramHideKeyboardOnScroll, "keyboard scroll клавиатуру клавиатура прокрутка"),
    HIDE_GIFT_BUTTON(Group.CHAT_BEHAVIOR, R.string.RevGramHideGiftButton, "gift button подарок подарка кнопка"),
    SCREENSHOT_SHARE_PROMPT(Group.CHAT_BEHAVIOR, R.string.RevGramScreenshotSharePrompt, "screenshot share image card photo скриншот картинка фото пересылка"),
    HQ_PHOTO(Group.MEDIA, R.string.RevGramHighQualityPhoto, "hq hd фото photo"),
    DISABLE_CAMERA(Group.MEDIA, R.string.RevGramDisableCamera, "camera камера"),
    CONFIRM_CALLS(Group.CALLS, R.string.RevGramConfirmCalls, "calls вызовы"),
    DISABLE_PROXIMITY(Group.CALLS, R.string.RevGramDisableProximity, "proximity голосовые"),
    GHOST_MODE(Group.GHOST, R.string.RevGramGhostMode, "ghost невидимка"),
    GHOST_DONT_READ(Group.SIGNALS, R.string.RevGramGhostDontRead, "read галочки прочтение"),
    GHOST_DONT_CONTENT(Group.SIGNALS, R.string.RevGramGhostDontReadContents, "voice прослушивание голосовые"),
    GHOST_DONT_TYPING(Group.SIGNALS, R.string.RevGramGhostDontTyping, "typing набор текста"),
    GHOST_DONT_ONLINE(Group.SIGNALS, R.string.RevGramGhostDontOnline, "online в сети"),
    SAVE_DELETED(Group.HISTORY, R.string.RevGramSaveDeleted, "deleted удалённые"),
    SAVE_EDITS(Group.HISTORY, R.string.RevGramSaveEdits, "edits изменения"),
    CLEAR_HISTORY(Group.CLEAR, R.string.RevGramClearHistory, "clear очистка"),
    PRIVACY_SERVER(Group.SERVER, R.string.RevGramPrivacyLinkAccount, "бот bot revrp.org"),
    PRIVACY_NO_DEL(Group.PRIVACY, R.string.RevGramDisallowSaveDeleted, "deleted удалённые"),
    PRIVACY_NO_EDIT(Group.PRIVACY, R.string.RevGramDisallowSaveEdits, "edits изменения"),
    SOURCE_CODE(Group.ABOUT, R.string.RevGramSourceCode, "github revgram"),
    BASED_ON_TG(Group.ABOUT, R.string.RevGramBasedOnTelegram, "github drklo gpl");

    val id = ordinal + 1
}

internal object RevGramSettingsCatalog {
    private val spaces = Regex("\\s+")
    private fun normalize(text: String) = text.lowercase().replace('ё', 'е')

    val groups = Item.entries.groupBy { it.group }

    fun search(query: String, label: (Int) -> String): Map<Section, List<Item>> {
        if (query.isBlank()) return emptyMap()
        val words = normalize(query.trim()).split(spaces)
        return Item.entries.filter { item ->
            val group = item.group
            val header = if (group.title == 0) "" else label(group.title)
            val text = normalize("${label(group.section.title)} $header ${label(item.title)} ${item.keywords}")
            words.all { it in text }
        }.groupBy { it.group.section }
    }
}
