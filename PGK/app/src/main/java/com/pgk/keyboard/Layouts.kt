package com.pgk.keyboard

enum class Act { CHAR, SHIFT, BACKSPACE, ENTER, SPACE, SYMBOLS, LANG, NONE }

data class Key(
    val label: String,
    val act: Act = Act.CHAR,
    val out: String = label,
    val weight: Float = 1f,
    val alt: String? = null,
    val special: Boolean = false,
    val spacer: Boolean = false
)

data class RowDef(val keys: List<Key>, val h: Float = 1f)

object Layouts {
    private const val ZWNJ = "\u200c"
    private val faDigits = "۱۲۳۴۵۶۷۸۹۰".map { it.toString() }
    private val enDigits = "1234567890".map { it.toString() }

    // Secondary characters (long press, or Shift). Proposed, pending user confirmation.
    private val faAlt = mapOf(
        "ص" to "ض", "ع" to "غ", "ط" to "ظ", "ز" to "ژ", "د" to "ذ",
        "و" to "ؤ", "ی" to "ئ", "ا" to "آ", "ه" to "ة"
    )

    private val faRows = listOf("صثقفعهخحجچ", "شسیبلاتنمپ", "طزردوکگ")
    private val enRows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
    private val symRows = listOf("!؟،؛\"'():-", "@#%&+=/*_…", "«»<>[]|")

    private fun letter(c: Char, lang: String, shift: Boolean): Key {
        val s = c.toString()
        if (lang == "fa") {
            val a = faAlt[s]
            return when {
                a == null -> Key(s)
                shift -> Key(a)
                else -> Key(s, alt = a)
            }
        }
        return Key(if (shift) s.uppercase() else s)
    }

    fun build(lang: String, shift: Boolean, sym: Boolean, numRow: Boolean): List<RowDef> {
        val rows = ArrayList<RowDef>()
        val fa = lang == "fa"
        if (numRow) {
            rows.add(RowDef((if (fa) faDigits else enDigits).map { Key(it) }, 0.72f))
        }
        val src = if (sym) symRows else if (fa) faRows else enRows
        src.forEachIndexed { i, chars ->
            var keys: List<Key> =
                if (sym) chars.map { Key(it.toString()) } else chars.map { letter(it, lang, shift) }
            if (!sym && !fa && i == 1) {
                val sp = Key("", Act.NONE, weight = 0.5f, spacer = true)
                keys = listOf(sp) + keys + listOf(sp)
            }
            if (i == 2) {
                val left = if (sym) Key("", Act.NONE, weight = 1.5f, spacer = true)
                else Key("⇧", Act.SHIFT, weight = 1.5f, special = true)
                keys = listOf(left) + keys + listOf(Key("⌫", Act.BACKSPACE, weight = 1.5f, special = true))
            }
            rows.add(RowDef(keys))
        }
        rows.add(
            RowDef(
                listOf(
                    Key(if (sym) (if (fa) "ابج" else "ABC") else (if (fa) "!#۱" else "!#1"),
                        Act.SYMBOLS, weight = 1.3f, special = true),
                    Key(if (fa) "،" else ",", weight = 0.9f, special = true),
                    Key("🌐", Act.LANG, weight = 0.9f, special = true),
                    Key(if (fa) "فارسی" else "English", Act.SPACE, out = " ", weight = 3.5f),
                    if (fa) Key("‿", out = ZWNJ, weight = 0.9f, special = true)
                    else Key("'", weight = 0.9f, special = true),
                    Key(".", weight = 0.9f, special = true),
                    Key("↵", Act.ENTER, out = "\n", weight = 1.6f)
                )
            )
        )
        return rows
    }
}
