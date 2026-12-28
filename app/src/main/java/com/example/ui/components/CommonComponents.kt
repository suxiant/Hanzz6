package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HanziFontStyle
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkButton
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintDeep
import com.example.ui.theme.NotoSansSCFamily
import com.example.ui.theme.NotoSerifSCFamily
import com.example.ui.theme.PastelCoral
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SoftSurfaceMuted
import java.util.Locale

fun formatSpeed(speedSec: Float): String {
    val hundredths = kotlin.math.round(speedSec * 100f).toInt()
    return if (hundredths % 10 == 0) {
        String.format(Locale.US, "%.1fs", hundredths / 100f)
    } else {
        String.format(Locale.US, "%.2fs", hundredths / 100f)
    }
}

fun formatRate(rate: Float): String = String.format(Locale.US, "%.1fx", rate)

/**
 * Builds an AnnotatedString highlighting the middle Hanzi (non-punctuation) character
 * in soft coral accent color to anchor eye focus for RSVP speed reading.
 */
fun buildRsvpAnnotatedString(
    text: String,
    rsvpEnabled: Boolean,
    accentColor: Color = CoralAccent,
    highlightBackground: Color = PastelCoral.copy(alpha = 0.55f)
): AnnotatedString {
    if (!rsvpEnabled || text.isEmpty()) return AnnotatedString(text)

    val hanIndices = text.indices.filter { i ->
        val ch = text[i]
        ch !in " ，。！？、；：“”‘’（）《》,.!?;:()[]\"'—…"
    }
    if (hanIndices.isEmpty()) return AnnotatedString(text)

    val anchorPos = hanIndices[hanIndices.size / 2]

    return buildAnnotatedString {
        text.forEachIndexed { index, ch ->
            if (index == anchorPos) {
                withStyle(
                    SpanStyle(
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        background = highlightBackground
                    )
                ) {
                    append(ch)
                }
            } else {
                append(ch)
            }
        }
    }
}

@Composable
fun HanziDisplayText(
    text: String,
    fontStyle: HanziFontStyle,
    rsvpEnabled: Boolean,
    modifier: Modifier = Modifier,
    fontSize: TextUnit? = null,
    textAlign: TextAlign = TextAlign.Center
) {
    val family = when (fontStyle) {
        HanziFontStyle.SANS -> NotoSansSCFamily
        HanziFontStyle.SERIF -> NotoSerifSCFamily
    }

    val adaptiveSize = fontSize ?: when {
        text.length <= 2 -> 64.sp
        text.length <= 4 -> 52.sp
        text.length <= 8 -> 40.sp
        text.length <= 14 -> 32.sp
        text.length <= 22 -> 27.sp
        else -> 23.sp
    }

    val annotated = remember(text, rsvpEnabled) {
        buildRsvpAnnotatedString(text, rsvpEnabled)
    }

    Text(
        text = annotated,
        modifier = modifier,
        color = InkCharcoal,
        fontFamily = family,
        fontWeight = FontWeight.Medium,
        fontSize = adaptiveSize,
        lineHeight = adaptiveSize * 1.45f,
        letterSpacing = if (text.length <= 4) 4.sp else 1.5.sp,
        textAlign = textAlign
    )
}

@Composable
fun SegmentedPillToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "segment"
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SoftSurfaceMuted
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val bgColor by animateColorAsState(
                    targetValue = if (selected) PureWhite else Color.Transparent,
                    animationSpec = spring(),
                    label = "segment_bg"
                )
                val textColor by animateColorAsState(
                    targetValue = if (selected) InkCharcoal else InkSecondary,
                    animationSpec = spring(),
                    label = "segment_fg"
                )
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple()
                        ) { onSelect(index) }
                        .testTag("${testTagPrefix}_$index"),
                    shape = RoundedCornerShape(10.dp),
                    color = bgColor,
                    shadowElevation = if (selected) 1.dp else 0.dp
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = textColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SelectableChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedContainerColor: Color = PastelMint,
    selectedContentColor: Color = MintDeep,
    testTag: String = "chip"
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) selectedContainerColor else SoftSurface,
        label = "chip_bg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) selectedContentColor else InkSecondary,
        label = "chip_fg"
    )
    val border = if (selected) {
        BorderStroke(1.dp, selectedContentColor.copy(alpha = 0.25f))
    } else {
        BorderStroke(1.dp, HairlineBorder)
    }

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple()
            ) { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = border
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = fgColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SoftSettingCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SoftSurface,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun SettingToggleRow(
    icon: ImageVector,
    iconTint: Color,
    iconBackground: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkCharcoal
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = MintAccent,
                uncheckedThumbColor = PureWhite,
                uncheckedTrackColor = HairlineBorder,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
fun BrandHeaderMark(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(InkButton),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(CoralAccent)
            )
        }
        Column {
            Text(
                text = "HanziFlash",
                style = MaterialTheme.typography.headlineMedium,
                color = InkCharcoal
            )
            Text(
                text = "Mandarin Speed Reader",
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary
            )
        }
    }
}
