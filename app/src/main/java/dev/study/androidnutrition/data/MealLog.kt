package dev.study.androidnutrition.data

import android.content.SharedPreferences
import dev.study.androidnutrition.domain.Meal
import org.json.JSONArray
import org.json.JSONObject

class MealLog(private val preferences: SharedPreferences) {
    fun load(): List<Meal> {
        val entries = JSONArray(preferences.getString("rows", "[]"))
        return List(entries.length()) { index ->
            val row = entries.getJSONObject(index)
            Meal(row.getString("name"), row.getDouble("kcal"))
        }
    }

    fun save(meals: List<Meal>) {
        val rows = JSONArray()
        meals.forEach { meal ->
            rows.put(JSONObject().put("name", meal.name).put("kcal", meal.energy))
        }
        preferences.edit().putString("rows", rows.toString()).apply()
    }
}
