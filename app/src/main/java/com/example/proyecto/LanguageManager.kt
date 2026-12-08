package com.example.proyecto

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import java.util.Locale

enum class AppLanguage(
    val code: String,
    val nativeLabel: String
) {
    SPANISH("es", "Español"),
    ENGLISH("en", "English"),
    JAPANESE("ja", "日本語");

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SPANISH
        }
    }
}

object LanguageManager {
    private const val PREFS_NAME = "ecorescate_prefs"
    private const val KEY_LANGUAGE = "app_language"

    fun getSavedLanguage(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_LANGUAGE, null)
        return AppLanguage.fromCode(saved)
    }

    fun saveLanguage(context: Context, language: AppLanguage) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun wrapContext(base: Context): Context {
        val lang = getSavedLanguage(base)
        val locale = Locale.forLanguageTag(lang.code)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLocales(LocaleList(locale))
        return base.createConfigurationContext(config)
    }

    fun applyLanguageAndRecreate(context: Context, language: AppLanguage) {
        val current = getSavedLanguage(context)
        if (current == language) return
        saveLanguage(context, language)
        val locale = Locale.forLanguageTag(language.code)
        Locale.setDefault(locale)
        (context as? Activity)?.recreate()
    }
}
