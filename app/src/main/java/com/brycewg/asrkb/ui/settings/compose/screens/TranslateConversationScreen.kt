/**
 * 对话翻译 Compose 页面：底部语言选择 + 双麦克风，上方对话记录。
 *
 * 归属模块：ui/settings/compose/screens
 */
@file:Suppress("FunctionName")

package com.brycewg.asrkb.ui.settings.compose.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brycewg.asrkb.R
import com.brycewg.asrkb.store.Prefs
import com.brycewg.asrkb.ui.settings.compose.components.SettingsDetailScaffold
import com.brycewg.asrkb.ui.settings.compose.core.BibiUiMode
import com.brycewg.asrkb.ui.settings.compose.core.LocalSettingsHapticTap
import com.brycewg.asrkb.ui.settings.compose.screens.TranslateConversationViewModel.Phase
import com.brycewg.asrkb.ui.settings.compose.screens.TranslateConversationViewModel.Side
import com.brycewg.asrkb.ui.settings.compose.screens.TranslateConversationViewModel.Utterance
import java.util.Locale
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.popup.OverlayDropdownPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val ConversationBlue = Color(0xFF4285F4)
private val ConversationGreen = Color(0xFF30D158)

@Composable
internal fun TranslateConversationScreen(
    uiMode: BibiUiMode,
    onBack: () -> Unit,
    onOpenTranslationSettings: () -> Unit,
    onOpenAiSettings: () -> Unit
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val prefs = remember(appContext) { Prefs(appContext) }
    val viewModel: TranslateConversationViewModel = viewModel(
        factory = remember(prefs) {
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = TranslateConversationViewModel(appContext, prefs) as T
            }
        }
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val languages = rememberConversationLanguages(state.langA, state.langB)
    val haptic = LocalSettingsHapticTap.current
    var permissionDenied by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionDenied = !granted
    }
    val canRecord = {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            permissionDenied = false
        } else {
            permission.launch(Manifest.permission.RECORD_AUDIO)
        }
        granted
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.cancelRecording() }
    DisposableEffect(viewModel) {
        onDispose { viewModel.cancelRecording() }
    }

    SettingsDetailScaffold(
        uiMode = uiMode,
        titleRes = R.string.title_translate_conversation,
        onBack = onBack,
        actions = {
            if (state.messages.isNotEmpty()) {
                ConversationAction(
                    uiMode,
                    Icons.Rounded.DeleteOutline,
                    languages.description(R.string.conversation_clear)
                ) {
                    haptic()
                    viewModel.clearConversation()
                }
            }
            ConversationSettingsMenu(
                uiMode = uiMode,
                languages = languages,
                refineTranscript = state.refineTranscript,
                onRefineChange = viewModel::setTranscriptRefinement,
                onTranslationSettings = {
                    viewModel.cancelRecording()
                    onOpenTranslationSettings()
                },
                onAiSettings = {
                    viewModel.cancelRecording()
                    onOpenAiSettings()
                }
            )
        },
        bottomBar = {
            ConversationControlBar(
                uiMode = uiMode,
                state = state,
                languages = languages,
                onOpenPicker = viewModel::openPicker,
                onClosePicker = viewModel::closePicker,
                onSelectLanguage = viewModel::selectLanguage,
                onSwap = viewModel::swapLanguages,
                onMicDown = { side -> if (canRecord()) viewModel.startRecording(side) else null },
                onMicUp = viewModel::finishRecording,
                onMicAction = { side -> if (canRecord()) viewModel.toggleRecording(side) }
            )
        }
    ) { innerPadding, _ ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            if (permissionDenied) {
                ConversationGuidance(
                    uiMode,
                    languages,
                    R.string.conversation_permission,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (state.messages.isEmpty()) {
                    ConversationGuidance(
                        uiMode = uiMode,
                        languages = languages,
                        textRes = R.string.conversation_empty_hint,
                        secondary = true,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                } else {
                    ConversationTranscript(uiMode, languages, state.messages, viewModel::retryTranslation)
                }
            }
        }
    }
}

