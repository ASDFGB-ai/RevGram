/*
 * RevGram for Android — based on official Telegram for Android (GPLv2+).
 */

package com.revgram.messenger.ayu

import com.revgram.messenger.RevGramConfig
import org.json.JSONArray
import org.json.JSONObject
import org.telegram.messenger.AndroidUtilities
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

data class PeerPrivacy(
    val noDel: Boolean,
    val noEdit: Boolean,
    val fetchedAtMs: Long
)

data class PrivacyHealth(
    val ok: Boolean,
    val botConfigured: Boolean,
    val botUsername: String,
    val error: String = ""
)

data class PrivacyAuthStart(
    val ok: Boolean,
    val code: String = "",
    val botConfigured: Boolean = false,
    val botUsername: String = "",
    val deepLink: String = "",
    val error: String = ""
)

data class PrivacyAuthPoll(
    val ok: Boolean,
    val status: String = "",
    val token: String = "",
    val tgUserId: Long = 0L,
    val noDel: Boolean = false,
    val noEdit: Boolean = false,
    val error: String = ""
)

/**
 * Zero-Message Privacy API client.
 * Never transmits message text or chat metadata — only Telegram user IDs and boolean opt-out flags.
 */
object RevGramPrivacyClient {
    private const val CACHE_TTL_MS = 15L * 60L * 1000L
    private const val CONNECT_TIMEOUT_MS = 4000
    private const val READ_TIMEOUT_MS = 4000
    private const val MAX_BATCH = 100

    private val executor = Executors.newSingleThreadExecutor()
    private val cache = ConcurrentHashMap<Long, PeerPrivacy>()
    private val inFlight = ConcurrentHashMap<Long, Boolean>()

    private fun baseUrl(): String = RevGramConfig.privacyServerUrl.trimEnd('/')

    @JvmStatic
    fun isPeerDisallowSaveDeleted(userId: Long): Boolean {
        if (userId <= 0L) return false
        val now = System.currentTimeMillis()
        val entry = cache[userId]
        if (entry == null || now - entry.fetchedAtMs > CACHE_TTL_MS) {
            prefetchUsers(listOf(userId))
        }
        return entry?.noDel ?: false
    }

    @JvmStatic
    fun isPeerDisallowSaveEdits(userId: Long): Boolean {
        if (userId <= 0L) return false
        val now = System.currentTimeMillis()
        val entry = cache[userId]
        if (entry == null || now - entry.fetchedAtMs > CACHE_TTL_MS) {
            prefetchUsers(listOf(userId))
        }
        return entry?.noEdit ?: false
    }

    @JvmStatic
    fun prefetchUsers(userIds: Collection<Long>) {
        if (userIds.isEmpty()) return
        val now = System.currentTimeMillis()
        val toFetch = ArrayList<Long>()
        for (uid in userIds) {
            if (uid <= 0L) continue
            val existing = cache[uid]
            if (existing != null && now - existing.fetchedAtMs <= CACHE_TTL_MS) continue
            if (inFlight.putIfAbsent(uid, true) == null) {
                toFetch.add(uid)
                if (toFetch.size >= MAX_BATCH) break
            }
        }
        if (toFetch.isEmpty()) return

        executor.execute {
            try {
                val arr = JSONArray()
                for (uid in toFetch) arr.put(uid)
                val body = JSONObject().put("user_ids", arr).toString()
                val resp = requestJson("POST", "${baseUrl()}/privacy/check", body, null)
                val flagsObj = resp?.optJSONObject("flags")
                val fetchedAt = System.currentTimeMillis()
                for (uid in toFetch) {
                    val userObj = flagsObj?.optJSONObject(uid.toString())
                    cache[uid] = PeerPrivacy(
                        noDel = userObj?.optBoolean("no_del", false) ?: false,
                        noEdit = userObj?.optBoolean("no_edit", false) ?: false,
                        fetchedAtMs = fetchedAt
                    )
                }
            } catch (_: Throwable) {
                val fetchedAt = System.currentTimeMillis()
                for (uid in toFetch) {
                    if (!cache.containsKey(uid)) {
                        // Backoff briefly on network failure so we don't spam retries
                        cache[uid] = PeerPrivacy(false, false, fetchedAt - CACHE_TTL_MS + 60_000L)
                    }
                }
            } finally {
                for (uid in toFetch) {
                    inFlight.remove(uid)
                }
            }
        }
    }

