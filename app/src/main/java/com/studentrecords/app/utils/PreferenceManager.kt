package com.studentrecords.app.utils

import android.content.Context
import android.content.SharedPreferences

class PreferenceManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("student_records_prefs", Context.MODE_PRIVATE)

    fun setDarkMode(enabled: Boolean) = prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_DARK_MODE, false)

    fun setNotificationsEnabled(enabled: Boolean) =
        prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply()
    fun isNotificationsEnabled(): Boolean = prefs.getBoolean(KEY_NOTIFICATIONS, true)

    fun setSortOrder(order: String) = prefs.edit().putString(KEY_SORT_ORDER, order).apply()
    fun getSortOrder(): String = prefs.getString(KEY_SORT_ORDER, SORT_NAME_ASC) ?: SORT_NAME_ASC

    fun setFilterStatus(status: String) = prefs.edit().putString(KEY_FILTER_STATUS, status).apply()
    fun getFilterStatus(): String = prefs.getString(KEY_FILTER_STATUS, "All") ?: "All"

    fun clear() = prefs.edit().clear().apply()

    companion object {
        private const val KEY_DARK_MODE      = "dark_mode"
        private const val KEY_NOTIFICATIONS  = "notifications"
        private const val KEY_SORT_ORDER     = "sort_order"
        private const val KEY_FILTER_STATUS  = "filter_status"

        const val SORT_NAME_ASC   = "name_asc"
        const val SORT_NAME_DESC  = "name_desc"
        const val SORT_GPA_DESC   = "gpa_desc"
        const val SORT_DATE_DESC  = "date_desc"
    }
}
