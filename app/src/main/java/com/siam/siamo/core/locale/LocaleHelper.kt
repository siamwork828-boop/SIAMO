package com.siam.siamo.core.locale

import android.content.Context
import android.content.res.Configuration
import com.siam.siamo.data.repository.LocalSettingsRepository
import com.siam.siamo.domain.model.AppLanguage
import java.util.Locale

/**
 * Applies the persisted SIAMO [AppLanguage] to an Activity's base [Context]
 * so every screen, dialog, error, and resource consistently renders in English
 * or Bangla across restarts.
 */
object LocaleHelper {

    fun getSavedLanguage(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(
            LocalSettingsRepository.PREFS_NAME,
            Context.MODE_PRIVATE
        )
        return AppLanguage.fromTag(
            prefs.getString(LocalSettingsRepository.KEY_LANGUAGE, AppLanguage.ENGLISH.tag)
        )
    }

    fun wrapContext(base: Context): Context {
        val language = getSavedLanguage(base)
        val locale = Locale(language.tag)
        Locale.setDefault(locale)

        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }
}
