package com.chaidukan.stock.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class Lang { EN, GU }
enum class MessageStyle { NUMBERED, BULLETS, PLAIN }

data class Settings(
    val messageStyle: MessageStyle = MessageStyle.NUMBERED,
    val appLanguage: Lang = Lang.EN,
    val messageLanguage: Lang = Lang.EN,
)

/** Settings kept in SharedPreferences (tiny, offline, no database needed). */
class SettingsRepository private constructor(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<Settings> = _settings

    fun setMessageStyle(value: MessageStyle) = save { it.copy(messageStyle = value) }
    fun setAppLanguage(value: Lang) = save { it.copy(appLanguage = value) }
    fun setMessageLanguage(value: Lang) = save { it.copy(messageLanguage = value) }

    private fun save(change: (Settings) -> Settings) {
        val s = change(_settings.value)
        prefs.edit()
            .putString("style", s.messageStyle.name)
            .putString("appLang", s.appLanguage.name)
            .putString("msgLang", s.messageLanguage.name)
            .apply()
        _settings.value = s
    }

    private fun read() = Settings(
        messageStyle = runCatching { MessageStyle.valueOf(prefs.getString("style", "") ?: "") }
            .getOrDefault(MessageStyle.NUMBERED),
        appLanguage = runCatching { Lang.valueOf(prefs.getString("appLang", "") ?: "") }.getOrDefault(Lang.EN),
        messageLanguage = runCatching { Lang.valueOf(prefs.getString("msgLang", "") ?: "") }.getOrDefault(Lang.EN),
    )

    companion object {
        @Volatile private var instance: SettingsRepository? = null
        fun get(context: Context): SettingsRepository =
            instance ?: synchronized(this) { instance ?: SettingsRepository(context).also { instance = it } }
    }
}
