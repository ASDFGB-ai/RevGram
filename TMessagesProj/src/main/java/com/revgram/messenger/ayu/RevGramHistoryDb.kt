/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */

package com.revgram.messenger.ayu

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLog
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

data class EditHistoryEntry(
    val editDate: Int,
    val oldText: String
)

object RevGramHistoryDb {
    private const val DB_NAME = "revgram_history.db"
    private const val DB_VERSION = 1

    private const val TABLE_DELETED = "deleted_messages"
    private const val TABLE_EDITS = "edit_history"

    private val executor = Executors.newSingleThreadExecutor()
    private val deletedCache = ConcurrentHashMap<String, Boolean>()
    private val editedCache = ConcurrentHashMap<String, Boolean>()

    @Volatile
    private var dbHelper: Helper? = null

    @Volatile
    private var preloaded = false

    private fun key(account: Int, dialogId: Long, msgId: Int): String = "$account:$dialogId:$msgId"

    private class Helper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {
        override fun onConfigure(db: SQLiteDatabase) {
            super.onConfigure(db)
            runCatching { db.enableWriteAheadLogging() }
        }

        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS $TABLE_DELETED (
                    account INTEGER NOT NULL,
                    dialog_id INTEGER NOT NULL,
                    msg_id INTEGER NOT NULL,
                    deleted_at INTEGER NOT NULL,
                    PRIMARY KEY (account, dialog_id, msg_id)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS $TABLE_EDITS (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    account INTEGER NOT NULL,
                    dialog_id INTEGER NOT NULL,
                    msg_id INTEGER NOT NULL,
                    edit_date INTEGER NOT NULL,
                    old_text TEXT NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS idx_edits_lookup ON $TABLE_EDITS(account, dialog_id, msg_id)"
            )
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }

    private fun getHelper(): Helper? {
        dbHelper?.let { return it }
        val ctx = ApplicationLoader.applicationContext ?: return null
        return synchronized(this) {
            dbHelper ?: Helper(ctx).also { dbHelper = it }
        }
    }

    @JvmStatic
    fun init() {
        if (preloaded) return
        preloaded = true
        executor.execute {
            runCatching {
                val db = getHelper()?.readableDatabase ?: return@execute
                db.rawQuery("SELECT account, dialog_id, msg_id FROM $TABLE_DELETED", null).use { c ->
                    while (c.moveToNext()) {
                        deletedCache[key(c.getInt(0), c.getLong(1), c.getInt(2))] = true
                    }
                }
                db.rawQuery("SELECT DISTINCT account, dialog_id, msg_id FROM $TABLE_EDITS", null).use { c ->
                    while (c.moveToNext()) {
                        editedCache[key(c.getInt(0), c.getLong(1), c.getInt(2))] = true
                    }
                }
            }.onFailure { FileLog.e("RevGramHistoryDb init failed", it) }
        }
    }

    @JvmStatic
    fun markDeleted(account: Int, dialogId: Long, msgId: Int) {
        if (msgId <= 0) return
        init()
        val k = key(account, dialogId, msgId)
        if (deletedCache.putIfAbsent(k, true) != null) return
        val nowSec = System.currentTimeMillis() / 1000L
        executor.execute {
            runCatching {
                val db = getHelper()?.writableDatabase ?: return@execute
                val values = ContentValues(4).apply {
                    put("account", account)
                    put("dialog_id", dialogId)
                    put("msg_id", msgId)
                    put("deleted_at", nowSec)
                }
                db.insertWithOnConflict(TABLE_DELETED, null, values, SQLiteDatabase.CONFLICT_IGNORE)
            }.onFailure { FileLog.e("RevGramHistoryDb markDeleted failed", it) }
        }
    }

    @JvmStatic
    fun isDeleted(account: Int, dialogId: Long, msgId: Int): Boolean {
        if (msgId <= 0) return false
        if (!preloaded) init()
        return deletedCache.containsKey(key(account, dialogId, msgId))
    }

    @JvmStatic
    fun recordEdit(account: Int, dialogId: Long, msgId: Int, editDate: Int, oldText: String) {
        if (msgId <= 0 || oldText.isEmpty()) return
        init()
        val k = key(account, dialogId, msgId)
        editedCache[k] = true
        executor.execute {
            runCatching {
                val db = getHelper()?.writableDatabase ?: return@execute
                // Avoid duplicate consecutive entries with identical text
                db.rawQuery(
                    "SELECT old_text FROM $TABLE_EDITS WHERE account = ? AND dialog_id = ? AND msg_id = ? ORDER BY id DESC LIMIT 1",
                    arrayOf(account.toString(), dialogId.toString(), msgId.toString())
                ).use { c ->
                    if (c.moveToFirst() && c.getString(0) == oldText) {
                        return@execute
                    }
                }
                val values = ContentValues(5).apply {
                    put("account", account)
                    put("dialog_id", dialogId)
                    put("msg_id", msgId)
                    put("edit_date", editDate)
                    put("old_text", oldText)
                }
                db.insert(TABLE_EDITS, null, values)
            }.onFailure { FileLog.e("RevGramHistoryDb recordEdit failed", it) }
        }
    }

    @JvmStatic
    fun hasEditHistory(account: Int, dialogId: Long, msgId: Int): Boolean {
        if (msgId <= 0) return false
        if (!preloaded) init()
        return editedCache.containsKey(key(account, dialogId, msgId))
    }

    @JvmStatic
    fun getEditHistoryAsync(
        account: Int,
        dialogId: Long,
        msgId: Int,
        callback: (List<EditHistoryEntry>) -> Unit
    ) {
        executor.execute {
            val entries = ArrayList<EditHistoryEntry>()
            runCatching {
                val db = getHelper()?.readableDatabase ?: return@runCatching
                db.rawQuery(
                    "SELECT edit_date, old_text FROM $TABLE_EDITS WHERE account = ? AND dialog_id = ? AND msg_id = ? ORDER BY id DESC",
                    arrayOf(account.toString(), dialogId.toString(), msgId.toString())
                ).use { c ->
                    while (c.moveToNext()) {
                        entries.add(EditHistoryEntry(c.getInt(0), c.getString(1) ?: ""))
                    }
                }
            }.onFailure { FileLog.e("RevGramHistoryDb getEditHistory failed", it) }
            AndroidUtilities.runOnUIThread { callback(entries) }
        }
    }

    @JvmStatic
    fun clearAll(callback: (Boolean) -> Unit) {
        deletedCache.clear()
        editedCache.clear()
        executor.execute {
            val result = runCatching {
                val db = checkNotNull(getHelper()).writableDatabase
                db.beginTransaction()
                try {
                    db.delete(TABLE_DELETED, null, null)
                    db.delete(TABLE_EDITS, null, null)
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
            }.onFailure {
                FileLog.e("RevGramHistoryDb clearAll failed", it)
                preloaded = false
                init()
            }
            AndroidUtilities.runOnUIThread { callback(result.isSuccess) }
        }
    }
}
