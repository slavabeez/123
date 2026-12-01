package ru.matule.app.data.system

import android.app.Application
import io.appmetrica.analytics.AppMetrica
import io.appmetrica.analytics.AppMetricaConfig
import ru.matule.app.domain.service.Analytics

/**
 * Аналитика на Яндекс AppMetrica. Если ключ не задан (`matule.appmetricaKey`
 * в gradle.properties), события только пишутся в лог.
 */
class AppMetricaAnalytics(app: Application, apiKey: String) : Analytics {
    private val enabled = apiKey.isNotBlank()

    init {
        if (enabled) {
            AppMetrica.activate(app, AppMetricaConfig.newConfigBuilder(apiKey).withLogs().build())
            AppMetrica.enableActivityAutoTracking(app)
        }
    }

    override fun event(name: String, params: Map<String, Any>) {
        if (enabled) AppMetrica.reportEvent(name, params) else android.util.Log.d("Analytics", "$name $params")
    }
}
