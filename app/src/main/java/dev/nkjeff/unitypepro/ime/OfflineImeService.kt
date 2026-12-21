package dev.nkjeff.unitypepro.ime

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.KeyEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.HorizontalScrollView
import android.widget.FrameLayout
import android.widget.TextView
import dev.nkjeff.unitypepro.engine.PinyinEngine
import dev.nkjeff.unitypepro.engine.UserLexicon

class OfflineImeService : InputMethodService() {
    private val engine = PinyinEngine()
    private lateinit var userLexicon: UserLexicon
    private var composing = StringBuilder()
    private lateinit var candidates: LinearLayout
    private var englishMode = false

    override fun onCreate() {
        super.onCreate()
        userLexicon = UserLexicon(this)
    }

    override fun onStartInput(attribute: android.view.inputmethod.EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        composing.clear()
        refresh()
    }

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(6), dp(4), dp(6))
            setBackgroundColor(Color.rgb(235, 237, 241))
        }
        candidates = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val candidateScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(candidates, FrameLayout.LayoutParams(android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT))
        }
        root.addView(candidateScroll, LinearLayout.LayoutParams(-1, dp(48)))
        listOf("qwertyuiop", "asdfghjkl", "zxcvbnm").forEach { row ->
            val line = LinearLayout(this).apply { gravity = Gravity.CENTER }
            row.forEach { ch -> line.addView(key(ch.toString()), weightParams()) }
            root.addView(line, LinearLayout.LayoutParams(-1, dp(52)))
        }
        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        bottom.addView(actionKey("中/英") { toggleMode() }, weightParams(1.2f))
        bottom.addView(actionKey("，") { commitPunctuation("，") }, weightParams())
        bottom.addView(actionKey("空格") { space() }, weightParams(3f))
        bottom.addView(actionKey("。") { commitPunctuation("。") }, weightParams())
        bottom.addView(actionKey("⌫") { backspace() }, weightParams(1.1f))
        bottom.addView(actionKey("回车") { enter() }, weightParams(1.2f))
        root.addView(bottom, LinearLayout.LayoutParams(-1, dp(56)))
        refresh()
        root.minimumHeight = dp(260)
        root.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(260))
        return root
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun weightParams(weight: Float = 1f) = LinearLayout.LayoutParams(0, -1, weight).apply {
        setMargins(dp(2), dp(2), dp(2), dp(2))
    }

    private fun key(label: String) = actionKey(label) { typeChar(label) }
    private fun actionKey(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 16f
        isAllCaps = false
        setPadding(dp(2), dp(2), dp(2), dp(2))
        setOnClickListener { action() }
    }

    private fun typeChar(value: String) {
        if (englishMode) {
            currentInputConnection?.commitText(value, 1)
            return
        }
        composing.append(value)
        currentInputConnection?.setComposingText(composing, 1)
        refresh()
    }

    private fun space() {
        if (composing.isEmpty()) {
            currentInputConnection?.commitText(" ", 1)
            return
        }
        val pinyin = composing.toString()
        val text = rankedCandidates(pinyin).firstOrNull() ?: pinyin
        commitComposition(text + " ")
        userLexicon.learn(pinyin, text)
    }

    private fun chooseCandidate(word: String) {
        val pinyin = composing.toString()
        commitComposition(word)
        userLexicon.learn(pinyin, word)
    }

    private fun enter() {
        if (composing.isNotEmpty()) {
            val pinyin = composing.toString()
            val word = rankedCandidates(pinyin).firstOrNull() ?: pinyin
            currentInputConnection?.commitText(word, 1)
            userLexicon.learn(pinyin, word)
            composing.clear()
        }
        if (!sendDefaultEditorAction(true)) {
            currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
        refresh()
    }

    private fun backspace() {
        if (composing.isNotEmpty()) {
            composing.deleteCharAt(composing.length - 1)
            currentInputConnection?.setComposingText(composing, 1)
            if (composing.isEmpty()) currentInputConnection?.finishComposingText()
            refresh()
        } else currentInputConnection?.deleteSurroundingText(1, 0)
    }

    private fun toggleMode() {
        if (composing.isNotEmpty()) {
            val pinyin = composing.toString()
            val word = rankedCandidates(pinyin).firstOrNull() ?: pinyin
            currentInputConnection?.commitText(word, 1)
            userLexicon.learn(pinyin, word)
            composing.clear()
        }
        englishMode = !englishMode
        refresh()
    }

    private fun commitPunctuation(value: String) {
        if (composing.isNotEmpty()) {
            val pinyin = composing.toString()
            val word = rankedCandidates(pinyin).firstOrNull() ?: pinyin
            currentInputConnection?.commitText(word, 1)
            userLexicon.learn(pinyin, word)
            composing.clear()
        }
        currentInputConnection?.commitText(value, 1)
        refresh()
    }

    private fun commitComposition(text: String) {
        currentInputConnection?.commitText(text, 1)
        composing.clear()
        refresh()
    }

    private fun rankedCandidates(input: String): List<String> =
        (userLexicon.candidates(input) + engine.candidates(input)).distinct()

    private fun refresh() {
        if (!::candidates.isInitialized) return
        candidates.removeAllViews()
        if (composing.isEmpty()) {
            candidates.addView(TextView(this).apply {
                text = if (englishMode) "English · Offline" else "离线拼音 · 本地学习已启用"
                setPadding(dp(12), dp(8), dp(12), dp(8))
            })
            return
        }
        val input = composing.toString()
        rankedCandidates(input).take(8).forEach { word ->
            candidates.addView(TextView(this).apply {
                text = word
                textSize = 18f
                setPadding(dp(12), dp(8), dp(12), dp(8))
                setOnClickListener { chooseCandidate(word) }
            })
        }
    }

    override fun onDestroy() {
        if (::userLexicon.isInitialized) userLexicon.close()
        super.onDestroy()
    }
}
