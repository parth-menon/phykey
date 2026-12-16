package com.phykey

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.InputMethod
import android.text.InputType
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.view.inputmethod.EditorInfo
import java.util.Locale

private const val DOUBLE_SPACE_TIMEOUT_MS = 1100L

private val SKIPPED_VARIATIONS = setOf(
    InputType.TYPE_TEXT_VARIATION_PASSWORD,
    InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
    InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
    InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
    InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
    InputType.TYPE_TEXT_VARIATION_URI,
    InputType.TYPE_TEXT_VARIATION_PHONETIC,
)

private val CLOSING_MARKS = ")]}\"'’”".map { it.code }.toSet()

class DoubleSpacePeriodService : AccessibilityService() {

    private var lastSpaceTime = 0L
    private var afterSpace = false
    private val consumedKeys = mutableSetOf<Int>()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onCreateInputMethod(): InputMethod =
        object : InputMethod(this) {
            override fun onStartInput(attribute: EditorInfo, restarting: Boolean) {
                lastSpaceTime = 0
                afterSpace = false
            }

            override fun onUpdateSelection(
                oldSelStart: Int,
                oldSelEnd: Int,
                newSelStart: Int,
                newSelEnd: Int,
                candidatesStart: Int,
                candidatesEnd: Int,
            ) {
                val moved = newSelEnd - oldSelEnd
                if (newSelStart != newSelEnd || moved !in 0..1) lastSpaceTime = 0
                if (newSelStart != newSelEnd || moved !in -1..2) afterSpace = false
            }
        }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val keyCode = event.keyCode
        return when {
            event.action == KeyEvent.ACTION_UP -> consumedKeys.remove(keyCode)
            event.action != KeyEvent.ACTION_DOWN -> false
            event.repeatCount > 0 && keyCode in consumedKeys -> true
            !isFeatureOn() -> false
            else ->
                handleKeyDown(event).also { consumed ->
                    if (consumed) consumedKeys += keyCode else consumedKeys -= keyCode
                }
        }
    }

    private fun handleKeyDown(event: KeyEvent): Boolean {
        val wasAfterSpace = afterSpace
        afterSpace = event.keyCode == KeyEvent.KEYCODE_SPACE && event.hasNoModifiers()
        if (event.keyCode != KeyEvent.KEYCODE_SPACE) {
            lastSpaceTime = 0
            return wasAfterSpace && capitalizeSentenceStart(event)
        }
        val plainSpace = event.repeatCount == 0 && event.hasNoModifiers()
        val isDoubleSpace =
            plainSpace &&
                    lastSpaceTime > 0 &&
                    event.eventTime - lastSpaceTime <= DOUBLE_SPACE_TIMEOUT_MS
        val converted = isDoubleSpace && replaceSpaceWithPeriod()
        lastSpaceTime = if (plainSpace && !converted) event.eventTime else 0
        return converted
    }

    private fun replaceSpaceWithPeriod(): Boolean {
        val inputMethod = inputMethod ?: return false
        val inputType = inputMethod.currentInputEditorInfo?.inputType ?: return false
        if (!isGeneralTextField(inputType)) return false
        val connection = inputMethod.currentInputConnection ?: return false
        val surrounding = connection.getSurroundingText(3, 0, 0) ?: return false
        val text = surrounding.text
        val cursor = surrounding.selectionStart
        if (cursor < 2 || cursor != surrounding.selectionEnd || text[cursor - 1] != ' ') return false
        if (!canPrecedePeriod(Character.codePointBefore(text, cursor - 1))) return false
        connection.deleteSurroundingText(1, 0)
        connection.commitText(". ", 1, null)
        return true
    }

    private fun capitalizeSentenceStart(event: KeyEvent): Boolean {
        val letter = event.unicodeChar
        if (!event.hasNoModifiers() || !Character.isLowerCase(letter)) return false
        val inputMethod = inputMethod ?: return false
        val inputType = inputMethod.currentInputEditorInfo?.inputType ?: return false
        if (!isGeneralTextField(inputType)) return false
        val connection = inputMethod.currentInputConnection ?: return false
        if ((connection.getCursorCapsMode(inputType) and InputType.TYPE_TEXT_FLAG_CAP_SENTENCES) == 0) {
            return false
        }
        connection.commitText(String(Character.toChars(letter)).uppercase(Locale.getDefault()), 1, null)
        return true
    }

    private fun isGeneralTextField(inputType: Int) =
        (inputType and InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT &&
                (inputType and InputType.TYPE_MASK_VARIATION) !in SKIPPED_VARIATIONS

    private fun canPrecedePeriod(codePoint: Int) =
        Character.isLetterOrDigit(codePoint) || codePoint in CLOSING_MARKS
}
