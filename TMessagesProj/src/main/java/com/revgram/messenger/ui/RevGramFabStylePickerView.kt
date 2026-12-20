/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */
package com.revgram.messenger.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import androidx.core.graphics.ColorUtils
import com.revgram.messenger.RevGramConfig
import com.revgram.messenger.RevGramPalette
import org.telegram.messenger.AndroidUtilities
import org.telegram.ui.ActionBar.Theme

/**
 * Side-by-side visual picker for FAB button shape (Round vs Squircle).
 * Zero allocations in onDraw().
 */
class RevGramFabStylePickerView(
    context: Context,
    private val onSelect: (squircle: Boolean) -> Unit
) : View(context) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fabPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = AndroidUtilities.dpf2(1.7f)
        strokeCap = Paint.Cap.ROUND
    }

    private val leftRect = RectF()
    private val rightRect = RectF()
    private val tempRect = RectF()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(w, AndroidUtilities.dp(108f))
    }

    override fun onDraw(canvas: Canvas) {
        val isDark = Theme.isCurrentThemeDark()
        val accent = Theme.getColor(Theme.key_featuredStickers_addButton)
        val fabInk = Theme.getColor(Theme.key_chats_actionIcon)
        val cardFill = if (isDark) 0xFF17171B.toInt() else 0xFFEFF1F5.toInt()
        val idleBorder = if (isDark) RevGramPalette.BORDER else RevGramPalette.LIGHT_BORDER
        val barColor = if (isDark) 0xFF3E3E46.toInt() else 0xFFC5CCD8.toInt()
        val avatarColor = if (isDark) 0xFF32323A.toInt() else 0xFFD4DAE4.toInt()

        val outerH = AndroidUtilities.dpf2(16f)
        val outerV = AndroidUtilities.dpf2(12f)
        val gap = AndroidUtilities.dpf2(12f)
        val cardW = (width - outerH * 2f - gap) * 0.5f

        leftRect.set(outerH, outerV, outerH + cardW, height - outerV)
        rightRect.set(outerH + cardW + gap, outerV, width - outerH, height - outerV)

        val squircle = RevGramConfig.squircleFab
        drawOptionCard(canvas, leftRect, !squircle, false, cardFill, accent, idleBorder, avatarColor, barColor, fabInk)
        drawOptionCard(canvas, rightRect, squircle, true, cardFill, accent, idleBorder, avatarColor, barColor, fabInk)
    }

    private fun drawOptionCard(
        canvas: Canvas,
        rect: RectF,
        selected: Boolean,
        isSquircle: Boolean,
        cardFill: Int,
        accent: Int,
        idleBorder: Int,
        avatarColor: Int,
        barColor: Int,
        fabInk: Int
    ) {
        val cardR = AndroidUtilities.dpf2(14f)
        bgPaint.color = cardFill
        canvas.drawRoundRect(rect, cardR, cardR, bgPaint)

        // Two miniature rows inside card
        val avSize = AndroidUtilities.dpf2(20f)
        val avR = AndroidUtilities.dpf2(6f)
        val avL = rect.left + AndroidUtilities.dpf2(12f)
        val row1T = rect.top + AndroidUtilities.dpf2(14f)
        val row2T = row1T + avSize + AndroidUtilities.dpf2(12f)

        val barL = avL + avSize + AndroidUtilities.dpf2(8f)
        val maxBarW = rect.right - barL - AndroidUtilities.dpf2(22f)
        val barH = AndroidUtilities.dpf2(4.5f)
        val barR = barH * 0.5f

        barPaint.color = avatarColor
        tempRect.set(avL, row1T, avL + avSize, row1T + avSize)
        canvas.drawRoundRect(tempRect, avR, avR, barPaint)
        tempRect.set(avL, row2T, avL + avSize, row2T + avSize)
        canvas.drawRoundRect(tempRect, avR, avR, barPaint)

        barPaint.color = barColor
        tempRect.set(barL, row1T + AndroidUtilities.dpf2(3f), barL + maxBarW * 0.7f, row1T + AndroidUtilities.dpf2(3f) + barH)
        canvas.drawRoundRect(tempRect, barR, barR, barPaint)
        tempRect.set(barL, row1T + AndroidUtilities.dpf2(12f), barL + maxBarW, row1T + AndroidUtilities.dpf2(12f) + barH)
        canvas.drawRoundRect(tempRect, barR, barR, barPaint)

        tempRect.set(barL, row2T + AndroidUtilities.dpf2(3f), barL + maxBarW * 0.55f, row2T + AndroidUtilities.dpf2(3f) + barH)
        canvas.drawRoundRect(tempRect, barR, barR, barPaint)
        tempRect.set(barL, row2T + AndroidUtilities.dpf2(12f), barL + maxBarW * 0.8f, row2T + AndroidUtilities.dpf2(12f) + barH)
        canvas.drawRoundRect(tempRect, barR, barR, barPaint)

        // Miniature FAB
        val fabSize = AndroidUtilities.dpf2(28f)
        val fabR = if (isSquircle) AndroidUtilities.dpf2(9f) else fabSize * 0.5f
        val fabRight = rect.right - AndroidUtilities.dpf2(10f)
        val fabBottom = rect.bottom - AndroidUtilities.dpf2(10f)
        tempRect.set(fabRight - fabSize, fabBottom - fabSize, fabRight, fabBottom)
        fabPaint.color = if (selected) accent else ColorUtils.setAlphaComponent(accent, 195)
        canvas.drawRoundRect(tempRect, fabR, fabR, fabPaint)

        // Simple compose/plus icon
        val cx = tempRect.centerX()
        val cy = tempRect.centerY()
        val arm = AndroidUtilities.dpf2(5f)
        iconPaint.color = fabInk
        canvas.drawLine(cx - arm, cy, cx + arm, cy, iconPaint)
        canvas.drawLine(cx, cy - arm, cx, cy + arm, iconPaint)

        // Selection ring
        strokePaint.color = if (selected) accent else idleBorder
        strokePaint.strokeWidth = AndroidUtilities.dpf2(if (selected) 2f else 1f)
        val hs = strokePaint.strokeWidth * 0.5f
        tempRect.set(rect.left + hs, rect.top + hs, rect.right - hs, rect.bottom - hs)
        canvas.drawRoundRect(tempRect, cardR - hs, cardR - hs, strokePaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            val selectSquircle = event.x >= width * 0.5f
            if (RevGramConfig.squircleFab != selectSquircle) {
                RevGramConfig.squircleFab = selectSquircle
                invalidate()
                onSelect(selectSquircle)
            }
            performClick()
            return true
        }
        return event.action == MotionEvent.ACTION_DOWN
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
