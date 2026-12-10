@file:Suppress("FunctionName")

package com.brycewg.asrkb.ui.settings.compose.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brycewg.asrkb.R
import com.brycewg.asrkb.ui.settings.compose.components.SettingsDetailScaffold
import com.brycewg.asrkb.ui.settings.compose.components.SettingsSectionContainer
import com.brycewg.asrkb.ui.settings.compose.components.SettingsTextField
import com.brycewg.asrkb.ui.settings.compose.core.BibiUiMode

@Composable
internal fun TranslateConversationSettingsScreen(uiMode: BibiUiMode, onBack: () -> Unit) {
    val viewModel = rememberTranslateConversationViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsDetailScaffold(uiMode, R.string.conversation_options, onBack) { padding, scrollModifier ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .then(scrollModifier)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSectionContainer(uiMode = uiMode, titleRes = null) {
                AiSwitchPreference(
                    id = "conversation_tap_to_record",
                    titleRes = R.string.conversation_tap_to_record,
                    checked = state.tapToRecord,
                    summaryRes = R.string.conversation_tap_to_record_helper,
                    index = 0,
                    count = 1,
                    onCheckedChange = viewModel::setTapToRecord
                )
            }
            SettingsSectionContainer(uiMode = uiMode, titleRes = null) {
                AiSwitchPreference(
                    id = "conversation_show_live_text",
                    titleRes = R.string.conversation_live_text,
                    checked = state.showLiveText,
                    summaryRes = R.string.conversation_live_text_helper,
                    index = 0,
                    count = 2,
                    onCheckedChange = viewModel::setShowLiveText
                )
                ConversationNumberSetting(
                    uiMode,
                    state.liveTextDelaySeconds,
                    R.string.conversation_live_text_delay,
                    R.string.conversation_live_text_delay_helper,
                    enabled = state.showLiveText,
                    onValueChange = viewModel::setLiveTextDelay
                )
            }
            SettingsSectionContainer(uiMode = uiMode, titleRes = null) {
                AiSwitchPreference(
                    id = "conversation_refine_transcript",
                    titleRes = R.string.conversation_refine,
                    checked = state.refineTranscript,
                    index = 0,
                    count = 2,
                    onCheckedChange = viewModel::setTranscriptRefinement
                )
                ConversationNumberSetting(
                    uiMode = uiMode,
                    initialValue = state.refineMinimumChars,
                    labelRes = R.string.conversation_refine_minimum,
                    helperRes = R.string.conversation_refine_minimum_helper,
                    enabled = state.refineTranscript,
                    onValueChange = viewModel::setRefinementMinimumChars
                )
            }
            SettingsSectionContainer(uiMode = uiMode, titleRes = null) {
                AiSwitchPreference(
                    id = "conversation_voice_correction",
                    titleRes = R.string.conversation_voice_correction,
                    checked = state.voiceCorrectionEnabled,
                    summaryRes = R.string.conversation_voice_correction_helper,
                    index = 0,
                    count = 1,
                    onCheckedChange = viewModel::setVoiceCorrection
                )
            }
        }
    }
}

@Composable
private fun ConversationNumberSetting(
    uiMode: BibiUiMode,
    initialValue: Int,
    @StringRes labelRes: Int,
    @StringRes helperRes: Int,
    enabled: Boolean,
    onValueChange: (Int) -> Unit
) {
    var text by rememberSaveable { mutableStateOf(initialValue.toString()) }
    SettingsTextField(
        uiMode = uiMode,
        value = text,
        onValueChange = { input ->
            if (input.all { it.digitToIntOrNull() != null }) {
                val digits = input.map(Char::digitToInt).joinToString("")
                digits.ifEmpty { "0" }.toIntOrNull()?.let { value ->
                    text = digits
                    onValueChange(value)
                }
            }
        },
        label = stringResource(labelRes),
        helper = stringResource(helperRes),
        enabled = enabled,
        keyboardType = KeyboardType.Number,
        index = 1,
        count = 2
    )
}
