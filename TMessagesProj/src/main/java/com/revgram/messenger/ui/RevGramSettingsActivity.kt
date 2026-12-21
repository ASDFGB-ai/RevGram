/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */

package com.revgram.messenger.ui

import android.content.Context
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.EditText
import com.revgram.messenger.RevGramAppIconManager
import com.revgram.messenger.RevGramConfig
import com.revgram.messenger.RevGramFonts
import com.revgram.messenger.ayu.RevGramAyuManager
import com.revgram.messenger.ayu.RevGramHistoryDb
import com.revgram.messenger.ayu.RevGramPrivacyClient
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.R
import org.telegram.messenger.SharedConfig
import org.telegram.messenger.browser.Browser
import org.telegram.ui.ActionBar.ActionBarMenuItem
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.RecyclerListView
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import org.telegram.ui.Components.UniversalFragment
import org.telegram.ui.SettingsActivity
import java.util.ArrayList

class RevGramSettingsActivity private constructor(
    private val section: Section?,
    private var highlight: Item?
) : UniversalFragment() {
    constructor() : this(null, null)

    private var query = ""
    private var pendingAuthCode: String? = null
    private var privacyStatusText: String? = null
    private var savedScrollIndex = -1
    private var savedScrollOffset = 0

    private var avatarPreview: RevGramChatListPreviewView? = null
    private var headerPreview: RevGramChatListPreviewView? = null
    private var foldersPreview: RevGramChatListPreviewView? = null
    private var fabStylePicker: RevGramFabStylePickerView? = null

    private var pendingAvatarRebuild: Runnable? = null
    private var pendingSectionRebuild: Runnable? = null
    private var pendingStickerRebuild: Runnable? = null
    private var md3Expanded = false

    private fun isMd3SubItem(item: Item?): Boolean = when (item) {
        Item.MD3_LOADERS,
        Item.MD3_SLIDERS,
        Item.MD3_SWITCHES,
        Item.MD3_CHAT_HEADER,
        Item.MD3_BOTTOM_BAR,
        Item.MD3_FAB,
        Item.MD3_PROFILE_BUTTONS,
        Item.MD3_PLAYER -> true
        else -> false
    }

    override fun useSimpleActionBar(): Boolean = true

    override fun createView(context: Context): View {
        setHasOwnBackground(true)
        if (isMd3SubItem(highlight)) {
            md3Expanded = true
        }
        when (section) {
            Section.INTERFACE -> {
                avatarPreview = RevGramChatListPreviewView(context, RevGramChatListPreviewView.Mode.AVATAR)
                headerPreview = RevGramChatListPreviewView(context, RevGramChatListPreviewView.Mode.HEADER)
                foldersPreview = RevGramChatListPreviewView(context, RevGramChatListPreviewView.Mode.FOLDERS)
            }
            Section.APPEARANCE -> {
                fabStylePicker = RevGramFabStylePickerView(context) {
                    listView?.adapter?.update(true)
                    parentLayout?.rebuildAllFragmentViews(false, false)
                }
            }
            else -> Unit
        }
        fragmentView = super.createView(context)
        listView.setSections()
        listView.setSectionsDrawBackground(true)
        if (section == null) setupSearch()
        if (savedScrollIndex >= 0) {
            val idx = savedScrollIndex
            val off = savedScrollOffset
            savedScrollIndex = -1
            val rv = listView
            rv.viewTreeObserver.addOnPreDrawListener(object : android.view.ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    rv.viewTreeObserver.removeOnPreDrawListener(this)
                    rv.layoutManager?.scrollToPositionWithOffset(idx, off)
                    return true
                }
            })
        }
        return fragmentView
    }

    private fun refreshPreviews() {
        avatarPreview?.refresh()
        headerPreview?.refresh()
        foldersPreview?.refresh()
        fabStylePicker?.invalidate()
    }

    private fun rebuildBackgroundOnly() {
        parentLayout?.rebuildAllFragmentViews(false, false)
    }

    private fun refreshInPlace() {
        refreshPreviews()
        listView?.adapter?.update(true)
        listView?.invalidateItemDecorations()
        listView?.invalidate()
        simpleActionBar?.invalidate()
        fragmentView?.invalidate()
        rebuildBackgroundOnly()
    }

    private fun refreshSectionsInPlace() {
        listView?.setSections()
        listView?.setSectionsDrawBackground(true)
        listView?.invalidateItemDecorations()
        listView?.adapter?.update(false)
        listView?.invalidate()
        rebuildBackgroundOnly()
    }

    private fun rebuildLive() {
        val rv = listView
        if (rv != null && rv.childCount > 0) {
            val first = rv.getChildAt(0)
            val pos = rv.getChildAdapterPosition(first)
            if (pos >= 0) {
                savedScrollIndex = pos
                savedScrollOffset = first.top - rv.paddingTop
            }
        }
        parentLayout?.rebuildAllFragmentViews(true, true)
    }

    override fun getListViewForSimpleGlass(): RecyclerListView = listView

    override fun isSupportEdgeToEdge(): Boolean = true

    override fun getTitle(): CharSequence = getString(section?.title ?: R.string.RevGramSettings)

    private fun setupSearch() {
        val hint = getString(R.string.RevGramSearch)
        val button = simpleActionBar.createMenu().addItem(0, R.drawable.outline_header_search)
        button.contentDescription = hint
        button.setIsSearchField(true)
        button.setSearchFieldHint(hint)
        button.setActionBarMenuItemSearchListener(object : ActionBarMenuItem.ActionBarMenuItemSearchListener() {
            override fun onTextChanged(editText: EditText) = updateQuery(editText.text.toString())
            override fun onSearchCollapse() = updateQuery("")
        })
        if (query.isNotEmpty()) {
            simpleActionBar.setSearchFieldText(query)
            simpleActionBar.openSearchField(false, false)
        }
    }

    private fun updateQuery(value: String) {
        if (query == value) return
        query = value
        listView.adapter.update(false)
        listView.layoutManager.scrollToPositionWithOffset(0, 0)
    }

    override fun onResume() {
        super.onResume()
        refreshPreviews()
        if (section == null) listView?.adapter?.update(false)
    }

    override fun onFragmentDestroy() {
        pendingAvatarRebuild?.let {
            AndroidUtilities.cancelRunOnUIThread(it)
            pendingAvatarRebuild = null
            parentLayout?.rebuildAllFragmentViews(false, false)
        }
        pendingSectionRebuild?.let {
            AndroidUtilities.cancelRunOnUIThread(it)
            pendingSectionRebuild = null
        }
        pendingStickerRebuild?.let {
            AndroidUtilities.cancelRunOnUIThread(it)
            pendingStickerRebuild = null
            parentLayout?.rebuildAllFragmentViews(false, false)
        }
        avatarPreview = null
        headerPreview = null
        foldersPreview = null
        fabStylePicker = null
        super.onFragmentDestroy()
    }

    override fun onTransitionAnimationEnd(isOpen: Boolean, backward: Boolean) {
        super.onTransitionAnimationEnd(isOpen, backward)
        if (!isOpen) return
        val target = highlight ?: return
        highlight = null
        val position = listView.findPositionByItemId(target.id)
        if (position >= 0) {
            listView.layoutManager.scrollToPositionWithOffset(position, AndroidUtilities.dp(84f))
            listView.highlightRow { position }
        }
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        when {
            section != null -> {
                for ((group, settings) in RevGramSettingsCatalog.groups) {
                    if (group.section != section) continue
                    if (group.title != 0) items.add(UItem.asHeader(getString(group.title)))
                    if (group == Group.CHAT_LIST) {
                        headerPreview?.let { items.add(UItem.asCustom(it)) }
                    } else if (group == Group.FOLDERS) {
                        foldersPreview?.let { items.add(UItem.asCustom(it)) }
                    }
                    for (item in settings) {
                        if (!md3Expanded && isMd3SubItem(item)) {
                            continue
                        }
                        items.add(settingRow(item))
                        if (item == Item.AVATAR_CORNERS) {
                            avatarPreview?.let { items.add(UItem.asCustom(it)) }
                        }
                    }
                    items.add(UItem.asShadow(if (group.note == 0) null else getString(group.note)))
                }
            }
            query.isBlank() -> {
                items.add(UItem.asHeader(getString(R.string.RevGramPersonalization)))
                items.add(sectionRow(Section.APPEARANCE))
                items.add(sectionRow(Section.INTERFACE))
                items.add(sectionRow(Section.CHATS))
                items.add(UItem.asShadow(null))
                items.add(UItem.asHeader(getString(R.string.RevGramData)))
                items.add(sectionRow(Section.GHOST))
                items.add(sectionRow(Section.HISTORY))
                items.add(sectionRow(Section.PRIVACY))
                items.add(UItem.asShadow(null))
                items.add(sectionRow(Section.ABOUT))
                items.add(UItem.asShadow(null))
            }
            else -> {
                val matches = RevGramSettingsCatalog.search(query) { getString(it) }
                for ((category, settings) in matches) {
                    items.add(UItem.asHeader(getString(category.title)))
                    settings.mapTo(items) { UItem.asButton(it.id, getString(it.title)) }
                    items.add(UItem.asShadow(null))
                }
                if (matches.isEmpty()) items.add(UItem.asCenterShadow(getString(R.string.RevGramNoResults)))
            }
        }
    }

    private fun sectionRow(category: Section): UItem {
        val subtitle = when (category) {
            Section.GHOST -> getString(if (RevGramConfig.ghostModeEnabled) R.string.RevGramGhostOn else R.string.RevGramGhostOff)
            Section.ABOUT -> "RevGram ${RevGramConfig.VERSION} · Telegram ${RevGramConfig.BASE_VERSION}"
            else -> getString(category.subtitle)
        }
        val value = when {
            category != Section.APPEARANCE -> null
            RevGramConfig.isRevGramOledActive() -> "OLED"
            RevGramConfig.isRevGramLightActive() -> "Light"
            else -> null
        }
        return SettingsActivity.SettingCell.Factory.of(
            category.id, 0xFF34343A.toInt(), 0xFF1A1A1E.toInt(), category.icon,
            getString(category.title), subtitle, value
        )
    }

    private fun settingRow(item: Item): UItem {
        val title = getString(item.title)
        fun check(value: Boolean) = UItem.asCheck(item.id, title).setChecked(value)
        fun checkSub(value: Boolean, sub: Int) = UItem.asButtonCheck(item.id, title, getString(sub)).setChecked(value)
        fun radio(selected: Boolean) = UItem.asRadio(item.id, title).setChecked(selected).onBind { view ->
            view.accessibilityDelegate = object : View.AccessibilityDelegate() {
                override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
                    super.onInitializeAccessibilityNodeInfo(host, info)
                    info.className = "android.widget.RadioButton"
                    info.isCheckable = true
                    info.isChecked = selected
                    info.text = title
                }
            }
        }
        return when (item) {
            Item.APPLY_OLED -> radio(RevGramConfig.isRevGramOledActive())
            Item.APPLY_LIGHT -> radio(RevGramConfig.isRevGramLightActive())
            Item.FAB_STYLE -> {
                val view = fabStylePicker ?: View(parentActivity)
                UItem.asCustom(item.id, view)
            }
            Item.USE_SYSTEM_FONTS -> check(RevGramConfig.useSystemFonts)
            Item.USE_SYSTEM_EMOJI -> check(SharedConfig.useSystemEmoji)
            Item.MD3_MASTER -> {
                val active = if (RevGramConfig.md3Enabled) {
                    (if (RevGramConfig.md3Loaders) 1 else 0) +
                        (if (RevGramConfig.md3Sliders) 1 else 0) +
                        (if (RevGramConfig.md3Switches) 1 else 0) +
                        (if (RevGramConfig.md3ChatHeader) 1 else 0) +
                        (if (RevGramConfig.md3BottomBar) 1 else 0) +
                        (if (RevGramConfig.squircleFab) 1 else 0) +
                        (if (RevGramConfig.md3ProfileButtons) 1 else 0) +
                        (if (RevGramConfig.md3Player) 1 else 0)
                } else 0
                UItem.asExpandableSwitch(item.id, title, "$active/8")
                    .setChecked(RevGramConfig.md3Enabled)
                    .setCollapsed(!md3Expanded)
                    .setClickCallback {
                        RevGramConfig.md3Enabled = !RevGramConfig.md3Enabled
                        refreshInPlace()
                    }
            }
            Item.MD3_LOADERS -> UItem.asRoundCheckbox(item.id, title).setChecked(RevGramConfig.md3Enabled && RevGramConfig.md3Loaders).setPad(1)
            Item.MD3_SLIDERS -> UItem.asRoundCheckbox(item.id, title).setChecked(RevGramConfig.md3Enabled && RevGramConfig.md3Sliders).setPad(1)
            Item.MD3_SWITCHES -> UItem.asRoundCheckbox(item.id, title).setChecked(RevGramConfig.md3Enabled && RevGramConfig.md3Switches).setPad(1)
            Item.MD3_CHAT_HEADER -> UItem.asRoundCheckbox(item.id, title).setChecked(RevGramConfig.md3Enabled && RevGramConfig.md3ChatHeader).setPad(1)
            Item.MD3_BOTTOM_BAR -> UItem.asRoundCheckbox(item.id, title).setChecked(RevGramConfig.md3Enabled && RevGramConfig.md3BottomBar).setPad(1)
            Item.MD3_FAB -> UItem.asRoundCheckbox(item.id, title).setChecked(RevGramConfig.md3Enabled && RevGramConfig.squircleFab).setPad(1)
            Item.MD3_PROFILE_BUTTONS -> UItem.asRoundCheckbox(item.id, title).setChecked(RevGramConfig.md3Enabled && RevGramConfig.md3ProfileButtons).setPad(1)
            Item.MD3_PLAYER -> UItem.asRoundCheckbox(item.id, title).setChecked(RevGramConfig.md3Enabled && RevGramConfig.md3Player).setPad(1)
            Item.PER_CHAT_THEMES -> check(RevGramConfig.perChatThemes)
            Item.SECTION_RADIUS -> UItem.asIntSlideView(
                0,
                0,
                RevGramConfig.sectionRadius,
                24,
                { value ->
                    when (value) {
                        0 -> getString(R.string.RevGramSectionRadiusOff)
                        24 -> getString(R.string.RevGramSectionRadiusMax)
                        else -> "$value dp"
                    }
                },
                { value -> onSectionRadiusChanged(value) }
            ).apply { id = item.id }
            Item.SEPARATE_HEADERS -> check(RevGramConfig.separateHeaders)
            Item.DIVIDER_TYPE -> UItem.asButton(item.id, title, currentDividerTypeLabel())
            Item.GLASS_STROKE -> UItem.asButton(item.id, title, currentGlassStrokeLabel())
            Item.GLASS_MESSAGE_MENU -> checkSub(RevGramConfig.glassMessageMenu, R.string.RevGramGlassMessageMenuInfo)
            Item.FORCE_BLUR -> check(RevGramConfig.forceBlur)
            Item.OBSIDIAN_BORDERS -> check(RevGramConfig.obsidianBorders)
            Item.UNBOUNDED_HEADERS -> check(RevGramConfig.unboundedHeaders)
            Item.MONO_COUNTERS -> check(RevGramConfig.monoCountersAndTime)
            Item.CUSTOM_FONT -> check(RevGramConfig.useRevGramFont)
            Item.PIXEL_BRAND -> check(RevGramConfig.usePixelBrand)
            Item.REVGRAM_ICONS -> check(RevGramConfig.useRevGramIcons)
            Item.ICON_MONO -> radio(RevGramConfig.appIconVariant == RevGramAppIconManager.ICON_MONO)
            Item.ICON_ICE -> radio(RevGramConfig.appIconVariant == RevGramAppIconManager.ICON_ICE)
            Item.ICON_PIXEL -> radio(RevGramConfig.appIconVariant == RevGramAppIconManager.ICON_PIXEL)
            Item.AVATAR_CORNERS -> UItem.asIntSlideView(
                0,
                0,
                RevGramConfig.avatarCorners,
                28,
                { value ->
                    when (value) {
                        0 -> getString(R.string.RevGramAvatarCornersSquare)
                        28 -> getString(R.string.RevGramAvatarCornersCircle)
                        else -> "$value dp"
                    }
                },
                { value -> onAvatarCornersChanged(value) }
            ).apply { id = item.id }
            Item.SINGLE_CORNER_RADIUS -> check(RevGramConfig.singleCornerRadius)
            Item.FORCE_SNOW -> checkSub(RevGramConfig.forceSnow, R.string.RevGramForceSnowInfo)
            Item.CENTER_TITLE -> check(RevGramConfig.centerActionBarTitle)
            Item.HIDE_STORIES -> check(RevGramConfig.hideStories)
            Item.HIDE_FAB -> check(RevGramConfig.hideFab)
            Item.HIDE_SEARCH_BAR -> check(RevGramConfig.hideSearchBar)
            Item.SHOW_SENDER_AVATARS -> check(RevGramConfig.showSenderAvatars)
            Item.CHAT_LIST_TITLE -> UItem.asButton(item.id, title, currentTitleModeLabel())
            Item.FOLDER_COUNTER_MODE -> UItem.asButton(item.id, title, currentFolderCounterLabel())
            Item.HIDE_ALL_CHATS -> check(RevGramConfig.hideAllChatsTab)
            Item.HIDE_PHONE -> check(RevGramConfig.hidePhoneNumber)
            Item.DISABLE_ROUNDING -> checkSub(RevGramConfig.disableNumberRounding, R.string.RevGramDisableRoundingInfo)
            Item.DOUBLE_TAP_IN -> UItem.asButton(item.id, title, doubleTapActionLabel(RevGramConfig.doubleTapIncoming))
            Item.DOUBLE_TAP_OUT -> UItem.asButton(item.id, title, doubleTapActionLabel(RevGramConfig.doubleTapOutgoing))
            Item.STICKER_SIZE -> UItem.asIntSlideView(
                0,
                50,
                RevGramConfig.stickerSize,
                100,
                { value -> "$value%" },
                { value -> onStickerSizeChanged(value) }
            ).apply { id = item.id }
            Item.HIDE_TIME_ON_STICKERS -> check(RevGramConfig.hideTimeOnStickers)
            Item.HIDE_KEYBOARD_ON_SCROLL -> check(RevGramConfig.hideKeyboardOnScroll)
            Item.HIDE_GIFT_BUTTON -> check(RevGramConfig.hideGiftButton)
            Item.SCREENSHOT_SHARE_PROMPT -> checkSub(RevGramConfig.screenshotSharePrompt, R.string.RevGramScreenshotSharePromptDesc)
            Item.HQ_PHOTO -> check(RevGramConfig.highQualityPhoto)
            Item.DISABLE_CAMERA -> check(RevGramConfig.disableCameraInAttach)
            Item.CONFIRM_CALLS -> check(RevGramConfig.confirmCalls)
            Item.DISABLE_PROXIMITY -> check(RevGramConfig.disableProximityEvents)
            Item.GHOST_MODE -> check(RevGramConfig.ghostModeEnabled)
            Item.GHOST_DONT_READ -> check(RevGramConfig.ghostDontReadMessages)
            Item.GHOST_DONT_CONTENT -> check(RevGramConfig.ghostDontReadContents)
            Item.GHOST_DONT_TYPING -> check(RevGramConfig.ghostDontSendTyping)
            Item.GHOST_DONT_ONLINE -> check(RevGramConfig.ghostDontSendOnline)
            Item.SAVE_DELETED -> check(RevGramConfig.saveDeletedMessages)
            Item.SAVE_EDITS -> check(RevGramConfig.saveEditHistory)
            Item.CLEAR_HISTORY -> UItem.asButton(item.id, R.drawable.msg_delete, title).red()
            Item.PRIVACY_NO_DEL -> check(RevGramConfig.privacyDisallowOthersSaveDeleted)
            Item.PRIVACY_NO_EDIT -> check(RevGramConfig.privacyDisallowOthersSaveEdits)
            Item.PRIVACY_SERVER -> {
                val status = privacyStatusText ?: if (RevGramConfig.privacyAuthToken.isNotBlank()) getString(R.string.RevGramLinked) else "revrp.org"
                UItem.asButton(item.id, R.drawable.msg_secret, title, status)
            }
            Item.SOURCE_CODE -> UItem.asButton(item.id, R.drawable.msg_link, title, RevGramConfig.VERSION)
            Item.BASED_ON_TG -> UItem.asButton(item.id, R.drawable.msg_info, title, RevGramConfig.BASE_VERSION)
        }
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        val setting = Item.entries.getOrNull(item.id - 1)
        if (section == null) {
            val category = setting?.group?.section ?: Section.entries.find { it.id == item.id } ?: return
            if (simpleActionBar.isSearchFieldVisible) AndroidUtilities.hideKeyboard(simpleActionBar.searchField)
            presentFragment(RevGramSettingsActivity(category, setting))
            return
        }
        if (setting == null || setting.group.section != section) return
        when (setting) {
            Item.FAB_STYLE -> Unit
            Item.USE_SYSTEM_FONTS -> {
                RevGramConfig.useSystemFonts = !RevGramConfig.useSystemFonts
                RevGramFonts.clearCache()
                AndroidUtilities.clearTypefaceCache()
                Theme.updateRevGramDialogTypefaces()
                Theme.applyChatTheme(true, false)
                rebuildLive()
            }
            Item.USE_SYSTEM_EMOJI -> {
                SharedConfig.setUseSystemEmoji(!SharedConfig.useSystemEmoji)
                rebuildLive()
            }
            Item.MD3_MASTER -> {
                md3Expanded = !md3Expanded
                listView.adapter.update(true)
            }
            Item.MD3_LOADERS -> {
                val next = !(RevGramConfig.md3Enabled && RevGramConfig.md3Loaders)
                RevGramConfig.md3Loaders = next
                if (next && !RevGramConfig.md3Enabled) RevGramConfig.md3Enabled = true
                refreshInPlace()
            }
            Item.MD3_SLIDERS -> {
                val next = !(RevGramConfig.md3Enabled && RevGramConfig.md3Sliders)
                RevGramConfig.md3Sliders = next
                if (next && !RevGramConfig.md3Enabled) RevGramConfig.md3Enabled = true
                refreshInPlace()
            }
            Item.MD3_SWITCHES -> {
                val next = !(RevGramConfig.md3Enabled && RevGramConfig.md3Switches)
                RevGramConfig.md3Switches = next
                if (next && !RevGramConfig.md3Enabled) RevGramConfig.md3Enabled = true
                refreshInPlace()
            }
            Item.MD3_CHAT_HEADER -> {
                val next = !(RevGramConfig.md3Enabled && RevGramConfig.md3ChatHeader)
                RevGramConfig.md3ChatHeader = next
                if (next && !RevGramConfig.md3Enabled) RevGramConfig.md3Enabled = true
                refreshInPlace()
            }
            Item.MD3_BOTTOM_BAR -> {
                val next = !(RevGramConfig.md3Enabled && RevGramConfig.md3BottomBar)
                RevGramConfig.md3BottomBar = next
                if (next && !RevGramConfig.md3Enabled) RevGramConfig.md3Enabled = true
                refreshInPlace()
            }
            Item.MD3_FAB -> {
                val next = !(RevGramConfig.md3Enabled && RevGramConfig.squircleFab)
                RevGramConfig.squircleFab = next
                if (next && !RevGramConfig.md3Enabled) RevGramConfig.md3Enabled = true
                refreshInPlace()
            }
            Item.MD3_PROFILE_BUTTONS -> {
                val next = !(RevGramConfig.md3Enabled && RevGramConfig.md3ProfileButtons)
                RevGramConfig.md3ProfileButtons = next
                if (next && !RevGramConfig.md3Enabled) RevGramConfig.md3Enabled = true
                refreshInPlace()
            }
            Item.MD3_PLAYER -> {
                val next = !(RevGramConfig.md3Enabled && RevGramConfig.md3Player)
                RevGramConfig.md3Player = next
                if (next && !RevGramConfig.md3Enabled) RevGramConfig.md3Enabled = true
                refreshInPlace()
            }
            Item.PER_CHAT_THEMES -> {
                RevGramConfig.perChatThemes = !RevGramConfig.perChatThemes
                listView.adapter.update(true)
            }
            Item.SECTION_RADIUS -> Unit
            Item.SEPARATE_HEADERS -> {
                RevGramConfig.separateHeaders = !RevGramConfig.separateHeaders
                refreshSectionsInPlace()
            }
            Item.DIVIDER_TYPE -> showDividerTypeDialog()
            Item.GLASS_STROKE -> showGlassStrokeDialog()
            Item.GLASS_MESSAGE_MENU -> {
                RevGramConfig.glassMessageMenu = !RevGramConfig.glassMessageMenu
                listView.adapter.update(true)
            }
            Item.FORCE_BLUR -> {
                RevGramConfig.forceBlur = !RevGramConfig.forceBlur
                refreshInPlace()
            }
            Item.OBSIDIAN_BORDERS -> {
                RevGramConfig.obsidianBorders = !RevGramConfig.obsidianBorders
                NotificationCenter.getGlobalInstance()
                    .postNotificationName(NotificationCenter.didSetNewTheme, Theme.isCurrentThemeNight())
                refreshInPlace()
            }
            Item.UNBOUNDED_HEADERS -> {
                RevGramConfig.unboundedHeaders = !RevGramConfig.unboundedHeaders
                refreshInPlace()
            }
            Item.MONO_COUNTERS -> {
                RevGramConfig.monoCountersAndTime = !RevGramConfig.monoCountersAndTime
                Theme.updateRevGramDialogTypefaces()
                refreshInPlace()
            }
            Item.CUSTOM_FONT -> {
                RevGramConfig.useRevGramFont = !RevGramConfig.useRevGramFont
                RevGramFonts.clearCache()
                AndroidUtilities.clearTypefaceCache()
                Theme.updateRevGramDialogTypefaces()
                Theme.applyChatTheme(true, false)
                rebuildLive()
            }
            Item.PIXEL_BRAND -> {
                RevGramConfig.usePixelBrand = !RevGramConfig.usePixelBrand
                refreshInPlace()
            }
            Item.REVGRAM_ICONS -> {
                RevGramConfig.useRevGramIcons = !RevGramConfig.useRevGramIcons
                refreshInPlace()
            }
            Item.APPLY_OLED -> {
                if (Theme.applyRevGramOledTheme()) {
                    Theme.applyCommonTheme()
                    Theme.applyDialogsTheme()
                    Theme.applyChatTheme(false, true)
                    NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewTheme, Theme.isCurrentThemeNight())
                    rebuildLive()
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.done, getString(R.string.RevGramThemeApplied)).show()
                }
            }
            Item.APPLY_LIGHT -> {
                if (Theme.applyRevGramLightTheme()) {
                    Theme.applyCommonTheme()
                    Theme.applyDialogsTheme()
                    Theme.applyChatTheme(false, true)
                    NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewTheme, Theme.isCurrentThemeNight())
                    rebuildLive()
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.done, getString(R.string.RevGramLightThemeApplied)).show()
                }
            }
            Item.ICON_MONO -> applyAppIcon(RevGramAppIconManager.ICON_MONO)
            Item.ICON_ICE -> applyAppIcon(RevGramAppIconManager.ICON_ICE)
            Item.ICON_PIXEL -> applyAppIcon(RevGramAppIconManager.ICON_PIXEL)
            Item.AVATAR_CORNERS -> Unit
            Item.SINGLE_CORNER_RADIUS -> {
                RevGramConfig.singleCornerRadius = !RevGramConfig.singleCornerRadius
                listView.adapter.update(true)
                parentLayout?.rebuildAllFragmentViews(false, false)
            }
            Item.FORCE_SNOW -> {
                RevGramConfig.forceSnow = !RevGramConfig.forceSnow
                refreshInPlace()
                parentLayout?.rebuildAllFragmentViews(false, false)
            }
            Item.CENTER_TITLE -> {
                RevGramConfig.centerActionBarTitle = !RevGramConfig.centerActionBarTitle
                refreshInPlace()
            }
            Item.HIDE_STORIES -> {
                RevGramConfig.hideStories = !RevGramConfig.hideStories
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.storiesUpdated)
                refreshInPlace()
            }
            Item.HIDE_FAB -> {
                RevGramConfig.hideFab = !RevGramConfig.hideFab
                refreshInPlace()
            }
            Item.HIDE_SEARCH_BAR -> {
                RevGramConfig.hideSearchBar = !RevGramConfig.hideSearchBar
                refreshInPlace()
            }
            Item.SHOW_SENDER_AVATARS -> {
                RevGramConfig.showSenderAvatars = !RevGramConfig.showSenderAvatars
                refreshInPlace()
            }
            Item.CHAT_LIST_TITLE -> showChatListTitleDialog()
            Item.FOLDER_COUNTER_MODE -> showFolderCounterDialog()
            Item.HIDE_ALL_CHATS -> {
                RevGramConfig.hideAllChatsTab = !RevGramConfig.hideAllChatsTab
                refreshInPlace()
            }
            Item.HIDE_PHONE -> {
                RevGramConfig.hidePhoneNumber = !RevGramConfig.hidePhoneNumber
                refreshInPlace()
            }
            Item.DISABLE_ROUNDING -> {
                RevGramConfig.disableNumberRounding = !RevGramConfig.disableNumberRounding
                listView.adapter.update(true)
            }
            Item.DOUBLE_TAP_IN -> showDoubleTapDialog(outgoing = false)
            Item.DOUBLE_TAP_OUT -> showDoubleTapDialog(outgoing = true)
            Item.STICKER_SIZE -> Unit
            Item.HIDE_TIME_ON_STICKERS -> {
                RevGramConfig.hideTimeOnStickers = !RevGramConfig.hideTimeOnStickers
                refreshInPlace()
            }
            Item.HIDE_KEYBOARD_ON_SCROLL -> {
                RevGramConfig.hideKeyboardOnScroll = !RevGramConfig.hideKeyboardOnScroll
                listView.adapter.update(true)
            }
            Item.HIDE_GIFT_BUTTON -> {
                RevGramConfig.hideGiftButton = !RevGramConfig.hideGiftButton
                refreshInPlace()
            }
            Item.SCREENSHOT_SHARE_PROMPT -> {
                RevGramConfig.screenshotSharePrompt = !RevGramConfig.screenshotSharePrompt
                listView.adapter.update(true)
            }
            Item.CONFIRM_CALLS -> {
                RevGramConfig.confirmCalls = !RevGramConfig.confirmCalls
                listView.adapter.update(true)
            }
            Item.DISABLE_CAMERA -> {
                RevGramConfig.disableCameraInAttach = !RevGramConfig.disableCameraInAttach
                listView.adapter.update(true)
            }
            Item.DISABLE_PROXIMITY -> {
                RevGramConfig.disableProximityEvents = !RevGramConfig.disableProximityEvents
                listView.adapter.update(true)
            }
            Item.HQ_PHOTO -> {
                RevGramConfig.highQualityPhoto = !RevGramConfig.highQualityPhoto
                listView.adapter.update(true)
            }
            Item.SAVE_DELETED -> {
                RevGramConfig.saveDeletedMessages = !RevGramConfig.saveDeletedMessages
                listView.adapter.update(true)
            }
            Item.SAVE_EDITS -> {
                RevGramConfig.saveEditHistory = !RevGramConfig.saveEditHistory
                listView.adapter.update(true)
            }
            Item.GHOST_MODE -> {
                RevGramConfig.ghostModeEnabled = !RevGramConfig.ghostModeEnabled
                if (RevGramConfig.isGhostDontSendOnline()) RevGramAyuManager.sendOfflineNow(currentAccount)
                listView.adapter.update(true)
            }
            Item.GHOST_DONT_READ -> {
                RevGramConfig.ghostDontReadMessages = !RevGramConfig.ghostDontReadMessages
                listView.adapter.update(true)
            }
            Item.GHOST_DONT_CONTENT -> {
                RevGramConfig.ghostDontReadContents = !RevGramConfig.ghostDontReadContents
                listView.adapter.update(true)
            }
            Item.GHOST_DONT_TYPING -> {
                RevGramConfig.ghostDontSendTyping = !RevGramConfig.ghostDontSendTyping
                listView.adapter.update(true)
            }
            Item.GHOST_DONT_ONLINE -> {
                RevGramConfig.ghostDontSendOnline = !RevGramConfig.ghostDontSendOnline
                if (RevGramConfig.isGhostDontSendOnline()) RevGramAyuManager.sendOfflineNow(currentAccount)
                listView.adapter.update(true)
            }
            Item.CLEAR_HISTORY -> confirmClearHistory()
            Item.PRIVACY_NO_DEL -> {
                val next = !RevGramConfig.privacyDisallowOthersSaveDeleted
                RevGramConfig.privacyDisallowOthersSaveDeleted = next
                listView.adapter.update(true)
                if (RevGramConfig.privacyAuthToken.isNotBlank()) {
                    RevGramPrivacyClient.pushSelfPrivacyFlags(next, RevGramConfig.privacyDisallowOthersSaveEdits) { ok, err ->
                        val msg = if (ok) getString(R.string.RevGramPrivacyLinked) else err
                        BulletinFactory.of(this).createSimpleBulletin(if (ok) R.raw.done else R.raw.info, msg).show()
                    }
                }
            }
            Item.PRIVACY_NO_EDIT -> {
                val next = !RevGramConfig.privacyDisallowOthersSaveEdits
                RevGramConfig.privacyDisallowOthersSaveEdits = next
                listView.adapter.update(true)
                if (RevGramConfig.privacyAuthToken.isNotBlank()) {
                    RevGramPrivacyClient.pushSelfPrivacyFlags(RevGramConfig.privacyDisallowOthersSaveDeleted, next) { ok, err ->
                        val msg = if (ok) getString(R.string.RevGramPrivacyLinked) else err
                        BulletinFactory.of(this).createSimpleBulletin(if (ok) R.raw.done else R.raw.info, msg).show()
                    }
                }
            }
            Item.PRIVACY_SERVER -> handlePrivacyServerClick()
            Item.SOURCE_CODE -> Browser.openUrl(parentActivity, RevGramConfig.GITHUB_URL)
            Item.BASED_ON_TG -> Browser.openUrl(parentActivity, RevGramConfig.UPSTREAM_URL)
        }
    }

    override fun onLongClick(item: UItem, view: View, position: Int, x: Float, y: Float): Boolean = false

    private fun onAvatarCornersChanged(value: Int) {
        if (RevGramConfig.avatarCorners == value) return
        RevGramConfig.avatarCorners = value
        avatarPreview?.refresh()
        pendingAvatarRebuild?.let { AndroidUtilities.cancelRunOnUIThread(it) }
        val task = Runnable {
            pendingAvatarRebuild = null
            parentLayout?.rebuildAllFragmentViews(false, false)
        }
        pendingAvatarRebuild = task
        AndroidUtilities.runOnUIThread(task, 250)
    }

    private fun onStickerSizeChanged(value: Int) {
        if (RevGramConfig.stickerSize == value) return
        RevGramConfig.stickerSize = value
        pendingStickerRebuild?.let { AndroidUtilities.cancelRunOnUIThread(it) }
        val task = Runnable {
            pendingStickerRebuild = null
            parentLayout?.rebuildAllFragmentViews(false, false)
        }
        pendingStickerRebuild = task
        AndroidUtilities.runOnUIThread(task, 250)
    }

    private fun doubleTapActionLabel(action: Int): String = when (action) {
        RevGramConfig.DOUBLE_TAP_NONE -> getString(R.string.RevGramDoubleTapNone)
        RevGramConfig.DOUBLE_TAP_REPLY -> getString(R.string.RevGramDoubleTapReply)
        RevGramConfig.DOUBLE_TAP_COPY -> getString(R.string.RevGramDoubleTapCopy)
        RevGramConfig.DOUBLE_TAP_FORWARD -> getString(R.string.RevGramDoubleTapForward)
        RevGramConfig.DOUBLE_TAP_EDIT -> getString(R.string.RevGramDoubleTapEdit)
        RevGramConfig.DOUBLE_TAP_DELETE -> getString(R.string.RevGramDoubleTapDelete)
        else -> getString(R.string.RevGramDoubleTapReaction)
    }

    private fun showDoubleTapDialog(outgoing: Boolean) {
        val context = parentActivity ?: return
        val actions = if (outgoing) {
            intArrayOf(
                RevGramConfig.DOUBLE_TAP_NONE,
                RevGramConfig.DOUBLE_TAP_REACTION,
                RevGramConfig.DOUBLE_TAP_REPLY,
                RevGramConfig.DOUBLE_TAP_COPY,
                RevGramConfig.DOUBLE_TAP_FORWARD,
                RevGramConfig.DOUBLE_TAP_EDIT,
                RevGramConfig.DOUBLE_TAP_DELETE
            )
        } else {
            intArrayOf(
                RevGramConfig.DOUBLE_TAP_NONE,
                RevGramConfig.DOUBLE_TAP_REACTION,
                RevGramConfig.DOUBLE_TAP_REPLY,
                RevGramConfig.DOUBLE_TAP_COPY,
                RevGramConfig.DOUBLE_TAP_FORWARD,
                RevGramConfig.DOUBLE_TAP_DELETE
            )
        }
        val labels = Array<CharSequence>(actions.size) { idx -> doubleTapActionLabel(actions[idx]) }
        val titleRes = if (outgoing) R.string.RevGramDoubleTapOutgoing else R.string.RevGramDoubleTapIncoming
        showDialog(
            AlertDialog.Builder(context, resourceProvider)
                .setTitle(getString(titleRes))
                .setItems(labels) { _, which ->
                    val chosen = actions[which]
                    if (outgoing) {
                        RevGramConfig.doubleTapOutgoing = chosen
                    } else {
                        RevGramConfig.doubleTapIncoming = chosen
                    }
                    listView.adapter.update(true)
                }
                .setNegativeButton(getString(R.string.Cancel), null)
                .create()
        )
    }

    private fun onSectionRadiusChanged(value: Int) {
        if (RevGramConfig.sectionRadius == value) return
        RevGramConfig.sectionRadius = value
        pendingSectionRebuild?.let { AndroidUtilities.cancelRunOnUIThread(it) }
        val task = Runnable {
            pendingSectionRebuild = null
            refreshSectionsInPlace()
        }
        pendingSectionRebuild = task
        AndroidUtilities.runOnUIThread(task, 180)
    }

    private fun currentDividerTypeLabel(): String = when (RevGramConfig.dividerType) {
        RevGramConfig.DIVIDER_FULL -> getString(R.string.RevGramDividerFull)
        RevGramConfig.DIVIDER_NONE -> getString(R.string.RevGramDividerNone)
        else -> getString(R.string.RevGramDividerLine)
    }

    private fun showDividerTypeDialog() {
        val context = parentActivity ?: return
        val options = arrayOf<CharSequence>(
            getString(R.string.RevGramDividerLine),
            getString(R.string.RevGramDividerFull),
            getString(R.string.RevGramDividerNone)
        )
        showDialog(
            AlertDialog.Builder(context, resourceProvider)
                .setTitle(getString(R.string.RevGramDividerType))
                .setItems(options) { _, which ->
                    if (RevGramConfig.dividerType != which) {
                        RevGramConfig.dividerType = which
                        Theme.applyCommonTheme()
                        NotificationCenter.getGlobalInstance()
                            .postNotificationName(NotificationCenter.didSetNewTheme, Theme.isCurrentThemeNight())
                        refreshInPlace()
                    }
                }
                .setNegativeButton(getString(R.string.Cancel), null)
                .create()
        )
    }

    private fun currentGlassStrokeLabel(): String = when (RevGramConfig.glassStrokeMode) {
        RevGramConfig.GLASS_STROKE_THIN -> getString(R.string.RevGramGlassStrokeThin)
        RevGramConfig.GLASS_STROKE_OFF -> getString(R.string.RevGramGlassStrokeOff)
        else -> getString(R.string.RevGramGlassStrokeHighlights)
    }

    private fun showGlassStrokeDialog() {
        val context = parentActivity ?: return
        val options = arrayOf<CharSequence>(
            getString(R.string.RevGramGlassStrokeHighlights),
            getString(R.string.RevGramGlassStrokeThin),
            getString(R.string.RevGramGlassStrokeOff)
        )
        showDialog(
            AlertDialog.Builder(context, resourceProvider)
                .setTitle(getString(R.string.RevGramGlassStroke))
                .setItems(options) { _, which ->
                    if (RevGramConfig.glassStrokeMode != which) {
                        RevGramConfig.glassStrokeMode = which
                        refreshInPlace()
                    }
                }
                .setNegativeButton(getString(R.string.Cancel), null)
                .create()
        )
    }

    private fun currentFolderCounterLabel(): String = when (RevGramConfig.folderCounterMode) {
        RevGramConfig.FOLDER_COUNTER_UNMUTED -> getString(R.string.RevGramFolderCounterUnmuted)
        RevGramConfig.FOLDER_COUNTER_OFF -> getString(R.string.RevGramFolderCounterOff)
        else -> getString(R.string.RevGramFolderCounterAll)
    }

    private fun showFolderCounterDialog() {
        val context = parentActivity ?: return
        val options = arrayOf<CharSequence>(
            getString(R.string.RevGramFolderCounterAll),
            getString(R.string.RevGramFolderCounterUnmuted),
            getString(R.string.RevGramFolderCounterOff)
        )
        showDialog(
            AlertDialog.Builder(context, resourceProvider)
                .setTitle(getString(R.string.RevGramFolderCounterMode))
                .setItems(options) { _, which ->
                    if (RevGramConfig.folderCounterMode != which) {
                        RevGramConfig.folderCounterMode = which
                        foldersPreview?.refresh()
                        listView.adapter.update(true)
                        parentLayout?.rebuildAllFragmentViews(false, false)
                    }
                }
                .setNegativeButton(getString(R.string.Cancel), null)
                .create()
        )
    }

    private fun currentTitleModeLabel(): String = when (RevGramConfig.chatListTitleMode) {
        RevGramConfig.TITLE_MODE_TELEGRAM -> getString(R.string.RevGramTitleModeTelegram)
        RevGramConfig.TITLE_MODE_FIRST_NAME -> getString(R.string.RevGramTitleModeFirstName)
        RevGramConfig.TITLE_MODE_USERNAME -> getString(R.string.RevGramTitleModeUsername)
        RevGramConfig.TITLE_MODE_HIDDEN -> getString(R.string.RevGramTitleModeHidden)
        else -> getString(R.string.RevGramTitleModeRevGram)
    }

    private fun showChatListTitleDialog() {
        val context = parentActivity ?: return
        val options = arrayOf<CharSequence>(
            getString(R.string.RevGramTitleModeRevGram),
            getString(R.string.RevGramTitleModeTelegram),
            getString(R.string.RevGramTitleModeFirstName),
            getString(R.string.RevGramTitleModeUsername),
            getString(R.string.RevGramTitleModeHidden)
        )
        showDialog(
            AlertDialog.Builder(context, resourceProvider)
                .setTitle(getString(R.string.RevGramChatListTitle))
                .setItems(options) { _, which ->
                    if (RevGramConfig.chatListTitleMode != which) {
                        RevGramConfig.chatListTitleMode = which
                        refreshInPlace()
                    }
                }
                .setNegativeButton(getString(R.string.Cancel), null)
                .create()
        )
    }

    private fun confirmClearHistory() {
        val context = parentActivity ?: return
        showDialog(
            AlertDialog.Builder(context, resourceProvider)
                .setTitle(getString(R.string.RevGramClearHistory))
                .setMessage(getString(R.string.RevGramClearConfirm))
                .setNegativeButton(getString(R.string.Cancel), null)
                .setPositiveButton(getString(R.string.Delete)) { _, _ ->
                    RevGramHistoryDb.clearAll { success ->
                        if (!isFinished) {
                            val text = if (success) R.string.RevGramHistoryCleared else R.string.ErrorOccurred
                            BulletinFactory.of(this).createSimpleBulletin(if (success) R.raw.done else R.raw.info, getString(text)).show()
                        }
                    }
                }.create()
        )
    }

    private fun applyAppIcon(variant: String) {
        if (variant == RevGramConfig.appIconVariant) return
        RevGramAppIconManager.setIcon(variant, parentActivity)
        listView.adapter.update(true)
        BulletinFactory.of(this).createSimpleBulletin(R.raw.done, getString(R.string.RevGramIconChanged)).show()
    }

    private fun handlePrivacyServerClick() {
        val code = pendingAuthCode
        if (!code.isNullOrBlank()) {
            RevGramPrivacyClient.pollBotAuth(code) { poll ->
                if (poll.ok && poll.status == "verified" && poll.token.isNotBlank()) {
                    pendingAuthCode = null
                    RevGramConfig.privacyAuthToken = poll.token
                    privacyStatusText = getString(R.string.RevGramLinked)
                    listView.adapter.update(true)
                    RevGramPrivacyClient.pushSelfPrivacyFlags(
                        RevGramConfig.privacyDisallowOthersSaveDeleted,
                        RevGramConfig.privacyDisallowOthersSaveEdits
                    )
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.done, getString(R.string.RevGramPrivacyLinked)).show()
                } else {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, poll.error.ifBlank { "status: ${poll.status}" }).show()
                }
            }
            return
        }

        privacyStatusText = "..."
        listView.adapter.update(true)
        RevGramPrivacyClient.checkServerHealth { health ->
            if (!health.ok) {
                privacyStatusText = getString(R.string.RevGramServerOffline)
                listView.adapter.update(true)
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, health.error).show()
                return@checkServerHealth
            }
            if (!health.botConfigured) {
                privacyStatusText = getString(R.string.RevGramServerOnline)
                listView.adapter.update(true)
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.RevGramPrivacyBotNotReady)).show()
                return@checkServerHealth
            }
            RevGramPrivacyClient.startBotAuth { start ->
                if (start.ok && start.deepLink.isNotBlank()) {
                    pendingAuthCode = start.code
                    privacyStatusText = getString(R.string.RevGramVerify)
                    listView.adapter.update(true)
                    Browser.openUrl(parentActivity, start.deepLink)
                } else {
                    privacyStatusText = getString(R.string.RevGramServerOnline)
                    listView.adapter.update(true)
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, start.error.ifBlank { getString(R.string.RevGramPrivacyBotNotReady) }).show()
                }
            }
        }
    }
}
