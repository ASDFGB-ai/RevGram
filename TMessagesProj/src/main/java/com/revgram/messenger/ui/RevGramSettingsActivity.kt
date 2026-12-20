/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */

package com.revgram.messenger.ui

import android.content.Context
import android.view.View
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
import org.telegram.messenger.browser.Browser
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.RecyclerListView
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import org.telegram.ui.Components.UniversalFragment
import java.util.ArrayList

class RevGramSettingsActivity : UniversalFragment() {

    private enum class Item {
        OBSIDIAN_BORDERS,
        UNBOUNDED_HEADERS,
        MONO_COUNTERS,
        CUSTOM_FONT,
        PIXEL_BRAND,
        REVGRAM_ICONS,
        APPLY_OLED,
        APPLY_LIGHT,
        ICON_MONO,
        ICON_ICE,
        ICON_PIXEL,
        SAVE_DELETED,
        SAVE_EDITS,
        GHOST_MODE,
        GHOST_DONT_READ,
        GHOST_DONT_CONTENT,
        GHOST_DONT_TYPING,
        GHOST_DONT_ONLINE,
        CLEAR_HISTORY,
        PRIVACY_NO_DEL,
        PRIVACY_NO_EDIT,
        PRIVACY_SERVER,
        HIDE_STORIES,
        HIDE_PHONE,
        DISABLE_ROUNDING,
        CENTER_TITLE,
        CONFIRM_CALLS,
        DISABLE_CAMERA,
        DISABLE_PROXIMITY,
        HQ_PHOTO,
        SOURCE_CODE,
        BASED_ON_TG;

        val id: Int = ordinal + 1
    }

    private var pendingAuthCode: String? = null
    private var privacyStatusText: String? = null
    private var savedScrollIndex = -1
    private var savedScrollOffset = 0

    override fun useSimpleActionBar(): Boolean = true

