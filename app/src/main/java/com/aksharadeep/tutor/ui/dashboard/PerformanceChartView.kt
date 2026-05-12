package com.aksharadeep.tutor.ui.dashboard

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class PerformanceChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var scores: List<Int> = emptyList()

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9C27B0")
        style = Paint.Style.STROKE
        strokeWidth = 5f
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#269C27B0")
        style = Paint.Style.FILL
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9C27B0")
        style = Paint.Style.FILL
    }
    private val dotBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E8E8E8")
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
        pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9E9E9E")
        textSize = 26f
        textAlign = Paint.Align.RIGHT
    }
    private val scoreLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6750A4")
        textSize = 24f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#BDBDBD")
        textSize = 32f
        textAlign = Paint.Align.CENTER
    }

    fun setScores(scores: List<Int>) {
        this.scores = scores.takeLast(8)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (scores.size < 2) { drawEmpty(canvas); return }

        val padL = 52f; val padR = 16f; val padT = 28f; val padB = 20f
        val chartW = width - padL - padR
        val chartH = height - padT - padB

        // Grid lines at 0, 25, 50, 75, 100
        for (pct in listOf(0, 25, 50, 75, 100)) {
            val y = padT + chartH * (1f - pct / 100f)
            canvas.drawLine(padL, y, padL + chartW, y, gridPaint)
            canvas.drawText("$pct", padL - 6f, y + labelPaint.textSize / 3f, labelPaint)
        }

        val n = scores.size
        val xStep = chartW / (n - 1).toFloat()

        fun xOf(i: Int) = padL + i * xStep
        fun yOf(s: Int) = padT + chartH * (1f - s / 100f)

        // Fill area under line
        val fillPath = Path()
        fillPath.moveTo(xOf(0), padT + chartH)
        fillPath.lineTo(xOf(0), yOf(scores[0]))
        for (i in 1 until n) fillPath.lineTo(xOf(i), yOf(scores[i]))
        fillPath.lineTo(xOf(n - 1), padT + chartH)
        fillPath.close()
        canvas.drawPath(fillPath, fillPaint)

        // Draw connecting line
        val linePath = Path()
        linePath.moveTo(xOf(0), yOf(scores[0]))
        for (i in 1 until n) linePath.lineTo(xOf(i), yOf(scores[i]))
        canvas.drawPath(linePath, linePaint)

        // Draw dots + score labels
        for (i in 0 until n) {
            val x = xOf(i); val y = yOf(scores[i])
            canvas.drawCircle(x, y, 9f, dotBorderPaint)
            canvas.drawCircle(x, y, 6f, dotPaint)
            canvas.drawText("${scores[i]}", x, y - 14f, scoreLabelPaint)
        }
    }

    private fun drawEmpty(canvas: Canvas) {
        canvas.drawText("Take quizzes to see your", width / 2f, height / 2f - 18f, emptyPaint)
        canvas.drawText("performance trend here", width / 2f, height / 2f + 18f, emptyPaint)
    }
}
