package com.brycewg.asrkb.ui.settings.compose.screens

import android.content.Context
import androidx.test.core.app.ApplicationProvider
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
            fixture.engines.last().listener.onFinal("reply")
            runCurrent()
            assertEquals(
                listOf(
                    Triple("partial", "en", "zh-Hans"),
                    Triple("latest", "en", "zh-Hans"),
                    Triple("final", "en", "zh-Hans"),
                    Triple("reply", "zh-Hans", "en")
                ),
                requests
            )
            assertEquals("translated reply", vm.uiState.value.messages.last().translation)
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

    private class Fixture(translate: suspend (TranslationVendor, String, String, String) -> String) {
        private val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = Prefs(context).apply {
            conversationSourceLanguage = "en"
            conversationTargetLanguage = "zh-Hans"
            translationVendor = TranslationVendor.Microsoft.id
        }
        val engines = mutableListOf<FakeEngine>()
        val viewModel = TranslateConversationViewModel(
            context,
            prefs,
            createEngine = { _, listener -> FakeEngine(listener).also(engines::add) },
            translate = translate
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
