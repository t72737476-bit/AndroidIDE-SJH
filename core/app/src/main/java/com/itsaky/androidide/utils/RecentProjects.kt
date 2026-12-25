package com.itsaky.androidide.utils

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Stores the recent projects history (path, name, last opened time)
 * in SharedPreferences as JSON. Removing an entry only removes it
 * from the history; project files are never touched.
 */
object RecentProjects {

  data class Entry(val path: String, val name: String, val lastOpened: Long)

  private const val PREFS = "recent_projects"
  private const val KEY = "entries"
  private const val MAX = 50

  fun record(context: Context, root: File) {
    val entries = list(context).filter { it.path != root.absolutePath }.toMutableList()
    entries.add(0, Entry(root.absolutePath, root.name, System.currentTimeMillis()))
    save(context, entries.take(MAX))
  }

  fun list(context: Context): List<Entry> {
    val raw = prefs(context).getString(KEY, null) ?: return emptyList()
    return try {
      val arr = JSONArray(raw)
      List(arr.length()) { i ->
        val obj = arr.getJSONObject(i)
        Entry(obj.getString("path"), obj.getString("name"), obj.optLong("time"))
      }
    } catch (err: Throwable) {
      emptyList()
    }
  }

  fun remove(context: Context, path: String) {
    save(context, list(context).filter { it.path != path })
  }

  private fun save(context: Context, entries: List<Entry>) {
    val arr = JSONArray()
    entries.forEach { entry ->
      arr.put(JSONObject().apply {
        put("path", entry.path)
        put("name", entry.name)
        put("time", entry.lastOpened)
      })
    }
    prefs(context).edit().putString(KEY, arr.toString()).apply()
  }

  private fun prefs(context: Context) =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
