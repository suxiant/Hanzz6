package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AiGenerationState
import com.example.data.DifficultyLevel
import com.example.data.DisplayMode
import com.example.data.FlashItem
import com.example.data.HanziFontStyle
import com.example.data.HanziUiState
import com.example.data.InputMode
import com.example.data.ItemOrder
import com.example.data.QuizFrequency
import com.example.data.SentenceLength
import com.example.ui.components.BrandHeaderMark
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.components.SelectableChipPill
import com.example.ui.components.SettingToggleRow
import com.example.ui.components.SoftSettingCard
import com.example.ui.components.formatRate
import com.example.ui.components.formatSpeed
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkButton
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintDeep
import com.example.ui.theme.NotoSansSCFamily
import com.example.ui.theme.NotoSerifSCFamily
import com.example.ui.theme.PastelCoral
import com.example.ui.theme.PastelCoralSoft
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelMintSoft
import com.example.ui.theme.PastelYellow
import com.example.ui.theme.PastelYellowSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.YellowDeep

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(
    state: HanziUiState,
    onInputModeChange: (InputMode) -> Unit,
    onRawListTextChange: (String) -> Unit,
    onLoadSampleList: () -> Unit,
    onLoadSampleChars: () -> Unit,
    onImportText: (String, String?) -> Unit,
    onTargetCharsChange: (String) -> Unit,
    onDifficultyChange: (DifficultyLevel) -> Unit,
    onSentenceLengthChange: (SentenceLength) -> Unit,
    onGenerateSentences: () -> Unit,
    onBaseSpeedChange: (Float) -> Unit,
    onAdaptiveSpeedToggle: (Boolean) -> Unit,
    onDisplayModeChange: (DisplayMode) -> Unit,
    onRsvpToggle: (Boolean) -> Unit,
    onAudioShadowingToggle: (Boolean) -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onShowPinyinToggle: (Boolean) -> Unit,
    onQuizFrequencyChange: (QuizFrequency) -> Unit,
    onItemOrderChange: (ItemOrder) -> Unit,
    onFontStyleChange: (HanziFontStyle) -> Unit,
    onClearNotice: () -> Unit,
    onStartSession: () -> Unit
) {
    val context = LocalContext.current
    val txtPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val fileName = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && nameIdx >= 0) cursor.getString(nameIdx) else null
                }
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                }.orEmpty()
                onImportText(content, fileName)
            }
        }
    }

    val scrollState = rememberScrollState()
    val itemCount = when (state.inputMode) {
        InputMode.MY_LIST -> state.rawListText.lines().count { it.trim().isNotEmpty() }
        InputMode.AI_GENERATE -> state.generatedItems.size
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Header
                BrandHeaderMark()

                // Optional subtle notice banner
                AnimatedVisibility(visible = state.statusNotice != null) {
                    state.statusNotice?.let { notice ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PastelYellowSoft,
                            border = BorderStroke(1.dp, PastelYellow)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = notice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = YellowDeep,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = onClearNotice) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss notice",
                                        tint = YellowDeep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Input Mode Switcher
                SegmentedPillToggle(
                    options = InputMode.entries.map { it.label },
                    selectedIndex = InputMode.entries.indexOf(state.inputMode),
                    onSelect = { onInputModeChange(InputMode.entries[it]) },
                    testTagPrefix = "input_mode"
                )

                // Input Content Area
                AnimatedContent(
                    targetState = state.inputMode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "input_mode_content"
                ) { mode ->
                    when (mode) {
                        InputMode.MY_LIST -> MyListInputCard(
                            text = state.rawListText,
                            onTextChange = onRawListTextChange,
                            onLoadSample = onLoadSampleList,
                            onImportTxt = { txtPickerLauncher.launch(arrayOf("text/plain")) },
                            lineCount = itemCount
                        )
                        InputMode.AI_GENERATE -> AiGenerateInputCard(
                            targetChars = state.targetCharsText,
                            difficulty = state.difficulty,
                            sentenceLength = state.sentenceLength,
                            aiState = state.aiGenerateState,
                            generatedItems = state.generatedItems,
                            fontStyle = state.settings.fontStyle,
                            onTargetCharsChange = onTargetCharsChange,
                            onLoadSampleChars = onLoadSampleChars,
                            onDifficultyChange = onDifficultyChange,
                            onSentenceLengthChange = onSentenceLengthChange,
                            onGenerate = onGenerateSentences
                        )
                    }
                }

                // Section Title
                Text(
                    text = "Session Settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkCharcoal,
                    modifier = Modifier.padding(top = 4.dp)
                )

                // Card 1: Pacing & Adaptive Speed
                SoftSettingCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = null,
                                tint = MintDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Base Speed",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkCharcoal
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PastelMint
                        ) {
                            Text(
                                text = "${formatSpeed(state.settings.baseSpeedSec)} / item",
                                style = MaterialTheme.typography.labelLarge,
                                color = MintDeep,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Slider(
                        value = state.settings.baseSpeedSec,
                        onValueChange = onBaseSpeedChange,
                        valueRange = 0.3f..5.0f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("base_speed_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = MintAccent,
                            activeTrackColor = MintAccent,
                            inactiveTrackColor = HairlineBorder
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0.3s fast", style = MaterialTheme.typography.labelSmall, color = InkTertiary)
                        Text("1.0s default", style = MaterialTheme.typography.labelSmall, color = InkTertiary)
                        Text("5.0s calm", style = MaterialTheme.typography.labelSmall, color = InkTertiary)
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = HairlineBorder
                    )

                    SettingToggleRow(
                        icon = Icons.Rounded.TrendingUp,
                        iconTint = MintDeep,
                        iconBackground = PastelMint,
                        title = "Adaptive Speed (Auto-Ramp)",
                        subtitle = "0.1s faster when right, 0.15s slower if missed",
                        checked = state.settings.adaptiveSpeed,
                        onCheckedChange = onAdaptiveSpeedToggle,
                        testTag = "adaptive_speed_toggle"
                    )
                }

                // Card 2: Display & Eye-Anchor Focus
                SoftSettingCard {
                    Text(
                        text = "Display Mode",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkCharcoal
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DisplayMode.entries.forEach { mode ->
                            SelectableChipPill(
                                label = mode.label,
                                selected = state.settings.displayMode == mode,
                                onClick = { onDisplayModeChange(mode) },
                                modifier = Modifier.weight(1f),
                                selectedContainerColor = PastelMint,
                                selectedContentColor = MintDeep,
                                testTag = "display_mode_${mode.name.lowercase()}"
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = state.settings.displayMode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = HairlineBorder
                    )

                    SettingToggleRow(
                        icon = Icons.Rounded.CenterFocusStrong,
                        iconTint = CoralDeep,
                        iconBackground = PastelCoral,
                        title = "Center-Point Focus (RSVP)",
                        subtitle = "Highlights middle Hanzi in soft coral to anchor eyes",
                        checked = state.settings.rsvpCenterFocus,
                        onCheckedChange = onRsvpToggle,
                        testTag = "rsvp_toggle"
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = HairlineBorder
                    )

                    SettingToggleRow(
                        icon = Icons.Rounded.Translate,
                        iconTint = YellowDeep,
                        iconBackground = PastelYellow,
                        title = "Pinyin on Pause & Review",
                        subtitle = "Hidden while flashing; shown when paused or flagged",
                        checked = state.settings.showPinyinWhenPaused,
                        onCheckedChange = onShowPinyinToggle,
                        testTag = "pinyin_pause_toggle"
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = HairlineBorder
                    )

                    Text(
                        text = "Chinese Typeface",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkCharcoal
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HanziFontStyle.entries.forEach { style ->
                            val selected = state.settings.fontStyle == style
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .testTag("font_style_${style.name.lowercase()}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) PastelYellow else PureWhite,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) YellowDeep.copy(alpha = 0.3f) else HairlineBorder
                                ),
                                onClick = { onFontStyleChange(style) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = if (style == HanziFontStyle.SANS) "汉" else "漢",
                                        fontFamily = if (style == HanziFontStyle.SANS) NotoSansSCFamily else NotoSerifSCFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (selected) YellowDeep else InkCharcoal
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (style == HanziFontStyle.SANS) "Sans" else "Serif / Kai",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) YellowDeep else InkSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Card 3: Audio Shadowing & Quiz Rules
                SoftSettingCard {
                    SettingToggleRow(
                        icon = Icons.Rounded.RecordVoiceOver,
                        iconTint = MintDeep,
                        iconBackground = PastelMint,
                        title = "Audio Shadowing (zh-CN)",
                        subtitle = "Speaks item aloud right after the text disappears",
                        checked = state.settings.audioShadowing,
                        onCheckedChange = onAudioShadowingToggle,
                        testTag = "audio_shadowing_toggle"
                    )

                    AnimatedVisibility(visible = state.settings.audioShadowing) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Speech Rate",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkSecondary
                                )
                                Text(
                                    text = formatRate(state.settings.speechRate),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MintDeep
                                )
                            }
                            Slider(
                                value = state.settings.speechRate,
                                onValueChange = onSpeechRateChange,
                                valueRange = 0.8f..1.5f,
                                steps = 6,
                                modifier = Modifier.testTag("speech_rate_slider"),
                                colors = SliderDefaults.colors(
                                    thumbColor = MintAccent,
                                    activeTrackColor = MintAccent,
                                    inactiveTrackColor = HairlineBorder
                                )
                            )
                            if (!state.ttsAvailable) {
                                Text(
                                    text = "Note: Mandarin (zh-CN) TTS voice not detected on this device.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoralDeep
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = HairlineBorder
                    )

                    Text(
                        text = "AI Quiz Frequency",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkCharcoal
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuizFrequency.entries.forEach { freq ->
                            SelectableChipPill(
                                label = freq.label,
                                selected = state.settings.quizFrequency == freq,
                                onClick = { onQuizFrequencyChange(freq) },
                                testTag = "quiz_freq_${freq.name.lowercase()}"
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = HairlineBorder
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = null,
                                tint = InkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Order",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkCharcoal
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ItemOrder.entries.forEach { order ->
                                SelectableChipPill(
                                    label = order.label,
                                    selected = state.settings.order == order,
                                    onClick = { onItemOrderChange(order) },
                                    testTag = "order_${order.name.lowercase()}"
                                )
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Primary CTA
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PureWhite,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = onStartSession,
                        enabled = state.canStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_session_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = InkButton,
                            contentColor = PureWhite,
                            disabledContainerColor = SoftSurface,
                            disabledContentColor = InkTertiary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (itemCount > 0) "Start Speed Reading ($itemCount)" else "Add items to start",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MyListInputCard(
    text: String,
    onTextChange: (String) -> Unit,
    onLoadSample: () -> Unit,
    onImportTxt: () -> Unit,
    lineCount: Int
) {
    SoftSettingCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Your Chinese List",
                style = MaterialTheme.typography.titleMedium,
                color = InkCharcoal
            )
            if (lineCount > 0) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PastelMint
                ) {
                    Text(
                        text = "$lineCount items",
                        style = MaterialTheme.typography.labelSmall,
                        color = MintDeep,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 160.dp, max = 260.dp)
                .testTag("my_list_input"),
            placeholder = {
                Text(
                    text = "Paste Mandarin words or sentences\nOne item per line…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkTertiary
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = NotoSansSCFamily,
                lineHeight = 26.sp,
                color = InkCharcoal
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = PureWhite,
                focusedBorderColor = MintAccent,
                unfocusedBorderColor = HairlineBorder
            )
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onImportTxt,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("import_txt_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = InkCharcoal
                ),
                contentPadding = PaddingValues(horizontal = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.UploadFile,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MintDeep
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Import .txt", style = MaterialTheme.typography.labelLarge)
            }

            TextButton(
                onClick = onLoadSample,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("load_sample_list_button")
            ) {
                Text(
                    text = "Try sample list",
                    style = MaterialTheme.typography.labelLarge,
                    color = MintDeep
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiGenerateInputCard(
    targetChars: String,
    difficulty: DifficultyLevel,
    sentenceLength: SentenceLength,
    aiState: AiGenerationState,
    generatedItems: List<FlashItem>,
    fontStyle: HanziFontStyle,
    onTargetCharsChange: (String) -> Unit,
    onLoadSampleChars: () -> Unit,
    onDifficultyChange: (DifficultyLevel) -> Unit,
    onSentenceLengthChange: (SentenceLength) -> Unit,
    onGenerate: () -> Unit
) {
    SoftSettingCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = YellowDeep,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Target Characters / Vocab",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkCharcoal
                )
            }
            TextButton(
                onClick = onLoadSampleChars,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("load_sample_chars_button")
            ) {
                Text("Sample", style = MaterialTheme.typography.labelMedium, color = MintDeep)
            }
        }

        OutlinedTextField(
            value = targetChars,
            onValueChange = onTargetCharsChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 96.dp)
                .testTag("target_chars_input"),
            placeholder = {
                Text(
                    text = "e.g. 阅读 坚持 速度 理解 练习",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkTertiary
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = NotoSansSCFamily,
                fontSize = 18.sp,
                color = InkCharcoal
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = PureWhite,
                focusedBorderColor = MintAccent,
                unfocusedBorderColor = HairlineBorder
            )
        )

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Difficulty",
            style = MaterialTheme.typography.labelLarge,
            color = InkSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DifficultyLevel.entries.forEach { level ->
                SelectableChipPill(
                    label = level.label,
                    selected = difficulty == level,
                    onClick = { onDifficultyChange(level) },
                    testTag = "difficulty_${level.name.lowercase()}"
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Sentence Length",
            style = MaterialTheme.typography.labelLarge,
            color = InkSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SentenceLength.entries.forEach { len ->
                SelectableChipPill(
                    label = len.label,
                    selected = sentenceLength == len,
                    onClick = { onSentenceLengthChange(len) },
                    selectedContainerColor = PastelYellow,
                    selectedContentColor = YellowDeep,
                    testTag = "length_${len.name.lowercase()}"
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = onGenerate,
            enabled = aiState !is AiGenerationState.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("generate_sentences_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MintAccent,
                contentColor = PureWhite
            )
        ) {
            if (aiState is AiGenerationState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generating with Gemini…", style = MaterialTheme.typography.labelLarge)
            } else {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (generatedItems.isEmpty()) "Generate Natural Sentences" else "Regenerate Sentences",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Error or Success status
        when (aiState) {
            is AiGenerationState.Error -> {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PastelCoralSoft,
                    border = BorderStroke(1.dp, PastelCoral)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = CoralAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = aiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralDeep
                        )
                    }
                }
            }
            is AiGenerationState.Success -> {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = aiState.message,
                    style = MaterialTheme.typography.labelMedium,
                    color = MintDeep
                )
            }
            else -> Unit
        }

        // Compact Preview of generated sentences
        if (generatedItems.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            val fontFamily = if (fontStyle == HanziFontStyle.SANS) NotoSansSCFamily else NotoSerifSCFamily
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    generatedItems.take(4).forEachIndexed { idx, item ->
                        Column {
                            Text(
                                text = item.hanzi,
                                fontFamily = fontFamily,
                                fontSize = 16.sp,
                                color = InkCharcoal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.pinyin.isNotBlank() || item.meaning.isNotBlank()) {
                                Text(
                                    text = listOfNotNull(
                                        item.pinyin.takeIf { it.isNotBlank() },
                                        item.meaning.takeIf { it.isNotBlank() }
                                    ).joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (idx < minOf(3, generatedItems.lastIndex)) {
                            HorizontalDivider(color = HairlineBorder)
                        }
                    }
                    if (generatedItems.size > 4) {
                        Text(
                            text = "+${generatedItems.size - 4} more sentences ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = MintDeep
                        )
                    }
                }
            }
        }
    }
}
