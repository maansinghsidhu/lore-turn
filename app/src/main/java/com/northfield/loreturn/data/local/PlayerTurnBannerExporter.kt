package com.northfield.loreturn.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.loreturn.domain.engine.InitiativeEngine
import com.northfield.loreturn.domain.engine.QrMatrixEncoder
import com.northfield.loreturn.domain.model.Campaign
import com.northfield.loreturn.domain.model.CombatState
import com.northfield.loreturn.domain.model.Combatant
import com.northfield.loreturn.domain.model.EncounterDifficultyResult
import com.northfield.loreturn.domain.model.NpcEntry
import java.io.File
import java.io.FileOutputStream

/**
 * Generates shareable Live Player-View Turn Banner PNG (with embedded QR code)
 * and formatted Pro PDF Campaign Session Dossiers via FileProvider.
 */
object PlayerTurnBannerExporter {

    private data class BannerRowDraw(
        val width: Int,
        val y: Float,
        val rank: Int,
        val combatant: Combatant,
        val isActive: Boolean,
        val hideMonsterHp: Boolean,
    )

    fun generateTurnBannerPngUri(
        context: Context,
        combatState: CombatState,
        hideMonsterHp: Boolean,
    ): Uri {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        drawBannerFrame(canvas, width, height, combatState.encounterTitle, combatState.round)

        val sorted = InitiativeEngine.sortTurnOrder(combatState.combatants).take(8)
        var y = 260f
        sorted.forEachIndexed { idx, combatant ->
            drawBannerRow(
                canvas = canvas,
                row = BannerRowDraw(
                    width = width,
                    y = y,
                    rank = idx + 1,
                    combatant = combatant,
                    isActive = combatant.id == combatState.activeCombatantId,
                    hideMonsterHp = hideMonsterHp,
                ),
            )
            y += 108f
        }

        val activeName = sorted.firstOrNull { it.id == combatState.activeCombatantId }?.name?.take(12) ?: "TABLE"
        val qrPayload = "LT|R${combatState.round}|$activeName"
        drawQrMatrix(canvas, width, height, qrPayload)

        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#554B43")
            textSize = 26f
        }
        canvas.drawText("LoreTurn DM Screen · Player Table Snapshot", 88f, height - 132f, footPaint)
        canvas.drawText("Scan QR for Live Round ${combatState.round} Order", 88f, height - 92f, footPaint)

        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(outDir, "loreturn_turn_banner_r${combatState.round}.png")
        FileOutputStream(outFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
        }
        bitmap.recycle()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

