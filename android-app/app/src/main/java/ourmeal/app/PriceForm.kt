package ourmeal.app

import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import app.ourmeat.R
import app.ourmeat.databinding.DialogItemPriceBinding
import ourmeal.app.model.PriceInput
import ourmeal.app.model.QUANTITY_MAX
import ourmeal.app.model.ShownPrice
import ourmeal.app.model.formatPrice
import ourmeal.app.model.parsePrice
import ourmeal.app.model.priceFieldText
import ourmeal.app.model.validQuantity

/** The parts of an open quantity and price form that its submit handler uses. */
internal class PriceForm(
  override val dialog: AlertDialog,
  private val parts: DialogItemPriceBinding
) : OpenForm {
  /** What the user typed, read as the price of one unit. */
  val price: PriceInput get() = parsePrice(parts.etPrice.text?.toString().orEmpty())

  var units: Int = 1
    private set

  private var busy = false

  override fun showError(message: String) {
    parts.priceField.showError(message)
  }

  fun clearError() {
    parts.priceField.error = null
  }

  fun setUnits(value: Int) {
    units = validQuantity(value)
    render()
  }

  /** Shows the chosen quantity and, with a valid unit price, what all the units cost. */
  fun render() {
    val context = parts.root.context
    parts.tvQuantity.text = "%d".format(units)
    parts.tvQuantity.contentDescription =
      context.resources.getQuantityString(R.plurals.quantity_units, units, units)
    parts.btnQuantityLess.isEnabled = !busy && units > 1
    parts.btnQuantityMore.isEnabled = !busy && units < QUANTITY_MAX
    val unitCents = (price as? PriceInput.Valid)?.cents
    parts.tvPriceTotal.isVisible = unitCents != null && units > 1
    if (unitCents != null) {
      parts.tvPriceTotal.text = context.getString(
        R.string.price_form_total, units, formatPrice(unitCents), formatPrice(unitCents * units)
      )
    }
  }

  /** While busy the form cannot be edited, cancelled, cleared or submitted again. */
  fun setBusy(busy: Boolean) {
    this.busy = busy
    dialog.setFormSaving(parts.priceField, busy)
    dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setText(if (busy) R.string.saving else R.string.save)
    dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.isEnabled = !busy
    render()
  }
}

/**
 * Opens the quantity and price form of the product [target], named [itemName]. It starts with
 * the [units] the list asks for and the [current] unit price, written in the list or
 * remembered; leaving the price blank or tapping "Quitar precio" submits [PriceInput.Empty].
 * Its draft, quantity included, survives recreation through [state].
 */
internal fun AppCompatActivity.openPriceForm(
  state: CreationFormState,
  target: Long,
  itemName: String,
  units: Int,
  current: ShownPrice?,
  onSubmit: (PriceForm, PriceInput, Int) -> Unit
) {
  val builder = ourmealDialog()
  val parts = DialogItemPriceBinding.inflate(LayoutInflater.from(builder.context))
  parts.tvPriceDialogMessage.text = if (current?.remembered == true) {
    getString(R.string.price_message_remembered, formatPrice(current.cents))
  } else {
    getString(R.string.price_message)
  }
  parts.etPrice.setText(current?.let { priceFieldText(it.cents) }.orEmpty())
  parts.etPrice.setSelection(parts.etPrice.length())
  builder
    .setView(parts.root)
    .setNegativeButton(R.string.cancel, null)
    .setPositiveButton(R.string.save, null)
  if (current != null) builder.setNeutralButton(R.string.price_remove, null)
  val dialog = builder.create()
  titleForm(dialog, getString(R.string.price_title, itemName), parts.tvPriceDialogMessage, parts.priceField)
  val form = PriceForm(dialog, parts)
  form.setUnits(units)
  state.attach(dialog, parts.etPrice, FormKind.PRICE_ITEM, target, FormCount(form::units, form::setUnits))
  parts.btnQuantityLess.setOnClickListener { form.setUnits(form.units - 1) }
  parts.btnQuantityMore.setOnClickListener { form.setUnits(form.units + 1) }
  parts.etPrice.doAfterTextChanged { form.render() }
  form.render()
  dialog.prepareForm(parts.priceField, parts.etPrice, allowsEmpty = true) { onSubmit(form, form.price, form.units) }
  dialog.show()
  // The buttons exist once shown; like the confirm button, removing keeps the dialog open while it saves.
  dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.setOnClickListener { onSubmit(form, PriceInput.Empty, form.units) }
}