@Composable
private fun ConversationSettingsMenu(
    uiMode: BibiUiMode,
    languages: ConversationLanguages,
    refineTranscript: Boolean,
    onRefineChange: (Boolean) -> Unit,
    onTranslationSettings: () -> Unit,
    onAiSettings: () -> Unit
) {
    val haptic = LocalSettingsHapticTap.current
    var expanded by remember { mutableStateOf(false) }
    Box {
        ConversationAction(uiMode, Icons.Rounded.Settings, languages.description(R.string.conversation_options)) {
            haptic()
            expanded = true
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.widthIn(max = 300.dp)) {
            DropdownMenuItem(
                text = { ConversationGuidance(uiMode, languages, R.string.conversation_refine) },
                trailingIcon = { Checkbox(checked = refineTranscript, onCheckedChange = null) },
                onClick = {
                    haptic()
                    onRefineChange(!refineTranscript)
                }
            )
            DropdownMenuItem(
                text = { ConversationGuidance(uiMode, languages, R.string.conversation_ai_settings) },
                onClick = {
                    haptic()
                    expanded = false
                    onAiSettings()
                }
            )
            DropdownMenuItem(
                text = { ConversationGuidance(uiMode, languages, R.string.conversation_settings) },
                onClick = {
                    haptic()
                    expanded = false
                    onTranslationSettings()
                }
            )
        }
    }
}

@Composable
private fun ConversationAction(
    uiMode: BibiUiMode,
    icon: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    when (uiMode) {
        BibiUiMode.Material -> IconButton(onClick = onClick) { Icon(icon, contentDescription = description) }
        BibiUiMode.Miuix -> MiuixIconButton(onClick = onClick) { MiuixIcon(icon, contentDescription = description) }
    }
}

@Composable
private fun ConversationTranscript(
    uiMode: BibiUiMode,
    languages: ConversationLanguages,
    messages: List<Utterance>,
    onRetry: (Long) -> Unit
) {
    val listState = rememberLazyListState()
    val lastMessage = messages.last()
    var previousLastId by remember { mutableLongStateOf(-1L) }
    val followLatest = previousLastId != lastMessage.id || !listState.canScrollForward
    LaunchedEffect(lastMessage) {
        previousLastId = lastMessage.id
        if (followLatest) {
            listState.scrollToItem(messages.lastIndex)
            val layout = listState.layoutInfo
            val item = layout.visibleItemsInfo.lastOrNull { it.key == lastMessage.id }
            if (item != null) {
                val overflow = item.offset + item.size + layout.afterContentPadding - layout.viewportEndOffset
                if (overflow > 0) listState.scrollBy(overflow.toFloat())
            }
        }
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(messages, key = { it.id }) { message ->
            ConversationCard(uiMode, languages, message, onRetry)
        }
    }
}

@Composable
private fun ConversationCard(
    uiMode: BibiUiMode,
    languages: ConversationLanguages,
    message: Utterance,
    onRetry: (Long) -> Unit
) {
    val tint = if (message.side == Side.A) ConversationBlue else ConversationGreen
    val status = when (message.phase) {
        Phase.Finishing -> R.string.conversation_finishing
        Phase.Refining -> R.string.conversation_refining
        Phase.Translating -> R.string.conversation_translating
        Phase.RecognitionFailed -> message.errorRes
        Phase.TranslationFailed -> R.string.conversation_translation_failed
        Phase.Listening, Phase.Done -> null
    }
    if (message.original.isBlank() && message.translation.isBlank() && status == null) return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(tint.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (message.original.isNotBlank()) ConversationText(uiMode, message.original)
        if (message.translation.isNotBlank()) {
            HorizontalDivider(color = tint.copy(alpha = 0.35f))
            ConversationText(uiMode, message.translation, bold = true)
        }
        if (status != null) ConversationGuidance(uiMode, languages, status, secondary = true)
        if (message.refinementFailed) {
            ConversationGuidance(uiMode, languages, R.string.conversation_refine_fallback, secondary = true)
        }
        if (!message.error.isNullOrBlank()) ConversationText(uiMode, message.error, secondary = true)
        if (message.phase == Phase.TranslationFailed) {
            ConversationGuidance(
                uiMode,
                languages,
                R.string.conversation_retry,
                modifier = Modifier
                    .semantics(mergeDescendants = true) { }
                    .clickable(role = Role.Button) { onRetry(message.id) }
                    .padding(vertical = 8.dp),
                bold = true
            )
        }
    }
}

