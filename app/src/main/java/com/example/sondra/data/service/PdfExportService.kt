package com.example.sondra.data.service

import android.content.Context
import com.example.sondra.core.constants.AppConstants
import com.example.sondra.core.utils.DateUtils
import com.example.sondra.domain.model.ActionItem
import com.example.sondra.domain.model.Recording
import com.example.sondra.domain.model.Summary
import com.example.sondra.domain.model.TranscriptSegment
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Text
import com.itextpdf.layout.properties.TextAlignment
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PdfExportService @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    fun export(
        recording: Recording,
        segments: List<TranscriptSegment>,
        summary: Summary?,
        actionItems: List<ActionItem>
    ): File {
        val exportsDir = File(context.cacheDir, AppConstants.EXPORTS_DIR).also { it.mkdirs() }
        val pdfFile = File(exportsDir, "${recording.id}.pdf")

        val writer = PdfWriter(pdfFile)
        val pdfDoc = PdfDocument(writer)
        val doc = Document(pdfDoc, PageSize.A4)
        doc.setMargins(40f, 40f, 40f, 40f)

        val fontBold = PdfFontFactory.createFont(
            context.assets.open("fonts/NotoSans-Bold.ttf").readBytes(),
            com.itextpdf.io.font.PdfEncodings.IDENTITY_H,
            PdfFontFactory.EmbeddingStrategy.FORCE_EMBEDDED
        )
        val fontRegular = PdfFontFactory.createFont(
            context.assets.open("fonts/NotoSans-Regular.ttf").readBytes(),
            com.itextpdf.io.font.PdfEncodings.IDENTITY_H,
            PdfFontFactory.EmbeddingStrategy.FORCE_EMBEDDED
        )
        val fontMono = PdfFontFactory.createFont(
            context.assets.open("fonts/NotoSansMono-Regular.ttf").readBytes(),
            com.itextpdf.io.font.PdfEncodings.IDENTITY_H,
            PdfFontFactory.EmbeddingStrategy.FORCE_EMBEDDED
        )

        // Title
        doc.add(
            Paragraph(recording.title)
                .setFont(fontBold)
                .setFontSize(18f)
                .setMarginBottom(4f)
        )

        // Metadata line
        val meta = buildString {
            append(DateUtils.formatFull(recording.createdAt))
            if (recording.durationMs > 0) append("  |  ${DateUtils.formatDuration(recording.durationMs)}")
            if (recording.speakerCount > 0) append("  |  ${recording.speakerCount} speaker(s)")
        }
        doc.add(
            Paragraph(meta)
                .setFont(fontMono)
                .setFontSize(9f)
                .setFontColor(ColorConstants.GRAY)
                .setMarginBottom(20f)
        )

        // Transcript section
        if (segments.isNotEmpty()) {
            doc.add(
                Paragraph("TRANSCRIPT")
                    .setFont(fontBold)
                    .setFontSize(11f)
                    .setFontColor(ColorConstants.DARK_GRAY)
                    .setMarginBottom(8f)
            )
            segments.sortedBy { it.startMs }.forEach { seg ->
                val header = Text("[SPK_${seg.speakerId + 1}]  ${DateUtils.formatTimestamp(seg.startMs)}\n")
                    .setFont(fontMono).setFontSize(8f).setFontColor(ColorConstants.GRAY)
                val body = Text(seg.text + "\n")
                    .setFont(fontRegular).setFontSize(11f)
                doc.add(Paragraph().add(header).add(body).setMarginBottom(6f))
            }
        }

        // Summary section
        if (summary != null && summary.fullSummary.isNotBlank()) {
            doc.add(Paragraph(" ").setMarginBottom(8f))
            doc.add(
                Paragraph("SUMMARY")
                    .setFont(fontBold).setFontSize(11f)
                    .setFontColor(ColorConstants.DARK_GRAY)
                    .setMarginBottom(8f)
            )
            doc.add(
                Paragraph(summary.fullSummary)
                    .setFont(fontRegular).setFontSize(11f).setMarginBottom(12f)
            )
            if (summary.keyPoints.isNotEmpty()) {
                doc.add(
                    Paragraph("KEY POINTS")
                        .setFont(fontBold).setFontSize(10f)
                        .setFontColor(ColorConstants.DARK_GRAY)
                        .setMarginBottom(6f)
                )
                summary.keyPoints.forEach { point ->
                    doc.add(
                        Paragraph("- $point")
                            .setFont(fontRegular).setFontSize(11f)
                            .setMarginLeft(12f).setMarginBottom(3f)
                    )
                }
            }
        }

        // Action items section
        if (actionItems.isNotEmpty()) {
            doc.add(Paragraph(" ").setMarginBottom(8f))
            doc.add(
                Paragraph("ACTION ITEMS")
                    .setFont(fontBold).setFontSize(11f)
                    .setFontColor(ColorConstants.DARK_GRAY)
                    .setMarginBottom(6f)
            )
            actionItems.forEach { item ->
                val prefix = if (item.isDone) "[x] " else "[ ] "
                doc.add(
                    Paragraph(prefix + item.text)
                        .setFont(fontRegular).setFontSize(11f)
                        .setMarginLeft(12f).setMarginBottom(3f)
                )
            }
        }

        // Footer
        doc.add(
            Paragraph("\nGenerated by Sondra")
                .setFont(fontMono).setFontSize(8f)
                .setFontColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER)
        )

        doc.close()
        return pdfFile
    }
}
