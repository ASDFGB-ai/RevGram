/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */

package com.revgram.messenger.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.text.TextPaint
import android.util.SparseIntArray
import android.view.View
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.ChatThemeController
import org.telegram.messenger.R
import org.telegram.messenger.SvgHelper
import org.telegram.messenger.Utilities
import org.telegram.tgnet.ResultCallback
import org.telegram.tgnet.TLRPC
import org.telegram.ui.ActionBar.EmojiThemes
import org.telegram.ui.ActionBar.MessageDrawable
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Cells.ChatActionCell
import org.telegram.utils.wallpaper.drawable.MotionBackgroundDrawable
import java.io.File
import java.lang.ref.SoftReference

/**
 * Clean-room [Theme.ResourcesProvider] and [ChatActionCell.ThemeDelegate] supplying
 * Swatch 0 = RevGram theme (`RevGram OLED` / `RevGram Light`) and Swatches 1..N =
 * real Telegram chat themes loaded from [ChatThemeController].
 */
internal class RevGramShareThemeProvider(
    private val context: Context,
    private val account: Int,
    initialDark: Boolean = Theme.isCurrentThemeDark()
) : ChatActionCell.ThemeDelegate {

    sealed class ThemeEntry {
        data object RevGram : ThemeEntry()
        data class TelegramChatTheme(val emojiTheme: EmojiThemes) : ThemeEntry()
        data class BuiltInFallback(
            val id: String,
            val darkColors: IntArray,
            val lightColors: IntArray,
            val darkThemeName: String,
            val lightThemeName: String
        ) : ThemeEntry()
    }

    private val currentColors = SparseIntArray()
    private val currentDrawables = HashMap<String, Drawable>()
    private val currentPaints = HashMap<String, Paint>()
    private val actionMatrix = Matrix()

    private var revGramDarkColors: SparseIntArray? = null
    private var revGramLightColors: SparseIntArray? = null
    private var fallbackDarkColors: SparseIntArray? = null
    private var fallbackLightColors: SparseIntArray? = null

    private var serviceBitmap: Bitmap? = null
    private var serviceShader: BitmapShader? = null
    private var currentAvgColor: Int = Color.parseColor("#181C24")
    private var currentDark: Boolean = initialDark
    private var currentIndex: Int = 0
    private var wallpaperRequestToken = 0

    var entries: List<ThemeEntry> = listOf(ThemeEntry.RevGram)
        private set

    var backgroundDrawable: Drawable? = null
        private set

    init {
        Theme.createChatResources(context, false)
        loadBasePalettes()
        populateInitialEntries()
        apply(0, currentDark)
    }

    private fun loadBasePalettes() {
        revGramDarkColors = readThemeColors(listOf("RevGram OLED", "Dark Blue"))
        revGramLightColors = readThemeColors(listOf("RevGram Light", "Blue"))
        fallbackDarkColors = readThemeColors(listOf("Dark Blue", "RevGram OLED"))
        fallbackLightColors = readThemeColors(listOf("Blue", "RevGram Light"))
    }

    private fun readThemeColors(candidates: List<String>): SparseIntArray {
        for (name in candidates) {
            val info = Theme.getTheme(name) ?: continue
            val map = readThemeInfoColors(info)
            if (map != null && map.size() > 0) return map
        }
        return SparseIntArray()
    }

    private fun readThemeInfoColors(info: Theme.ThemeInfo?): SparseIntArray? {
        if (info == null) return null
        return try {
            when {
                info.pathToFile != null -> Theme.getThemeFileValues(File(info.pathToFile), null, null)
                info.assetName != null -> Theme.getThemeFileValues(null, info.assetName, null)
                else -> null
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun populateInitialEntries() {
        val list = ArrayList<ThemeEntry>()
        list.add(ThemeEntry.RevGram)
        val cached = try {
            ChatThemeController.getInstance(account)
                .getEmojiThemes(ChatThemeController.THEME_LIST_WITH_DEFAULT)
        } catch (_: Throwable) {
            null
        }
        if (!cached.isNullOrEmpty()) {
            appendEmojiThemes(list, cached)
        } else {
            appendFallbackThemes(list)
        }
        entries = list
    }

    fun requestTelegramThemesAsync(onUpdated: () -> Unit) {
        try {
            ChatThemeController.getInstance(account).requestAllChatThemes(object : ResultCallback<List<EmojiThemes>> {
                override fun onComplete(result: List<EmojiThemes>?) {
                    if (result.isNullOrEmpty()) return
                    val list = ArrayList<ThemeEntry>()
                    list.add(ThemeEntry.RevGram)
                    appendEmojiThemes(list, result)
                    if (list.size > 1) {
                        entries = list
                        if (currentIndex >= entries.size) currentIndex = 0
                        onUpdated()
                    }
                }

                override fun onError(error: TLRPC.TL_error?) = Unit
            }, false)
        } catch (_: Throwable) {
        }
    }

    private fun appendEmojiThemes(target: ArrayList<ThemeEntry>, themes: List<EmojiThemes>) {
        val seenKeys = HashSet<String>()
        for (theme in themes) {
            if (theme.showAsDefaultStub) continue
            val key = theme.emoticonOrSlug ?: continue
            if (!seenKeys.add(key)) continue
            theme.initColors()
            target.add(ThemeEntry.TelegramChatTheme(theme))
        }
    }

    private fun appendFallbackThemes(target: ArrayList<ThemeEntry>) {
        target.add(
            ThemeEntry.BuiltInFallback(
                id = "tg_blue",
                darkColors = intArrayOf(0xFF1F3B4D.toInt(), 0xFF12232E.toInt(), 0xFF2B5465.toInt(), 0xFF0E1B24.toInt()),
                lightColors = intArrayOf(0xFFD6E3EF.toInt(), 0xFFC9DBEC.toInt(), 0xFFDCE6F2.toInt(), 0xFFCBDCEB.toInt()),
                darkThemeName = "Dark Blue",
                lightThemeName = "Blue"
            )
        )
        target.add(
            ThemeEntry.BuiltInFallback(
                id = "tg_classic",
                darkColors = intArrayOf(0xFF1E2024.toInt(), 0xFF111215.toInt(), 0xFF2B2E35.toInt(), 0xFF141519.toInt()),
                lightColors = intArrayOf(0xFFCAE6EE.toInt(), 0xFFB0D8E5.toInt(), 0xFFD9EFF4.toInt(), 0xFFA2CFE0.toInt()),
                darkThemeName = "Night",
                lightThemeName = "Day"
            )
        )
    }

    fun getSelectedIndex(): Int = currentIndex

    override fun isDark(): Boolean = currentDark

    override fun getCurrentColor(): Int = currentAvgColor

    override fun hasGradientService(): Boolean = serviceShader != null

    fun apply(index: Int, dark: Boolean, patternView: View? = null, onAsyncWallpaperReady: ((Drawable) -> Unit)? = null) {
        currentIndex = index.coerceIn(0, entries.lastIndex)
        currentDark = dark
        val token = ++wallpaperRequestToken
        val entry = entries[currentIndex]

        currentColors.clear()
        val motion: MotionBackgroundDrawable
        val serviceBg: Int

        when (entry) {
            is ThemeEntry.RevGram -> {
                val base = if (dark) revGramDarkColors else revGramLightColors
                copyInto(base, currentColors)
                if (dark) {
                    // Preserve authentic RevGram OLED palette from revgram_oled.attheme
                    serviceBg = 0xE6141416.toInt()
                    put(Theme.key_chat_serviceBackground, serviceBg)
                    if (currentColors.indexOfKey(Theme.key_chat_serviceText) < 0) {
                        put(Theme.key_chat_serviceText, 0xFFB4B4B8.toInt())
                    }
                    if (currentColors.indexOfKey(Theme.key_chat_botKeyboardButtonBackground) < 0) {
                        put(Theme.key_chat_botKeyboardButtonBackground, 0xFF2C2C2E.toInt())
                    }
                    if (currentColors.indexOfKey(Theme.key_chat_botKeyboardButtonText) < 0) {
                        put(Theme.key_chat_botKeyboardButtonText, Color.WHITE)
                    }
                    motion = MotionBackgroundDrawable(
                        0xFF000000.toInt(), 0xFF070709.toInt(), 0xFF000000.toInt(), 0xFF0B0B0E.toInt(), true
                    )
                    applyPattern(motion, 18, patternView)
                } else {
                    // Preserve authentic RevGram Light monochrome palette from revgram_light.attheme
                    serviceBg = 0xE6FFFFFF.toInt()
                    put(Theme.key_chat_serviceBackground, serviceBg)
                    put(Theme.key_chat_serviceText, 0xFF4A4A52.toInt())
                    put(Theme.key_chat_serviceIcon, 0xFF4A4A52.toInt())
                    put(Theme.key_chat_serviceLink, 0xFF0B0B0E.toInt())
                    put(Theme.key_chat_botKeyboardButtonBackground, 0xFFE6E8EC.toInt())
                    put(Theme.key_chat_botKeyboardButtonBackgroundPressed, 0xFFD9DCE2.toInt())
                    put(Theme.key_chat_botKeyboardButtonText, 0xFF0B0B0E.toInt())
                    motion = MotionBackgroundDrawable(
                        0xFFF2F3F5.toInt(), 0xFFECEEF2.toInt(), 0xFFF5F6F8.toInt(), 0xFFEAEDF1.toInt(), true
                    )
                    applyPattern(motion, -12, patternView)
                }
            }

            is ThemeEntry.TelegramChatTheme -> {
                val themeIndex = if (dark) 1 else 0
                val emojiTheme = entry.emojiTheme
                val iTheme = runCatching { emojiTheme.getITheme(themeIndex) }.getOrNull()
                val settingsIndex = runCatching { emojiTheme.getSettingsIndex(themeIndex) }.getOrDefault(0)
                val baseThemeInfo = runCatching {
                    iTheme?.getThemeSettings(settingsIndex)?.let { settings ->
                        Theme.getTheme(Theme.getBaseThemeKey(settings))
                    }
                }.getOrNull() ?: Theme.getTheme(if (dark) "Dark Blue" else "Blue")

                val baseColors = readThemeInfoColors(baseThemeInfo)
                if (baseColors != null && baseColors.size() > 0) {
                    copyInto(baseColors, currentColors)
                } else {
                    copyInto(if (dark) fallbackDarkColors else fallbackLightColors, currentColors)
                }

                // Apply real theme accent overrides when present
                val themeInfo = emojiTheme.getThemeInfo(themeIndex)
                val fileColors = readThemeInfoColors(themeInfo)
                if (fileColors != null && fileColors.size() > 0) {
                    copyInto(fileColors, currentColors)
                }
                runCatching {
                    val accent = if (themeInfo != null) {
                        themeInfo.themeAccentsMap?.get(themeInfo.currentAccentId)
                    } else if (iTheme != null && baseThemeInfo != null) {
                        val tmpInfo = Theme.ThemeInfo(baseThemeInfo)
                        tmpInfo.createNewAccent(
                            iTheme.themeId,
                            iTheme.getThemeSettings(settingsIndex),
                            emojiTheme.getTlTheme(themeIndex),
                            account,
                            true
                        )
                    } else {
                        null
                    }
                    if (accent != null && baseColors != null && baseColors.size() > 0) {
                        val filled = baseColors.clone()
                        accent.fillAccentColors(baseColors, filled)
                        copyInto(filled, currentColors)
                    }
                }
                val previewColors = emojiTheme.getPreviewColors(account, themeIndex)
                if (previewColors != null && previewColors.size() > 0) {
                    copyInto(previewColors, currentColors)
                }

                // Ensure crisp readable bot buttons & shadows in Light mode
                if (!dark) {
                    if (currentColors.indexOfKey(Theme.key_chat_botKeyboardButtonBackground) < 0) {
                        put(Theme.key_chat_botKeyboardButtonBackground, 0xCCFFFFFF.toInt())
                    }
                    if (currentColors.indexOfKey(Theme.key_chat_botKeyboardButtonBackgroundPressed) < 0) {
                        put(Theme.key_chat_botKeyboardButtonBackgroundPressed, 0xFFE5EAF2.toInt())
                    }
                    if (currentColors.indexOfKey(Theme.key_chat_botKeyboardButtonText) < 0) {
                        put(Theme.key_chat_botKeyboardButtonText, 0xFF0F172A.toInt())
                    }
                    if (currentColors.indexOfKey(Theme.key_chat_inBubbleShadow) < 0) {
                        put(Theme.key_chat_inBubbleShadow, 0x18000000)
                    }
                }

                // Override wallpaper colors from real Telegram chat theme wallpaper settings
                val wp = emojiTheme.getWallpaper(themeIndex)
                val colors = extractWallpaperColors(wp, dark)
                val rotation = wp?.settings?.rotation ?: 0
                val rawIntensity = wp?.settings?.intensity ?: if (dark) 28 else -26
                val intensity = if (rawIntensity == 0) (if (dark) 28 else -26) else rawIntensity

                motion = MotionBackgroundDrawable(colors[0], colors[1], colors[2], colors[3], rotation, true)
                applyPattern(motion, intensity, patternView)

                val calc = AndroidUtilities.calcDrawableColor(motion)[0]
                serviceBg = blendColor(calc, if (dark) Color.BLACK else Color.parseColor("#334155"), if (dark) 0.25f else 0.35f)
                    .let { Color.argb(if (dark) 0x99 else 0x80, Color.red(it), Color.green(it), Color.blue(it)) }
                if (currentColors.indexOfKey(Theme.key_chat_serviceBackground) < 0) {
                    put(Theme.key_chat_serviceBackground, serviceBg)
                }
                put(Theme.key_chat_serviceText, Color.WHITE)
                put(Theme.key_chat_serviceIcon, Color.WHITE)
                put(Theme.key_chat_serviceLink, Color.WHITE)

                // Asynchronously load the real theme wallpaper/pattern if available
                if (wp != null && onAsyncWallpaperReady != null) {
                    try {
                        emojiTheme.loadWallpaper(themeIndex) { pair ->
                            AndroidUtilities.runOnUIThread {
                                if (token != wallpaperRequestToken) return@runOnUIThread
                                val holder = pair?.second ?: return@runOnUIThread
                                val bmp = holder.bitmap ?: return@runOnUIThread
                                if (bmp.isRecycled) return@runOnUIThread
                                if (wp.pattern) {
                                    motion.setPatternBitmap(intensity, bmp)
                                    backgroundDrawable = motion
                                    onAsyncWallpaperReady(motion)
                                } else {
                                    val bd = BitmapDrawable(context.resources, bmp)
                                    backgroundDrawable = bd
                                    onAsyncWallpaperReady(bd)
                                }
                            }
                        }
                    } catch (_: Throwable) {
                    }
                }
            }

            is ThemeEntry.BuiltInFallback -> {
                val base = readThemeColors(listOf(if (dark) entry.darkThemeName else entry.lightThemeName))
                copyInto(if (base.size() > 0) base else (if (dark) fallbackDarkColors else fallbackLightColors), currentColors)
                val colors = if (dark) entry.darkColors else entry.lightColors
                motion = MotionBackgroundDrawable(colors[0], colors[1], colors[2], colors[3], true)
                applyPattern(motion, if (dark) 26 else -24, patternView)
                serviceBg = if (dark) 0x99282F3D.toInt() else 0x80476078.toInt()
                put(Theme.key_chat_serviceBackground, serviceBg)
                put(Theme.key_chat_serviceText, Color.WHITE)
                put(Theme.key_chat_serviceIcon, Color.WHITE)
                put(Theme.key_chat_serviceLink, Color.WHITE)
            }
        }

        // Disable animated gradient overlay on outgoing bubbles so offscreen export matches preview 1:1
        put(Theme.key_chat_outBubbleGradientAnimated, 0)

        backgroundDrawable = motion
        currentAvgColor = AndroidUtilities.calcDrawableColor(motion)[0]

        updateServiceShader(serviceBg)
        initDrawables()
        initPaints()
    }

    private fun extractWallpaperColors(wp: TLRPC.WallPaper?, dark: Boolean): IntArray {
        val s = wp?.settings
        if (s != null) {
            val c1 = Theme.getWallpaperColor(s.background_color)
            if (c1 != 0) {
                val c2 = Theme.getWallpaperColor(s.second_background_color).let { if (it == 0) c1 else it }
                val c3 = Theme.getWallpaperColor(s.third_background_color).let { if (it == 0) c1 else it }
                val c4 = Theme.getWallpaperColor(s.fourth_background_color).let { if (it == 0) c2 else it }
                return intArrayOf(c1, c2, c3, c4)
            }
        }
        return if (dark) {
            intArrayOf(0xFF1F3B4D.toInt(), 0xFF12232E.toInt(), 0xFF2B5465.toInt(), 0xFF0E1B24.toInt())
        } else {
            intArrayOf(0xFFD6E3EF.toInt(), 0xFFC9DBEC.toInt(), 0xFFDCE6F2.toInt(), 0xFFCBDCEB.toInt())
        }
    }

    private fun applyPattern(motion: MotionBackgroundDrawable, intensity: Int, patternView: View?) {
        val pattern = getCachedPatternBitmap()
        if (pattern != null) {
            motion.setPatternBitmap(intensity, pattern)
        }
        if (patternView != null) {
            motion.setParentView(patternView)
        }
    }

    private fun copyInto(src: SparseIntArray?, dst: SparseIntArray) {
        if (src == null) return
        for (i in 0 until src.size()) {
            dst.put(src.keyAt(i), src.valueAt(i))
        }
    }

    private fun updateServiceShader(serviceBg: Int) {
        serviceBitmap = null
        serviceShader = null
        try {
            val tinted = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
            val c = Canvas(tinted)
            c.drawColor(serviceBg)
            serviceBitmap = tinted
            serviceShader = BitmapShader(tinted, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        } catch (_: Throwable) {
            serviceBitmap = null
            serviceShader = null
        }
    }

    private fun put(key: Int, value: Int) {
        currentColors.put(key, value)
    }

    private fun initDrawables() {
        currentDrawables.clear()
        val drawablesMap = Theme.getThemeDrawablesMap() ?: return
        for ((key, value) in drawablesMap) {
            val drawable: Drawable? = when (key) {
                Theme.key_drawable_msgIn -> MessageDrawable(MessageDrawable.TYPE_TEXT, false, false, this)
                Theme.key_drawable_msgInSelected -> MessageDrawable(MessageDrawable.TYPE_TEXT, false, true, this)
                Theme.key_drawable_msgInMedia -> MessageDrawable(MessageDrawable.TYPE_MEDIA, false, false, this)
                Theme.key_drawable_msgInMediaSelected -> MessageDrawable(MessageDrawable.TYPE_MEDIA, false, true, this)
                Theme.key_drawable_msgOut -> MessageDrawable(MessageDrawable.TYPE_TEXT, true, false, this)
                Theme.key_drawable_msgOutSelected -> MessageDrawable(MessageDrawable.TYPE_TEXT, true, true, this)
                Theme.key_drawable_msgOutMedia -> MessageDrawable(MessageDrawable.TYPE_MEDIA, true, false, this)
                Theme.key_drawable_msgOutMediaSelected -> MessageDrawable(MessageDrawable.TYPE_MEDIA, true, true, this)
                else -> {
                    val cloned = value.constantState?.newDrawable()?.mutate()
                    if (cloned != null) {
                        val colorKey = Theme.getThemeDrawableColorKey(key)
                        if (colorKey >= 0) {
                            Theme.setDrawableColor(cloned, getColor(colorKey))
                        }
                    }
                    cloned
                }
            }
            if (drawable != null) {
                currentDrawables[key] = drawable
            }
        }
    }

    private fun initPaints() {
        currentPaints.clear()
        val paintsMap = Theme.getThemePaintsMap() ?: return
        for ((key, oldPaint) in paintsMap) {
            val newPaint = if (oldPaint is TextPaint) {
                TextPaint().apply {
                    textSize = oldPaint.textSize
                    typeface = oldPaint.typeface
                }
            } else {
                Paint()
            }
            if ((oldPaint.flags and Paint.ANTI_ALIAS_FLAG) != 0) {
                newPaint.flags = newPaint.flags or Paint.ANTI_ALIAS_FLAG
            }
            val colorKey = Theme.getThemePaintColorKey(key)
            if (colorKey >= 0 && key != Theme.key_paint_chatActionBackgroundDarken) {
                newPaint.color = getColor(colorKey)
            }
            currentPaints[key] = newPaint
        }
    }

    override fun getColor(key: Int): Int {
        val idx = currentColors.indexOfKey(key)
        if (idx >= 0) return currentColors.valueAt(idx)
        val fallback = Theme.getFallbackKey(key)
        if (fallback >= 0) {
            val fIdx = currentColors.indexOfKey(fallback)
            if (fIdx >= 0) return currentColors.valueAt(fIdx)
        }
        return Theme.getColor(key)
    }

    override fun getCurrentColor(key: Int): Int = getColor(key)

    override fun getDrawable(drawableKey: String?): Drawable? =
        if (drawableKey != null) currentDrawables[drawableKey] else null

    override fun getPaint(paintKey: String?): Paint? =
        if (paintKey != null) currentPaints[paintKey] else null

    override fun applyServiceShaderMatrix(w: Int, h: Int, translationX: Float, translationY: Float) {
        val bmp = serviceBitmap
        val sh = serviceShader
        if (bmp != null && sh != null) {
            Theme.applyServiceShaderMatrix(bmp, sh, actionMatrix, w, h, translationX, translationY)
        } else {
            super.applyServiceShaderMatrix(w, h, translationX, translationY)
        }
    }

    fun makeSwatchDrawable(index: Int, dark: Boolean): Drawable {
        val entry = entries.getOrNull(index) ?: ThemeEntry.RevGram
        val colors = when (entry) {
            is ThemeEntry.RevGram -> if (dark) {
                intArrayOf(0xFF000000.toInt(), 0xFF1A1A1E.toInt(), 0xFF000000.toInt(), 0xFF1A1A1E.toInt())
            } else {
                intArrayOf(0xFFFFFFFF.toInt(), 0xFFE5E7EB.toInt(), 0xFFFFFFFF.toInt(), 0xFFE5E7EB.toInt())
            }
            is ThemeEntry.TelegramChatTheme -> {
                val wp = entry.emojiTheme.getWallpaper(if (dark) 1 else 0)
                extractWallpaperColors(wp, dark)
            }
            is ThemeEntry.BuiltInFallback -> if (dark) entry.darkColors else entry.lightColors
        }
        return MotionBackgroundDrawable(colors[0], colors[1], colors[2], colors[3], 45, true, true)
    }

    companion object {
        private var cachedPatternRef: SoftReference<Bitmap>? = null

        @JvmStatic
        fun preloadPatternAsync(onLoaded: Runnable? = null) {
            if (getCachedPatternBitmap() != null) {
                onLoaded?.let { AndroidUtilities.runOnUIThread(it) }
                return
            }
            Utilities.globalQueue.postRunnable {
                val bmp = decodePatternBitmap()
                if (bmp != null) {
                    cachedPatternRef = SoftReference(bmp)
                }
                onLoaded?.let { AndroidUtilities.runOnUIThread(it) }
            }
        }

        private fun getCachedPatternBitmap(): Bitmap? {
            val existing = cachedPatternRef?.get()
            if (existing != null && !existing.isRecycled) return existing
            return null
        }

        private fun decodePatternBitmap(): Bitmap? = try {
            val appCtx = ApplicationLoader.applicationContext
            if (appCtx != null) {
                SvgHelper.getBitmap(R.raw.default_pattern, 720, 1280, Color.WHITE)
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        }

        private fun blendColor(base: Int, overlay: Int, amount: Float): Int {
            val inv = 1f - amount
            val r = (Color.red(base) * inv + Color.red(overlay) * amount).toInt().coerceIn(0, 255)
            val g = (Color.green(base) * inv + Color.green(overlay) * amount).toInt().coerceIn(0, 255)
            val b = (Color.blue(base) * inv + Color.blue(overlay) * amount).toInt().coerceIn(0, 255)
            return Color.argb(Color.alpha(base), r, g, b)
        }
    }
}
