package com.example.ui.settings

import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import java.util.Locale

enum class AppLanguage(val code: String) {
    SYSTEM("system"),
    ZH_TW("zh-TW"),
    EN("en");

    fun resolveLocale(baseConfig: Configuration): Locale {
        return when (this) {
            ZH_TW -> Locale.forLanguageTag("zh-TW")
            EN -> Locale.ENGLISH
            SYSTEM -> {
                val systemLocale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    baseConfig.locales.get(0) ?: Locale.getDefault()
                } else {
                    @Suppress("DEPRECATION")
                    baseConfig.locale ?: Locale.getDefault()
                }
                if (isTraditionalChineseLocale(systemLocale)) {
                    Locale.forLanguageTag("zh-TW")
                } else {
                    Locale.ENGLISH
                }
            }
        }
    }

    fun createLocalizedContext(baseContext: Context): Context {
        val baseConfig = baseContext.resources.configuration
        val locale = resolveLocale(baseConfig)
        val config = Configuration(baseConfig).apply {
            setLocale(locale)
        }
        val configContext = baseContext.createConfigurationContext(config)
        return object : ContextWrapper(baseContext) {
            override fun getResources(): Resources = configContext.resources
            override fun getAssets(): AssetManager = configContext.assets
            override fun getTheme(): Resources.Theme = baseContext.theme
            override fun getSystemService(name: String): Any? {
                return if (name == Context.LAYOUT_INFLATER_SERVICE) {
                    configContext.getSystemService(name)
                } else {
                    super.getSystemService(name)
                }
            }
        }
    }

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.find { it.code == code } ?: SYSTEM

        fun isTraditionalChineseLocale(locale: Locale): Boolean {
            if (!locale.language.equals("zh", ignoreCase = true)) return false
            val script = locale.script
            val country = locale.country.uppercase(Locale.ROOT)
            return when {
                script.equals("Hant", ignoreCase = true) -> true
                script.equals("Hans", ignoreCase = true) -> false
                country in setOf("TW", "HK", "MO") -> true
                country in setOf("CN", "SG") -> false
                else -> true
            }
        }
    }
}
