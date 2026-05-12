package com.aksharadeep.tutor.ui.charts

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class SubjectBarChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    data class ChapterBar(val name: String, val score: Int, val attempted: Boolean)

    private var bars: List<ChapterBar> = emptyList()

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val bgPaint  = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F3F0F7"); style = Paint.Style.FILL
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E0E0E0"); style = Paint.Style.STROKE; strokeWidth = 1.5f
        pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#44474E"); textSize = 22f; textAlign = Paint.Align.CENTER
    }
    private val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A1C1E"); textSize = 22f; textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#BDBDBD"); textSize = 30f; textAlign = Paint.Align.CENTER
    }

    fun setData(bars: List<ChapterBar>) { this.bars = bars; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (bars.isEmpty()) {
            canvas.drawText("Take quizzes to see", width / 2f, height / 2f - 18f, emptyPaint)
            canvas.drawText("subject performance", width / 2f, height / 2f + 18f, emptyPaint)
            return
        }

        val padL = 12f; val padR = 12f; val padT = 24f; val padB = 36f
        val chartW = width - padL - padR
        val chartH = height - padT - padB
        val n = bars.size
        val barW = (chartW / n) * 0.6f
        val gap  = (chartW / n) * 0.4f

        // Background
        canvas.drawRoundRect(0f, 0f, width.toFloat(), height.toFloat(), 16f, 16f, bgPaint)

        // 70% threshold line
        val threshold70Y = padT + chartH * (1f - 70f / 100f)
        canvas.drawLine(padL, threshold70Y, padL + chartW, threshold70Y, gridPaint)
        scorePaint.textSize = 20f
        scorePaint.color = Color.parseColor("#9E9E9E")
        canvas.drawText("70%", padL + chartW + 4f, threshold70Y + 7f, scorePaint)
        scorePaint.textSize = 22f

        bars.forEachIndexed { i, bar ->
            val left  = padL + i * (barW + gap) + gap / 2f
            val right = left + barW
            val barH  = if (bar.attempted) chartH * bar.score / 100f else chartH * 0.05f

            barPaint.color = when {
                !bar.attempted        -> Color.parseColor("#E0E0E0")
                bar.score >= 70       -> Color.parseColor("#4CAF50")
                bar.score >= 40       -> Color.parseColor("#FF9800")
                else                  -> Color.parseColor("#F44336")
            }

            val rect = RectF(left, padT + chartH - barH, right, padT + chartH)
            canvas.drawRoundRect(rect, 6f, 6f, barPaint)

            // Score above bar
            if (bar.attempted) {
                scorePaint.color = barPaint.color
                canvas.drawText("${bar.score}%", (left + right) / 2f, rect.top - 6f, scorePaint)
            }

            // Label below
            val label = bar.name.take(4)
            canvas.drawText(label, (left + right) / 2f, padT + chartH + padB - 8f, labelPaint)
        }
    }
}
