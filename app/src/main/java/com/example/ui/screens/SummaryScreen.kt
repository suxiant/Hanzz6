package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HanziFontStyle
import com.example.data.SessionSummaryData
import com.example.ui.components.formatSpeed
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkButton
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkSecondary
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
import kotlin.math.roundToInt

@Composable
fun SummaryScreen(
    summary: SessionSummaryData,
    fontStyle: HanziFontStyle,
    exportTextProvider: () -> String,
    onPracticeFlagged: () -> Unit,
    onBackToSetup: () -> Unit
) {
    BackHandler { onBackToSetup() }

    val context = LocalContext.current
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                    it.write(exportTextProvider())
                }
                Toast.makeText(context, "Flagged list exported.", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "Could not export file.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val fontFamily = if (fontStyle == HanziFontStyle.SANS) NotoSansSCFamily else NotoSerifSCFamily
    val accuracyPercent = if (summary.quizTotalCount > 0) {
        ((summary.quizCorrectCount.toFloat() / summary.quizTotalCount.toFloat()) * 100f).roundToInt()
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Header
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = PastelMint,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Session complete",
                                tint = MintDeep,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Session Complete",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkCharcoal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Clean focus. Here is how your reading flow looked.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                // 2x2 Metrics Grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryStatCard(
                            icon = Icons.Rounded.AutoStories,
                            iconTint = MintDeep,
                            bg = PastelMintSoft,
                            border = PastelMint,
                            label = "Items Read",
                            value = "${summary.totalItemsRead}",
                            subtext = "${summary.totalCharactersRead} Hanzi chars",
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatCard(
                            icon = Icons.Rounded.Speed,
                            iconTint = YellowDeep,
                            bg = PastelYellowSoft,
                            border = PastelYellow,
                            label = "Adaptive Speed",
                            value = formatSpeed(summary.finalSpeedSec),
                            subtext = "Started at ${formatSpeed(summary.startSpeedSec)}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryStatCard(
                            icon = Icons.Rounded.TrackChanges,
                            iconTint = MintDeep,
                            bg = SoftSurface,
                            border = HairlineBorder,
                            label = "Quiz Accuracy",
                            value = accuracyPercent?.let { "$it%" } ?: "—",
                            subtext = if (summary.quizTotalCount > 0) {
                                "${summary.quizCorrectCount}/${summary.quizTotalCount} correct"
                            } else {
                                "No quiz answered"
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatCard(
                            icon = Icons.Rounded.Flag,
                            iconTint = CoralDeep,
                            bg = if (summary.flaggedItems.isNotEmpty()) PastelCoralSoft else SoftSurface,
                            border = if (summary.flaggedItems.isNotEmpty()) PastelCoral else HairlineBorder,
                            label = "Flagged Hard",
                            value = "${summary.flaggedItems.size}",
                            subtext = if (summary.flaggedItems.isEmpty()) "All clear!" else "Ready to retry",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Flagged Items List
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Flagged Items",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkCharcoal
                        )
                        if (summary.flaggedItems.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PastelCoral
                            ) {
                                Text(
                                    text = "${summary.flaggedItems.size} saved",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CoralDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (summary.flaggedItems.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SoftSurface,
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Nothing flagged this round. Press F or tap Flag during reading to save tricky items here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(22.dp)
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = PastelCoralSoft,
                            border = BorderStroke(1.dp, PastelCoral),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                summary.flaggedItems.forEachIndexed { idx, item ->
                                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                        Text(
                                            text = item.hanzi,
                                            fontFamily = fontFamily,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = InkCharcoal
                                        )
                                        if (item.pinyin.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = item.pinyin,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                                color = CoralDeep
                                            )
                                        }
                                        if (item.meaning.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(1.dp))
                                            Text(
                                                text = item.meaning,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkSecondary
                                            )
                                        }
                                    }
                                    if (idx < summary.flaggedItems.lastIndex) {
                                        HorizontalDivider(color = PastelCoral)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Actions
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PureWhite,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (summary.flaggedItems.isNotEmpty()) {
                        Button(
                            onClick = onPracticeFlagged,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("practice_flagged_button"),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = InkButton,
                                contentColor = PureWhite
                            )
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Practice Flagged Items (${summary.flaggedItems.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { exportLauncher.launch("hanziflash_flagged.txt") },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("export_flagged_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Icon(
                                    Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = MintDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export .txt", color = InkCharcoal)
                            }

                            OutlinedButton(
                                onClick = onBackToSetup,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("summary_back_setup_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Text("New Session", color = InkCharcoal)
                            }
                        }
                    } else {
                        Button(
                            onClick = onBackToSetup,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("summary_back_setup_button"),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MintAccent,
                                contentColor = PureWhite
                            )
                        ) {
                            Text("Back to Setup", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    icon: ImageVector,
    iconTint: Color,
    bg: Color,
    border: Color,
    label: String,
    value: String,
    subtext: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = InkCharcoal
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtext,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )
        }
    }
}
