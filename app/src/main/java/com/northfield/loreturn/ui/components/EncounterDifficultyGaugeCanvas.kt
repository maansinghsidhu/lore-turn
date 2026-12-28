package com.northfield.loreturn.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.loreturn.R
import com.northfield.loreturn.domain.model.DifficultyTier
import com.northfield.loreturn.domain.model.EncounterDifficultyResult
import com.northfield.loreturn.ui.theme.BurnishedBrassAccent
import com.northfield.loreturn.ui.theme.TabularNumTextStyle

/**
 * Live animated Encounter Difficulty Gauge Bar Canvas showing Trivial -> Easy -> Medium -> Hard -> Deadly
 * threshold segments, party XP budget indicator, and brass needle marker.
 */
@Composable
fun EncounterDifficultyGaugeCanvas(
    result: EncounterDifficultyResult,
    modifier: Modifier = Modifier,
) {
    val needleFraction by animateFloatAsState(
        targetValue = result.gaugeProgress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "encounterGaugeNeedle",
    )

    val hardBadgeColor = if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
        Color(0xFF7D5700)
    } else {
        BurnishedBrassAccent
    }
    val badgeColor = when (result.difficulty) {
        DifficultyTier.TRIVIAL -> MaterialTheme.colorScheme.onSurfaceVariant
        DifficultyTier.EASY -> MaterialTheme.colorScheme.tertiary
        DifficultyTier.MEDIUM -> MaterialTheme.colorScheme.secondary
        DifficultyTier.HARD -> hardBadgeColor
        DifficultyTier.DEADLY -> MaterialTheme.colorScheme.error
    }

    val tierLabel = when (result.difficulty) {
        DifficultyTier.TRIVIAL -> stringResource(R.string.diff_trivial)
        DifficultyTier.EASY -> stringResource(R.string.diff_easy)
        DifficultyTier.MEDIUM -> stringResource(R.string.diff_medium)
        DifficultyTier.HARD -> stringResource(R.string.diff_hard)
        DifficultyTier.DEADLY -> stringResource(R.string.diff_deadly)
    }

    val trackBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val easyColor = Color(0xFF4F8A73)
    val mediumColor = Color(0xFFC29545)
    val hardColor = Color(0xFFD17A3E)
    val deadlyColor = Color(0xFFB5384B)
    val needleColor = MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = tierLabel,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = badgeColor,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = Modifier.testTag("txt_difficulty_tier"),
            )
            Text(
                text = stringResource(
                    R.string.balancer_xp_summary,
                    result.adjustedXp,
                    result.multiplier,
                ),
                style = TabularNumTextStyle.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = Modifier.testTag("txt_adjusted_xp"),
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .padding(top = 8.dp)
                .testTag("canvas_difficulty_gauge"),
        ) {
            val barH = 14.dp.toPx()
            val barTop = (size.height - barH) / 2f
            val totalW = size.width.coerceAtLeast(1f)
            val gaugeMax = (result.deadlyThreshold * 1.25f).coerceAtLeast(1f)

            drawRoundRect(
                color = trackBg,
                topLeft = Offset(0f, barTop),
                size = Size(totalW, barH),
                cornerRadius = CornerRadius(barH / 2f, barH / 2f),
            )

            val easyX = (result.easyThreshold / gaugeMax).coerceIn(0f, 1f) * totalW
            val medX = (result.mediumThreshold / gaugeMax).coerceIn(0f, 1f) * totalW
            val hardX = (result.hardThreshold / gaugeMax).coerceIn(0f, 1f) * totalW
            val deadlyX = (result.deadlyThreshold / gaugeMax).coerceIn(0f, 1f) * totalW

            drawRect(easyColor, Offset(easyX, barTop), Size((medX - easyX).coerceAtLeast(0f), barH))
            drawRect(mediumColor, Offset(medX, barTop), Size((hardX - medX).coerceAtLeast(0f), barH))
            drawRect(hardColor, Offset(hardX, barTop), Size((deadlyX - hardX).coerceAtLeast(0f), barH))
            drawRect(deadlyColor, Offset(deadlyX, barTop), Size((totalW - deadlyX).coerceAtLeast(0f), barH))

            val needleX = needleFraction * totalW
            drawLine(
                color = needleColor,
                start = Offset(needleX, 0f),
                end = Offset(needleX, size.height),
                strokeWidth = 3.5.dp.toPx(),
            )
            drawCircle(
                color = BurnishedBrassAccent,
                radius = 5.dp.toPx(),
                center = Offset(needleX, barTop + barH / 2f),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.threshold_easy_val, result.easyThreshold),
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            )
            Text(
                text = stringResource(R.string.threshold_med_val, result.mediumThreshold),
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            )
            Text(
                text = stringResource(R.string.threshold_hard_val, result.hardThreshold),
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            )
            Text(
                text = stringResource(R.string.threshold_deadly_val, result.deadlyThreshold),
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            )
        }
    }
}
