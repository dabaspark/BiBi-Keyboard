@file:Suppress("FunctionName")

package com.brycewg.asrkb.ui.settings.compose.screens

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
    var threshold by rememberSaveable { mutableStateOf(state.refineMinimumChars.toString()) }

    SettingsDetailScaffold(uiMode, R.string.conversation_options, onBack) { padding, scrollModifier ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .then(scrollModifier)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            SettingsSectionContainer(uiMode = uiMode, titleRes = null) {
                AiSwitchPreference(
                    id = "conversation_refine_transcript",
                    titleRes = R.string.conversation_refine,
                    checked = state.refineTranscript,
                    index = 0,
                    count = 2,
                    onCheckedChange = viewModel::setTranscriptRefinement
                )
                SettingsTextField(
                    uiMode = uiMode,
                    value = threshold,
                    onValueChange = { input ->
                        if (input.all { it.digitToIntOrNull() != null }) {
                            val digits = input.map(Char::digitToInt).joinToString("")
                            digits.ifEmpty { "0" }.toIntOrNull()?.let { count ->
                                threshold = digits
                                viewModel.setRefinementMinimumChars(count)
                            }
                        }
                    },
                    label = stringResource(R.string.conversation_refine_minimum),
                    helper = stringResource(R.string.conversation_refine_minimum_helper),
                    enabled = state.refineTranscript,
                    keyboardType = KeyboardType.Number,
                    index = 1,
                    count = 2
                )
            }
        }
    }
}
