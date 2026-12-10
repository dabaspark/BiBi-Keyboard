package com.brycewg.asrkb.ui.settings.compose.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ConversationCorrectionEditsTest {
    @Test
    fun changesTheLastSentenceInPlace() {
        val transcript = "I caught the early train. My father met me at the station."
        val instruction = "Rather than father, replace it with brother."
        val response = """{"edits":[{"before":"father","after":"brother"}]}"""
        assertEquals(
            "I caught the early train. My brother met me at the station.",
            applyConversationCorrectionEdits(transcript, instruction, "en", response)
        )
    }

    @Test
    fun rejectsAnEchoEvenWhenWrappedAsAnEdit() {
        val transcript = "My father met me at the station."
        val instruction = "Rather than father, replace it with brother."
        val response = """{"edits":[{"before":"My father met me at the station.","after":"$instruction"}]}"""
        assertNull(applyConversationCorrectionEdits(transcript, instruction, "en", instruction))
        assertNull(applyConversationCorrectionEdits(transcript, instruction, "en", response))
    }

    @Test
    fun rejectsAnEditThatWouldReplaceSeveralSentencesWithTheLastOne() {
        val transcript = "I caught the early train. My father met me at the station."
        val instruction = "My brother met me, not my father."
        val response = """{"edits":[{"before":"$transcript","after":"My brother met me at the station."}]}"""
        assertNull(applyConversationCorrectionEdits(transcript, instruction, "en", response))
    }

    @Test
    fun usesExactContextToDistinguishRepeatedWords() {
        val transcript = "I called my father. My father met me at the station."
        val instruction = "On the second sentence, I meant my brother."
        val ambiguousResponse = """{"edits":[{"before":"father","after":"brother"}]}"""
        val response = """{"edits":[{"before":"father met me","after":"brother met me"}]}"""
        assertNull(applyConversationCorrectionEdits(transcript, instruction, "en", ambiguousResponse))
        assertEquals(
            "I called my father. My brother met me at the station.",
            applyConversationCorrectionEdits(transcript, instruction, "en", response)
        )
    }

    @Test
    fun appliesAPlanAgainstTheSavedRecognitionAndRejectsPartialApplication() {
        val transcript = "My bother came from Pairs."
        val instruction = "My brother came from Paris, please fix that."
        val response = """{"edits":[{"before":"Pairs","after":"Paris"},{"before":"bother","after":"brother"}]}"""
        val overlapping = """{"edits":[{"before":"My bother","after":"My brother"},{"before":"bother","after":"brother"}]}"""
        val missing = """{"edits":[{"before":"bother","after":"brother"},{"before":"London","after":"Paris"}]}"""
        assertEquals(
            "My brother came from Paris.",
            applyConversationCorrectionEdits(transcript, instruction, "en", response)
        )
        assertNull(applyConversationCorrectionEdits(transcript, instruction, "en", overlapping))
        assertNull(applyConversationCorrectionEdits(transcript, instruction, "en", missing))
        assertEquals(transcript, applyConversationCorrectionEdits(transcript, instruction, "en", """{"edits":[]}"""))
    }
}