    override fun createView(context: Context): View {
        setHasOwnBackground(true)
        fragmentView = super.createView(context)
        listView.setSections()
        listView.setSectionsDrawBackground(true)
        if (savedScrollIndex >= 0) {
            val idx = savedScrollIndex
            val off = savedScrollOffset
            savedScrollIndex = -1
            listView.post {
                listView?.layoutManager?.scrollToPositionWithOffset(idx, off)
            }
        }
        return fragmentView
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

    override fun getTitle(): CharSequence = getString(R.string.RevGramSettings)

    private fun check(item: Item, text: Int, checked: Boolean): UItem =
        UItem.asCheck(item.id, getString(text)).setChecked(checked)

    private fun button(item: Item, icon: Int, text: Int, value: String? = null): UItem =
        if (value != null) UItem.asButton(item.id, icon, getString(text), value)
        else UItem.asButton(item.id, icon, getString(text))

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.RevGramAppearanceSection)))
        items.add(check(Item.OBSIDIAN_BORDERS, R.string.RevGramObsidianBorders, RevGramConfig.obsidianBorders))
        items.add(check(Item.UNBOUNDED_HEADERS, R.string.RevGramUnboundedHeaders, RevGramConfig.unboundedHeaders))
        items.add(check(Item.MONO_COUNTERS, R.string.RevGramMonoCounters, RevGramConfig.monoCountersAndTime))
        items.add(check(Item.CUSTOM_FONT, R.string.RevGramUseCustomFont, RevGramConfig.useRevGramFont))
        items.add(check(Item.PIXEL_BRAND, R.string.RevGramPixelBrand, RevGramConfig.usePixelBrand))
        items.add(check(Item.REVGRAM_ICONS, R.string.RevGramUseRevGramIcons, RevGramConfig.useRevGramIcons))
        items.add(button(Item.APPLY_OLED, R.drawable.msg_theme, R.string.RevGramApplyOledTheme))
        items.add(button(Item.APPLY_LIGHT, R.drawable.msg_theme, R.string.RevGramApplyLightTheme))
        items.add(UItem.asShadow(getString(R.string.RevGramRestartNotice)))

        items.add(UItem.asHeader(getString(R.string.RevGramAppIconSection)))
        val curIcon = RevGramConfig.appIconVariant
        items.add(check(Item.ICON_MONO, R.string.RevGramIconMono, curIcon == RevGramAppIconManager.ICON_MONO))
        items.add(check(Item.ICON_ICE, R.string.RevGramIconIce, curIcon == RevGramAppIconManager.ICON_ICE))
        items.add(check(Item.ICON_PIXEL, R.string.RevGramIconPixel, curIcon == RevGramAppIconManager.ICON_PIXEL))
        items.add(UItem.asShadow(null))

        items.add(UItem.asHeader(getString(R.string.RevGramAyuSection)))
        items.add(check(Item.SAVE_DELETED, R.string.RevGramSaveDeleted, RevGramConfig.saveDeletedMessages))
        items.add(check(Item.SAVE_EDITS, R.string.RevGramSaveEdits, RevGramConfig.saveEditHistory))
        items.add(check(Item.GHOST_MODE, R.string.RevGramGhostMode, RevGramConfig.ghostModeEnabled))
        if (RevGramConfig.ghostModeEnabled) {
            items.add(check(Item.GHOST_DONT_READ, R.string.RevGramGhostDontRead, RevGramConfig.ghostDontReadMessages))
            items.add(check(Item.GHOST_DONT_CONTENT, R.string.RevGramGhostDontReadContents, RevGramConfig.ghostDontReadContents))
            items.add(check(Item.GHOST_DONT_TYPING, R.string.RevGramGhostDontTyping, RevGramConfig.ghostDontSendTyping))
            items.add(check(Item.GHOST_DONT_ONLINE, R.string.RevGramGhostDontOnline, RevGramConfig.ghostDontSendOnline))
        }
        items.add(button(Item.CLEAR_HISTORY, R.drawable.msg_delete, R.string.RevGramClearHistory))
        items.add(UItem.asShadow(null))

        items.add(UItem.asHeader(getString(R.string.RevGramPrivacySection)))
        items.add(check(Item.PRIVACY_NO_DEL, R.string.RevGramDisallowSaveDeleted, RevGramConfig.privacyDisallowOthersSaveDeleted))
        items.add(check(Item.PRIVACY_NO_EDIT, R.string.RevGramDisallowSaveEdits, RevGramConfig.privacyDisallowOthersSaveEdits))
        val statusVal = privacyStatusText ?: if (RevGramConfig.privacyAuthToken.isNotBlank()) "linked" else "revrp.org"
        items.add(button(Item.PRIVACY_SERVER, R.drawable.msg_secret, R.string.RevGramPrivacyLinkAccount, statusVal))
        items.add(UItem.asShadow(null))

        items.add(UItem.asHeader(getString(R.string.RevGramTweaksSection)))
        items.add(check(Item.HIDE_STORIES, R.string.RevGramHideStories, RevGramConfig.hideStories))
        items.add(check(Item.HIDE_PHONE, R.string.RevGramHidePhone, RevGramConfig.hidePhoneNumber))
        items.add(check(Item.DISABLE_ROUNDING, R.string.RevGramDisableRounding, RevGramConfig.disableNumberRounding))
        items.add(check(Item.CENTER_TITLE, R.string.RevGramCenterTitle, RevGramConfig.centerActionBarTitle))
        items.add(check(Item.CONFIRM_CALLS, R.string.RevGramConfirmCalls, RevGramConfig.confirmCalls))
        items.add(check(Item.DISABLE_CAMERA, R.string.RevGramDisableCamera, RevGramConfig.disableCameraInAttach))
        items.add(check(Item.DISABLE_PROXIMITY, R.string.RevGramDisableProximity, RevGramConfig.disableProximityEvents))
        items.add(check(Item.HQ_PHOTO, R.string.RevGramHighQualityPhoto, RevGramConfig.highQualityPhoto))
        items.add(UItem.asShadow(null))

        items.add(UItem.asHeader(getString(R.string.RevGramAboutSection)))
        items.add(button(Item.SOURCE_CODE, R.drawable.msg_link, R.string.RevGramSourceCode, "RevGram ${RevGramConfig.VERSION}"))
        items.add(button(Item.BASED_ON_TG, R.drawable.msg_info, R.string.RevGramBasedOnTelegram, "13.4.6 · GPLv2+"))
        items.add(UItem.asShadow(getString(R.string.RevGramBasedOnTelegramInfo)))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > Item.entries.size) return
        when (Item.entries[item.id - 1]) {
            Item.OBSIDIAN_BORDERS -> {
                RevGramConfig.obsidianBorders = !RevGramConfig.obsidianBorders
                NotificationCenter.getGlobalInstance()
                    .postNotificationName(NotificationCenter.didSetNewTheme, Theme.isCurrentThemeNight())
                rebuildLive()
            }
            Item.UNBOUNDED_HEADERS -> {
                RevGramConfig.unboundedHeaders = !RevGramConfig.unboundedHeaders
                rebuildLive()
            }
            Item.MONO_COUNTERS -> {
                RevGramConfig.monoCountersAndTime = !RevGramConfig.monoCountersAndTime
                Theme.updateRevGramDialogTypefaces()
                rebuildLive()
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
                rebuildLive()
            }
            Item.REVGRAM_ICONS -> {
                RevGramConfig.useRevGramIcons = !RevGramConfig.useRevGramIcons
                rebuildLive()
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
            Item.CLEAR_HISTORY -> {
                RevGramHistoryDb.clearAll {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.done, getString(R.string.RevGramHistoryCleared)).show()
                }
            }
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
            Item.HIDE_STORIES -> {
                RevGramConfig.hideStories = !RevGramConfig.hideStories
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.storiesUpdated)
                rebuildLive()
            }
            Item.HIDE_PHONE -> {
                RevGramConfig.hidePhoneNumber = !RevGramConfig.hidePhoneNumber
                rebuildLive()
            }
            Item.DISABLE_ROUNDING -> {
                RevGramConfig.disableNumberRounding = !RevGramConfig.disableNumberRounding
                listView.adapter.update(true)
            }
            Item.CENTER_TITLE -> {
                RevGramConfig.centerActionBarTitle = !RevGramConfig.centerActionBarTitle
                rebuildLive()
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
            Item.SOURCE_CODE -> Browser.openUrl(parentActivity, RevGramConfig.GITHUB_URL)
            Item.BASED_ON_TG -> Browser.openUrl(parentActivity, RevGramConfig.UPSTREAM_URL)
        }
    }

    override fun onLongClick(item: UItem, view: View, position: Int, x: Float, y: Float): Boolean = false

    private fun applyAppIcon(variant: String) {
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
                    privacyStatusText = "linked"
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
                privacyStatusText = "offline"
                listView.adapter.update(true)
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, health.error).show()
                return@checkServerHealth
            }
            if (!health.botConfigured) {
                privacyStatusText = "online"
                listView.adapter.update(true)
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.RevGramPrivacyBotNotReady)).show()
                return@checkServerHealth
            }
            RevGramPrivacyClient.startBotAuth { start ->
                if (start.ok && start.deepLink.isNotBlank()) {
                    pendingAuthCode = start.code
                    privacyStatusText = "verify"
                    listView.adapter.update(true)
                    Browser.openUrl(parentActivity, start.deepLink)
                } else {
                    privacyStatusText = "online"
                    listView.adapter.update(true)
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, start.error.ifBlank { getString(R.string.RevGramPrivacyBotNotReady) }).show()
                }
            }
        }
    }
}
