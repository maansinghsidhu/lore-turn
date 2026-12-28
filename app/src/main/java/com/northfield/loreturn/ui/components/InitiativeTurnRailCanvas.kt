package com.northfield.loreturn.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.northfield.loreturn.R
import com.northfield.loreturn.domain.model.Combatant
import com.northfield.loreturn.ui.theme.BurnishedBrassAccent
import com.northfield.loreturn.ui.theme.TabularNumTextStyle
import com.northfield.loreturn.ui.theme.WaxCrimsonAccent
import kotlin.math.roundToInt

/**
 * Edge-pinned vertical animated Initiative Turn Rail Canvas showing round sequence,
 * active turn ruby beacon, and per-combatant HP arc rings.
 */
@Composable
fun InitiativeTurnRailCanvas(
    combatants: List<Combatant>,
    activeCombatantId: String?,
    round: Int,
    onSelectCombatant: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeIdx = combatants.indexOfFirst { it.id == activeCombatantId }.coerceAtLeast(0)
    val beaconFraction by animateFloatAsState(
        targetValue = if (combatants.size <= 1) 0.5f else activeIdx.toFloat() / (combatants.size - 1).toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "turnBeaconFraction",
    )

    val spineColor = BurnishedBrassAccent.copy(alpha = 0.55f)
    val activeBeaconColor = WaxCrimsonAccent
    val playerRingColor = MaterialTheme.colorScheme.tertiary
    val enemyRingColor = MaterialTheme.colorScheme.primary
    val trackBg = MaterialTheme.colorScheme.surfaceContainerHigh

    Column(
        modifier = modifier
            .width(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.rail_round_short, round),
            style = TabularNumTextStyle.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
            ),
            modifier = Modifier.testTag("txt_rail_round"),
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp)
                .testTag("canvas_initiative_rail")
                .pointerInput(combatants) {
                    detectTapGestures { offset ->
                        if (combatants.isEmpty()) return@detectTapGestures
                        val slotH = size.height.toFloat() / combatants.size.coerceAtLeast(1)
                        val tappedIdx = (offset.y / slotH).toInt().coerceIn(0, combatants.lastIndex)
                        onSelectCombatant(combatants[tappedIdx].id)
                    }
                },
        ) {
            val centerX = size.width / 2f
            val topPad = 18.dp.toPx()
            val usableH = (size.height - topPad * 2f).coerceAtLeast(1f)

            drawLine(
                color = spineColor,
                start = Offset(centerX, topPad),
                end = Offset(centerX, topPad + usableH),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )

            if (combatants.isNotEmpty()) {
                val beaconY = if (combatants.size == 1) {
                    topPad + usableH / 2f
                } else {
                    topPad + beaconFraction * usableH
                }
                drawCircle(
                    color = activeBeaconColor.copy(alpha = 0.28f),
                    radius = 20.dp.toPx(),
                    center = Offset(centerX, beaconY),
                )

                combatants.forEachIndexed { idx, c ->
                    val y = if (combatants.size == 1) {
                        topPad + usableH / 2f
                    } else {
                        topPad + (idx.toFloat() / (combatants.size - 1).toFloat()) * usableH
                    }
                    val isActive = c.id == activeCombatantId
                    val nodeRadius = if (isActive) 13.dp.toPx() else 9.dp.toPx()

                    drawCircle(
                        color = trackBg,
                        radius = nodeRadius,
                        center = Offset(centerX, y),
                    )
                    val hpRatio = if (c.maxHp > 0) (c.currentHp.toFloat() / c.maxHp.toFloat()).coerceIn(0f, 1f) else 0f
                    val arcColor = if (c.isPlayer) playerRingColor else enemyRingColor
                    drawArc(
                        color = if (c.currentHp <= 0) Color.Gray else arcColor,
                        startAngle = -90f,
                        sweepAngle = 360f * hpRatio,
                        useCenter = false,
                        topLeft = Offset(centerX - nodeRadius, y - nodeRadius),
                        size = Size(nodeRadius * 2f, nodeRadius * 2f),
                        style = Stroke(width = if (isActive) 4.dp.toPx() else 2.5.dp.toPx(), cap = StrokeCap.Round),
                    )
                    if (isActive) {
                        drawCircle(
                            color = activeBeaconColor,
                            radius = 6.dp.toPx(),
                            center = Offset(centerX, y),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Swipe-to-damage/heal HP gesture pill (swipe left for damage, right for heal) with spring snap-back
 * and deterministic tap-friendly visual hint.
 */
@Composable
fun SwipeHpGesturePill(
    combatant: Combatant,
    onHpDelta: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var dragOffsetPx by remember(combatant.id) { mutableFloatStateOf(0f) }
    val animatedOffset by animateFloatAsState(
        targetValue = dragOffsetPx,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "hpPillSwipe",
    )

    val pendingDelta = (dragOffsetPx / 18f).roundToInt().coerceIn(-15, 15)
    val pillBg = when {
        pendingDelta < 0 -> MaterialTheme.colorScheme.errorContainer
        pendingDelta > 0 -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val textColor = when {
        pendingDelta < 0 -> MaterialTheme.colorScheme.onErrorContainer
        pendingDelta > 0 -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(pillBg)
            .pointerInput(combatant.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        val delta = (dragOffsetPx / 18f).roundToInt().coerceIn(-15, 15)
                        if (delta != 0) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onHpDelta(delta)
                        }
                        dragOffsetPx = 0f
                    },
                    onDragCancel = { dragOffsetPx = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        val prevStep = (dragOffsetPx / 18f).roundToInt()
                        dragOffsetPx = (dragOffsetPx + dragAmount).coerceIn(-220f, 220f)
                        val nextStep = (dragOffsetPx / 18f).roundToInt()
                        if (prevStep != nextStep) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                )
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(animatedOffset.roundToInt() / 4, 0) },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (pendingDelta < 0) {
                    stringResource(R.string.swipe_damage_preview, pendingDelta)
                } else {
                    stringResource(R.string.swipe_damage_hint)
                },
                style = TabularNumTextStyle.copy(color = textColor, fontWeight = FontWeight.Bold),
            )
            Text(
                text = "${combatant.currentHp}/${combatant.maxHp}" +
                    if (combatant.tempHp > 0) " (+${combatant.tempHp})" else "",
                style = TabularNumTextStyle.copy(color = textColor, fontWeight = FontWeight.Bold),
            )
            Text(
                text = if (pendingDelta > 0) {
                    stringResource(R.string.swipe_heal_preview, pendingDelta)
                } else {
                    stringResource(R.string.swipe_heal_hint)
                },
                style = TabularNumTextStyle.copy(color = textColor, fontWeight = FontWeight.Bold),
            )
        }
    }
}
