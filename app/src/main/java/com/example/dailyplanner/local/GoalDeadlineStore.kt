package com.example.dailyplanner.local

import android.content.Context

class GoalDeadlineStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveDeadline(goalId: Int, deadlineIsoDate: String) {
        prefs.edit().putString(keyFor(goalId), deadlineIsoDate).apply()
    }

    fun getDeadline(goalId: Int): String? {
        return prefs.getString(keyFor(goalId), null)
    }

    fun removeDeadline(goalId: Int) {
        prefs.edit().remove(keyFor(goalId)).apply()
    }

    fun getAllDeadlines(): Map<Int, String> {
        val result = mutableMapOf<Int, String>()
        for ((key, value) in prefs.all) {
            if (key.startsWith(KEY_PREFIX) && value is String) {
                val id = key.removePrefix(KEY_PREFIX).toIntOrNull()
                if (id != null) {
                    result[id] = value
                }
            }
        }
        return result
    }

    private fun keyFor(goalId: Int): String = "$KEY_PREFIX$goalId"

    companion object {
        private const val PREFS_NAME = "dailyplanner_goal_deadlines"
        private const val KEY_PREFIX = "goal_deadline_"
    }
}
