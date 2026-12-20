/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */
package com.revgram.messenger.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import android.view.View
import androidx.core.graphics.ColorUtils
import com.revgram.messenger.RevGramConfig
import com.revgram.messenger.RevGramFonts
import com.revgram.messenger.RevGramPalette
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.UserConfig
import org.telegram.messenger.UserObject
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.SnowflakesEffect

/**
 * Compact live preview widgets matching the 3 visual cards in RevGram settings:
 * - AVATAR: single chat row skeleton reflecting avatar corner radius live
 * - HEADER: chat list header reflecting title mode, centering, and live snow effect
 * - FOLDERS: horizontal pill strip reflecting "All Chats" visibility & counter mode
 */
class RevGramChatListPreviewView(
    context: Context,
    private val mode: Mode = Mode.HEADER
) : View(context) {

    enum class Mode { AVATAR, HEADER, FOLDERS }

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = AndroidUtilities.dpf2(1f)
    }
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = AndroidUtilities.dpf2(19f)
    }
    private val tabPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = AndroidUtilities.dpf2(13.5f)
        typeface = AndroidUtilities.bold()
    }
    private val badgeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = AndroidUtilities.dpf2(11f)
        typeface = AndroidUtilities.bold()
        textAlign = Paint.Align.CENTER
    }

    private val cardRect = RectF()
    private val tempRect = RectF()
    private val clipPath = android.graphics.Path()
    private var snowflakes: SnowflakesEffect? = null

    private val tabAll = "Все чаты"
    private val tabPersonal = "Личные"
    private val tabChannels = "Каналы"

    fun refresh() {
        if (mode == Mode.HEADER) {
            if (RevGramConfig.forceSnow && snowflakes == null) {
                snowflakes = SnowflakesEffect(0)
            } else if (!RevGramConfig.forceSnow) {
                snowflakes = null
            }
        }
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val hDp = when (mode) {
            Mode.AVATAR -> 92f
            Mode.HEADER -> 76f
            Mode.FOLDERS -> 64f
        }
        setMeasuredDimension(w, AndroidUtilities.dp(hDp))
    }

    private fun resolveTitle(): String {
        val titleMode = RevGramConfig.chatListTitleMode
        val me = UserConfig.getInstance(UserConfig.selectedAccount).currentUser
        return when (titleMode) {
            RevGramConfig.TITLE_MODE_TELEGRAM -> "Telegram"
            RevGramConfig.TITLE_MODE_FIRST_NAME ->
                me?.first_name?.takeIf { it.isNotEmpty() } ?: RevGramConfig.APP_NAME
            RevGramConfig.TITLE_MODE_USERNAME -> {
                val uname = me?.let { UserObject.getPublicUsername(it) }
                if (!TextUtils.isEmpty(uname)) "@$uname"
                else me?.first_name?.takeIf { it.isNotEmpty() } ?: RevGramConfig.APP_NAME
            }
            RevGramConfig.TITLE_MODE_HIDDEN -> ""
            else -> RevGramConfig.APP_NAME
        }
    }

    private fun resolveHeaderTypeface(): Typeface {
        val titleMode = RevGramConfig.chatListTitleMode
        return when {
            titleMode == RevGramConfig.TITLE_MODE_REVGRAM && RevGramConfig.usePixelBrand ->
                RevGramFonts.dotGothic16() ?: AndroidUtilities.bold()
            RevGramConfig.unboundedHeaders ->
                RevGramFonts.unboundedSemiBold() ?: AndroidUtilities.bold()
            else -> AndroidUtilities.bold()
        }
    }

    override fun onDraw(canvas: Canvas) {
        val isDark = Theme.isCurrentThemeDark()
        val cardFill = if (isDark) 0xFF17171B.toInt() else 0xFFEFF1F5.toInt()
        val borderColor = if (isDark) RevGramPalette.BORDER else RevGramPalette.LIGHT_BORDER
        val textMain = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText)
        val textSub = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText)
        val accent = Theme.getColor(Theme.key_featuredStickers_addButton)
        val accentInk = Theme.getColor(Theme.key_chats_actionIcon)

        val padH = AndroidUtilities.dpf2(16f)
        val padV = AndroidUtilities.dpf2(8f)
        cardRect.set(padH, padV, width - padH, height - padV)
        val r = AndroidUtilities.dpf2(16f)

        bgPaint.color = cardFill
        canvas.drawRoundRect(cardRect, r, r, bgPaint)

        strokePaint.color = borderColor
        val hs = strokePaint.strokeWidth * 0.5f
        tempRect.set(cardRect.left + hs, cardRect.top + hs, cardRect.right - hs, cardRect.bottom - hs)
        canvas.drawRoundRect(tempRect, r - hs, r - hs, strokePaint)

        when (mode) {
            Mode.AVATAR -> drawAvatarPreview(canvas, isDark, cardFill, accent)
            Mode.HEADER -> drawHeaderPreview(canvas, r, textMain)
            Mode.FOLDERS -> drawFoldersPreview(canvas, isDark, textMain, textSub, accent, accentInk)
        }
    }

    private fun drawAvatarPreview(canvas: Canvas, isDark: Boolean, cardFill: Int, accent: Int) {
        val avatarSize = AndroidUtilities.dpf2(52f)
        val avatarLeft = cardRect.left + AndroidUtilities.dpf2(16f)
        val avatarTop = (height - avatarSize) * 0.5f
        val avatarRadius = (RevGramConfig.avatarCorners.toFloat() / 28f) * (avatarSize * 0.5f)

        barPaint.color = if (isDark) 0xFF424249.toInt() else 0xFFCCD2DC.toInt()
        tempRect.set(avatarLeft, avatarTop, avatarLeft + avatarSize, avatarTop + avatarSize)
        canvas.drawRoundRect(tempRect, avatarRadius, avatarRadius, barPaint)

        // Online status dot at bottom-right of avatar
        val dotR = AndroidUtilities.dpf2(5.5f)
        val cx = avatarLeft + avatarSize - AndroidUtilities.dpf2(5f)
        val cy = avatarTop + avatarSize - AndroidUtilities.dpf2(5f)
        dotPaint.color = cardFill
        canvas.drawCircle(cx, cy, dotR + AndroidUtilities.dpf2(2f), dotPaint)
        dotPaint.color = accent
        canvas.drawCircle(cx, cy, dotR, dotPaint)

        // Skeleton text bars
        val barL = avatarLeft + avatarSize + AndroidUtilities.dpf2(14f)
        val barR = cardRect.right - AndroidUtilities.dpf2(18f)
        val barH = AndroidUtilities.dpf2(6f)
        val barRadius = barH * 0.5f
        barPaint.color = if (isDark) 0xFF4A4A52.toInt() else 0xFFB8C0CC.toInt()
        tempRect.set(barL, avatarTop + AndroidUtilities.dpf2(6f), barL + (barR - barL) * 0.52f, avatarTop + AndroidUtilities.dpf2(6f) + barH)
        canvas.drawRoundRect(tempRect, barRadius, barRadius, barPaint)

        // Time bar on right
        barPaint.color = if (isDark) 0xFF34343B.toInt() else 0xFFCFD5DF.toInt()
        tempRect.set(barR - AndroidUtilities.dpf2(34f), avatarTop + AndroidUtilities.dpf2(6f), barR, avatarTop + AndroidUtilities.dpf2(6f) + barH)
        canvas.drawRoundRect(tempRect, barRadius, barRadius, barPaint)

        // Second & third message bars
        tempRect.set(barL, avatarTop + AndroidUtilities.dpf2(23f), barL + (barR - barL) * 0.78f, avatarTop + AndroidUtilities.dpf2(23f) + barH)
        canvas.drawRoundRect(tempRect, barRadius, barRadius, barPaint)
        tempRect.set(barL, avatarTop + AndroidUtilities.dpf2(38f), barL + (barR - barL) * 0.58f, avatarTop + AndroidUtilities.dpf2(38f) + barH)
        canvas.drawRoundRect(tempRect, barRadius, barRadius, barPaint)
    }

    private fun drawHeaderPreview(canvas: Canvas, radius: Float, textMain: Int) {
        if (RevGramConfig.forceSnow) {
            if (snowflakes == null) {
                snowflakes = SnowflakesEffect(0)
            }
            canvas.save()
            clipPath.rewind()
            clipPath.addRoundRect(cardRect, radius, radius, android.graphics.Path.Direction.CW)
            canvas.clipPath(clipPath)
            snowflakes?.onDraw(this, canvas)
            canvas.restore()
        }

        val title = resolveTitle()
        titlePaint.color = textMain
        titlePaint.typeface = resolveHeaderTypeface()
        if (title.isNotEmpty()) {
            val tw = titlePaint.measureText(title)
            val tx = if (RevGramConfig.centerActionBarTitle) {
                (cardRect.left + cardRect.right - tw) * 0.5f
            } else {
                cardRect.left + AndroidUtilities.dpf2(20f)
            }
            val ty = cardRect.centerY() - (titlePaint.descent() + titlePaint.ascent()) * 0.5f
            canvas.drawText(title, tx, ty, titlePaint)
        }

        // Three-dot menu icon on right
        dotPaint.color = ColorUtils.setAlphaComponent(textMain, 200)
        val dx = cardRect.right - AndroidUtilities.dpf2(22f)
        val dy = cardRect.centerY()
        val dr = AndroidUtilities.dpf2(1.8f)
        val gap = AndroidUtilities.dpf2(5.5f)
        canvas.drawCircle(dx, dy - gap, dr, dotPaint)
        canvas.drawCircle(dx, dy, dr, dotPaint)
        canvas.drawCircle(dx, dy + gap, dr, dotPaint)
    }

    private fun drawFoldersPreview(
        canvas: Canvas,
        isDark: Boolean,
        textMain: Int,
        textSub: Int,
        accent: Int,
        accentInk: Int
    ) {
        val counterMode = RevGramConfig.folderCounterMode
        val hideAll = RevGramConfig.hideAllChatsTab

        val countAll = when (counterMode) {
            RevGramConfig.FOLDER_COUNTER_UNMUTED -> 7
            RevGramConfig.FOLDER_COUNTER_OFF -> 0
            else -> 29
        }
        val countPersonal = when (counterMode) {
            RevGramConfig.FOLDER_COUNTER_UNMUTED -> 4
            RevGramConfig.FOLDER_COUNTER_OFF -> 0
            else -> 14
        }
        val countChannels = when (counterMode) {
            RevGramConfig.FOLDER_COUNTER_UNMUTED -> 2
            RevGramConfig.FOLDER_COUNTER_OFF -> 0
            else -> 12
        }

        var x = cardRect.left + AndroidUtilities.dpf2(12f)
        val cy = cardRect.centerY()

        if (!hideAll) {
            x = drawFolderPill(canvas, tabAll, countAll, x, cy, true, isDark, textMain, textSub, accent, accentInk)
        }
        x = drawFolderPill(canvas, tabPersonal, countPersonal, x, cy, hideAll, isDark, textMain, textSub, accent, accentInk)
        drawFolderPill(canvas, tabChannels, countChannels, x, cy, false, isDark, textMain, textSub, accent, accentInk)
    }

    private fun drawFolderPill(
        canvas: Canvas,
        label: String,
        count: Int,
        startX: Float,
        centerY: Float,
        selected: Boolean,
        isDark: Boolean,
        textMain: Int,
        textSub: Int,
        accent: Int,
        accentInk: Int
    ): Float {
        val labelW = tabPaint.measureText(label)
        val badgeH = AndroidUtilities.dpf2(18f)
        val badgeText = if (count > 0) count.toString() else ""
        val badgeW = if (count > 0) maxOf(badgeH, badgeTextPaint.measureText(badgeText) + AndroidUtilities.dpf2(10f)) else 0f
        val innerGap = if (count > 0) AndroidUtilities.dpf2(6f) else 0f
        val padH = if (selected) AndroidUtilities.dpf2(12f) else AndroidUtilities.dpf2(6f)
        val pillH = AndroidUtilities.dpf2(30f)
        val pillW = padH + labelW + innerGap + badgeW + padH

        if (startX + pillW > cardRect.right - AndroidUtilities.dpf2(6f)) return startX

        if (selected) {
            pillPaint.color = ColorUtils.setAlphaComponent(accent, if (isDark) 52 else 36)
            tempRect.set(startX, centerY - pillH * 0.5f, startX + pillW, centerY + pillH * 0.5f)
            canvas.drawRoundRect(tempRect, pillH * 0.5f, pillH * 0.5f, pillPaint)
        }

        tabPaint.color = if (selected) accent else textSub
        val textY = centerY - (tabPaint.descent() + tabPaint.ascent()) * 0.5f
        canvas.drawText(label, startX + padH, textY, tabPaint)

        if (count > 0) {
            val bl = startX + padH + labelW + innerGap
            tempRect.set(bl, centerY - badgeH * 0.5f, bl + badgeW, centerY + badgeH * 0.5f)
            pillPaint.color = if (selected) accent else ColorUtils.setAlphaComponent(textSub, if (isDark) 95 else 60)
            canvas.drawRoundRect(tempRect, badgeH * 0.5f, badgeH * 0.5f, pillPaint)
            badgeTextPaint.color = if (selected) accentInk else textMain
            val by = centerY - (badgeTextPaint.descent() + badgeTextPaint.ascent()) * 0.5f
            canvas.drawText(badgeText, tempRect.centerX(), by, badgeTextPaint)
        }

        return startX + pillW + AndroidUtilities.dpf2(10f)
    }
}
