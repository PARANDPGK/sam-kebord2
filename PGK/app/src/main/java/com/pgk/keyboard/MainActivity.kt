package com.pgk.keyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val p = Prefs(this)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(20), dp(24), dp(20), dp(24))
        root.layoutDirection = View.LAYOUT_DIRECTION_RTL

        root.addView(TextView(this).apply { text = "PGK Keyboard"; textSize = 24f })
        status = TextView(this).apply { textSize = 14f; setPadding(0, dp(8), 0, dp(12)) }
        root.addView(status)

        root.addView(Button(this).apply {
            text = "۱. فعال‌سازی کیبورد"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "۲. انتخاب PGK به‌عنوان کیبورد"
            setOnClickListener {
                getSystemService(InputMethodManager::class.java).showInputMethodPicker()
            }
        })
        root.addView(EditText(this).apply { hint = "۳. اینجا تایپ کنید و کیبورد را امتحان کنید" })

        root.addView(TextView(this).apply { text = "تنظیمات"; textSize = 18f; setPadding(0, dp(20), 0, dp(4)) })
        addSeek(root, "ارتفاع کلید", 34, 64, p.keyHeight) { p.keyHeight = it }
        addSeek(root, "فاصله کلیدها", 2, 10, p.gap) { p.gap = it }
        addSwitch(root, "ردیف اعداد", p.numberRow) { p.numberRow = it }
        addSwitch(root, "لرزش هنگام لمس", p.haptic) { p.haptic = it }
        addSwitch(root, "تم تیره", p.dark) { p.dark = it }

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        val imm = getSystemService(InputMethodManager::class.java)
        val enabled = imm.enabledInputMethodList.any { it.packageName == packageName }
        val current = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        val selected = current != null && current.startsWith("$packageName/")
        status.text = when {
            selected -> "وضعیت: فعال و انتخاب‌شده"
            enabled -> "وضعیت: فعال است، اما انتخاب نشده"
            else -> "وضعیت: هنوز فعال نشده"
        }
    }

    private fun addSeek(root: LinearLayout, label: String, min: Int, max: Int, value: Int, onChange: (Int) -> Unit) {
        val t = TextView(this)
        t.text = "$label: $value"
        val s = SeekBar(this)
        s.min = min
        s.max = max
        s.progress = value
        s.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, v: Int, fromUser: Boolean) {
                t.text = "$label: $v"
                if (fromUser) onChange(v)
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })
        root.addView(t)
        root.addView(s)
    }

    private fun addSwitch(root: LinearLayout, label: String, value: Boolean, onChange: (Boolean) -> Unit) {
        val sw = Switch(this)
        sw.text = label
        sw.isChecked = value
        sw.setPadding(0, dp(8), 0, dp(8))
        sw.setOnCheckedChangeListener { _, checked -> onChange(checked) }
        root.addView(sw)
    }
}
