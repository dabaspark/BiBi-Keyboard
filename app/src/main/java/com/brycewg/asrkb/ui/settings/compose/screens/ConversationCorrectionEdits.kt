package com.brycewg.asrkb.ui.settings.compose.screens

import java.text.BreakIterator
import java.util.Locale
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private data class CorrectionEdit(val start: Int, val end: Int, val replacement: String)

/**
 * Applies a response atomically against the saved text. A model response never becomes the turn itself.
 */
internal fun applyConversationCorrectionEdits(
    transcript: String,
    instruction: String,
    source: String,
    response: String
): String? {
    val raw = response.trim()
    val json = if (raw.startsWith("```") && raw.endsWith("```")) {
        raw.substringAfter('\n', "").removeSuffix("```").trim()
    } else {
        raw
    }
    val parsed = try {
        Json.parseToJsonElement(json) as? JsonObject
    } catch (_: SerializationException) {
        return null
    }
    if (parsed?.keys != setOf("edits")) return null
    val edits = parsed["edits"] as? JsonArray ?: return null
    val sentences = BreakIterator.getSentenceInstance(Locale.forLanguageTag(source)).apply { setText(transcript) }
    val spoken = normalizedCorrectionText(instruction)
    val replacements = edits.map { item ->
        val edit = item as? JsonObject ?: return null
        if (edit.keys != setOf("before", "after")) return null
        val before = edit.stringValue("before")?.takeIf(String::isNotBlank) ?: return null
        val after = edit.stringValue("after") ?: return null
        val start = transcript.indexOf(before)
        if (start < 0 || transcript.indexOf(before, start + 1) >= 0) return null
        val end = start + before.length
        val sentenceEnd = sentences.following(start)
        if (sentenceEnd != BreakIterator.DONE && end > sentenceEnd) return null
        val originalWords = normalizedCorrectionText(before)
        if (after != before &&
            normalizedCorrectionText(after) == spoken &&
            (spoken.contains(' ') || (originalWords.isNotEmpty() && spoken.contains(originalWords)))
        ) {
            return null
        }
        CorrectionEdit(start, end, after)
    }.sortedBy { it.start }
    if (replacements.zipWithNext().any { (first, next) -> first.end > next.start }) return null
    return StringBuilder(transcript).apply {
        replacements.asReversed().forEach { replace(it.start, it.end, it.replacement) }
    }.toString().takeIf(String::isNotBlank)
}

private fun JsonObject.stringValue(key: String): String? = (get(key) as? JsonPrimitive)?.takeIf { it.isString }?.content

private val correctionSeparators = Regex("[^\\p{L}\\p{M}\\p{N}]+")

private fun normalizedCorrectionText(text: String): String = text.lowercase().replace(correctionSeparators, " ").trim()
