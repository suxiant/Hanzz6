package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.OutlinedFlag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DisplayMode
import com.example.data.HanziFontStyle
import com.example.data.HanziUiState
import com.example.ui.components.HanziDisplayText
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
import com.example.ui.theme.PastelCoral
import com.example.ui.theme.PastelCoralSoft
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelMintSoft
import com.example.ui.theme.PastelYellow
import com.example.ui.theme.PastelYellowSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.YellowDeep

@Composable
fun PlayerScreen(
    state: HanziUiState,
    onTogglePlayPause: () -> Unit,
    onReplayPrevious: () -> Unit,
    onReplayAudio: () -> Unit,
    onToggleFlag: () -> Unit,
    onToggleFontStyle: () -> Unit,
    onEndSession: () -> Unit,
    onExitToSetup: () -> Unit
) {
    BackHandler { onExitToSetup() }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val currentItem = state.currentItem
    val isFlagged = state.isCurrentFlagged

    // Glance Fade blur & alpha effect at end of flash timer
    val textAlpha by animateFloatAsState(
        targetValue = when {
            !state.isItemVisible -> 0f
            state.isGlanceFading -> 0.14f
            else -> 1f
        },
        animationSpec = tween(durationMillis = if (state.isGlanceFading) 240 else 90),
        label = "flash_alpha"
    )
    val blurRadius by animateDpAsState(
        targetValue = if (state.isGlanceFading) 8.dp else 0.dp,
        animationSpec = tween(durationMillis = 220),
        label = "flash_blur"
    )

    val showPinyinCard = !state.isPlaying &&
        state.settings.showPinyinWhenPaused &&
        currentItem != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.Spacebar -> {
                            onTogglePlayPause()
                            true
                        }
                        Key.DirectionLeft -> {
                            onReplayPrevious()
                            true
                        }
                        Key.F -> {
                            onToggleFlag()
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            // Thin top progress bar (soft mint)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(SoftSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(state.sessionProgress.coerceIn(0f, 1f))
                        .background(MintAccent)
                )
            }

            // Minimalist top status bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onExitToSetup,
                    modifier = Modifier.testTag("player_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Exit to setup",
                        tint = InkSecondary
                    )
                }

                // Live speed + counter pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PastelMintSoft,
                        border = BorderStroke(1.dp, PastelMint)
                    ) {
                        Text(
                            text = formatSpeed(state.currentSpeedSec),
                            style = MaterialTheme.typography.labelLarge,
                            color = MintDeep,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("live_speed_indicator")
                        )
                    }

                    Text(
                        text = "${state.currentIndex + 1} / ${state.deck.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkSecondary
                    )

                    if (state.settings.displayMode == DisplayMode.GLANCE_FADE) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PastelYellowSoft
                        ) {
                            Text(
                                text = "Glance",
                                style = MaterialTheme.typography.labelSmall,
                                color = YellowDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Quick Font Switcher (Sans / Serif)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    onClick = onToggleFontStyle,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("player_font_switcher")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = if (state.settings.fontStyle == HanziFontStyle.SANS) "黑 Sans" else "宋 Serif",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = InkCharcoal
                        )
                    }
                }
            }

            // Center distraction-free Flash Stage (tap anywhere to play/pause)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onTogglePlayPause() }
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Subtle center-point anchor tick above text when RSVP is enabled
                    if (state.settings.rsvpCenterFocus) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(16.dp)
                                .background(CoralAccent.copy(alpha = 0.45f), RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    } else {
                        Spacer(modifier = Modifier.height(30.dp))
                    }

                    // Main Chinese word / sentence
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (currentItem != null) {
                            val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Modifier.blur(blurRadius)
                            } else {
                                Modifier
                            }
                            HanziDisplayText(
                                text = currentItem.hanzi,
                                fontStyle = state.settings.fontStyle,
                                rsvpEnabled = state.settings.rsvpCenterFocus,
                                modifier = Modifier
                                    .alpha(textAlpha)
                                    .then(blurModifier)
                                    .testTag("flash_hanzi_text")
                            )
                        }

                        // Audio shadowing listening pulse when text disappears
                        this@Column.AnimatedVisibility(
                            visible = !state.isItemVisible && state.isSpeakingAudio,
                            enter = fadeIn(tween(120)),
                            exit = fadeOut(tween(120))
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = PastelMintSoft,
                                border = BorderStroke(1.dp, PastelMint)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = "Playing audio",
                                        tint = MintDeep,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Shadowing audio…",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MintDeep
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Subtle center-point anchor tick below text when RSVP is enabled
                    if (state.settings.rsvpCenterFocus) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(16.dp)
                                .background(CoralAccent.copy(alpha = 0.45f), RoundedCornerShape(2.dp))
                        )
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Subtle countdown bar directly beneath the text
                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(HairlineBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(state.itemProgress.coerceIn(0f, 1f))
                                .align(Alignment.CenterStart)
                                .background(
                                    color = if (state.isGlanceFading) CoralAccent else MintAccent,
                                    shape = RoundedCornerShape(2.dp)
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Flagged status pill (subtle coral)
                    AnimatedVisibility(
                        visible = isFlagged,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PastelCoral,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flag,
                                    contentDescription = null,
                                    tint = CoralDeep,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Flagged for retry deck",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoralDeep
                                )
                            }
                        }
                    }

                    // Pinyin + English reveal card ONLY when paused / replaying
                    AnimatedVisibility(
                        visible = showPinyinCard,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(100))
                    ) {
                        if (currentItem != null) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = PastelYellowSoft,
                                border = BorderStroke(1.dp, PastelYellow),
                                modifier = Modifier
                                    .widthIn(max = 440.dp)
                                    .fillMaxWidth()
                                    .testTag("pinyin_reveal_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (currentItem.pinyin.isNotBlank()) {
                                        Text(
                                            text = currentItem.pinyin,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = YellowDeep,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    if (currentItem.meaning.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = currentItem.meaning,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    if (currentItem.pinyin.isBlank() && currentItem.meaning.isBlank()) {
                                        Text(
                                            text = if (state.isEnrichingPinyin) {
                                                "Looking up Pinyin & meaning…"
                                            } else {
                                                "Paused · Tap play to resume"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = YellowDeep,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    if (state.ttsAvailable) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        TextButton(
                                            onClick = onReplayAudio,
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("replay_audio_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.VolumeUp,
                                                contentDescription = null,
                                                tint = YellowDeep,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Listen (zh-CN)",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = YellowDeep
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Gentle subtle pause indicator when paused and pinyin reveal is off
                    if (!state.isPlaying && !showPinyinCard) {
                        Text(
                            text = "Paused",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkTertiary
                        )
                    }
                }
            }

            // Bottom Minimal Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Replay Previous (Left Arrow)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = SoftSurface,
                            border = BorderStroke(1.dp, HairlineBorder),
                            onClick = onReplayPrevious,
                            modifier = Modifier
                                .size(56.dp)
                                .testTag("replay_prev_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Replay previous item",
                                    tint = InkCharcoal,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Replay", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    }

                    // Primary Play / Pause (Spacebar)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = InkButton,
                            shadowElevation = 2.dp,
                            onClick = onTogglePlayPause,
                            modifier = Modifier
                                .size(72.dp)
                                .testTag("play_pause_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (state.isPlaying) "Pause" else "Play",
                                    tint = PureWhite,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (state.isPlaying) "Pause" else "Play",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }

                    // Flag as Hard (F key)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = if (isFlagged) PastelCoral else SoftSurface,
                            border = BorderStroke(1.dp, if (isFlagged) CoralAccent else HairlineBorder),
                            onClick = onToggleFlag,
                            modifier = Modifier
                                .size(56.dp)
                                .testTag("flag_hard_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isFlagged) Icons.Rounded.Flag else Icons.Rounded.OutlinedFlag,
                                    contentDescription = if (isFlagged) "Remove flag" else "Flag as hard",
                                    tint = if (isFlagged) CoralDeep else InkCharcoal,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isFlagged) "Flagged" else "Flag",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isFlagged) CoralDeep else InkSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Keys: Space · ← Replay · F Flag",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkTertiary
                    )
                    TextButton(
                        onClick = onEndSession,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("end_session_button")
                    ) {
                        Text(
                            text = "Finish",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = InkSecondary
                        )
                    }
                }
            }
        }
    }
}
