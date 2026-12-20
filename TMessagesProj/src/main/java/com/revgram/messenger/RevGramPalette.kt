/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */

package com.revgram.messenger

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import androidx.core.graphics.ColorUtils
import org.telegram.messenger.AndroidUtilities

/**
 * Color tokens and reusable OLED drawables matching RevGram's web design system
 * (pure #000000 OLED canvas, hairline white borders, monochrome CTAs, ice/lantern/ok/danger accents).
 */
object RevGramPalette {
    const val BG_OLED: Int = 0xFF000000.toInt()
    const val BG_ALT: Int = 0xFF050505.toInt()
    const val BG_ELEVATED: Int = 0xFF080808.toInt()
    const val SURFACE_INPUT: Int = 0xFF0A0A0C.toInt()
    const val SURFACE_DIALOG: Int = 0xFF0F0F12.toInt()
    const val SURFACE_CARD: Int = 0xFF141416.toInt()
    const val SURFACE: Int = 0xFF171717.toInt()
    const val SURFACE_2: Int = 0xFF1F1F22.toInt()
    const val SURFACE_GLASS: Int = 0xD608080A.toInt()

    const val BORDER: Int = 0x1AFFFFFF
    const val BORDER_BUBBLE_IN: Int = 0x22FFFFFF
    const val BORDER_BUBBLE_OUT: Int = 0x32FFFFFF
    const val BORDER_DIALOG: Int = 0x26FFFFFF
    const val BORDER_STRONG: Int = 0x30FFFFFF

    const val INK: Int = 0xFFF5F5F7.toInt()
    const val INK_2: Int = 0xFFB4B4B8.toInt()
    const val INK_MUTED: Int = 0xFF808085.toInt()

    const val CTA_BG: Int = 0xFFFFFFFF.toInt()
    const val CTA_INK: Int = 0xFF000000.toInt()
    const val SEC_BG: Int = 0xFF1D1D1D.toInt()
    const val SEC_BORDER: Int = 0xFF292929.toInt()

    const val ICE: Int = 0xFF8CC9F9.toInt()
    const val LANTERN: Int = 0xFFF5B855.toInt()
    const val OK: Int = 0xFF4FD19B.toInt()
    const val DANGER: Int = 0xFFF27474.toInt()

    // RevGram Light palette (editorial monochrome alabaster counterpart)
    const val LIGHT_BG: Int = 0xFFF2F3F5.toInt()
    const val LIGHT_SURFACE: Int = 0xFFFFFFFF.toInt()
    const val LIGHT_SURFACE_2: Int = 0xFFE7EAEF.toInt()
    const val LIGHT_BORDER: Int = 0x17000000
    const val LIGHT_BORDER_STRONG: Int = 0x22000000
    const val LIGHT_INK: Int = 0xFF0B0B0E.toInt()
    const val LIGHT_INK_2: Int = 0xFF4A4A52.toInt()
    const val LIGHT_INK_MUTED: Int = 0xFF7A7A84.toInt()
    const val LIGHT_CTA_BG: Int = 0xFF0B0B0E.toInt()
    const val LIGHT_CTA_INK: Int = 0xFFFFFFFF.toInt()
    const val LIGHT_SEC_BG: Int = 0xFFEAECEF.toInt()
    const val LIGHT_SEC_BORDER: Int = 0xFFD4D7DF.toInt()

