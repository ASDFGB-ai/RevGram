/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */

package com.revgram.messenger.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.collection.LongSparseArray
import androidx.core.content.FileProvider
import com.revgram.messenger.RevGramConfig
import org.telegram.messenger.AccountInstance
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.messenger.ChatMessageSharedResources
import org.telegram.messenger.ChatObject
import org.telegram.messenger.LocaleController
import org.telegram.messenger.MessageObject
import org.telegram.messenger.MessagesController
import org.telegram.messenger.R
import org.telegram.messenger.SendMessagesHelper
import org.telegram.messenger.Utilities
import org.telegram.tgnet.TLRPC
import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.ActionBar.BottomSheet
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Cells.ChatActionCell
import org.telegram.ui.Cells.ChatMessageCell
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.ItemOptions
import org.telegram.ui.Components.LayoutHelper
import org.telegram.ui.Components.ShareAlert
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Clean-room "Share beautifully" BottomSheet using real [ChatMessageCell] and
 * [ChatActionCell] instances over Swatch 0 = RevGram theme (`RevGram OLED` / `RevGram Light`)
 * and Swatches 1..N = real Telegram chat themes. Shares strictly inside Telegram via [ShareAlert]
 * with Photo / Document / Sticker modes, clipboard copy, gallery save, and preview toggles.
 */
