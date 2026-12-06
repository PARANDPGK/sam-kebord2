package com.pgk.keyboard

import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo

class PgkImeService : InputMethodService() {

    private var view: KeyboardView? = null
    private var lang = "fa"
    private var shift = false
    private var sym = false

    override fun onCreateInputView(): View {
        val v = KeyboardView(this) { handle(it) }
        view = v
        rebuild()
        return v
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        shift = false
        sym = false
        if (isPassword(info)) lang = "en"
        rebuild()
    }

    private fun isPassword(info: EditorInfo): Boolean {
        val cls = info.inputType and InputType.TYPE_MASK_CLASS
        val v = info.inputType and InputType.TYPE_MASK_VARIATION
        return (cls == InputType.TYPE_CLASS_TEXT &&
                (v == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                        v == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                        v == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)) ||
                (cls == InputType.TYPE_CLASS_NUMBER && v == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
    }

    private fun rebuild() {
        val p = Prefs(this)
        view?.setLayout(Layouts.build(lang, shift, sym, p.numberRow), shift)
    }

    private fun handle(k: Key) {
        when (k.act) {
            Act.CHAR -> {
                currentInputConnection?.commitText(k.out, 1)
                if (shift) { shift = false; rebuild() }
            }
            Act.SPACE -> currentInputConnection?.commitText(" ", 1)
            Act.BACKSPACE -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            Act.SHIFT -> { shift = !shift; rebuild() }
            Act.SYMBOLS -> { sym = !sym; shift = false; rebuild() }
            Act.LANG -> { lang = if (lang == "fa") "en" else "fa"; sym = false; shift = false; rebuild() }
            Act.ENTER -> enter()
            Act.NONE -> {}
        }
    }

    private fun enter() {
        val ei = currentInputEditorInfo
        val ic = currentInputConnection ?: return
        if (ei == null) { sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER); return }
        val action = ei.imeOptions and EditorInfo.IME_MASK_ACTION
        val multiLine = (ei.inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        val noAction = (ei.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        if (multiLine || noAction || action == EditorInfo.IME_ACTION_NONE ||
            action == EditorInfo.IME_ACTION_UNSPECIFIED) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        } else {
            ic.performEditorAction(action)
        }
    }
}
