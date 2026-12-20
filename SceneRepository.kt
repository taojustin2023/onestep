package com.onestep.panes.repo

import android.content.Context
import com.onestep.panes.data.Scene
import org.json.JSONArray
import org.json.JSONObject

/** Persists named "scenes" — a saved main app + small-window app set. */
class SceneRepository(context: Context) {
    private val sp = context.applicationContext.getSharedPreferences("onestep_scenes", Context.MODE_PRIVATE)

    fun list(): List<Scene> {
        val arr = JSONArray(sp.getString(KEY_SCENES, "[]") ?: "[]")
        val out = mutableListOf<Scene>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val small = JSONArray(o.optString("small", "[]"))
            val apps = (0 until small.length()).map { small.getString(it) }
            out += Scene(
                id = o.optLong("id"),
                name = o.optString("name"),
                mainApp = o.optString("main").takeIf { it.isNotEmpty() },
                smallApps = apps,
                createdAt = o.optLong("createdAt")
            )
        }
        return out.sortedByDescending { it.createdAt }
    }

    fun save(scene: Scene) {
        val current = list().filter { it.id != scene.id }.toMutableList()
        current.add(0, scene)
        persist(current)
    }

    fun remove(id: Long) = persist(list().filter { it.id != id })

    private fun persist(scenes: List<Scene>) {
        val arr = JSONArray()
        scenes.forEach { s ->
            val small = JSONArray()
            s.smallApps.forEach { small.put(it) }
            arr.put(JSONObject().apply {
                put("id", s.id); put("name", s.name); put("createdAt", s.createdAt)
                s.mainApp?.let { put("main", it) }
                put("small", small.toString())
            })
        }
        sp.edit().putString(KEY_SCENES, arr.toString()).apply()
    }

    companion object { private const val KEY_SCENES = "scenes" }
}