class RevGramMessageImageSheet private constructor(
    private val fragment: BaseFragment,
    messages: List<MessageObject>,
    private val currentChat: TLRPC.Chat?,
    private val currentUser: TLRPC.User?,
    resourcesProvider: Theme.ResourcesProvider?,
    private val fromScreenshot: Boolean
) : BottomSheet(fragment.parentActivity, false, resourcesProvider) {

    private val allMessages: List<MessageObject> = messages
        .filter { it.messageOwner != null && !it.isSponsored && it.messageOwner.action == null }
        .sortedWith(compareBy<MessageObject> { it.messageOwner.date }.thenBy { it.id })
        .takeLast(10)

    private val msgAccount: Int = allMessages.firstOrNull()?.currentAccount ?: fragment.currentAccount
    private val sharedResources = ChatMessageSharedResources(context)

    private var selectedThemeIndex = RevGramConfig.shareImageThemeIndex
    private var isDarkPreview = when (RevGramConfig.shareImageDarkMode) {
        0 -> false
        1 -> true
        else -> Theme.isCurrentThemeDark()
    }
    private var showWatermark = RevGramConfig.shareImageShowWatermark
    private var showAuthors = RevGramConfig.shareImageShowAuthors
    private var showTime = RevGramConfig.shareImageShowTime
    private val busyExporting = AtomicBoolean(false)

    private val accentBlue = Color.parseColor("#3390EC")
    private val themeProvider = RevGramShareThemeProvider(context, msgAccount, isDarkPreview)

    private val previewToggleButton: ImageView
    private val previewCard: FrameLayout
    private val exportContainer: WallpaperLinearLayout
    private val messagesHost: LinearLayout
    private val watermarkPill: LinearLayout
    private val watermarkLogo: ImageView
    private val watermarkText: TextView
    private val swatchRow: LinearLayout
    private val swatchViews = ArrayList<SwatchView>()
    private val shareButton: TextView

    private val readOnlyDelegate = object : ChatMessageCell.ChatMessageCellDelegate {
        override fun canPerformActions(): Boolean = false
    }

    init {
        setApplyBottomPadding(false)
        setApplyTopPadding(false)
        val sheetBg = Theme.getColor(Theme.key_dialogBackground, resourcesProvider).let {
            if (Theme.isCurrentThemeDark()) Color.parseColor("#181A20") else it
        }
        fixNavigationBar(sheetBg)
        setBackgroundColor(sheetBg)

        val isSheetDark = Theme.isCurrentThemeDark()
        val headerTextColor = if (isSheetDark) Color.WHITE else Color.parseColor("#0F172A")
        val headerSubColor = if (isSheetDark) Color.parseColor("#8D96A5") else Color.parseColor("#64748B")
        val circleBtnBg = if (isSheetDark) Color.parseColor("#2A2E38") else Color.parseColor("#E8EDF4")

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12f), dp(10f), dp(12f), dp(18f))
            background = GradientDrawable().apply {
                setColor(sheetBg)
                cornerRadii = floatArrayOf(
                    dp(22f).toFloat(), dp(22f).toFloat(),
                    dp(22f).toFloat(), dp(22f).toFloat(),
                    0f, 0f, 0f, 0f
                )
            }
        }

        // 1. Header bar: Close (left), Title + count (center), Sun/Moon toggle (right)
        val headerRow = FrameLayout(context).apply {
            minimumHeight = dp(52f)
        }
        val closeBtn = createCircleIconButton(R.drawable.msg_close, circleBtnBg, headerTextColor) {
            dismiss()
        }
        headerRow.addView(closeBtn, LayoutHelper.createFrame(36, 36f, Gravity.START or Gravity.CENTER_VERTICAL, 2f, 0f, 0f, 0f))

        val titleStack = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val titleView = TextView(context).apply {
            text = LocaleController.getString(R.string.RevGramShareBeautifully)
            setTextColor(headerTextColor)
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17f)
            typeface = AndroidUtilities.bold()
            gravity = Gravity.CENTER
        }
        val subtitleView = TextView(context).apply {
            text = LocaleController.formatPluralString("messages", allMessages.size)
            setTextColor(headerSubColor)
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f)
            gravity = Gravity.CENTER
        }
        titleStack.addView(titleView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT))
        titleStack.addView(subtitleView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0f, 1f, 0f, 0f))
        headerRow.addView(titleStack, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT.toFloat(), Gravity.CENTER, 48f, 0f, 48f, 0f))

        previewToggleButton = createCircleIconButton(
            if (isDarkPreview) R.drawable.menu_day_mode_24 else R.drawable.menu_night_mode_24,
            circleBtnBg,
            headerTextColor
        ) {
            isDarkPreview = !isDarkPreview
            RevGramConfig.shareImageDarkMode = if (isDarkPreview) 1 else 0
            updateThemeToggleIcon()
            refreshSwatches()
            applyPreviewThemeAndRebuild()
        }
        headerRow.addView(previewToggleButton, LayoutHelper.createFrame(36, 36f, Gravity.END or Gravity.CENTER_VERTICAL, 0f, 0f, 2f, 0f))
        root.addView(headerRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 10f))

        // 2. Rounded preview viewport hosting scrollable full-height exportContainer
        val maxPreviewHeight = (AndroidUtilities.displaySize.y * 0.54f).toInt().coerceAtLeast(dp(260f))
        previewCard = FrameLayout(context).apply {
            background = GradientDrawable().apply {
                setColor(if (isDarkPreview) Color.parseColor("#0A0C10") else Color.parseColor("#EAEEF4"))
                cornerRadius = dp(22f).toFloat()
            }
            clipToOutline = true
        }

        val previewScroll = object : ScrollView(context) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                val maxHSpec = MeasureSpec.makeMeasureSpec(maxPreviewHeight, MeasureSpec.AT_MOST)
                super.onMeasure(widthMeasureSpec, maxHSpec)
            }
        }.apply {
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        }

        exportContainer = WallpaperLinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4f), dp(10f), dp(4f), dp(14f))
            setOnClickListener { showOptionsMenu(shareButton) }
        }

        messagesHost = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }
        exportContainer.addView(messagesHost, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT))

        // Watermark pill at bottom of preview
        watermarkPill = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12f), dp(5f), dp(14f), dp(5f))
        }
        watermarkLogo = ImageView(context).apply {
            setImageResource(R.drawable.revgram_splash_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        watermarkText = TextView(context).apply {
            text = "RevGram"
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            typeface = AndroidUtilities.bold()
        }
        watermarkPill.addView(watermarkLogo, LayoutHelper.createLinear(18, 18, 0f, 0f, 6f, 0f))
        watermarkPill.addView(watermarkText, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT))
        exportContainer.addView(
            watermarkPill,
            LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 10, 0, 0)
        )

        previewScroll.addView(exportContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT.toFloat()))
        previewCard.addView(previewScroll, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT.toFloat()))
        root.addView(previewCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 14f))

        // 3. Circular theme swatch row (Swatch 0 = RevGram, 1..N = real Telegram chat themes)
        val swatchScroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            clipToPadding = false
            setPadding(dp(2f), 0, dp(2f), 0)
        }
        swatchRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        swatchScroll.addView(swatchRow)
        root.addView(swatchScroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 14f))

        // 4. Full-width Share button: tap opens Telegram ShareAlert; long-press opens options menu
        shareButton = TextView(context).apply {
            text = LocaleController.getString(R.string.RevGramImageShare)
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f)
            typeface = AndroidUtilities.bold()
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(accentBlue)
                cornerRadius = dp(25f).toFloat()
            }
            setOnClickListener { openTelegramSharePicker(SEND_MODE_PHOTO) }
            setOnLongClickListener {
                showOptionsMenu(this)
                true
            }
        }
        root.addView(shareButton, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 50))

        setCustomView(root)

        rebuildSwatches()
        applyPreviewThemeAndRebuild()

        // Preload doodle pattern SVG asynchronously and re-apply once decoded.
        RevGramShareThemeProvider.preloadPatternAsync {
            if (!isDismissed) {
                themeProvider.apply(selectedThemeIndex, isDarkPreview, exportContainer) { loaded ->
                    if (!isDismissed) {
                        exportContainer.wallpaperDrawable = loaded
                        exportContainer.invalidate()
                    }
                }
                exportContainer.wallpaperDrawable = themeProvider.backgroundDrawable
                exportContainer.invalidate()
            }
        }

        // Fetch real Telegram chat themes from server if needed.
        themeProvider.requestTelegramThemesAsync {
            AndroidUtilities.runOnUIThread {
                if (!isDismissed) {
                    val restored = RevGramConfig.shareImageThemeIndex.coerceIn(0, themeProvider.entries.lastIndex)
                    selectedThemeIndex = restored
                    rebuildSwatches()
                    if (selectedThemeIndex != themeProvider.getSelectedIndex()) {
                        applyPreviewThemeAndRebuild()
                    }
                }
            }
        }
    }

    private fun createCircleIconButton(resId: Int, bgColor: Int, iconColor: Int, onClick: () -> Unit): ImageView =
        ImageView(context).apply {
            setImageResource(resId)
            scaleType = ImageView.ScaleType.CENTER
            colorFilter = PorterDuffColorFilter(iconColor, PorterDuff.Mode.SRC_IN)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(bgColor)
            }
            setOnClickListener { onClick() }
        }

    private fun updateThemeToggleIcon() {
        previewToggleButton.setImageResource(
            if (isDarkPreview) R.drawable.menu_day_mode_24 else R.drawable.menu_night_mode_24
        )
    }

    private fun rebuildSwatches() {
        swatchRow.removeAllViews()
        swatchViews.clear()
        val list = themeProvider.entries
        list.forEachIndexed { idx, _ ->
            val sw = SwatchView(context, accentBlue, isRevGram = idx == 0).apply {
                isSelectedSwatch = idx == selectedThemeIndex
                isDarkMode = isDarkPreview
                swatchDrawable = themeProvider.makeSwatchDrawable(idx, isDarkPreview)
                setOnClickListener {
                    if (selectedThemeIndex != idx) {
                        selectedThemeIndex = idx
                        RevGramConfig.shareImageThemeIndex = idx
                        refreshSwatches()
                        applyPreviewThemeAndRebuild()
                    }
                }
            }
            swatchViews.add(sw)
            swatchRow.addView(
                sw,
                LayoutHelper.createLinear(50, 50, 0f, 0f, if (idx < list.lastIndex) 10f else 0f, 0f)
            )
        }
    }

    private fun refreshSwatches() {
        swatchViews.forEachIndexed { idx, sw ->
            sw.isSelectedSwatch = idx == selectedThemeIndex
            sw.isDarkMode = isDarkPreview
            sw.swatchDrawable = themeProvider.makeSwatchDrawable(idx, isDarkPreview)
            sw.invalidate()
        }
    }

    private fun updateWatermarkStyle() {
        watermarkPill.visibility = if (showWatermark) View.VISIBLE else View.GONE
        val pillBg = if (isDarkPreview) Color.parseColor("#B01C2029") else Color.parseColor("#D9F8FAFC")
        val fg = if (isDarkPreview) Color.WHITE else Color.parseColor("#0F172A")
        watermarkPill.background = GradientDrawable().apply {
            setColor(pillBg)
            cornerRadius = dp(18f).toFloat()
        }
        watermarkLogo.colorFilter = PorterDuffColorFilter(fg, PorterDuff.Mode.SRC_IN)
        watermarkText.setTextColor(fg)
        watermarkPill.alpha = 1f
    }

    private fun applyPreviewThemeAndRebuild() {
        themeProvider.apply(selectedThemeIndex, isDarkPreview, exportContainer) { loaded ->
            if (!isDismissed) {
                exportContainer.wallpaperDrawable = loaded
                exportContainer.invalidate()
            }
        }
        exportContainer.wallpaperDrawable = themeProvider.backgroundDrawable
        exportContainer.invalidate()
        previewCard.background = GradientDrawable().apply {
            setColor(if (isDarkPreview) Color.parseColor("#0A0C10") else Color.parseColor("#EAEEF4"))
            cornerRadius = dp(22f).toFloat()
        }
        updateWatermarkStyle()

        messagesHost.removeAllViews()
        var prevDayKey = -1
        for (i in allMessages.indices) {
            val msg = allMessages[i]
            val dayKey = calendarDayKey(msg.messageOwner.date)
            if (showTime && (i == 0 || dayKey != prevDayKey)) {
                val dateCell = ChatActionCell(context, false, themeProvider)
                messagesHost.addView(
                    dateCell,
                    LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 4f, 0f, 4f)
                )
                dateCell.setCustomDate(msg.messageOwner.date, false, false)
            }
            prevDayKey = dayKey

            val prev = allMessages.getOrNull(i - 1)
            val next = allMessages.getOrNull(i + 1)
            val topNear = prev != null && sameGroup(prev, msg)
            val bottomNear = next != null && sameGroup(msg, next)

            val cell = ChatMessageCell(context, msgAccount, false, sharedResources, themeProvider).apply {
                isChat = showAuthors
                revGramHideAuthor = !showAuthors
                revGramHideTime = !showTime
                setDelegate(readOnlyDelegate)
            }
            // Add to parent before setMessageObject so attached state applies content immediately on rebuilds.
            messagesHost.addView(cell, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT))
            cell.setMessageObject(msg, null, bottomNear, topNear, false)
        }
        exportContainer.requestLayout()
        exportContainer.invalidate()
    }

    private fun showOptionsMenu(anchor: View) {
        val opts = ItemOptions.makeOptions(container, resourcesProvider, anchor, true)
        val sendAsSub = opts.makeSwipeback()
        sendAsSub.add(R.drawable.ic_ab_back, LocaleController.getString(R.string.Back)) {
            opts.closeSwipeback()
        }
        sendAsSub.addGap()
        sendAsSub.add(R.drawable.msg_gallery, LocaleController.getString(R.string.RevGramSendAsPhoto)) {
            opts.dismiss()
            openTelegramSharePicker(SEND_MODE_PHOTO)
        }
        sendAsSub.add(R.drawable.msg_filehq, LocaleController.getString(R.string.RevGramSendAsDocument)) {
            opts.dismiss()
            openTelegramSharePicker(SEND_MODE_DOCUMENT)
        }
        sendAsSub.add(R.drawable.msg_sticker, LocaleController.getString(R.string.RevGramSendAsSticker)) {
            opts.dismiss()
            openTelegramSharePicker(SEND_MODE_STICKER)
        }

        opts.add(R.drawable.msg_send, LocaleController.getString(R.string.RevGramSendAs)) {
            opts.openSwipeback(sendAsSub)
        }
        opts.add(R.drawable.msg_gallery, LocaleController.getString(R.string.RevGramCopyPhoto)) {
            copyPhotoToClipboard()
        }
        opts.add(R.drawable.msg_download, LocaleController.getString(R.string.RevGramSaveToGallery)) {
            exportAndSave()
        }
        opts.addGap()
        opts.addChecked(showWatermark, R.drawable.msg_send, LocaleController.getString(R.string.RevGramWatermark)) {
            showWatermark = !showWatermark
            RevGramConfig.shareImageShowWatermark = showWatermark
            updateWatermarkStyle()
        }
        opts.addChecked(showAuthors, R.drawable.msg_contacts, LocaleController.getString(R.string.RevGramShowAuthors)) {
            showAuthors = !showAuthors
            RevGramConfig.shareImageShowAuthors = showAuthors
            applyPreviewThemeAndRebuild()
        }
        opts.addChecked(showTime, R.drawable.msg_recent, LocaleController.getString(R.string.RevGramShowTime)) {
            showTime = !showTime
            RevGramConfig.shareImageShowTime = showTime
            applyPreviewThemeAndRebuild()
        }
        opts.setGravity(Gravity.CENTER_HORIZONTAL)
        opts.show()
    }

    private fun sameGroup(a: MessageObject, b: MessageObject): Boolean {
        if (calendarDayKey(a.messageOwner.date) != calendarDayKey(b.messageOwner.date)) return false
        if (a.isOutOwner != b.isOutOwner) return false
        if (a.fromChatId != b.fromChatId) return false
        return kotlin.math.abs(b.messageOwner.date - a.messageOwner.date) < 300
    }

    private fun calendarDayKey(unixSeconds: Int): Int {
        val cal = Calendar.getInstance()
        cal.timeInMillis = unixSeconds.toLong() * 1000L
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    private fun captureExportBitmap(): Bitmap? {
        val w = exportContainer.width
        val h = exportContainer.height
        if (w <= 0 || h <= 0) return null
        return try {
            val scale = (1080f / w.toFloat()).coerceIn(1f, 2f)
            val outW = (w * scale).toInt().coerceAtLeast(1)
            val outH = (h * scale).toInt().coerceIn(1, 4096)
            val bmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            // Full-bleed rectangular export so apps without alpha support never show black corners.
            canvas.scale(scale, scale)
            exportContainer.draw(canvas)
            bmp
        } catch (_: Throwable) {
            null
        }
    }

    private fun openTelegramSharePicker(mode: Int) {
        if (!busyExporting.compareAndSet(false, true)) return
        val bmp = captureExportBitmap()
        if (bmp == null) {
            busyExporting.set(false)
            showErrorBulletin()
            return
        }
        val appContext = context.applicationContext
        Utilities.globalQueue.postRunnable {
            val outFile = writeExportFile(appContext, bmp, asSticker = mode == SEND_MODE_STICKER)
            AndroidUtilities.runOnUIThread {
                busyExporting.set(false)
                val activity = fragment.parentActivity
                if (outFile == null || activity == null || activity.isFinishing) {
                    showErrorBulletin()
                    return@runOnUIThread
                }
                val shareAlert = object : ShareAlert(activity, null, null, false, null, false, resourcesProvider) {
                    override fun onSend(
                        dids: LongSparseArray<TLRPC.Dialog>,
                        count: Int,
                        topic: TLRPC.TL_forumTopic?,
                        showToast: Boolean
                    ) {
                        val accountInstance = AccountInstance.getInstance(msgAccount)
                        val mc = MessagesController.getInstance(msgAccount)
                        for (i in 0 until dids.size()) {
                            val dialogId = dids.keyAt(i)
                            val replyTopMsg = if (topic != null && !mc.isMonoForum(dialogId)) {
                                MessageObject(msgAccount, topic.topicStartMessage, false, false)
                            } else {
                                null
                            }
                            when (mode) {
                                SEND_MODE_PHOTO -> SendMessagesHelper.prepareSendingPhoto(
                                    accountInstance,
                                    outFile.absolutePath,
                                    null,
                                    dialogId,
                                    null,
                                    replyTopMsg,
                                    null,
                                    null,
                                    null,
                                    null,
                                    null,
                                    0,
                                    null,
                                    true,
                                    0,
                                    0,
                                    null
                                )
                                SEND_MODE_DOCUMENT -> SendMessagesHelper.prepareSendingDocument(
                                    accountInstance,
                                    outFile.absolutePath,
                                    outFile.absolutePath,
                                    null,
                                    null,
                                    "image/png",
                                    dialogId,
                                    null,
                                    replyTopMsg,
                                    null,
                                    null,
                                    null,
                                    true,
                                    0,
                                    null,
                                    null,
                                    false
                                )
                                SEND_MODE_STICKER -> SendMessagesHelper.prepareSendingDocument(
                                    accountInstance,
                                    outFile.absolutePath,
                                    outFile.absolutePath,
                                    null,
                                    null,
                                    "image/webp",
                                    dialogId,
                                    null,
                                    replyTopMsg,
                                    null,
                                    null,
                                    null,
                                    true,
                                    0,
                                    null,
                                    null,
                                    false
                                )
                            }
                        }
                        this@RevGramMessageImageSheet.dismiss()
                        if (showToast && BulletinFactory.canShowBulletin(fragment)) {
                            BulletinFactory.of(fragment)
                                .createSimpleBulletin(R.raw.forward, LocaleController.getString(R.string.RevGramImageSent))
                                .show()
                        }
                    }
                }
                shareAlert.show()
            }
        }
    }

    private fun copyPhotoToClipboard() {
        if (!busyExporting.compareAndSet(false, true)) return
        val bmp = captureExportBitmap()
        if (bmp == null) {
            busyExporting.set(false)
            showErrorBulletin()
            return
        }
        val appContext = context.applicationContext
        Utilities.globalQueue.postRunnable {
            val file = writeExportFile(appContext, bmp, asSticker = false)
            AndroidUtilities.runOnUIThread {
                busyExporting.set(false)
                if (file == null) {
                    showErrorBulletin()
                    return@runOnUIThread
                }
                try {
                    val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.provider", file)
                    val cm = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newUri(appContext.contentResolver, "RevGram", uri))
                    if (BulletinFactory.canShowBulletin(fragment)) {
                        BulletinFactory.of(fragment)
                            .createSimpleBulletin(R.raw.ic_save_to_gallery, LocaleController.getString(R.string.RevGramPhotoCopied))
                            .show()
                    }
                } catch (_: Throwable) {
                    showErrorBulletin()
                }
            }
        }
    }

    private fun writeExportFile(appContext: Context, source: Bitmap, asSticker: Boolean): File? {
        var scaled: Bitmap? = null
        return try {
            // MUST live under filesDir/cache/ to match res/xml/provider_paths.xml (<files-path name="cache" path="/cache/"/>)
            val dir = File(appContext.filesDir, "cache/revgram_share")
            if (!dir.exists()) dir.mkdirs()
            pruneOldFiles(dir, keepNewest = 6)

            val bitmapToWrite = if (asSticker) {
                val maxSide = 512f
                val ratio = minOf(maxSide / source.width, maxSide / source.height, 1f)
                val sw = (source.width * ratio).toInt().coerceAtLeast(1)
                val sh = (source.height * ratio).toInt().coerceAtLeast(1)
                if (sw != source.width || sh != source.height) {
                    Bitmap.createScaledBitmap(source, sw, sh, true).also { scaled = it }
                } else {
                    source
                }
            } else {
                source
            }

            val ext = if (asSticker) "webp" else "png"
            val file = File(dir, "RevGram_${System.currentTimeMillis()}.$ext")
            val format = if (asSticker) {
                if (Build.VERSION.SDK_INT >= 30) {
                    Bitmap.CompressFormat.WEBP_LOSSLESS
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }
            } else {
                Bitmap.CompressFormat.PNG
            }
            val ok = FileOutputStream(file).use { out ->
                bitmapToWrite.compress(format, if (asSticker) 95 else 100, out)
            }
            if (ok && file.exists()) file else null
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { scaled?.let { if (!it.isRecycled && it !== source) it.recycle() } }
            runCatching { if (!source.isRecycled) source.recycle() }
        }
    }

    private fun exportAndSave() {
        if (!busyExporting.compareAndSet(false, true)) return
        val bmp = captureExportBitmap()
        if (bmp == null) {
            busyExporting.set(false)
            showErrorBulletin()
            return
        }
        val appContext = context.applicationContext
        Utilities.globalQueue.postRunnable {
            val saved = try {
                writeToGallery(appContext, bmp)
            } finally {
                runCatching { if (!bmp.isRecycled) bmp.recycle() }
            }
            AndroidUtilities.runOnUIThread {
                busyExporting.set(false)
                if (saved) {
                    dismiss()
                    if (BulletinFactory.canShowBulletin(fragment)) {
                        BulletinFactory.of(fragment)
                            .createSimpleBulletin(
                                R.raw.ic_save_to_gallery,
                                LocaleController.getString(R.string.RevGramImageSavedToGallery)
                            )
                            .show()
                    }
                } else {
                    showErrorBulletin()
                }
            }
        }
    }

    private fun writeToGallery(appContext: Context, bitmap: Bitmap): Boolean {
        val fileName = "RevGram_${System.currentTimeMillis()}.png"
        return try {
            if (Build.VERSION.SDK_INT >= 29) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/RevGram")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = appContext.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
                val ok = resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: false
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                ok
            } else {
                @Suppress("DEPRECATION")
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "RevGram")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, fileName)
                val ok = FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                if (ok) {
                    MediaScannerConnection.scanFile(appContext, arrayOf(file.absolutePath), arrayOf("image/png"), null)
                }
                ok
            }
        } catch (_: Throwable) {
            false
        }
    }

    private fun pruneOldFiles(dir: File, keepNewest: Int) {
        val files = dir.listFiles()?.sortedByDescending { it.lastModified() } ?: return
        if (files.size <= keepNewest) return
        files.drop(keepNewest).forEach { runCatching { it.delete() } }
    }

    private fun showErrorBulletin() {
        if (BulletinFactory.canShowBulletin(fragment)) {
            BulletinFactory.of(fragment)
                .createSimpleBulletin(R.raw.info, LocaleController.getString(R.string.ErrorOccurred))
                .show()
        }
    }

    private class WallpaperLinearLayout(context: Context) : LinearLayout(context) {
        var wallpaperDrawable: Drawable? = null
            set(value) {
                field = value
                invalidate()
            }

        init {
            setWillNotDraw(false)
        }

        override fun onDraw(canvas: Canvas) {
            wallpaperDrawable?.let { d ->
                // Draw directly without setting View.background so MotionBackgroundDrawable's
                // 1280px intrinsic pattern height never forces tall empty space on 1-2 messages.
                d.setBounds(0, 0, width, height)
                d.draw(canvas)
            }
            super.onDraw(canvas)
        }
    }

    private class SwatchView(
        context: Context,
        private val ringColor: Int,
        private val isRevGram: Boolean
    ) : View(context) {
        var isSelectedSwatch: Boolean = false
        var isDarkMode: Boolean = Theme.isCurrentThemeDark()
        var swatchDrawable: Drawable? = null

        private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(2.5f).toFloat()
            color = ringColor
        }
        private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1f).toFloat()
            color = Color.parseColor("#2EFFFFFF")
        }
        private val revLogo: Drawable? = if (isRevGram) {
            context.getDrawable(R.drawable.revgram_splash_logo)?.mutate()
        } else {
            null
        }
        private val clipPath = Path()
        private val circleRect = RectF()

        override fun onDraw(canvas: Canvas) {
            val w = width.toFloat()
            val h = height.toFloat()
            val cx = w / 2f
            val cy = h / 2f
            val outerR = minOf(w, h) / 2f - dp(2f)
            val innerR = if (isSelectedSwatch) outerR - dp(4.5f) else outerR - dp(1f)

            if (isSelectedSwatch) {
                canvas.drawCircle(cx, cy, outerR, ringPaint)
            }

            val d = swatchDrawable
            if (d != null) {
                circleRect.set(cx - innerR, cy - innerR, cx + innerR, cy + innerR)
                clipPath.reset()
                clipPath.addOval(circleRect, Path.Direction.CW)
                canvas.save()
                canvas.clipPath(clipPath)
                d.setBounds(
                    (cx - innerR).toInt(),
                    (cy - innerR).toInt(),
                    (cx + innerR).toInt(),
                    (cy + innerR).toInt()
                )
                d.draw(canvas)
                canvas.restore()
            }

            if (isRevGram && revLogo != null) {
                val logoHalf = (innerR * 0.48f).toInt()
                revLogo.colorFilter = PorterDuffColorFilter(
                    if (isDarkMode) Color.WHITE else Color.parseColor("#0F172A"),
                    PorterDuff.Mode.SRC_IN
                )
                revLogo.setBounds(
                    cx.toInt() - logoHalf,
                    cy.toInt() - logoHalf,
                    cx.toInt() + logoHalf,
                    cy.toInt() + logoHalf
                )
                revLogo.draw(canvas)
            }

            if (!isSelectedSwatch) {
                canvas.drawCircle(cx, cy, innerR, borderPaint)
            }
        }
    }

    companion object {
        private const val SEND_MODE_PHOTO = 0
        private const val SEND_MODE_DOCUMENT = 1
        private const val SEND_MODE_STICKER = 2

        @JvmStatic
        fun show(
            fragment: BaseFragment,
            messages: List<MessageObject>,
            currentChat: TLRPC.Chat?,
            currentUser: TLRPC.User?,
            resourcesProvider: Theme.ResourcesProvider?,
            fromScreenshot: Boolean
        ) {
            val activity = fragment.parentActivity ?: return
            if (activity.isFinishing) return
            val valid = messages.filter { it.messageOwner != null && !it.isSponsored && it.messageOwner.action == null }
            if (valid.isEmpty()) return
            val sheet = RevGramMessageImageSheet(fragment, valid, currentChat, currentUser, resourcesProvider, fromScreenshot)
            fragment.showDialog(sheet)
        }
    }
}
