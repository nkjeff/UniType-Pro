package dev.nkjeff.unitypepro.ime

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import dev.nkjeff.unitypepro.engine.PinyinEngine

class OfflineImeService : InputMethodService() {
    private val engine = PinyinEngine()
    private var composing = StringBuilder()
    private lateinit var candidates: LinearLayout
    private lateinit var keys: LinearLayout

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 6, 4, 6)
            setBackgroundColor(Color.rgb(235, 237, 241))
        }
        candidates = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        root.addView(candidates, LinearLayout.LayoutParams(-1, 48))
        val rows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
        rows.forEach { row ->
            val line = LinearLayout(this).apply { gravity = Gravity.CENTER }
            row.forEach { ch -> line.addView(key(ch.toString()), weightParams()) }
            root.addView(line, LinearLayout.LayoutParams(-1, 52))
        }
        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        bottom.addView(actionKey("中/英") { commitText(if (composing.isNotEmpty()) engine.best(composing.toString()) else ""); composing.clear(); refresh() }, weightParams(1.2f))
        bottom.addView(actionKey("，") { typeChar(",") }, weightParams())
        bottom.addView(actionKey("空格") { space() }, weightParams(3f))
        bottom.addView(actionKey("。") { typeChar("。") }, weightParams())
        bottom.addView(actionKey("删除") { backspace() }, weightParams(1.2f))
        root.addView(bottom, LinearLayout.LayoutParams(-1, 54))
        refresh()
        return root
    }

    private fun weightParams(weight: Float = 1f) = LinearLayout.LayoutParams(0, -1, weight).apply {
        setMargins(2, 2, 2, 2)
    }

    private fun key(label: String) = actionKey(label) { typeChar(label) }
    private fun actionKey(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 16f
        isAllCaps = false
        setPadding(0, 0, 0, 0)
        setOnClickListener { action() }
    }

    private fun typeChar(value: String) {
        composing.append(value)
        currentInputConnection?.setComposingText(composing, 1)
        refresh()
    }

    private fun space() {
        val text = if (composing.isNotEmpty()) engine.best(composing.toString()) else " "
        currentInputConnection?.commitText(if (text.isEmpty()) " " else text, 1)
        composing.clear()
        refresh()
    }

    private fun backspace() {
        if (composing.isNotEmpty()) {
            composing.deleteCharAt(composing.length - 1)
            if (composing.isEmpty()) currentInputConnection?.finishComposingText()
            else currentInputConnection?.setComposingText(composing, 1)
            refresh()
        } else currentInputConnection?.deleteSurroundingText(1, 0)
    }

    private fun commitText(text: String) {
        if (text.isNotEmpty()) currentInputConnection?.commitText(text, 1)
    }

    private fun refresh() {
        if (!::candidates.isInitialized) return
        candidates.removeAllViews()
        if (composing.isEmpty()) {
            candidates.addView(TextView(this).apply { text = "离线拼音"; setPadding(12, 8, 12, 8) })
            return
        }
        engine.candidates(composing.toString()).take(6).forEach { word ->
            candidates.addView(TextView(this).apply {
                text = word
                textSize = 18f
                setPadding(12, 8, 12, 8)
                setOnClickListener {
                    commitText(word)
                    composing.clear()
                    refresh()
                }
            })
        }
    }
}
