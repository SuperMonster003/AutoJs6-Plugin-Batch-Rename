package io.github.supermonster003.autojs6.plugin.batch.rename.ui

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.net.Uri
import android.os.Bundle
import org.autojs.plugin.common.api.AutoJs6HostSettingsContract
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * The host's appearance (roadmap D24): its theme colors, whether it is dark right now and its language, read through
 * the versioned host settings contract. Null fields mean "follow the system".
 * zh-CN: 宿主的外观 (路线图 D24): 主题色, 当前是否为深色以及界面语言, 经带版本的宿主设置契约读取. 字段为 null 表示跟随系统.
 */
internal data class HostAppearance(
    val primary: Int?,
    val accent: Int?,
    val dark: Boolean?,
    val languageTag: String?,
    /** The night mode policy of AutoJs6 is to follow the system. zh-CN: AutoJs6 的夜间模式策略为跟随系统. */
    val followsSystem: Boolean = false,
) {
    /** [base] with the host's language and night mode applied. zh-CN: 应用了宿主语言与夜间模式的 [base]. */
    fun wrap(base: Context): Context {
        if (languageTag == null && dark == null) return base
        val configuration = Configuration(base.resources.configuration)
        languageTag?.let { tag ->
            val locale = Locale.forLanguageTag(tag)
            configuration.setLocale(locale)
            configuration.setLayoutDirection(locale)
        }
        dark?.let { night ->
            val mode = if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
            configuration.uiMode = (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or mode
        }
        return base.createConfigurationContext(configuration)
    }

    companion object {
        val SYSTEM = HostAppearance(null, null, null, null)

        private val executor = Executors.newSingleThreadExecutor { runnable -> Thread(runnable, "BatchRenameHostAppearance").apply { isDaemon = true } }

        @Volatile
        private var cached: HostAppearance? = null

        /**
         * The appearance for a new screen: asks the host (in the host process, which just launched the plugin) and
         * waits at most [TIMEOUT_MILLIS]; the last answer serves when the host is slow, then the copy the previous
         * process stored ([HostAppearanceCopy]), the system appearance when it never answered.
         * zh-CN: 新界面的外观: 询问宿主 (宿主进程刚启动了插件) 并至多等待 [TIMEOUT_MILLIS]; 宿主较慢时使用上次的应答, 其次是上个进程存下的副本,
         * 从未应答时跟随系统.
         */
        fun load(context: Context): HostAppearance {
            val application = context.applicationContext ?: context
            val future = executor.submit<HostAppearance?> { query(application) }
            val fresh = runCatching { future.get(TIMEOUT_MILLIS, TimeUnit.MILLISECONDS) }.getOrNull()
            fresh?.let { cached = it }
            return fresh ?: cached ?: HostAppearanceCopy.load(application) ?: SYSTEM
        }

        /** Replaced by instrumentation only. zh-CN: 仅供仪器测试替换. */
        @Volatile
        internal var reader: (Context) -> HostAppearance? = ::ask

        private fun query(context: Context): HostAppearance? {
            val answer = reader(context)
            if (answer == null || answer != HostAppearanceCopy.load(context)) HostAppearanceCopy.store(context, answer)
            return answer
        }

        private fun ask(context: Context): HostAppearance? = runCatching {
            val answer: Bundle = context.contentResolver.call(
                Uri.parse(AutoJs6HostSettingsContract.CONTENT_URI),
                AutoJs6HostSettingsContract.METHOD_GET_SETTINGS,
                null,
                null,
            ) ?: return null
            parse(answer)
        }.getOrNull()

        /** The appearance of a contract answer; null for an answer of another protocol version. */
        fun parse(answer: Bundle): HostAppearance? {
            if (answer.getInt(AutoJs6HostSettingsContract.KEY_PROTOCOL_VERSION, -1) != AutoJs6HostSettingsContract.PROTOCOL_VERSION) return null
            fun color(key: String): Int? = if (answer.containsKey(key)) answer.getInt(key) else null
            return HostAppearance(
                primary = color(AutoJs6HostSettingsContract.KEY_THEME_COLOR_PRIMARY),
                accent = color(AutoJs6HostSettingsContract.KEY_THEME_COLOR_ACCENT),
                dark = if (answer.containsKey(AutoJs6HostSettingsContract.KEY_DARK_MODE_ACTIVE)) {
                    answer.getBoolean(AutoJs6HostSettingsContract.KEY_DARK_MODE_ACTIVE)
                } else {
                    null
                },
                languageTag = answer.getString(AutoJs6HostSettingsContract.KEY_RESOLVED_LANGUAGE_TAG)?.takeIf { it.isNotBlank() },
                followsSystem = answer.getString(AutoJs6HostSettingsContract.KEY_DARK_MODE_POLICY) == AutoJs6HostSettingsContract.DARK_MODE_FOLLOW_SYSTEM,
            )
        }

        private const val TIMEOUT_MILLIS = 400L
    }
}

/**
 * The last host appearance stored for the next process: a cache, not a user choice, so neither a
 * settings export nor a backup lists it. Pure JVM apart from the preferences.
 */
internal object HostAppearanceCopy {
    const val FILE = "host-appearance"
    private const val KEY_PRIMARY = "primary"
    private const val KEY_ACCENT = "accent"
    private const val KEY_DARK = "dark"
    private const val KEY_LANGUAGE_TAG = "languageTag"
    private const val KEY_FOLLOWS_SYSTEM = "followsSystem"

    /** The preference entries of [appearance]; empty unless the host answered (every part is known). */
    fun entries(appearance: HostAppearance): Map<String, Any> = linkedMapOf(
        KEY_PRIMARY to appearance.primary,
        KEY_ACCENT to appearance.accent,
        KEY_DARK to appearance.dark,
        KEY_LANGUAGE_TAG to appearance.languageTag,
        KEY_FOLLOWS_SYSTEM to appearance.followsSystem,
    ).mapNotNull { (key, value) -> value?.let { key to it } }.toMap()

    /** The stored copy, or null when a part is missing or malformed. */
    fun fromStored(values: Map<String, *>): HostAppearance? {
        return HostAppearance(
            primary = values[KEY_PRIMARY] as? Int ?: return null,
            accent = values[KEY_ACCENT] as? Int ?: return null,
            dark = values[KEY_DARK] as? Boolean ?: return null,
            languageTag = (values[KEY_LANGUAGE_TAG] as? String)
                ?.takeIf { Locale.forLanguageTag(it).language.isNotBlank() } ?: return null,
            followsSystem = values[KEY_FOLLOWS_SYSTEM] as? Boolean ?: return null,
        )
    }

    /**
     * The copy for the first frame of a process. Of an AutoJs6 that follows the system only the
     * policy is kept: its night mode is the system's now, which may have changed since.
     */
    fun load(context: Context): HostAppearance? = runCatching { fromStored(preferences(context).all) }.getOrNull()
        ?.let { copy -> if (copy.followsSystem) copy.copy(dark = systemDark()) else copy }

    /** Stores [appearance]; null clears the copy, so a missing host falls back to the system. */
    fun store(context: Context, appearance: HostAppearance?) {
        val editor = preferences(context).edit().clear()
        appearance?.let(::entries)?.forEach { (key, value) ->
            when (value) {
                is Int -> editor.putInt(key, value)
                is Boolean -> editor.putBoolean(key, value)
                else -> editor.putString(key, value.toString())
            }
        }
        editor.apply()
    }

    private fun preferences(context: Context) =
        (context.applicationContext ?: context).getSharedPreferences(FILE, Context.MODE_PRIVATE)
}

/**
 * The night mode of the process: the system's, or the recorded one while there is one. The
 * configuration of an Activity can still carry the old mode while a recorded one is being replaced.
 */
internal fun systemDark(): Boolean = Resources.getSystem().configuration.uiMode and
    Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
