package com.lee.miapkcls.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mSettingsStore: DataStore<Preferences> by preferencesDataStore(name = "miapk_settings")

/**
 * 应用设置存储。
 *
 * @property context 应用上下文
 * @author AI-Generated
 */
class SettingsStore(private val context: Context) {

    /** 主题模式：0 跟随系统，1 浅色，2 深色。 */
    val themeMode: Flow<Int> = context.mSettingsStore.data.map { prefs ->
        prefs[KEY_THEME_MODE] ?: 0
    }

    /** 默认提权通道索引。 */
    val defaultChannel: Flow<Int> = context.mSettingsStore.data.map { prefs ->
        prefs[KEY_DEFAULT_CHANNEL] ?: 0
    }

    /** 是否启用操作前二次确认。 */
    val confirmBeforeAction: Flow<Boolean> = context.mSettingsStore.data.map { prefs ->
        prefs[KEY_CONFIRM] ?: true
    }

    /** 禁用时是否清空数据。 */
    val clearDataOnDisable: Flow<Boolean> = context.mSettingsStore.data.map { prefs ->
        prefs[KEY_CLEAR_DATA] ?: true
    }

    /** 日志最大保留条数。 */
    val logMaxCount: Flow<Int> = context.mSettingsStore.data.map { prefs ->
        prefs[KEY_LOG_MAX] ?: 500
    }

    suspend fun setThemeMode(value: Int) {
        context.mSettingsStore.edit { it[KEY_THEME_MODE] = value }
    }

    suspend fun setDefaultChannel(value: Int) {
        context.mSettingsStore.edit { it[KEY_DEFAULT_CHANNEL] = value }
    }

    suspend fun setConfirmBeforeAction(value: Boolean) {
        context.mSettingsStore.edit { it[KEY_CONFIRM] = value }
    }

    suspend fun setClearDataOnDisable(value: Boolean) {
        context.mSettingsStore.edit { it[KEY_CLEAR_DATA] = value }
    }

    suspend fun setLogMaxCount(value: Int) {
        context.mSettingsStore.edit { it[KEY_LOG_MAX] = value }
    }

    private companion object {
        val KEY_THEME_MODE = intPreferencesKey("theme_mode")
        val KEY_DEFAULT_CHANNEL = intPreferencesKey("default_channel")
        val KEY_CONFIRM = booleanPreferencesKey("confirm_before_action")
        val KEY_CLEAR_DATA = booleanPreferencesKey("clear_data_on_disable")
        val KEY_LOG_MAX = intPreferencesKey("log_max_count")
    }
}
