package com.duplex.mobile

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** 全局外观设置（主题）。 */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("duplex_settings", Context.MODE_PRIVATE)

    var theme by mutableStateOf(prefs.getString("theme", THEME_SYSTEM) ?: THEME_SYSTEM)
        private set

    fun updateTheme(value: String) {
        theme = value
        prefs.edit().putString("theme", value).apply()
    }

    /** 单轮最多执行多少次工具调用（默认 60）。 */
    var maxToolRounds by mutableStateOf(
        (prefs.getInt("max_tool_rounds", 60)).coerceIn(1, 200)
    )
        private set

    fun updateMaxToolRounds(value: Int) {
        val next = value.coerceIn(1, 200)
        maxToolRounds = next
        prefs.edit().putInt("max_tool_rounds", next).apply()
    }

    /** 浏览器操作审批：strict 全部确认 / critical 仅关键操作 / auto 全自动。 */
    var approvalMode by mutableStateOf(
        prefs.getString("approval_mode", MODE_STRICT) ?: MODE_STRICT
    )
        private set

    fun updateApprovalMode(value: String) {
        if (value !in APPROVAL_MODES) return
        approvalMode = value
        prefs.edit().putString("approval_mode", value).apply()
    }

    companion object {
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"

        const val MODE_STRICT = "strict"
        const val MODE_CRITICAL = "critical"
        const val MODE_AUTO = "auto"
        val APPROVAL_MODES = listOf(MODE_STRICT, MODE_CRITICAL, MODE_AUTO)
        val APPROVAL_OPTIONS = listOf(
            MODE_STRICT to "严格",
            MODE_CRITICAL to "仅关键",
            MODE_AUTO to "全自动"
        )

        val THEME_OPTIONS = listOf(
            THEME_SYSTEM to "跟随系统",
            THEME_LIGHT to "浅色",
            THEME_DARK to "深色"
        )
    }
}
