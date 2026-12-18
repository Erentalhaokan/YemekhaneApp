package com.example.yemekhane.ui.home

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.example.yemekhane.R
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.OccupancyLevel
import com.example.yemekhane.data.ServiceHours
import com.example.yemekhane.data.levelOf

/**
 * Günün 9 dilimini çubuklarla gösterir. Her çubuk kendi düzeyinin renginde ve soluktur;
 * o anki dilim tam renkli ve üstünde yüzdesi yazılı. Ekran okuyucu özeti kartın açıklamasında verilir.
 */
internal class SlotChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var percents: List<Int> = ServiceHours.DEFAULT_PERCENTS
    private var current: Int? = null

    private val levelColors = mapOf(
        OccupancyLevel.QUIET to ContextCompat.getColor(context, R.color.occupancy_quiet),
        OccupancyLevel.MODERATE to ContextCompat.getColor(context, R.color.occupancy_moderate),
        OccupancyLevel.BUSY to ContextCompat.getColor(context, R.color.occupancy_busy)
    )
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_secondary)
        textSize = sp(11f)
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = sp(11f)
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val rect = RectF()
    private val corner = dp(3f)
    private val gap = dp(4f)

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    /** [current] o anki dilimin sırası; hizmet saati dışında null. */
    fun show(percents: List<Int>, current: Int?) {
        this.percents = percents
        this.current = current
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val wanted = (dp(64f) + valuePaint.textSize + labelPaint.textSize + dp(10f)).toInt()
        setMeasuredDimension(
            getDefaultSize(suggestedMinimumWidth, widthMeasureSpec),
            resolveSize(wanted + paddingTop + paddingBottom, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        val left = paddingLeft.toFloat()
        val width = (this.width - paddingLeft - paddingRight).toFloat()
        val top = paddingTop + valuePaint.textSize + dp(4f)
        val labelBaseline = (height - paddingBottom).toFloat() - labelPaint.descent()
        val bottom = labelBaseline - labelPaint.textSize - dp(2f)
        val barWidth = (width - gap * (percents.size - 1)) / percents.size

        percents.forEachIndexed { index, percent ->
            val x = left + index * (barWidth + gap)
            val barTop = bottom - (bottom - top) * percent.coerceIn(2, 100) / 100f
            val color = levelColors.getValue(levelOf(percent))
            barPaint.color = if (index == current) color else ColorUtils.setAlphaComponent(color, 90)
            rect.set(x, barTop, x + barWidth, bottom)
            canvas.drawRoundRect(rect, corner, corner, barPaint)
            if (index == current) {
                canvas.drawText(String.format(Campus.locale, "%%%d", percent), x + barWidth / 2, barTop - dp(4f), valuePaint)
            }
        }

        // Saat başları: 11:00, 12:00, 13:00 çubukların altında; 14:00 sağ uçta.
        listOf(0, 3, 6).forEach { index ->
            labelPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(ServiceHours.slots[index].start.toString(), left + index * (barWidth + gap), labelBaseline, labelPaint)
        }
        labelPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(ServiceHours.CLOSE.toString(), left + width, labelBaseline, labelPaint)
    }

    private fun dp(value: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)
    private fun sp(value: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)
}
