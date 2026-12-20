/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */

package com.revgram.messenger

import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.util.SparseIntArray
import org.telegram.messenger.R

/**
 * Clean-room RevGram Minimal icon pack mapping core Telegram drawables to our bespoke 1.75dp vectors.
 */
object RevGramIconPack {
    private val map: SparseIntArray by lazy {
        SparseIntArray(40).apply {
            put(R.drawable.outline_profile_settings, R.drawable.msg_settings_revgram)
            put(R.drawable.filled_profile_settings, R.drawable.filled_profile_settings_revgram)
            put(R.drawable.msg_search, R.drawable.msg_search_revgram)
            put(R.drawable.filled_fab_compose_32, R.drawable.filled_fab_compose_revgram)
            put(R.drawable.msg_addcontact, R.drawable.msg_addcontact_revgram)
            put(R.drawable.msg_groups, R.drawable.msg_groups_revgram)
            put(R.drawable.msg_channel, R.drawable.msg_channel_revgram)
            put(R.drawable.msg_saved, R.drawable.msg_saved_revgram)
            put(R.drawable.chats_archive, R.drawable.msg_archive_revgram)
            put(R.drawable.msg_folders, R.drawable.msg_folders_revgram)
            put(R.drawable.msg_pin, R.drawable.msg_pin_revgram)
            put(R.drawable.msg_unpin, R.drawable.msg_unpin_revgram)
            put(R.drawable.input_attach, R.drawable.input_attach_revgram)
            put(R.drawable.input_mic, R.drawable.input_mic_revgram)
            put(R.drawable.input_video, R.drawable.input_video_revgram)
            put(R.drawable.input_smile, R.drawable.input_smile_revgram)
            put(R.drawable.msg_send, R.drawable.msg_send_revgram)
            put(R.drawable.send_plane_24, R.drawable.msg_send_revgram)
            put(R.drawable.send_outline, R.drawable.msg_send_revgram)
            put(R.drawable.msg_input_attach2, R.drawable.input_attach_revgram)
            put(R.drawable.settings_account, R.drawable.msg_openprofile_revgram)
            put(R.drawable.settings_chat, R.drawable.msg_theme_revgram)
            put(R.drawable.settings_privacy, R.drawable.msg_secret_revgram)
            put(R.drawable.settings_sounds, R.drawable.msg_notifications_revgram)
            put(R.drawable.settings_data, R.drawable.msg_data_revgram)
            put(R.drawable.settings_folders, R.drawable.msg_folders_revgram)
            put(R.drawable.settings_devices, R.drawable.msg_qrcode_revgram)
            put(R.drawable.settings_language, R.drawable.msg_language_revgram)
            put(R.drawable.settings_features, R.drawable.msg_settings_revgram)
            put(R.drawable.filled_button_reply, R.drawable.msg_reply_revgram)
            put(R.drawable.msg_forward, R.drawable.msg_forward_revgram)
            put(R.drawable.msg_copy, R.drawable.msg_copy_revgram)
            put(R.drawable.msg_delete, R.drawable.msg_delete_revgram)
            put(R.drawable.msg_edit, R.drawable.msg_edit_revgram)
            put(R.drawable.msg_settings, R.drawable.msg_settings_alt_revgram)
            put(R.drawable.msg_theme, R.drawable.msg_theme_revgram)
            put(R.drawable.msg_notifications, R.drawable.msg_notifications_revgram)
            put(R.drawable.msg_secret, R.drawable.msg_secret_revgram)
            put(R.drawable.msg_language, R.drawable.msg_language_revgram)
            put(R.drawable.msg_info, R.drawable.msg_info_revgram)
            put(R.drawable.msg_link, R.drawable.msg_link_revgram)
            put(R.drawable.msg_calls, R.drawable.msg_calls_revgram)
            put(R.drawable.msg_openprofile, R.drawable.msg_openprofile_revgram)
            put(R.drawable.msg_qrcode, R.drawable.msg_qrcode_revgram)
            put(R.drawable.msg_mute, R.drawable.msg_mute_revgram)
            put(R.drawable.msg_unmute, R.drawable.msg_unmute_revgram)
            put(R.drawable.msg_share, R.drawable.msg_share_revgram)
        }
    }

    @JvmStatic
    fun resolve(resId: Int): Int {
        if (!RevGramConfig.useRevGramIcons) return resId
        val mapped = map.get(resId, 0)
        return if (mapped != 0) mapped else resId
    }
}

@Suppress("DEPRECATION")
class RevGramResources(private val base: Resources) : Resources(
    base.assets,
    base.displayMetrics,
    base.configuration
) {
    override fun getDrawable(id: Int): Drawable {
        return base.getDrawable(RevGramIconPack.resolve(id))
    }

    override fun getDrawable(id: Int, theme: Theme?): Drawable {
        return base.getDrawable(RevGramIconPack.resolve(id), theme)
    }

    override fun getDrawableForDensity(id: Int, density: Int): Drawable? {
        return base.getDrawableForDensity(RevGramIconPack.resolve(id), density)
    }

    override fun getDrawableForDensity(id: Int, density: Int, theme: Theme?): Drawable? {
        return base.getDrawableForDensity(RevGramIconPack.resolve(id), density, theme)
    }
}
