package ourmeal.app

import android.content.Context
import android.graphics.Rect
import android.text.Editable
import android.text.GetChars
import android.text.Spanned
import android.text.SpannedString
import android.text.TextUtils
import android.text.method.TransformationMethod
import android.util.AttributeSet
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inspector.WindowInspector
import android.widget.EditText
import android.widget.TextView
import androidx.annotation.StyleRes
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.chip.Chip
import com.google.android.material.textfield.TextInputLayout
import ourmeal.app.model.TextCase

/**
 * For the few texts that Material draws without a TextView of their own: chips, floating labels
 * and field errors. Everything else is converted when drawn and must keep its original text.
 */
internal fun String.inAppCase(): String = AppPreferences.textCase.convert(this)

/** Shows [message] under the field in the chosen case, or removes it when null. */
internal fun TextInputLayout.showError(message: String?) {
  error = message?.inAppCase()
}

/** The `android:tag` of the few texts that show a case instead of following the chosen one. */
private const val OWN_CASE = "own_case"

/** Shared images go to other people, so what is inflated with this context keeps its case. */
internal class SharedImageContext(base: Context, @StyleRes theme: Int) : ContextThemeWrapper(base, theme)

/**
 * Creates the views of an activity, and those of its dialogs, menus and snackbars, which copy
 * its inflater, so that all of them draw their text in the chosen case.
 */
internal class TextCaseFactory(private val delegate: AppCompatDelegate) : LayoutInflater.Factory2 {
  override fun onCreateView(parent: View?, name: String, context: Context, attrs: AttributeSet): View? {
    val view = delegate.createView(parent, name, context, attrs)
    val case = AppPreferences.textCase
    if (case == TextCase.NORMAL || context is SharedImageContext) return view
    // AppCompat leaves the views with a full class name, such as Material's, to the inflater.
    val created = view
      ?: if ('.' in name) LayoutInflater.from(context).createView(context, name, null, attrs) else null
    created?.setTextCase(case)
    if (created is TextInputLayout) created.keepOwnTextsInCase()
    return created
  }

  /**
   * A field creates the views of its error and its example by itself, without the inflater, and
   * the calendar writes both on its own: they get the case as soon as they are laid out.
   */
  private fun TextInputLayout.keepOwnTextsInCase() {
    addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> applyToLabels(AppPreferences.textCase) }
  }

  private fun ViewGroup.applyToLabels(case: TextCase) {
    for (index in 0 until childCount) when (val child = getChildAt(index)) {
      is EditText -> Unit
      is TextView -> child.setTextCase(case)
      is ViewGroup -> child.applyToLabels(case)
    }
  }

  override fun onCreateView(name: String, context: Context, attrs: AttributeSet): View? =
    onCreateView(null, name, context, attrs)
}

/** Changes the case of everything on screen: dialogs, menus and calendars have their own windows. */
internal fun applyTextCaseToWindows(case: TextCase) {
  WindowInspector.getGlobalWindowViews().forEach { it.applyTextCase(case) }
}

/** Changes the case of a view tree already on screen. */
internal fun View.applyTextCase(case: TextCase) {
  setTextCase(case)
  if (this is ViewGroup) for (index in 0 until childCount) getChildAt(index).applyTextCase(case)
}

/** Going back to [TextCase.NORMAL] restores the text of a view, but not the hint of a field. */
private fun View.setTextCase(case: TextCase) {
  if (tag == OWN_CASE) return
  when (this) {
    is Chip -> if (!text.isNullOrEmpty()) text = case.convert(text.toString())
    is TextInputLayout -> {
      hint?.let { hint = case.convert(it.toString()) }
      helperText?.let { helperText = case.convert(it.toString()) }
    }
    is TextView -> {
      // A dialog title that does not fit in one line drops its transformation to use two.
      if (case != TextCase.NORMAL && id == androidx.appcompat.R.id.alertTitle) {
        isSingleLine = false
        maxLines = Int.MAX_VALUE
      }
      val current = transformationMethod
      val original = if (current is TextCaseTransformation) current.original else current
      val next = when {
        case == TextCase.NORMAL -> original
        // Setting an equal one again would lay the text out for nothing.
        current is TextCaseTransformation && current.case == case -> current
        else -> TextCaseTransformation(case, original)
      }
      if (next !== current) transformationMethod = next
      hint?.let { hint = case.convert(it.toString()) }
    }
  }
}

/** Draws a text in another case on top of what [original] does, without touching the text itself. */
private class TextCaseTransformation(
  val case: TextCase,
  val original: TransformationMethod?
) : TransformationMethod {
  override fun getTransformation(source: CharSequence?, view: View?): CharSequence {
    val text = original?.getTransformation(source, view) ?: source ?: ""
    // What is being typed changes in place, so it needs a view of the text and not a copy.
    if (source is Editable) return if (text is Spanned) SpannedCasedText(text, case) else CasedText(text, case)
    return if (text is Spanned) SpannedString(SpannedCasedText(text, case)) else case.convert(text.toString())
  }

  override fun onFocusChanged(
    view: View?, sourceText: CharSequence?, focused: Boolean, direction: Int, previouslyFocusedRect: Rect?
  ) {
    original?.onFocusChanged(view, sourceText, focused, direction, previouslyFocusedRect)
  }
}

private open class CasedText(private val source: CharSequence, private val case: TextCase) : CharSequence, GetChars {
  override val length: Int get() = source.length

  override fun get(index: Int): Char = case.convert(source[index])

  override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
    CharArray(endIndex - startIndex).also { getChars(startIndex, endIndex, it, 0) }.concatToString()

  override fun getChars(start: Int, end: Int, dest: CharArray, destoff: Int) {
    TextUtils.getChars(source, start, end, dest, destoff)
    for (index in destoff until destoff + end - start) dest[index] = case.convert(dest[index])
  }

  override fun toString(): String = subSequence(0, length).toString()
}

private class SpannedCasedText(private val spanned: Spanned, case: TextCase) : CasedText(spanned, case), Spanned {
  override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
    SpannedString(this).subSequence(startIndex, endIndex)

  // SpannedString copies its source through toString(), which must not come back here.
  override fun toString(): String = CharArray(length).also { getChars(0, length, it, 0) }.concatToString()

  override fun <T : Any?> getSpans(start: Int, end: Int, type: Class<T>?): Array<T> = spanned.getSpans(start, end, type)
  override fun getSpanStart(tag: Any?): Int = spanned.getSpanStart(tag)
  override fun getSpanEnd(tag: Any?): Int = spanned.getSpanEnd(tag)
  override fun getSpanFlags(tag: Any?): Int = spanned.getSpanFlags(tag)
  override fun nextSpanTransition(start: Int, limit: Int, type: Class<*>?): Int =
    spanned.nextSpanTransition(start, limit, type)
}
