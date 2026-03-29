package com.fridgesystem.ui.common

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object LanguageManager {
    private const val PREFS_NAME = "language_prefs"
    private const val KEY_LANGUAGE = "app_language"

    private lateinit var preferences: SharedPreferences
    private val _language = MutableStateFlow(AppLanguage.ZH)
    val language: StateFlow<AppLanguage> = _language

    fun initialize(context: Context) {
        if (::preferences.isInitialized) return
        preferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _language.value = preferences.getString(KEY_LANGUAGE, null)?.toLanguage() ?: AppLanguage.ZH
    }

    fun toggle() {
        val next = _language.value.toggle()
        _language.value = next
        if (::preferences.isInitialized) {
            preferences.edit().putString(KEY_LANGUAGE, next.name).apply()
        }
    }

    private fun String.toLanguage(): AppLanguage = when (this) {
        AppLanguage.EN.name -> AppLanguage.EN
        else -> AppLanguage.ZH
    }
}
