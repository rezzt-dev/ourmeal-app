package ourmeal.app.controller

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import app.ourmeat.R
import com.google.android.material.progressindicator.LinearProgressIndicator
import ourmeal.app.model.UserList
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ListAdapter(
  private val onOpen: (UserList) -> Unit,
  private val onRename: (UserList) -> Unit,
  private val onMore: (UserList, View) -> Unit
) : RecyclerView.Adapter<ListAdapter.Holder>() {
  private val items = mutableListOf<UserList>()
  private var interactionsEnabled = true
  private val dateFormat = SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("es-ES"))

  init {
    setHasStableIds(true)
  }

  class Holder(view: View) : RecyclerView.ViewHolder(view) {
    val name: TextView = view.findViewById(R.id.tvListName)
    val date: TextView = view.findViewById(R.id.tvCreatedDate)
    val progress: TextView = view.findViewById(R.id.tvProgress)
    val bar: LinearProgressIndicator = view.findViewById(R.id.progressCompletion)
    val more: View = view.findViewById(R.id.btnListRowActions)
  }

  fun submitList(newItems: List<UserList>) {
    val oldItems = items.toList()
    val result = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
      override fun getOldListSize(): Int = oldItems.size
      override fun getNewListSize(): Int = newItems.size
      override fun areItemsTheSame(oldPosition: Int, newPosition: Int): Boolean =
        oldItems[oldPosition].id == newItems[newPosition].id
      override fun areContentsTheSame(oldPosition: Int, newPosition: Int): Boolean =
        oldItems[oldPosition] == newItems[newPosition]
    })
    items.clear()
    items.addAll(newItems)
    result.dispatchUpdatesTo(this)
  }

  fun setInteractionsEnabled(enabled: Boolean) {
    if (interactionsEnabled == enabled) return
    interactionsEnabled = enabled
    notifyItemRangeChanged(0, items.size)
  }

  override fun getItemId(position: Int): Long = items[position].id

  override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
    Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_list, parent, false))

  override fun onBindViewHolder(holder: Holder, position: Int) {
    val list = items[position]
    val context = holder.itemView.context
    val total = list.getTotalCount()
    val done = list.getCompletedCount()
    holder.name.text = list.name
    holder.date.text = context.getString(
      R.string.list_created_date,
      dateFormat.format(Date(list.createdAt))
    )
    holder.progress.text = if (total == 0) {
      context.getString(R.string.items_empty_label)
    } else {
      context.resources.getQuantityString(R.plurals.list_progress, total, done, total)
    }
    holder.bar.progress = list.getCompletionPercentage()
    holder.bar.isVisible = total > 0
    holder.itemView.isEnabled = interactionsEnabled
    holder.itemView.setOnClickListener {
      if (interactionsEnabled) onOpen(list)
    }
    holder.itemView.setRenameAction(interactionsEnabled) { onRename(list) }
    holder.more.contentDescription = context.getString(R.string.row_actions, list.name)
    holder.more.isEnabled = interactionsEnabled
    holder.more.setOnClickListener { onMore(list, it) }
  }

  override fun getItemCount(): Int = items.size
}
