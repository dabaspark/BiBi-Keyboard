package com.brycewg.asrkb.ui.settings.compose.screens

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.brycewg.asrkb.R
import com.brycewg.asrkb.asr.CancelableAsrEngine
import com.brycewg.asrkb.asr.StreamingAsrEngine
import com.brycewg.asrkb.store.Prefs
import com.brycewg.asrkb.translation.TranslationVendor
import com.brycewg.asrkb.ui.settings.compose.screens.TranslateConversationViewModel.Phase
import com.brycewg.asrkb.ui.settings.compose.screens.TranslateConversationViewModel.Side
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class TranslateConversationViewModelTest {
    @Test
    fun translatesPartialsAndFinalInEachSpeakersDirection() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val requests = mutableListOf<Triple<String, String, String>>()
            val fixture = Fixture { _, text, source, target ->
                requests.add(Triple(text, source, target))
                "translated $text"
            }
            val vm = fixture.viewModel
            val left = requireNotNull(vm.startRecording(Side.A))
            assertNull(vm.startRecording(Side.B))
            fixture.engines.last().listener.onPartial("partial")
            runCurrent()
            assertEquals("translated partial", vm.uiState.value.messages.single().translation)
            fixture.engines.last().listener.onPartial("more")
            fixture.engines.last().listener.onPartial("latest")
            runCurrent()
            advanceTimeBy(800)
            runCurrent()
            assertEquals("translated latest", vm.uiState.value.messages.single().translation)

            vm.finishRecording(left)
            assertEquals(Phase.Finishing, vm.uiState.value.messages.single().phase)
            fixture.engines.last().listener.onFinal("final")
            runCurrent()
            assertEquals(Phase.Done, vm.uiState.value.messages.single().phase)

            val right = requireNotNull(vm.startRecording(Side.B))
            vm.swapLanguages()
            vm.finishRecording(right)
            fixture.engines.last().listener.onFinal("你好")
            runCurrent()
            assertEquals(
                listOf(
                    Triple("partial", "en", "zh-Hans"),
                    Triple("latest", "en", "zh-Hans"),
                    Triple("final", "en", "zh-Hans"),
                    Triple("你好", "zh-Hans", "en")
                ),
                requests
            )
            assertEquals("translated 你好", vm.uiState.value.messages.last().translation)
            assertEquals(listOf("en", "zh-Hans"), fixture.sourceLanguages)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun offlineTranslationWaitsForFinalAndCanRetryWithNewProvider() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val providers = mutableListOf<TranslationVendor>()
            val fixture = Fixture { vendor, _, _, _ ->
                providers.add(vendor)
                check(!vendor.offline)
                "translated"
            }
            fixture.prefs.translationVendor = TranslationVendor.Foxlet.id
            val vm = fixture.viewModel
            val id = requireNotNull(vm.startRecording(Side.A))
            fixture.engines.last().listener.onPartial("speech")
            runCurrent()
            assertTrue(providers.isEmpty())
            vm.finishRecording(id)
            fixture.engines.last().listener.onFinal("speech")
            runCurrent()
            assertEquals(Phase.TranslationFailed, vm.uiState.value.messages.single().phase)

            fixture.prefs.translationVendor = TranslationVendor.Tencent.id
            vm.retryTranslation(id)
            runCurrent()
            assertEquals(listOf(TranslationVendor.Foxlet, TranslationVendor.Tencent), providers)
            assertEquals(Phase.Done, vm.uiState.value.messages.single().phase)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun staleCallbacksAndCancelledTranslationsCannotRepopulateClearedConversation() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture { _, text, _, _ ->
                delay(1_000)
                "translated $text"
            }
            val vm = fixture.viewModel
            val id = requireNotNull(vm.startRecording(Side.A))
            val first = fixture.engines.last()
            first.listener.onPartial("partial")
            runCurrent()
            vm.finishRecording(id)
            first.listener.onFinal("final")
            runCurrent()
            assertEquals(Phase.Translating, vm.uiState.value.messages.single().phase)
            vm.clearConversation()
            advanceTimeBy(1_000)
            runCurrent()
            assertTrue(vm.uiState.value.messages.isEmpty())

            requireNotNull(vm.startRecording(Side.B))
            first.listener.onError("stale")
            first.listener.onPartial("stale")
            vm.finishRecording(id)
            runCurrent()
            val second = fixture.engines.last()
            assertTrue(second.isRunning)
            assertEquals("", vm.uiState.value.messages.single().original)
            vm.cancelRecording()
            assertFalse(second.isRunning)
            assertTrue(vm.uiState.value.messages.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun refinesOnlyFinalTranscriptBeforeTranslatingAndFallsBackToRawText() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val polished = mutableListOf<Pair<String, String>>()
            val translated = mutableListOf<String>()
            val fixture = Fixture(
                refine = { text, source ->
                    polished.add(text to source)
                    delay(500)
                    if (source == "en") "Hello, how are you?" else null
                }
            ) { _, text, _, _ ->
                translated.add(text)
                "translated $text"
            }
            val vm = fixture.viewModel
            val first = requireNotNull(vm.startRecording(Side.A))
            fixture.engines.last().listener.onPartial("Hello")
            runCurrent()
            assertTrue(polished.isEmpty())

            vm.finishRecording(first)
            fixture.engines.last().listener.onFinal("Hello 你 how are you")
            runCurrent()
            assertEquals(Phase.Refining, vm.uiState.value.messages.single().phase)
            assertEquals(listOf("Hello"), translated)
            advanceTimeBy(500)
            runCurrent()
            assertEquals("Hello, how are you?", vm.uiState.value.messages.single().original)
            assertNull(vm.uiState.value.notice)

            val second = requireNotNull(vm.startRecording(Side.B))
            vm.finishRecording(second)
            fixture.engines.last().listener.onFinal("你好")
            runCurrent()
            advanceTimeBy(500)
            runCurrent()
            assertEquals(listOf("Hello 你 how are you" to "en", "你好" to "zh-Hans"), polished)
            assertEquals(listOf("Hello", "Hello, how are you?", "你好"), translated)
            assertEquals(Phase.Done, vm.uiState.value.messages.last().phase)
            assertEquals(R.string.conversation_refine_fallback, vm.uiState.value.notice?.textRes)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun minimumCountsLettersAndDigitsAndRejectsUncorrectedWrongScript() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val polished = mutableListOf<String>()
            val translated = mutableListOf<String>()
            val fixture = Fixture(refine = { text, _ ->
                polished.add(text)
                null
            }) { _, text, _, _ ->
                translated.add(text)
                text
            }
            val vm = fixture.viewModel
            vm.setRefinementMinimumChars(4)

            val short = requireNotNull(vm.startRecording(Side.A))
            vm.finishRecording(short)
            fixture.engines.last().listener.onFinal("Hi, 1!")
            runCurrent()
            assertTrue(polished.isEmpty())
            assertEquals(listOf("Hi, 1!"), translated)

            val mixed = requireNotNull(vm.startRecording(Side.A))
            fixture.engines.last().listener.onPartial("Hello 你好")
            runCurrent()
            assertEquals("", vm.uiState.value.messages.last().original)
            vm.finishRecording(mixed)
            fixture.engines.last().listener.onFinal("Hello 你好")
            runCurrent()
            assertEquals(listOf("Hello 你好"), polished)
            assertEquals(listOf("Hi, 1!"), translated)
            assertEquals(1, vm.uiState.value.messages.size)
            assertEquals(R.string.conversation_language_mismatch, vm.uiState.value.notice?.textRes)

            val exact = requireNotNull(vm.startRecording(Side.A))
            vm.finishRecording(exact)
            fixture.engines.last().listener.onFinal("Hi, 12!")
            runCurrent()
            assertEquals(listOf("Hello 你好", "Hi, 12!"), polished)
            assertEquals(listOf("Hi, 1!", "Hi, 12!"), translated)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun delaysLiveTextOrKeepsItHiddenUntilRelease() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val requests = mutableListOf<String>()
            val fixture = Fixture { _, text, _, _ ->
                requests.add(text)
                text
            }
            val vm = fixture.viewModel
            vm.setLiveTextDelay(3)
            var id = requireNotNull(vm.startRecording(Side.A))
            fixture.engines.last().listener.onPartial("First partial")
            runCurrent()
            advanceTimeBy(2_999)
            assertFalse(vm.uiState.value.livePreviewReady)
            assertTrue(vm.uiState.value.messages.last().original.isEmpty())
            assertTrue(requests.isEmpty())

            advanceTimeBy(1)
            runCurrent()
            assertTrue(vm.uiState.value.livePreviewReady)
            assertEquals(listOf("First partial"), requests)
            vm.finishRecording(id)
            fixture.engines.last().listener.onFinal("First turn")
            runCurrent()

            vm.setShowLiveText(false)
            id = requireNotNull(vm.startRecording(Side.A))
            fixture.engines.last().listener.onPartial("Second turn")
            runCurrent()
            advanceTimeBy(10_000)
            assertFalse(vm.uiState.value.livePreviewReady)
            assertTrue(vm.uiState.value.messages.last().original.isEmpty())
            assertEquals(listOf("First partial", "First turn"), requests)
            vm.finishRecording(id)
            fixture.engines.last().listener.onFinal("")
            runCurrent()
            assertEquals(listOf("First partial", "First turn", "Second turn"), requests)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun repeatsHighlightTheNoticeOrSavedTurnWithoutAddingHistory() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val requests = mutableListOf<String>()
            val fixture = Fixture { _, text, _, _ ->
                requests.add(text)
                text
            }
            val vm = fixture.viewModel
            fun finish(text: String): Long {
                val id = requireNotNull(vm.startRecording(Side.A))
                vm.finishRecording(id)
                fixture.engines.last().listener.onFinal(text)
                return id
            }
            finish("")
            runCurrent()
            val firstNotice = requireNotNull(vm.uiState.value.notice)
            finish("")
            runCurrent()
            val secondNotice = requireNotNull(vm.uiState.value.notice)
            assertTrue(vm.uiState.value.messages.isEmpty())
            assertEquals(R.string.conversation_no_speech, secondNotice.textRes)
            assertTrue(secondNotice.revision > firstNotice.revision)

            finish("你好")
            runCurrent()
            assertTrue(vm.uiState.value.messages.isEmpty())
            assertEquals(R.string.conversation_language_mismatch, vm.uiState.value.notice?.textRes)

            val firstTurn = finish("Hello.")
            runCurrent()
            finish("Hello.")
            runCurrent()
            assertEquals(firstTurn, vm.uiState.value.messages.single().id)
            assertEquals(firstTurn, vm.uiState.value.highlight?.turnId)
            assertEquals(listOf("Hello."), requests)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun spokenCorrectionUpdatesOnlyTheSelectedTurnInItsOriginalLanguagePair() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val corrections = mutableListOf<Triple<String, String, String>>()
            val translations = mutableListOf<Triple<String, String, String>>()
            val fixture = Fixture(correct = { transcript, instruction, source ->
                corrections.add(Triple(transcript, instruction, source))
                """{"edits":[{"before":"wife","after":"husband"}]}"""
            }) { _, text, source, target ->
                translations.add(Triple(text, source, target))
                "Translated: $text"
            }
            val vm = fixture.viewModel
            fun record(text: String): Long {
                val id = requireNotNull(vm.startRecording(Side.A))
                vm.finishRecording(id)
                fixture.engines.last().listener.onFinal(text)
                runCurrent()
                return id
            }
            val first = record("My wife is here.")
            record("We just arrived.")
            val second = vm.uiState.value.messages.last()
            assertNull(vm.startCorrectionRecording(first))
            assertNull(vm.uiState.value.correction)

            vm.setVoiceCorrection(true)
            vm.setTapToRecord(true)
            assertTrue(fixture.prefs.conversationTapToRecord)
            vm.selectLanguage(Side.A, "fr")
            vm.selectLanguage(Side.B, "ar")
            vm.toggleCorrectionRecording(first)
            assertTrue(fixture.engines.last().isRunning)
            assertNull(vm.startRecording(Side.B))
            vm.toggleCorrectionRecording(second.id)
            assertTrue(fixture.engines.last().isRunning)
            vm.toggleCorrectionRecording(first)
            assertFalse(fixture.engines.last().isRunning)
            fixture.engines.last().listener.onFinal("I meant husband, not wife.")
            runCurrent()

            assertEquals(listOf(Triple("My wife is here.", "I meant husband, not wife.", "en")), corrections)
            assertEquals(Triple("My husband is here.", "en", "zh-Hans"), translations.last())
            assertEquals(listOf("en", "en", "en"), fixture.sourceLanguages)
            val state = vm.uiState.value
            assertNull(state.correction)
            assertEquals(listOf(first, second.id), state.messages.map { it.id })
            assertEquals("My husband is here.", state.messages.first().original)
            assertEquals("Translated: My husband is here.", state.messages.first().translation)
            assertEquals(second, state.messages.last())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun failedCorrectionTranslationKeepsTheSavedTurnAndAllowsRetry() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture(correct = { _, _, _ -> """{"edits":[{"before":"wife","after":"husband"}]}""" }) { _, text, _, _ ->
                check(!text.contains("husband"))
                "Translated: $text"
            }
            val vm = fixture.viewModel
            val first = requireNotNull(vm.startRecording(Side.A))
            vm.finishRecording(first)
            fixture.engines.last().listener.onFinal("My wife is here.")
            runCurrent()
            val saved = vm.uiState.value.messages.single()

            vm.setVoiceCorrection(true)
            val correction = requireNotNull(vm.startCorrectionRecording(first))
            vm.finishRecording(correction)
            fixture.engines.last().listener.onFinal("I meant husband.")
            runCurrent()

            assertEquals(saved, vm.uiState.value.messages.single())
            assertEquals(R.string.conversation_correction_failed, vm.uiState.value.correction?.messageRes)
            assertTrue(vm.startCorrectionRecording(first) != null)
            vm.cancelRecording()
            fixture.engines.last().listener.onFinal("Late result")
            runCurrent()
            assertNull(vm.uiState.value.correction)
            assertEquals(saved, vm.uiState.value.messages.single())
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class Fixture(
        refine: (suspend (String, String) -> String?)? = null,
        correct: (suspend (String, String, String) -> String?)? = null,
        translate: suspend (TranslationVendor, String, String, String) -> String
    ) {
        private val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = Prefs(context).apply {
            conversationSourceLanguage = "en"
            conversationTargetLanguage = "zh-Hans"
            translationVendor = TranslationVendor.Microsoft.id
            conversationRefineTranscript = true
            conversationRefineMinimumChars = 0
            conversationShowLiveText = true
            conversationLiveTextDelay = 0
            conversationVoiceCorrection = false
            conversationTapToRecord = false
        }
        val engines = mutableListOf<FakeEngine>()
        val sourceLanguages = mutableListOf<String>()
        val viewModel = TranslateConversationViewModel(
            context,
            prefs,
            createEngine = { _, listener, source ->
                sourceLanguages.add(source)
                FakeEngine(listener).also(engines::add)
            },
            translate = translate,
            canRefine = { refine != null || correct != null },
            refine = refine ?: { text, _ -> text },
            requestCorrectionEdits = correct ?: { _, _, _ -> null }
        )
    }

    private class FakeEngine(val listener: StreamingAsrEngine.Listener) :
        StreamingAsrEngine,
        CancelableAsrEngine {
        override var isRunning = false

        override fun start() {
            isRunning = true
        }

        override fun stop() {
            isRunning = false
        }

        override fun cancel() {
            isRunning = false
        }
    }
}
