package com.mkflights.ticket

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import java.io.File
import java.io.FileOutputStream

object TicketPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_LEFT = 50f
    private const val MARGIN_RIGHT = 545f
    private const val CONTENT_WIDTH = MARGIN_RIGHT - MARGIN_LEFT // 495f

    private val COLOR_NAVY = Color.parseColor("#111827")
    private val COLOR_RED = Color.parseColor("#C41E22")
    private val COLOR_GRAY_DARK = Color.parseColor("#374151")
    private val COLOR_GRAY_MUTED = Color.parseColor("#6B7280")
    private val COLOR_BORDER_LIGHT = Color.parseColor("#E5E7EB")
    private val COLOR_CARD_BORDER = Color.parseColor("#9CA3AF")
    private val COLOR_NOTICE_BG = Color.parseColor("#F8F9FA")

    fun generate(data: TicketData, outputFile: File): File {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        canvas.drawColor(Color.WHITE)

        drawHeader(canvas, data)
        drawRedDivider(canvas)
        drawFlightItinerarySection(canvas, data)
        val tableBottomY = drawPassengerDetailsSection(canvas, data)
        drawNoticeBox(canvas, data, tableBottomY + 20f)
        drawFooter(canvas, data)

        document.finishPage(page)
        outputFile.parentFile?.mkdirs()
        FileOutputStream(outputFile).use { out ->
            document.writeTo(out)
        }
        document.close()
        return outputFile
    }

    private fun drawHeader(canvas: Canvas, data: TicketData) {
        // Logo box
        val logoRect = RectF(MARGIN_LEFT, 48f, MARGIN_LEFT + 66f, 90f)
        val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_NAVY
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        canvas.drawRect(logoRect, boxStroke)

        val logoTop = data.logoTopText.trim()
        val logoMkPaintDark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_NAVY
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textSize = 18.5f
        }
        val logoMkPaintRed = Paint(logoMkPaintDark).apply {
            color = COLOR_RED
        }
        if (logoTop.length >= 2) {
            val firstChar = logoTop.substring(0, 1)
            val restChars = logoTop.substring(1)
            val w1 = logoMkPaintDark.measureText(firstChar)
            val w2 = logoMkPaintRed.measureText(restChars)
            val startX = logoRect.centerX() - (w1 + w2) / 2f
            canvas.drawText(firstChar, startX, 71f, logoMkPaintDark)
            canvas.drawText(restChars, startX + w1, 71f, logoMkPaintRed)
        } else {
            logoMkPaintRed.textAlign = Paint.Align.CENTER
            canvas.drawText(logoTop, logoRect.centerX(), 71f, logoMkPaintRed)
        }

        val spacedLogoBottom = data.logoBottomText.trim().toCharArray().joinToString(" ")
        val logoFlightsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_RED
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 6.2f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(spacedLogoBottom, logoRect.centerX(), 83f, logoFlightsPaint)

        // Brand title & subtitle
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_NAVY
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 17.5f
        }
        canvas.drawText(data.brandTitle, MARGIN_LEFT + 78f, 67f, titlePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_GRAY_MUTED
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = 8.4f
            letterSpacing = 0.08f
        }
        canvas.drawText(data.brandSubtitle, MARGIN_LEFT + 78f, 83f, subtitlePaint)

        // PNR Box
        val pnrRect = RectF(MARGIN_RIGHT - 163f, 46f, MARGIN_RIGHT, 94f)
        canvas.drawRect(pnrRect, boxStroke)

        val pnrLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_RED
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 7.4f
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.04f
        }
        canvas.drawText(data.pnrBoxLabel, pnrRect.centerX(), 61f, pnrLabelPaint)

        val pnrValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_NAVY
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = 14.5f
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
        }
        canvas.drawText(data.pnr.trim(), pnrRect.centerX(), 81f, pnrValuePaint)
    }

    private fun drawRedDivider(canvas: Canvas) {
        val redLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_RED
            strokeWidth = 1.8f
        }
        canvas.drawLine(MARGIN_LEFT, 109f, MARGIN_RIGHT, 109f, redLine)
    }

    private fun drawSectionHeader(canvas: Canvas, title: String, topY: Float) {
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_RED
            style = Paint.Style.FILL
        }
        canvas.drawRect(MARGIN_LEFT, topY, MARGIN_LEFT + 2.8f, topY + 17f, barPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_NAVY
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 11.2f
            letterSpacing = 0.06f
        }
        canvas.drawText(title, MARGIN_LEFT + 9f, topY + 13f, textPaint)
    }

    private fun drawFlightItinerarySection(canvas: Canvas, data: TicketData) {
        drawSectionHeader(canvas, data.sectionItineraryTitle, 126f)

        val cardTop = 154f
        val cardBottom = 268f
        val cardRect = RectF(MARGIN_LEFT, cardTop, MARGIN_RIGHT, cardBottom)
        val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_CARD_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        canvas.drawRect(cardRect, cardBorder)

        // Flight header text inside card
        val flightMetaText = buildString {
            if (data.flightPrefix.isNotBlank()) {
                append(data.flightPrefix.trim())
                append(" — ")
            }
            append(data.flightDate.trim())
            if (data.airlineFlight.isNotBlank()) {
                append(" | ")
                append(data.airlineFlight.trim())
            }
        }
        val flightMetaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_GRAY_DARK
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = 9.0f
        }
        canvas.drawText(flightMetaText, MARGIN_LEFT + 14f, 176f, flightMetaPaint)

        // Fare badge (e.g. ECONOMY / BASIC)
        val badgeText = data.fareClass.trim().uppercase()
        if (badgeText.isNotEmpty()) {
            val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 7.8f
                letterSpacing = 0.06f
            }
            val textW = badgeTextPaint.measureText(badgeText)
            val badgeRight = MARGIN_RIGHT - 14f
            val badgeLeft = badgeRight - textW - 20f
            val badgeRect = RectF(badgeLeft, 163.5f, badgeRight, 180.5f)
            val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_NAVY
                style = Paint.Style.FILL
            }
            canvas.drawRect(badgeRect, badgeBg)
            canvas.drawText(badgeText, badgeLeft + 10f, 175f, badgeTextPaint)
        }

        // Inner subtle divider
        val innerLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER_LIGHT
            strokeWidth = 0.7f
        }
        canvas.drawLine(MARGIN_LEFT + 14f, 190f, MARGIN_RIGHT - 14f, 190f, innerLine)

        // Airport codes, cities, times
        val codePaintLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_NAVY
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 22f
            textAlign = Paint.Align.LEFT
        }
        val codePaintRight = Paint(codePaintLeft).apply {
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(data.originCode.trim().uppercase(), MARGIN_LEFT + 14f, 221f, codePaintLeft)
        canvas.drawText(data.destinationCode.trim().uppercase(), MARGIN_RIGHT - 14f, 221f, codePaintRight)

        val cityPaintLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_RED
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 9.2f
            textAlign = Paint.Align.LEFT
        }
        val cityPaintRight = Paint(cityPaintLeft).apply {
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(data.originCity.trim(), MARGIN_LEFT + 14f, 238f, cityPaintLeft)
        canvas.drawText(data.destinationCity.trim(), MARGIN_RIGHT - 14f, 238f, cityPaintRight)

        val timePaintLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_NAVY
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 12.2f
            letterSpacing = 0.05f
            textAlign = Paint.Align.LEFT
        }
        val timePaintRight = Paint(timePaintLeft).apply {
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(data.departureTime.trim(), MARGIN_LEFT + 14f, 256f, timePaintLeft)
        canvas.drawText(data.arrivalTime.trim(), MARGIN_RIGHT - 14f, 256f, timePaintRight)

        // Center Duration & Direct
        val centerX = (MARGIN_LEFT + MARGIN_RIGHT) / 2f
        val durationLabel = "${data.durationPrefix.trim()} ${data.duration.trim().uppercase()}"
        val durationPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_GRAY_MUTED
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 7.8f
            letterSpacing = 0.05f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(durationLabel, centerX, 223f, durationPaint)

        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_RED
            strokeWidth = 1.2f
            style = Paint.Style.STROKE
            pathEffect = DashPathEffect(floatArrayOf(4.5f, 4.5f), 0f)
        }
        canvas.drawLine(centerX - 72f, 234f, centerX + 72f, 234f, dashPaint)

        val directPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_GRAY_DARK
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8.2f
            letterSpacing = 0.05f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(data.stopType.trim().uppercase(), centerX, 249f, directPaint)
    }

    private fun drawPassengerDetailsSection(canvas: Canvas, data: TicketData): Float {
        drawSectionHeader(canvas, data.sectionPassengerTitle, 286f)

        var currentY = 313f
        val headerHeight = 26f
        val headerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_NAVY
            style = Paint.Style.FILL
        }
        canvas.drawRect(MARGIN_LEFT, currentY, MARGIN_RIGHT, currentY + headerHeight, headerBg)

        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8.2f
            letterSpacing = 0.05f
        }
        val col2X = MARGIN_LEFT + 170f
        canvas.drawText(data.tableHeaderField, MARGIN_LEFT + 10f, currentY + 16.5f, headerTextPaint)
        canvas.drawText(data.tableHeaderInfo, col2X, currentY + 16.5f, headerTextPaint)

        currentY += headerHeight

        val activePassengers = data.passengers.filter {
            it.fullName.isNotBlank() || it.passportNumber.isNotBlank()
        }.ifEmpty {
            if (data.fullName.isNotBlank() || data.passportNumber.isNotBlank()) {
                listOf(PassengerEntry(data.fullName, data.passportNumber))
            } else {
                emptyList()
            }
        }

        val rows = buildList {
            if (activePassengers.size == 1) {
                val p = activePassengers.first()
                if (p.fullName.isNotBlank()) add(Triple(data.labelFullName, p.fullName.trim(), ""))
                if (p.passportNumber.isNotBlank()) add(Triple(data.labelPassport, p.passportNumber.trim(), ""))
            } else {
                activePassengers.forEachIndexed { idx, p ->
                    val label = "PASSENGER ${idx + 1}"
                    add(Triple(label, p.fullName.trim(), p.passportNumber.trim()))
                }
            }
            if (data.eTicketNumber.isNotBlank()) add(Triple(data.labelETicket, data.eTicketNumber.trim(), ""))
            if (data.bookingDate.isNotBlank()) add(Triple(data.labelBookingDate, data.bookingDate.trim(), ""))
            if (data.pinCode.isNotBlank()) add(Triple(data.labelPinCode, data.pinCode.trim(), ""))
            if (data.baggageAllowance.isNotBlank()) add(Triple(data.labelBaggage, data.baggageAllowance.trim(), ""))
        }

        val fieldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_GRAY_MUTED
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8.4f
            letterSpacing = 0.03f
        }
        val valueTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_NAVY
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 9.0f
        }
        val passportTagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_GRAY_DARK
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8.6f
            textAlign = Paint.Align.RIGHT
        }
        val rowDividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER_LIGHT
            strokeWidth = 0.7f
        }

        val fullValueColWidth = (MARGIN_RIGHT - col2X - 10f).toInt()

        rows.forEachIndexed { index, (label, value, passport) ->
            val hasPassportSide = passport.isNotBlank()
            val passportDisplay = if (hasPassportSide) "Passport: $passport" else ""
            val passportWidth = if (hasPassportSide) passportTagPaint.measureText(passportDisplay) + 12f else 0f
            val nameColWidth = maxOf(80, (fullValueColWidth - passportWidth).toInt())

            val layout = StaticLayout.Builder
                .obtain(value, 0, value.length, valueTextPaint, nameColWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(3f, 1.1f)
                .build()

            val rowHeight = maxOf(28f, layout.height + 16f)
            canvas.drawText(label, MARGIN_LEFT + 10f, currentY + 17.5f, fieldPaint)

            canvas.save()
            canvas.translate(col2X, currentY + 9f)
            layout.draw(canvas)
            canvas.restore()

            if (hasPassportSide) {
                canvas.drawText(passportDisplay, MARGIN_RIGHT - 10f, currentY + 17.5f, passportTagPaint)
            }

            currentY += rowHeight
            if (index < rows.lastIndex) {
                canvas.drawLine(MARGIN_LEFT, currentY, MARGIN_RIGHT, currentY, rowDividerPaint)
            }
        }

        val tableBottomPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_NAVY
            strokeWidth = 1.2f
        }
        canvas.drawLine(MARGIN_LEFT, currentY, MARGIN_RIGHT, currentY, tableBottomPaint)
        return currentY
    }

    private fun drawNoticeBox(canvas: Canvas, data: TicketData, topY: Float) {
        val effectiveTime = data.noticeTime.trim().ifEmpty { data.departureTime.trim() }
        val ssb = SpannableStringBuilder()

        fun appendStyled(text: String, color: Int, bold: Boolean) {
            val start = ssb.length
            ssb.append(text)
            val end = ssb.length
            ssb.setSpan(ForegroundColorSpan(color), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            if (bold) {
                ssb.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }

        appendStyled("${data.noticePrefix.trim()} ", COLOR_RED, true)
        appendStyled("${data.noticeBeforeAirport.trim()} ", COLOR_GRAY_DARK, false)
        appendStyled("${data.noticeAirport.trim()} ", COLOR_GRAY_DARK, false)
        appendStyled("${data.noticeBetweenAirportAndHours.trim()} ", COLOR_GRAY_DARK, false)
        appendStyled("${data.noticeHours.trim()} ", COLOR_NAVY, true)
        appendStyled("${data.noticeBetweenHoursAndTime.trim()} (", COLOR_GRAY_DARK, false)
        appendStyled(effectiveTime, COLOR_NAVY, true)
        appendStyled(").", COLOR_GRAY_DARK, false)

        val noticeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = 8.7f
        }
        val textWidth = (CONTENT_WIDTH - 28f).toInt()
        val layout = StaticLayout.Builder
            .obtain(ssb, 0, ssb.length, noticeTextPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(3.5f, 1.15f)
            .build()

        val boxHeight = layout.height + 24f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_NOTICE_BG
            style = Paint.Style.FILL
        }
        canvas.drawRect(MARGIN_LEFT, topY, MARGIN_RIGHT, topY + boxHeight, bgPaint)

        val leftBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_NAVY
            style = Paint.Style.FILL
        }
        canvas.drawRect(MARGIN_LEFT, topY, MARGIN_LEFT + 3f, topY + boxHeight, leftBarPaint)

        canvas.save()
        canvas.translate(MARGIN_LEFT + 14f, topY + 12f)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawFooter(canvas: Canvas, data: TicketData) {
        val footerDivider = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER_LIGHT
            strokeWidth = 0.8f
        }
        canvas.drawLine(MARGIN_LEFT, 786f, MARGIN_RIGHT, 786f, footerDivider)

        val footerPaintLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_GRAY_MUTED
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = 8.3f
            textAlign = Paint.Align.LEFT
        }
        val footerPaintRight = Paint(footerPaintLeft).apply {
            textAlign = Paint.Align.RIGHT
        }

        val leftText = "${data.footerBrandPrefix.trim()} (PNR: ${data.pnr.trim()})"
        canvas.drawText(leftText, MARGIN_LEFT, 804f, footerPaintLeft)
        canvas.drawText(data.footerPageText.trim(), MARGIN_RIGHT, 804f, footerPaintRight)
    }
}
