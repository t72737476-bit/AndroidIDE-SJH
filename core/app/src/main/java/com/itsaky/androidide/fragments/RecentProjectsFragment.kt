package com.itsaky.androidide.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import com.itsaky.androidide.activities.MainActivity
import com.itsaky.androidide.adapters.RecentProjectsAdapter
import com.itsaky.androidide.databinding.FragmentRecentProjectsBinding
import com.itsaky.androidide.resources.R.string
import com.itsaky.androidide.utils.DialogUtils
import com.itsaky.androidide.utils.RecentProjects
import java.io.File

/**
 * Recent projects screen: tap opens the project in the editor,
 * long-press asks to remove it from the history (files are kept).
 * The folder button picks a folder as a project and opens it.
 */
class RecentProjectsFragment : BaseFragment() {

  private var binding: FragmentRecentProjectsBinding? = null
  private lateinit var adapter: RecentProjectsAdapter

  override fun onCreateView(
    inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
  ): View {
    binding = FragmentRecentProjectsBinding.inflate(inflater, container, false)
    return binding!!.root
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    adapter = RecentProjectsAdapter(
      onClick = { entry -> openProject(File(entry.path)) },
      onLongClick = { entry -> confirmRemove(entry) }
    )
    binding!!.recentList.adapter = adapter
    binding!!.pickFolder.setOnClickListener {
      pickDirectory { dir -> openProject(dir) }
    }
    refresh()
  }

  override fun onResume() {
    super.onResume()
    if (binding != null) refresh()
  }

  override fun onDestroyView() {
    super.onDestroyView()
    binding = null
  }

  private fun refresh() {
    val entries = RecentProjects.list(requireContext())
      .filter { File(it.path).exists() }
    adapter.submit(entries)
    binding!!.emptyText.isVisible = entries.isEmpty()
    binding!!.recentList.isVisible = entries.isNotEmpty()
  }

  private fun openProject(root: File) {
    (requireActivity() as MainActivity).openProject(root)
  }

  private fun confirmRemove(entry: RecentProjects.Entry) {
    DialogUtils.newMaterialDialogBuilder(requireContext())
      .setTitle(string.title_remove_recent_project)
      .setMessage(getString(string.msg_remove_recent_project, entry.name))
      .setPositiveButton(string.btn_remove) { dialog, _ ->
        dialog.dismiss()
        RecentProjects.remove(requireContext(), entry.path)
        refresh()
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }
}
