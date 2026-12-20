/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */

package com.revgram.messenger

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import org.telegram.messenger.ApplicationLoader

object RevGramAppIconManager {
    const val ICON_MONO = "mono"
    const val ICON_ICE = "ice"
    const val ICON_PIXEL = "pixel"

    private val ALIASES = mapOf(
        ICON_MONO to "org.telegram.messenger.DefaultIcon",
        ICON_ICE to "org.telegram.messenger.RevGramIceIcon",
        ICON_PIXEL to "org.telegram.messenger.RevGramPixelIcon"
    )

    private val DISABLED_STOCK = arrayOf(
        "org.telegram.messenger.VintageIcon",
        "org.telegram.messenger.AquaIcon",
        "org.telegram.messenger.PremiumIcon",
        "org.telegram.messenger.TurboIcon",
        "org.telegram.messenger.NoxIcon"
    )

    @JvmStatic
    fun setIcon(variant: String, context: Context? = ApplicationLoader.applicationContext) {
        val ctx = context ?: return
        val targetAlias = ALIASES[variant] ?: ALIASES[ICON_MONO]!!
        val pm = ctx.packageManager
        val pkg = ctx.packageName

        for ((_, alias) in ALIASES) {
            val state = if (alias == targetAlias) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            pm.setComponentEnabledSetting(
                ComponentName(pkg, alias),
                state,
                PackageManager.DONT_KILL_APP
            )
        }
        for (alias in DISABLED_STOCK) {
            runCatching {
                pm.setComponentEnabledSetting(
                    ComponentName(pkg, alias),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
        RevGramConfig.appIconVariant = variant
    }
}