    private fun drawBannerFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        encounterTitle: String,
        round: Int,
    ) {
        canvas.drawColor(Color.parseColor("#18151A"))
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F7F3EA") }
        canvas.drawRoundRect(RectF(40f, 40f, width - 40f, height - 40f), 36f, 36f, cardPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.parseColor("#C29545")
        }
        canvas.drawRoundRect(RectF(52f, 52f, width - 52f, height - 52f), 28f, 28f, borderPaint)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8E243B")
            textSize = 52f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("LORETURN · ROUND $round", 88f, 132f, headerPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#554B43")
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(encounterTitle.take(36), 88f, 184f, subPaint)
    }

    private fun drawBannerRow(canvas: Canvas, row: BannerRowDraw) {
        val rowBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (row.isActive) Color.parseColor("#8E243B") else Color.parseColor("#EFE8D8")
        }
        canvas.drawRoundRect(RectF(84f, row.y, row.width - 84f, row.y + 92f), 18f, 18f, rowBg)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (row.isActive) Color.WHITE else Color.parseColor("#1D1815")
            textSize = 32f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (row.isActive) Color.parseColor("#F5DFB0") else Color.parseColor("#785616")
            textSize = 30f
            typeface = Typeface.MONOSPACE
        }

        val prefix = if (row.isActive) "▶ " else "${row.rank}. "
        canvas.drawText("$prefix${row.combatant.name.take(24)}", 110f, row.y + 56f, textPaint)

        val statusLabel = resolvePlayerStatusLabel(row.combatant, row.hideMonsterHp)
        canvas.drawText("INIT ${row.combatant.initiativeTotal} · $statusLabel", 650f, row.y + 56f, monoPaint)
    }

    private fun resolvePlayerStatusLabel(combatant: Combatant, hideMonsterHp: Boolean): String {
        if (combatant.isPlayer || !hideMonsterHp) {
            return "HP ${combatant.currentHp}/${combatant.maxHp}"
        }
        val pct = if (combatant.maxHp > 0) (combatant.currentHp * 100) / combatant.maxHp else 0
        return when {
            combatant.currentHp <= 0 -> "DEFEATED"
            pct <= 50 -> "BLOODIED"
            else -> "HEALTHY"
        }
    }

    private fun drawQrMatrix(canvas: Canvas, width: Int, height: Int, payload: String) {
        val qrGrid = QrMatrixEncoder.encode(payload)
        val qrSizePx = 175f
        val qrLeft = width - 84f - qrSizePx
        val qrTop = height - 84f - qrSizePx
        val cell = qrSizePx / qrGrid.size.toFloat()
        val darkPaint = Paint().apply { color = Color.parseColor("#1D1815") }
        val lightPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRect(qrLeft - 8f, qrTop - 8f, qrLeft + qrSizePx + 8f, qrTop + qrSizePx + 8f, lightPaint)
        for (r in qrGrid.indices) {
            for (c in qrGrid[r].indices) {
                if (qrGrid[r][c]) {
                    canvas.drawRect(
                        qrLeft + c * cell,
                        qrTop + r * cell,
                        qrLeft + (c + 1) * cell,
                        qrTop + (r + 1) * cell,
                        darkPaint,
                    )
                }
            }
        }
    }

    fun generateSessionDossierPdfUri(
        context: Context,
        campaign: Campaign,
        combatState: CombatState,
        difficulty: EncounterDifficultyResult,
        codexEntries: List<NpcEntry>,
    ): Uri {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8E243B")
            textSize = 22f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D1815")
            textSize = 14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#332D29")
            textSize = 11f
        }

        var y = 52f
        canvas.drawText("${campaign.name} — Session Dossier", 40f, y, titlePaint)
        y += 26f
        canvas.drawText(
            "Party: ${campaign.partySize} Lv${campaign.partyLevel} · " +
                "Encounter: ${combatState.encounterTitle} (Round ${combatState.round})",
            40f,
            y,
            bodyPaint,
        )
        y += 18f
        canvas.drawText(
            "Difficulty: ${difficulty.difficulty.name} · ${difficulty.adjustedXp} adj XP (${difficulty.multiplier}x)",
            40f,
            y,
            bodyPaint,
        )
        y += 28f

        canvas.drawText("Combat Roster & Stat Cards", 40f, y, sectionPaint)
        y += 18f
        InitiativeEngine.sortTurnOrder(combatState.combatants).take(12).forEach { c ->
            canvas.drawText(
                "• [Init ${c.initiativeTotal}] ${c.name} — HP ${c.currentHp}/${c.maxHp}, AC ${c.armorClass}",
                48f,
                y,
                bodyPaint,
            )
            y += 16f
        }

        y += 14f
        canvas.drawText("NPC & Location Codex (${codexEntries.size})", 40f, y, sectionPaint)
        y += 18f
        codexEntries.take(10).forEach { npc ->
            if (y < 790f) {
                canvas.drawText(
                    "• ${npc.name} (${npc.disposition.name} · ${npc.faction}): ${npc.questHook.take(64)}",
                    48f,
                    y,
                    bodyPaint,
                )
                y += 16f
            }
        }

        doc.finishPage(page)
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(outDir, "loreturn_session_dossier.pdf")
        FileOutputStream(outFile).use { stream ->
            doc.writeTo(stream)
        }
        doc.close()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

    fun writeTextExportUri(context: Context, filename: String, content: String): Uri {
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(outDir, filename)
        outFile.writeText(content)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }
}
