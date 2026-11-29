package ourmeal.app.model

import com.google.gson.annotations.SerializedName

data class ListItem(
  @SerializedName("id")
  val id: Long,

  @SerializedName("name")
  var name: String,

  @SerializedName("is_completed")
  var isCompleted: Boolean = false,

  @SerializedName("created_at")
  val createdAt: Long,

  @SerializedName("updated_at")
  var updatedAt: Long = System.currentTimeMillis(),

  @SerializedName("notes")
  var notes: String? = null,

  /** Price of one unit written by the user for this list, in euro cents; null when none was written. */
  @SerializedName("price_cents")
  var priceCents: Long? = null,

  /** How many units to buy; null in lists saved before quantities existed, which means one. */
  @SerializedName("quantity")
  var quantity: Int? = null
) {
  /** The quantity to buy, always inside the limits a user could have chosen. */
  val units: Int get() = validQuantity(quantity)
}
