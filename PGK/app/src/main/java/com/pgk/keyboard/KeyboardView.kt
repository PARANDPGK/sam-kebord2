package com.pgk.keyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View

class KeyboardView(context: Context, private val onKey: (Key) -> Unit) : View(context) {

    private class Cell(val key: Key, val r: RectF, val hit: RectF)

    private var rows: List<RowDef> = emptyList()
    private val cells = ArrayList<Cell>()
    private var pressed: Cell? = null
    private var longFired = false
    private var shiftOn = false
    private var prefs = Prefs(context)
    private val handler = Handler(Looper.getMainLooper())

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val hint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.LEFT }
    private val density = resources.displayMetrics.density

    private fun dp(v: Float) = v * density
    private fun sp(v: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, resources.displayMetrics)

    fun setLayout(r: List<RowDef>, shift: Boolean) {
        prefs = Prefs(context)
        rows = r
        shiftOn = shift
        pressed = null
        handler.removeCallbacksAndMessages(null)
        requestLayout()
        buildCells()
        invalidate()
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val w = MeasureSpec.getSize(widthSpec)
        val kh = dp(prefs.keyHeight.toFloat())
        val gap = dp(prefs.gap.toFloat())
        var h = dp(6f) + dp(4f)
        for (row in rows) h += row.h * kh + gap
        setMeasuredDimension(w, h.toInt())
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        buildCells()
    }

    private fun buildCells() {
        cells.clear()
        if (width <= 0) return
        val kh = dp(prefs.keyHeight.toFloat())
        val gap = dp(prefs.gap.toFloat())
        val m = dp(4f)
        var y = dp(6f)
        for (row in rows) {
            val rh = row.h * kh
            var total = 0f
            for (k in row.keys) total += k.weight
            val avail = width - 2 * m - gap * (row.keys.size - 1)
            var x = m
            for (k in row.keys) {
                val kw = avail * k.weight / total
                val r = RectF(x, y, x + kw, y + rh)
                val hit = RectF(r.left - gap / 2, r.top - gap / 2, r.right + gap / 2, r.bottom + gap / 2)
                cells.add(Cell(k, r, hit))
                x += kw + gap
            }
            y += rh + gap
        }
    }

    override fun onDraw(canvas: Canvas) {
        val dark = prefs.dark
        val bg = if (dark) 0xFF151516.toInt() else 0xFFE4E4E8.toInt()
        val keyC = if (dark) 0xFF2B2B2D.toInt() else 0xFFFFFFFF.toInt()
        val specC = if (dark) 0xFF1D1D1F.toInt() else 0xFFCFCFD5.toInt()
        val pressC = if (dark) 0xFF48484B.toInt() else 0xFFBDBDC4.toInt()
        val fg = if (dark) 0xFFFFFFFF.toInt() else 0xFF111111.toInt()
        val inv = if (dark) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
        val sub = if (dark) 0xFF9A9A9F.toInt() else 0xFF6B6B72.toInt()
        canvas.drawColor(bg)
        val rad = dp(11f)
        for (c in cells) {
            val k = c.key
            if (k.spacer) continue
            val highlighted = k.act == Act.ENTER || (k.act == Act.SHIFT && shiftOn)
            fill.color = when {
                c === pressed -> pressC
                highlighted -> fg
                k.special -> specC
                else -> keyC
            }
            canvas.drawRoundRect(c.r, rad, rad, fill)
            text.color = if (highlighted && c !== pressed) inv else fg
            text.textSize = sp(
                when {
                    k.act == Act.CHAR && !k.special && c.r.height() < dp(prefs.keyHeight.toFloat()) -> 16f
                    k.act == Act.CHAR && !k.special -> 21f
                    k.act == Act.SPACE -> 14f
                    else -> 17f
                }
            )
            val y = c.r.centerY() - (text.ascent() + text.descent()) / 2
            canvas.drawText(k.label, c.r.centerX(), y, text)
            val a = k.alt
            if (a != null) {
                hint.color = sub
                hint.textSize = sp(10f)
                canvas.drawText(a, c.r.left + dp(5f), c.r.top + dp(13f), hint)
            }
        }
    }

    private fun find(x: Float, y: Float): Cell? {
        for (c in cells) if (!c.key.spacer && c.hit.contains(x, y)) return c
        return null
    }

    private fun fire(k: Key) {
        if (prefs.haptic) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        onKey(k)
    }

    private val repeat = object : Runnable {
        override fun run() {
            val p = pressed ?: return
            fire(p.key)
            handler.postDelayed(this, 55)
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val c = find(e.x, e.y) ?: return true
                pressed = c
                longFired = false
                invalidate()
                val k = c.key
                if (k.act == Act.BACKSPACE) {
                    fire(k)
                    longFired = true
                    handler.postDelayed(repeat, 400)
                } else if (k.alt != null) {
                    handler.postDelayed({
                        if (pressed === c) {
                            longFired = true
                            fire(Key(k.alt, out = k.alt))
                        }
                    }, 380)
                }
            }
            MotionEvent.ACTION_MOVE -> {
                val c = pressed ?: return true
                if (!c.hit.contains(e.x, e.y)) release(false)
            }
            MotionEvent.ACTION_UP -> release(true)
            MotionEvent.ACTION_CANCEL -> release(false)
        }
        return true
    }

    private fun release(commit: Boolean) {
        handler.removeCallbacksAndMessages(null)
        val c = pressed
        pressed = null
        invalidate()
        if (commit && c != null && !longFired) fire(c.key)
    }
}