    @JvmStatic
    fun checkServerHealth(callback: (PrivacyHealth) -> Unit) {
        executor.execute {
            val result = try {
                val json = requestJson("GET", "${baseUrl()}/health", null, null)
                if (json != null && json.optBoolean("ok", false)) {
                    PrivacyHealth(
                        ok = true,
                        botConfigured = json.optBoolean("bot_configured", false),
                        botUsername = json.optString("bot_username", "")
                    )
                } else {
                    PrivacyHealth(false, false, "", "Invalid server response")
                }
            } catch (e: Throwable) {
                PrivacyHealth(false, false, "", e.message ?: "Network error")
            }
            AndroidUtilities.runOnUIThread { callback(result) }
        }
    }

    @JvmStatic
    fun startBotAuth(callback: (PrivacyAuthStart) -> Unit) {
        executor.execute {
            val result = try {
                val json = requestJson("POST", "${baseUrl()}/auth/start", "{}", null)
                if (json != null && json.optBoolean("ok", false)) {
                    PrivacyAuthStart(
                        ok = true,
                        code = json.optString("code", ""),
                        botConfigured = json.optBoolean("bot_configured", false),
                        botUsername = json.optString("bot_username", ""),
                        deepLink = json.optString("deep_link", "")
                    )
                } else {
                    PrivacyAuthStart(false, error = "Invalid server response")
                }
            } catch (e: Throwable) {
                PrivacyAuthStart(false, error = e.message ?: "Network error")
            }
            AndroidUtilities.runOnUIThread { callback(result) }
        }
    }

    @JvmStatic
    fun pollBotAuth(code: String, callback: (PrivacyAuthPoll) -> Unit) {
        executor.execute {
            val result = try {
                val body = JSONObject().put("code", code).toString()
                val json = requestJson("POST", "${baseUrl()}/auth/poll", body, null)
                if (json != null && json.optBoolean("ok", false)) {
                    PrivacyAuthPoll(
                        ok = true,
                        status = json.optString("status", "pending"),
                        token = json.optString("token", ""),
                        tgUserId = json.optLong("tg_user_id", 0L),
                        noDel = json.optBoolean("no_del", false),
                        noEdit = json.optBoolean("no_edit", false)
                    )
                } else {
                    PrivacyAuthPoll(false, error = "Invalid server response")
                }
            } catch (e: Throwable) {
                PrivacyAuthPoll(false, error = e.message ?: "Network error")
            }
            AndroidUtilities.runOnUIThread { callback(result) }
        }
    }

    @JvmStatic
    fun pushSelfPrivacyFlags(noDel: Boolean, noEdit: Boolean, callback: ((Boolean, String) -> Unit)? = null) {
        val token = RevGramConfig.privacyAuthToken
        if (token.isBlank()) {
            callback?.let { AndroidUtilities.runOnUIThread { it(false, "Not linked") } }
            return
        }
        executor.execute {
            var ok = false
            var err = ""
            try {
                val body = JSONObject()
                    .put("no_del", noDel)
                    .put("no_edit", noEdit)
                    .toString()
                val json = requestJson("POST", "${baseUrl()}/privacy/set", body, token)
                ok = json?.optBoolean("ok", false) == true
                if (ok) {
                    val uid = json?.optLong("tg_user_id", 0L) ?: 0L
                    if (uid > 0L) {
                        cache[uid] = PeerPrivacy(noDel, noEdit, System.currentTimeMillis())
                    }
                } else {
                    err = "Server rejected update"
                }
            } catch (e: Throwable) {
                err = e.message ?: "Network error"
            }
            if (callback != null) {
                AndroidUtilities.runOnUIThread { callback(ok, err) }
            }
        }
    }

    private fun requestJson(method: String, urlStr: String, body: String?, bearerToken: String?): JSONObject? {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            if (!bearerToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $bearerToken")
            }
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        return try {
            if (body != null) {
                conn.outputStream.use { os ->
                    os.write(body.toByteArray(Charsets.UTF_8))
                }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = if (stream != null) {
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            } else {
                ""
            }
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            if (text.isBlank()) JSONObject() else JSONObject(text)
        } finally {
            conn.disconnect()
        }
    }
}
