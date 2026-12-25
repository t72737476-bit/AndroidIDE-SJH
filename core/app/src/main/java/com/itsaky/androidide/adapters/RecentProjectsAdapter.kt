package com.itsaky.androidide.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.itsaky.androidide.databinding.LayoutRecentProjectItemBinding
import com.itsaky.androidide.utils.RecentProjects
import java.text.DateFormat
import java.util.Date

class RecentProjectsAdapter(
  private val onClick: (RecentProjects.Entry) -> Unit,
  private val onLongClick: (RecentProjects.Entry) -> Unit
) : RecyclerView.Adapter<RecentProjectsAdapter.VH>() {

  private var entries: List<RecentProjects.Entry> = emptyList()

  class VH(val binding: LayoutRecentProjectItemBinding) :
    RecyclerView.ViewHolder(binding.root)

  fun submit(newEntries: List<RecentProjects.Entry>) {
    entries = newEntries
    notifyDataSetChanged()
  }

  override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
    LayoutRecentProjectItemBinding.inflate(
      LayoutInflater.from(parent.context), parent, false))

  override fun getItemCount(): Int = entries.size

  override fun onBindViewHolder(holder: VH, position: Int) {
    val entry = entries[position]
    holder.binding.apply {
      projectName.text = entry.name
      projectDate.text = DateFormat.getDateTimeInstance(
        DateFormat.MEDIUM, DateFormat.SHORT).format(Date(entry.lastOpened))
      root.setOnClickListener { onClick(entry) }
      root.setOnLongClickListener {
        onLongClick(entry)
        true
      }
    }
  }
}
