package com.aksharadeep.tutor.ui.strengthmap

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class RadarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : View(context, attrs, defStyle) {

    private var labels: List<String> = emptyList()
    private var values: List<Float> = emptyList()
    private val gridLevels = 5

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E0E0E0")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#BDBDBD")
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
    }
    private val dataFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#609C27B0")
        style = Paint.Style.FILL
    }
    private val dataStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9C27B0")
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9C27B0")
        style = Paint.Style.FILL
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A1C1E")
        textSize = 30f
        textAlign = Paint.Align.CENTER
    }
    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#BDBDBD")
        textSize = 36f
        textAlign = Paint.Align.CENTER
    }

    fun setData(labels: List<String>, values: List<Float>) {
        this.labels = labels
        this.values = values
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val n = labels.size
        if (n < 3) {
            canvas.drawText("Take quizzes to", width / 2f, height / 2f - 22f, emptyPaint)
            canvas.drawText("unlock your Strength Map!", width / 2f, height / 2f + 22f, emptyPaint)
            return
        }

        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) / 2f * 0.52f

        // Grid rings
        for (level in 1..gridLevels) {
            val r = radius * level / gridLevels
            val path = Path()
            for (i in 0 until n) {
                val angle = axisAngle(i, n)
                val x = cx + r * cos(angle)
                val y = cy + r * sin(angle)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            canvas.drawPath(path, gridPaint)
        }

        // Axis lines
        for (i in 0 until n) {
            val angle = axisAngle(i, n)
            canvas.drawLine(cx, cy, cx + radius * cos(angle), cy + radius * sin(angle), axisPaint)
        }

        // Data polygon
        val dataPath = Path()
        val dots = mutableListOf<PointF>()
        for (i in 0 until n) {
            val value = (if (i < values.size) values[i] else 0f).coerceIn(0f, 1f)
            val angle = axisAngle(i, n)
            val r = radius * value
            val x = cx + r * cos(angle)
            val y = cy + r * sin(angle)
            dots.add(PointF(x, y))
            if (i == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
        }
        dataPath.close()
        canvas.drawPath(dataPath, dataFillPaint)
        canvas.drawPath(dataPath, dataStrokePaint)
        dots.forEach { canvas.drawCircle(it.x, it.y, 8f, dotPaint) }

        // Labels
        val labelRadius = radius * 1.28f
        for (i in 0 until n) {
            val angle = axisAngle(i, n)
            val x = cx + labelRadius * cos(angle)
            val y = cy + labelRadius * sin(angle) + labelPaint.textSize / 3f
            canvas.drawText(labels[i], x, y, labelPaint)
        }
    }

    private fun axisAngle(index: Int, total: Int): Float =
        (2 * Math.PI * index / total - Math.PI / 2).toFloat()
}