    private val sectionStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = AndroidUtilities.dpf2(1f)
    }
    private val bubbleStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = AndroidUtilities.dpf2(1f)
    }
    private val sectionStrokeRect = RectF()
    private val sectionStrokePath = Path()
    private val sectionStrokeRadii = FloatArray(8)

    @JvmStatic
    @JvmOverloads
    fun createPillBadgeDrawable(
        fillColor: Int = SURFACE_CARD,
        strokeColor: Int = BORDER_STRONG
    ): Drawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = AndroidUtilities.dp(999f).toFloat()
            setColor(fillColor)
            setStroke(AndroidUtilities.dp(1f), strokeColor)
        }
    }

    @JvmStatic
    @JvmOverloads
    fun createCardDrawable(
        fillColor: Int = SURFACE_CARD,
        strokeColor: Int = BORDER,
        cornerRadiusDp: Float = 16f
    ): Drawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = AndroidUtilities.dp(cornerRadiusDp).toFloat()
            setColor(fillColor)
            setStroke(AndroidUtilities.dp(1f), strokeColor)
        }
    }

    @JvmStatic
    @JvmOverloads
    fun createAmbientHeaderBackdrop(isLight: Boolean = false): Drawable {
        val base = GradientDrawable().apply {
            setColor(if (isLight) LIGHT_SURFACE else BG_OLED)
        }
        val topGlow = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            gradientType = GradientDrawable.RADIAL_GRADIENT
            setGradientCenter(0.5f, 0.0f)
            gradientRadius = AndroidUtilities.dp(240f).toFloat()
            colors = if (isLight) {
                intArrayOf(
                    Color.argb(18, 27, 108, 229),
                    Color.argb(8, 11, 11, 14),
                    Color.TRANSPARENT
                )
            } else {
                intArrayOf(
                    Color.argb(26, 255, 255, 255),
                    Color.argb(12, 140, 201, 249),
                    Color.TRANSPARENT
                )
            }
        }
        return LayerDrawable(arrayOf(base, topGlow))
    }

    @JvmStatic
    fun drawSectionBorder(canvas: Canvas, rect: RectF, topRadius: Float, bottomRadius: Float, alpha: Float) {
        val borderColor = if (!org.telegram.ui.ActionBar.Theme.isCurrentThemeDark()) LIGHT_BORDER else BORDER
        val a = (Color.alpha(borderColor) * alpha).toInt().coerceIn(0, 255)
        if (a <= 0) return
        val half = sectionStrokePaint.strokeWidth * 0.5f
        sectionStrokeRect.set(rect.left + half, rect.top + half, rect.right - half, rect.bottom - half)
        sectionStrokePaint.color = ColorUtils.setAlphaComponent(borderColor, a)
        if (topRadius <= 0f && bottomRadius <= 0f) {
            canvas.drawRect(sectionStrokeRect, sectionStrokePaint)
        } else if (topRadius == bottomRadius) {
            val r = (topRadius - half).coerceAtLeast(0f)
            canvas.drawRoundRect(sectionStrokeRect, r, r, sectionStrokePaint)
        } else {
            val tr = (topRadius - half).coerceAtLeast(0f)
            val br = (bottomRadius - half).coerceAtLeast(0f)
            sectionStrokeRadii[0] = tr
            sectionStrokeRadii[1] = tr
            sectionStrokeRadii[2] = tr
            sectionStrokeRadii[3] = tr
            sectionStrokeRadii[4] = br
            sectionStrokeRadii[5] = br
            sectionStrokeRadii[6] = br
            sectionStrokeRadii[7] = br
            sectionStrokePath.rewind()
            sectionStrokePath.addRoundRect(sectionStrokeRect, sectionStrokeRadii, Path.Direction.CW)
            canvas.drawPath(sectionStrokePath, sectionStrokePaint)
        }
    }

    @JvmStatic
    fun drawBubbleBorder(canvas: Canvas, path: Path, isOut: Boolean, alpha: Int) {
        val isDark = org.telegram.ui.ActionBar.Theme.isCurrentThemeDark()
        val borderColor = when {
            isDark && isOut -> BORDER_BUBBLE_OUT
            isDark -> BORDER_BUBBLE_IN
            isOut -> LIGHT_BORDER_STRONG
            else -> LIGHT_BORDER
        }
        val a = (Color.alpha(borderColor) * alpha / 255).coerceIn(0, 255)
        if (a <= 0) return
        bubbleStrokePaint.color = ColorUtils.setAlphaComponent(borderColor, a)
        canvas.drawPath(path, bubbleStrokePaint)
    }

    @JvmStatic
    fun createObsidianSurfaceDrawable(
        paddings: Rect,
        fillColor: Int = SURFACE_DIALOG,
        strokeColor: Int = BORDER_DIALOG,
        radiusDp: Float = 24f,
        bottomRounded: Boolean = true
    ): Drawable = ObsidianSurfaceDrawable(paddings, fillColor, strokeColor, radiusDp, bottomRounded)

    /**
     * Rounded obsidian surface with hairline 1dp border that preserves exact 9-patch paddings
     * expected by Telegram's BottomSheet and AlertDialog layout code.
     */
    private class ObsidianSurfaceDrawable(
        paddings: Rect,
        private val fillColor: Int,
        private val strokeColor: Int,
        radiusDp: Float,
        private val bottomRounded: Boolean
    ) : Drawable() {
        private val inset = Rect(paddings)
        private val radiusPx = AndroidUtilities.dpf2(radiusDp)
        private val strokeWidth = AndroidUtilities.dpf2(1f)
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fillColor
            style = Paint.Style.FILL
        }
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = strokeColor
            style = Paint.Style.STROKE
            this.strokeWidth = this@ObsidianSurfaceDrawable.strokeWidth
        }
        private val rect = RectF()
        private val path = Path()
        private var currentAlpha = 255

        override fun getPadding(padding: Rect): Boolean {
            padding.set(inset)
            return inset.left != 0 || inset.top != 0 || inset.right != 0 || inset.bottom != 0
        }

        override fun draw(canvas: Canvas) {
            val b = bounds
            val left = b.left + inset.left
            val top = b.top + inset.top
            val right = b.right - inset.right
            val bottom = b.bottom - inset.bottom
            if (right <= left || bottom <= top) return

            val half = strokeWidth * 0.5f
            val br = if (bottomRounded) radiusPx else 0f
            val radii = floatArrayOf(radiusPx, radiusPx, radiusPx, radiusPx, br, br, br, br)

            rect.set(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat())
            path.rewind()
            path.addRoundRect(rect, radii, Path.Direction.CW)
            fillPaint.color = ColorUtils.setAlphaComponent(fillColor, Color.alpha(fillColor) * currentAlpha / 255)
            canvas.drawPath(path, fillPaint)

            val strokeBottom = if (bottomRounded) bottom - half else bottom + strokeWidth
            rect.set(left + half, top + half, right - half, strokeBottom)
            val sTopR = (radiusPx - half).coerceAtLeast(0f)
            val sBotR = if (bottomRounded) sTopR else 0f
            val sRadii = floatArrayOf(sTopR, sTopR, sTopR, sTopR, sBotR, sBotR, sBotR, sBotR)
            path.rewind()
            path.addRoundRect(rect, sRadii, Path.Direction.CW)
            strokePaint.color = ColorUtils.setAlphaComponent(strokeColor, Color.alpha(strokeColor) * currentAlpha / 255)
            canvas.drawPath(path, strokePaint)
        }

        override fun setAlpha(alpha: Int) {
            currentAlpha = alpha
            invalidateSelf()
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            // Intentionally ignore upstream MULTIPLY filters on obsidian surface drawables
        }

        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }
}
