package com.northfield.loreturn.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.loreturn.MainActivity
import com.northfield.loreturn.R
import com.northfield.loreturn.data.local.LoreDatabase
import com.northfield.loreturn.data.local.PreferencesRepository
import com.northfield.loreturn.domain.engine.InitiativeEngine
import kotlinx.coroutines.flow.first

class LoreTurnTableWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = PreferencesRepository(context).getSnapshot()
        val dao = LoreDatabase.getInstance(context).loreDao()
        val combatants = runCatching {
            InitiativeEngine.sortTurnOrder(
                dao.observeCombatants(prefs.activeCampaignId).first().map { it.toDomain() },
            )
        }.getOrDefault(emptyList())

        val activeIdx = combatants.indexOfFirst { it.id == prefs.activeCombatantId }.coerceAtLeast(0)
        val active = combatants.getOrNull(activeIdx)
        val nextUp = if (combatants.size > 1) combatants[(activeIdx + 1) % combatants.size] else null

        val headerText = context.getString(R.string.widget_round_header, prefs.currentRound)
        val activeLabel = active?.let {
            context.getString(R.string.widget_now_acting, it.name, it.currentHp, it.maxHp, it.armorClass)
        } ?: context.getString(R.string.widget_empty_table)
        val nextLabel = nextUp?.let {
            context.getString(R.string.widget_on_deck, it.name, it.initiativeTotal)
        } ?: prefs.encounterTitle

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ColorProvider(Color(0xFF18151A)))
                        .padding(14.dp)
                        .clickable(actionStartActivity<MainActivity>()),
                ) {
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        Text(
                            text = headerText,
                            style = TextStyle(
                                color = ColorProvider(Color(0xFFD9AC5B)),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Text(
                        text = activeLabel,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFF3ECE0)),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = nextLabel,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFC7BCAE)),
                            fontSize = 12.sp,
                        ),
                    )
                }
            }
        }
    }
}

class LoreTurnWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = LoreTurnTableWidget()
}
