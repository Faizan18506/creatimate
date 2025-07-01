package com.ahelps.app.helpers

import android.content.Context
import android.content.SharedPreferences

class SharePref(context: Context) {


    companion object {
        var isDark = "isDark"
        var messageCount = "messageCount"
        var imageCount = "imageCount"
        var lastMsgTime = "lastMsgTime"
        var isPremium = "isPremium"
        var lang = "lang"
        var langName = "langName"
        var shareAvail = "shareAvail"
        var freeGift = "freeGift"
    }

    val pref = context.getSharedPreferences("CreatimatePref", Context.MODE_PRIVATE) as SharedPreferences


    fun setInt(key: String, value: Int) {
        val a = pref.edit()
        a.putInt(key, value)
        a.apply()
    }

    fun getInt(key: String, default: Int = 0): Int {
        return pref.getInt(key, default)
    }

    fun setBoolean(key: String, value: Boolean) {
        val a = pref.edit()
        a.putBoolean(key, value)
        a.apply()
    }

    fun getBoolean(key: String, default: Boolean = false): Boolean {
        return pref.getBoolean(key, default)
    }

    fun setString(key: String, value: String) {
        val a = pref.edit()
        a.putString(key, value)
        a.apply()
    }

    fun getString(key: String, default: String = ""): String? {
        return pref.getString(key, default)
    }

    fun setLong(key: String, value: Long) {
        val a = pref.edit()
        a.putLong(key, value)
        a.apply()
    }

    fun getLong(key: String, default: Long = 0L): Long {
        return pref.getLong(key, default)
    }
}