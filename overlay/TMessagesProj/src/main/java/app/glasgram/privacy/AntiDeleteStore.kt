/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.privacy

import app.glasgram.GlasgramConfig
import org.json.JSONArray
import org.json.JSONObject
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLog
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Local persistent archive for deleted messages (Anti-Delete) and message edit history (Anti-Edit).
 */
object AntiDeleteStore {

    private const val MAX_RECORDS = 400

    data class Record(
        val type: String, // "deleted" | "edited"
        val dialogId: Long,
        val messageId: Int,
        val senderName: String,
        val oldText: String,
        val newText: String,
        val timestampMs: Long,
    ) {
        fun formattedTime(): String =
            SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date(timestampMs))
    }

    private val records = CopyOnWriteArrayList<Record>()
    private val file: File
        get() = File(ApplicationLoader.applicationContext.filesDir, "glasgram_antidelete.json")

    fun load() {
        try {
            if (!file.exists()) return
            val arr = JSONArray(file.readText())
            records.clear()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                records.add(
                    Record(
                        type = o.optString("type", "deleted"),
                        dialogId = o.optLong("dialogId", 0L),
                        messageId = o.optInt("messageId", 0),
                        senderName = o.optString("sender", "Неизвестно"),
                        oldText = o.optString("oldText", ""),
                        newText = o.optString("newText", ""),
                        timestampMs = o.optLong("ts", System.currentTimeMillis()),
                    ),
                )
            }
        } catch (t: Throwable) {
            FileLog.e("Glasgram AntiDeleteStore load failed", t)
        }
    }

    @JvmStatic
    fun recordDeletion(dialogId: Long, messageId: Int, senderName: String, text: String) {
        if (!GlasgramConfig.antiDeleteEnabled || text.isBlank()) return
        addRecord(Record("deleted", dialogId, messageId, senderName, text, "", System.currentTimeMillis()))
    }

    @JvmStatic
    fun recordEdit(dialogId: Long, messageId: Int, senderName: String, oldText: String, newText: String) {
        if (!GlasgramConfig.antiEditEnabled || oldText == newText || oldText.isBlank()) return
        addRecord(Record("edited", dialogId, messageId, senderName, oldText, newText, System.currentTimeMillis()))
    }

    private fun addRecord(record: Record) {
        records.add(0, record)
        while (records.size > MAX_RECORDS) {
            records.removeAt(records.lastIndex)
        }
        persist()
    }

    fun getRecords(): List<Record> = records.toList()

    fun clear() {
        records.clear()
        persist()
    }

    private fun persist() {
        try {
            val arr = JSONArray()
            for (r in records) {
                arr.put(JSONObject().apply {
                    put("type", r.type)
                    put("dialogId", r.dialogId)
                    put("messageId", r.messageId)
                    put("sender", r.senderName)
                    put("oldText", r.oldText)
                    put("newText", r.newText)
                    put("ts", r.timestampMs)
                })
            }
            file.writeText(arr.toString())
        } catch (t: Throwable) {
            FileLog.e("Glasgram AntiDeleteStore persist failed", t)
        }
    }
}
