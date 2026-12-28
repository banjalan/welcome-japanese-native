package com.welcomejapanese.app

import android.content.Context

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("wj_account_cache", Context.MODE_PRIVATE)

    var token: String
        get() = prefs.getString("token", "") ?: ""
        set(v) = prefs.edit().putString("token", v).apply()

    var apiBaseUrl: String
        get() = prefs.getString("api_base", BuildConfig.API_BASE_URL) ?: BuildConfig.API_BASE_URL
        set(v) = prefs.edit().putString("api_base", v).apply()

    var userName: String
        get() = prefs.getString("name", "Pejuang Jepang") ?: "Pejuang Jepang"
        set(v) = prefs.edit().putString("name", v).apply()

    var nickname: String
        get() = prefs.getString("nickname", "pejuang_jp") ?: "pejuang_jp"
        set(v) = prefs.edit().putString("nickname", v).apply()

    var targetJlpt: String
        get() = prefs.getString("target_jlpt", "JLPT N4") ?: "JLPT N4"
        set(v) = prefs.edit().putString("target_jlpt", v).apply()

    var xp: Int
        get() = prefs.getInt("xp", 0)
        set(v) = prefs.edit().putInt("xp", v).apply()

    var streak: Int
        get() = prefs.getInt("streak", 1)
        set(v) = prefs.edit().putInt("streak", v).apply()

    var bestCbt: Int
        get() = prefs.getInt("best_cbt", 0)
        set(v) = prefs.edit().putInt("best_cbt", v).apply()

    var masteredKotoba: Set<String>
        get() = prefs.getStringSet("mastered_kotoba", emptySet())?.toSet() ?: emptySet()
        set(v) = prefs.edit().putStringSet("mastered_kotoba", v).apply()

    var doneStories: Set<String>
        get() = prefs.getStringSet("done_stories", emptySet())?.toSet() ?: emptySet()
        set(v) = prefs.edit().putStringSet("done_stories", v).apply()

    var doneRenshu: Set<String>
        get() = prefs.getStringSet("done_renshu", emptySet())?.toSet() ?: emptySet()
        set(v) = prefs.edit().putStringSet("done_renshu", v).apply()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("logged_in", false)
        set(v) = prefs.edit().putBoolean("logged_in", v).apply()

    fun logout() {
        prefs.edit().remove("token").putBoolean("logged_in", false).apply()
    }
}
