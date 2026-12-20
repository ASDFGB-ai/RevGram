/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */

package com.revgram.messenger

import android.graphics.Typeface
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLog
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads RevGram's bundled static OFL TTF fonts directly via Typeface.createFromAsset,
 * avoiding FontUtils' synthetic setWeight(700) adjustment for paths containing "medium".
 */
object RevGramFonts {
    const val MANROPE_REGULAR = "fonts/revgram_manrope_regular.ttf"
    const val MANROPE_MEDIUM = "fonts/revgram_manrope_medium.ttf"
    const val MANROPE_BOLD = "fonts/revgram_manrope_bold.ttf"
    const val MANROPE_EXTRABOLD = "fonts/revgram_manrope_extrabold.ttf"
    const val UNBOUNDED_MEDIUM = "fonts/revgram_unbounded_medium.ttf"
    const val UNBOUNDED_SEMIBOLD = "fonts/revgram_unbounded_semibold.ttf"
    const val JETBRAINS_MONO = "fonts/revgram_jetbrains_mono.ttf"
    const val DOTGOTHIC16 = "fonts/revgram_dotgothic16.ttf"

    private val cache = ConcurrentHashMap<String, Typeface>()

    private fun loadAsset(path: String): Typeface? {
        cache[path]?.let { return it }
        return try {
            val assets = ApplicationLoader.applicationContext?.assets ?: return null
            val tf = Typeface.createFromAsset(assets, path)
            cache[path] = tf
            tf
        } catch (e: Throwable) {
            FileLog.e("RevGramFonts: failed to load $path", e)
            null
        }
    }

    private fun loadItalic(basePath: String, cacheKey: String): Typeface? {
        cache[cacheKey]?.let { return it }
        val base = loadAsset(basePath) ?: return null
        val italic = Typeface.create(base, Typeface.ITALIC)
        cache[cacheKey] = italic
        return italic
    }

    @JvmStatic
    fun resolveTypeface(assetPath: String): Typeface? {
        if (!RevGramConfig.useRevGramFont) return null
        return when (assetPath) {
            "fonts/rregular.ttf" -> loadAsset(MANROPE_REGULAR)
            "fonts/rmedium.ttf" -> loadAsset(MANROPE_MEDIUM)
            "fonts/rcondensedbold.ttf", "fonts/mw_bold.ttf" -> loadAsset(MANROPE_BOLD)
            "fonts/rextrabold.ttf", "fonts/nunito_extrabold.ttf" -> loadAsset(MANROPE_EXTRABOLD)
            "fonts/rmono.ttf", "fonts/rmono_var.ttf" -> loadAsset(JETBRAINS_MONO)
            "fonts/ritalic.ttf" -> loadItalic(MANROPE_REGULAR, "$MANROPE_REGULAR:italic")
            "fonts/rmediumitalic.ttf" -> loadItalic(MANROPE_MEDIUM, "$MANROPE_MEDIUM:italic")
            "fonts/mw_bolditalic.ttf" -> loadItalic(MANROPE_BOLD, "$MANROPE_BOLD:italic")
            else -> null
        }
    }

    @JvmStatic
    fun manropeRegular(): Typeface? = loadAsset(MANROPE_REGULAR)

    @JvmStatic
    fun manropeMedium(): Typeface? = loadAsset(MANROPE_MEDIUM)

    @JvmStatic
    fun manropeBold(): Typeface? = loadAsset(MANROPE_BOLD)

    @JvmStatic
    fun unboundedMedium(): Typeface? = loadAsset(UNBOUNDED_MEDIUM)

    @JvmStatic
    fun unboundedSemiBold(): Typeface? = loadAsset(UNBOUNDED_SEMIBOLD)

    @JvmStatic
    fun dotGothic16(): Typeface? = loadAsset(DOTGOTHIC16)

    @JvmStatic
    fun jetbrainsMono(): Typeface? = loadAsset(JETBRAINS_MONO)

    @JvmStatic
    fun clearCache() {
        cache.clear()
    }
}
