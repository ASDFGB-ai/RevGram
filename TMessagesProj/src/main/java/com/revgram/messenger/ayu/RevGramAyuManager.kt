/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */

package com.revgram.messenger.ayu

import com.revgram.messenger.RevGramConfig
import org.telegram.messenger.MessageObject
import org.telegram.messenger.MessagesStorage
import org.telegram.messenger.UserConfig
import org.telegram.tgnet.ConnectionsManager
import org.telegram.tgnet.TLObject
import org.telegram.tgnet.TLRPC
import org.telegram.tgnet.tl.TL_account
import org.telegram.tgnet.tl.TL_stories
import java.util.ArrayList
import java.util.HashMap

object RevGramAyuManager {

    @JvmStatic
    fun prefetchDialogPeer(dialogId: Long) {
        if (dialogId > 0L) {
            RevGramPrivacyClient.prefetchUsers(listOf(dialogId))
        }
    }

    /**
     * Universal network-level Ghost Mode interceptor called from ConnectionsManager.sendRequestInternal.
     * Returning null cancels the request completely before it leaves the device.
     */
    @JvmStatic
    fun interceptOutgoingRequest(request: TLObject?): TLObject? {
        if (request == null) return null

        if (RevGramConfig.isGhostDontReadMessages()) {
            when (request) {
                is TLRPC.TL_messages_readHistory,
                is TLRPC.TL_channels_readHistory,
                is TLRPC.TL_messages_readDiscussion,
                is TLRPC.TL_messages_readEncryptedHistory,
                is TLRPC.TL_messages_readSavedHistory,
                is TL_stories.TL_stories_readStories -> return null
            }
        }

        if (RevGramConfig.isGhostDontReadContents()) {
            when (request) {
                is TLRPC.TL_messages_readMessageContents,
                is TLRPC.TL_channels_readMessageContents -> return null
            }
        }

        if (RevGramConfig.isGhostDontSendTyping()) {
            when (request) {
                is TLRPC.TL_messages_setTyping,
                is TLRPC.TL_messages_setEncryptedTyping -> return null
            }
        }

        if (RevGramConfig.isGhostDontSendOnline() && request is TL_account.updateStatus && !request.offline) {
            request.offline = true
        }

        return request
    }

    @JvmStatic
    fun sendOfflineNow(currentAccount: Int) {
        val req = TL_account.updateStatus()
        req.offline = true
        ConnectionsManager.getInstance(currentAccount).sendRequest(req) { _, _ -> }
    }

    /**
     * Filters incoming server-side message deletions on storageQueue using SQLite messages_v2 metadata.
     * Note: TL_updateDeleteMessages / TL_updateDeleteChannelMessages only arrive for remote deletions
     * (other user deleting their message, deleting yours for both sides, or deleting from another device).
     */
    @JvmStatic
    fun filterAndArchiveServerDeletesOnStorageQueue(
        currentAccount: Int,
        storage: MessagesStorage,
        key: Long,
        incomingIds: ArrayList<Int>
    ): ArrayList<Int> {
        if (!RevGramConfig.saveDeletedMessages || incomingIds.isEmpty()) {
            return incomingIds
        }
        val selfId = UserConfig.getInstance(currentAccount).clientUserId
        val metas = storage.getMessagesMetaForAyu(key, incomingIds)
        val metaMap = HashMap<Int, MessagesStorage.AyuMessageMeta>(metas.size)
        for (meta in metas) {
            metaMap[meta.msgId] = meta
        }

        val toDelete = ArrayList<Int>()
        for (i in 0 until incomingIds.size) {
            val msgId = incomingIds[i]
            val meta = metaMap[msgId]
            if (meta == null) {
                toDelete.add(msgId)
                continue
            }
            if (meta.senderUserId > 0L
                && meta.senderUserId != selfId
                && RevGramPrivacyClient.isPeerDisallowSaveDeleted(meta.senderUserId)
            ) {
                toDelete.add(msgId)
                continue
            }
            RevGramHistoryDb.markDeleted(currentAccount, meta.dialogId, msgId)
        }
        return toDelete
    }

    /**
     * Captures the previous revision of an edited message by posting to storageQueue
     * BEFORE Telegram writes the new message into messages_v2.
     */
    @JvmStatic
    fun onServerEditMessage(
        currentAccount: Int,
        storage: MessagesStorage,
        newMessage: TLRPC.Message?
    ) {
        if (!RevGramConfig.saveEditHistory || newMessage == null) return
        val dialogId = MessageObject.getDialogId(newMessage)
        val msgId = newMessage.id
        if (msgId <= 0) return
        val newText = newMessage.message ?: ""
        val selfId = UserConfig.getInstance(currentAccount).clientUserId

        storage.storageQueue.postRunnable {
            val ids = ArrayList<Int>(1).apply { add(msgId) }
            val metas = storage.getMessagesMetaForAyu(dialogId, ids)
            if (metas.isEmpty()) return@postRunnable
            val meta = metas[0]
            val oldText = meta.text ?: return@postRunnable
            if (oldText.isEmpty() || oldText == newText) return@postRunnable
            if (meta.senderUserId > 0L
                && meta.senderUserId != selfId
                && RevGramPrivacyClient.isPeerDisallowSaveEdits(meta.senderUserId)
            ) {
                return@postRunnable
            }
            RevGramHistoryDb.recordEdit(currentAccount, meta.dialogId, msgId, meta.editDate, oldText)
        }
    }

    /**
     * Captures local edits made in this client before SendMessagesHelper mutates messageOwner.
     */
    @JvmStatic
    fun onLocalEditMessage(currentAccount: Int, messageObject: MessageObject?) {
        if (!RevGramConfig.saveEditHistory || messageObject == null || messageObject.id <= 0) return
        val owner = messageObject.messageOwner ?: return
        val oldText = owner.message ?: return
        val newText = messageObject.editingMessage?.toString() ?: ""
        if (oldText.isEmpty() || oldText == newText) return
        val editDate = if (owner.edit_date != 0) owner.edit_date else owner.date
        RevGramHistoryDb.recordEdit(currentAccount, messageObject.dialogId, messageObject.id, editDate, oldText)
    }
}