@Composable
private fun ConversationControlBar(
    uiMode: BibiUiMode,
    state: TranslateConversationViewModel.UiState,
    languages: ConversationLanguages,
    onOpenPicker: (TranslateConversationViewModel.Side) -> Unit,
    onClosePicker: () -> Unit,
    onSelectLanguage: (TranslateConversationViewModel.Side, String) -> Unit,
    onSwap: () -> Unit,
    onMicDown: (Side) -> Long?,
    onMicUp: (Long) -> Unit,
    onMicAction: (Side) -> Unit
) {
    val haptic = LocalSettingsHapticTap.current
    val swapDescription = languages.description(R.string.conversation_swap_languages)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (state.activeSide != null) {
            val tint = if (state.activeSide == Side.A) ConversationBlue else ConversationGreen
            ConversationGuidance(
                uiMode,
                languages,
                R.string.conversation_listening,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .semantics { liveRegion = LiveRegionMode.Polite }
                    .background(tint.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                textAlign = TextAlign.Center,
                bold = true
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ConversationLanguagePill(
                uiMode = uiMode,
                label = languagePillLabel(state.langA),
                tint = ConversationBlue,
                selectedTag = state.langA,
                expanded = state.pickerSide == TranslateConversationViewModel.Side.A,
                onOpen = { onOpenPicker(TranslateConversationViewModel.Side.A) },
                onClose = onClosePicker,
                onSelect = { tag -> onSelectLanguage(TranslateConversationViewModel.Side.A, tag) },
                modifier = Modifier.weight(1f)
            )
            val swap = {
                haptic()
                onSwap()
            }
            when (uiMode) {
                BibiUiMode.Material -> IconButton(onClick = swap) {
                    Icon(Icons.AutoMirrored.Rounded.CompareArrows, contentDescription = swapDescription)
                }
                BibiUiMode.Miuix -> MiuixIconButton(onClick = swap) {
                    MiuixIcon(Icons.AutoMirrored.Rounded.CompareArrows, contentDescription = swapDescription)
                }
            }
            ConversationLanguagePill(
                uiMode = uiMode,
                label = languagePillLabel(state.langB),
                tint = ConversationGreen,
                selectedTag = state.langB,
                expanded = state.pickerSide == TranslateConversationViewModel.Side.B,
                onOpen = { onOpenPicker(TranslateConversationViewModel.Side.B) },
                onClose = onClosePicker,
                onSelect = { tag -> onSelectLanguage(TranslateConversationViewModel.Side.B, tag) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ConversationMicButton(
                color = ConversationBlue,
                description = languages.microphoneDescription(state.langA),
                active = state.activeSide == Side.A,
                amplitude = state.amplitude,
                onDown = { onMicDown(Side.A) },
                onUp = onMicUp,
                onAction = { onMicAction(Side.A) }
            )
            ConversationMicButton(
                color = ConversationGreen,
                description = languages.microphoneDescription(state.langB),
                active = state.activeSide == Side.B,
                amplitude = state.amplitude,
                onDown = { onMicDown(Side.B) },
                onUp = onMicUp,
                onAction = { onMicAction(Side.B) }
            )
        }
    }
}

@Composable
private fun ConversationLanguagePill(
    uiMode: BibiUiMode,
    label: String,
    tint: Color,
    selectedTag: String,
    expanded: Boolean,
    onOpen: () -> Unit,
    onClose: () -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalSettingsHapticTap.current
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(tint.copy(alpha = 0.16f))
                .clickable(role = Role.Button) {
                    haptic()
                    onOpen()
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ConversationText(
                uiMode = uiMode,
                text = label,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            ConversationIcon(
                uiMode = uiMode,
                imageVector = Icons.Rounded.UnfoldMore,
                tint = conversationSecondaryColor(uiMode),
                size = 18.dp
            )
        }
        when (uiMode) {
            BibiUiMode.Material -> DropdownMenu(
                expanded = expanded,
                onDismissRequest = onClose
            ) {
                Column(
                    modifier = Modifier
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    TranslateConversationViewModel.languages.forEach { tag ->
                        val selected = tag == selectedTag
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = languageDisplayName(tag),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (selected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            },
                            onClick = {
                                haptic()
                                onSelect(tag)
                            }
                        )
                    }
                }
            }

            BibiUiMode.Miuix -> OverlayDropdownPopup(
                entry = DropdownEntry(
                    items = TranslateConversationViewModel.languages.map { tag ->
                        DropdownItem(
                            text = languageDisplayName(tag),
                            selected = tag == selectedTag,
                            onClick = {
                                haptic()
                                onSelect(tag)
                            }
                        )
                    }
                ),
                show = expanded,
                onDismiss = onClose,
                onDismissFinished = {},
                maxHeight = null,
                dropdownColors = DropdownDefaults.dropdownColors(),
                renderInRootScaffold = true,
                collapseOnSelection = true
            )
        }
    }
}

@Composable
private fun ConversationMicButton(
    color: Color,
    description: String,
    active: Boolean,
    amplitude: Float,
    onDown: () -> Long?,
    onUp: (Long) -> Unit,
    onAction: () -> Unit
) {
    val haptic = LocalSettingsHapticTap.current
    val currentDown by rememberUpdatedState(onDown)
    val currentUp by rememberUpdatedState(onUp)
    val currentHaptic by rememberUpdatedState(haptic)
    val pulse = if (active) {
        rememberInfiniteTransition(label = "Recording halo").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing)),
            label = "Microphone pulse"
        )
    } else {
        null
    }
    Box(
        modifier = Modifier
            .size(96.dp)
            .semantics {
                role = Role.Button
                onClick {
                    haptic()
                    onAction()
                    true
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    currentHaptic()
                    val id = currentDown()
                    try {
                        tryAwaitRelease()
                    } finally {
                        if (id != null) currentUp(id)
                    }
                })
            }
            .drawBehind {
                if (pulse != null) {
                    drawCircle(color.copy(alpha = 0.22f), radius = 46.dp.toPx())
                    val progress = pulse.value
                    drawCircle(
                        color = color.copy(alpha = 0.7f - 0.45f * progress),
                        radius = (39f + 6f * progress + 2f * amplitude).dp.toPx(),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.size(76.dp).background(color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Mic,
                contentDescription = description,
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

private class ConversationLanguages(private val contexts: List<Context>) {
    fun lines(@StringRes textRes: Int): List<String> = contexts.map { it.getString(textRes) }

    fun description(@StringRes textRes: Int): String = lines(textRes).joinToString("\n")

    fun microphoneDescription(tag: String): String {
        val language = conversationLocale(tag)
        return contexts.joinToString("\n") { context ->
            val label = language.getDisplayLanguage(context.resources.configuration.locales[0])
            context.getString(R.string.conversation_mic_cd, label)
        }
    }
}

@Composable
private fun rememberConversationLanguages(first: String, second: String): ConversationLanguages {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(context, configuration, first, second) {
        ConversationLanguages(
            listOf(first, second).map { tag ->
                context.createConfigurationContext(Configuration().apply { setLocale(conversationLocale(tag)) })
            }
        )
    }
}

@Composable
private fun ConversationGuidance(
    uiMode: BibiUiMode,
    languages: ConversationLanguages,
    @StringRes textRes: Int,
    modifier: Modifier = Modifier,
    secondary: Boolean = false,
    textAlign: TextAlign = TextAlign.Start,
    bold: Boolean = false
) {
    val lines = remember(languages, textRes) { languages.lines(textRes) }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = if (textAlign == TextAlign.Center) Alignment.CenterHorizontally else Alignment.Start
    ) {
        lines.forEach { line ->
            ConversationText(uiMode, line, secondary = secondary, textAlign = textAlign, bold = bold)
        }
    }
}

@Composable
private fun conversationSecondaryColor(uiMode: BibiUiMode): Color = when (uiMode) {
    BibiUiMode.Material -> MaterialTheme.colorScheme.onSurfaceVariant
    BibiUiMode.Miuix -> MiuixTheme.colorScheme.onSurfaceVariantSummary
}

@Composable
private fun ConversationText(
    uiMode: BibiUiMode,
    text: String,
    modifier: Modifier = Modifier,
    secondary: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    textAlign: TextAlign = TextAlign.Start,
    bold: Boolean = false
) {
    val color = if (secondary) {
        conversationSecondaryColor(uiMode)
    } else {
        when (uiMode) {
            BibiUiMode.Material -> MaterialTheme.colorScheme.onSurface
            BibiUiMode.Miuix -> MiuixTheme.colorScheme.onSurface
        }
    }
    when (uiMode) {
        BibiUiMode.Material -> Text(
            text = text,
            modifier = modifier,
            color = color,
            fontWeight = if (bold) FontWeight.Bold else null,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign
        )
        BibiUiMode.Miuix -> MiuixText(
            text = text,
            modifier = modifier,
            color = color,
            fontWeight = if (bold) FontWeight.Bold else null,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign
        )
    }
}

@Composable
private fun ConversationIcon(
    uiMode: BibiUiMode,
    imageVector: ImageVector,
    tint: Color,
    size: Dp
) {
    when (uiMode) {
        BibiUiMode.Material -> Icon(
            imageVector,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size)
        )
        BibiUiMode.Miuix -> MiuixIcon(
            imageVector,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size)
        )
    }
}

private fun conversationLocale(tag: String): Locale = when (tag) {
    "zh-Hans" -> Locale.SIMPLIFIED_CHINESE
    "zh-Hant" -> Locale.TRADITIONAL_CHINESE
    else -> Locale.forLanguageTag(tag)
}

private fun languageDisplayName(tag: String): String = conversationLocale(tag)
    .getDisplayName(Locale.getDefault())
    .replaceFirstChar { it.uppercase() }

private fun languagePillLabel(tag: String): String {
    // 繁体保留完整名称以区别简体；其余用短名避免 pill 截断。
    if (tag == "zh-Hant") return languageDisplayName(tag)
    return conversationLocale(tag).getDisplayLanguage(Locale.getDefault()).replaceFirstChar { it.uppercase() }
}
