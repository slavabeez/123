package ru.matule.app.data.system

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import ru.matule.app.MainActivity
import ru.matule.app.MatuleApp
import ru.matule.app.R
import ru.matule.app.domain.service.ReminderScheduler
import java.util.concurrent.TimeUnit

/** Показ локальных уведомлений. */
object Notifier {
    private const val CHANNEL = "reminders"

    fun createChannel(context: Context) {
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, "Напоминания", NotificationManager.IMPORTANCE_DEFAULT),
        )
    }

    /** Можно ли показывать уведомления: разрешение POST_NOTIFICATIONS есть только с Android 13. */
    private fun canNotify(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }

    fun show(context: Context, id: Int, title: String, text: String) {
        if (!canNotify(context)) return
        val intent = PendingIntent.getActivity(
            context, id,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()
        // Пользователь может отозвать разрешение между проверкой и показом.
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (e: SecurityException) {
            android.util.Log.w("Notifier", "Нет разрешения на уведомления", e)
        }
    }
}

/** Фоновая задача: показывает напоминание, если уведомления включены в профиле. */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val settings = (applicationContext as MatuleApp).container.settingsRepository
        if (!settings.isNotificationsEnabled()) return Result.success()
        val kind = inputData.getString(KEY_KIND)
        if (kind == KIND_PROJECT) {
            val title = inputData.getString(KEY_TITLE).orEmpty()
            Notifier.show(applicationContext, 1, "Проект ждёт вас", "Вы не работали над проектом «$title» больше 3 минут")
        } else {
            Notifier.show(applicationContext, 2, "Matule скучает", "Вы давно не заходили в приложение. Загляните в новые описания!")
        }
        return Result.success()
    }

    companion object {
        const val KEY_KIND = "kind"
        const val KEY_TITLE = "title"
        const val KIND_PROJECT = "project"
        const val KIND_APP = "app"
    }
}

/** Планировщик напоминаний на WorkManager. */
class WorkReminderScheduler(context: Context) : ReminderScheduler {
    private val work = WorkManager.getInstance(context)

    override fun scheduleProjectInactivity(projectId: String, title: String) {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(3, TimeUnit.MINUTES)
            .setInputData(workDataOf(ReminderWorker.KEY_KIND to ReminderWorker.KIND_PROJECT, ReminderWorker.KEY_TITLE to title))
            .build()
        // REPLACE: каждое действие в проекте перезапускает отсчёт трёх минут.
        work.enqueueUniqueWork(PROJECT_WORK, ExistingWorkPolicy.REPLACE, request)
    }

    override fun scheduleAppInactivity() {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(1, TimeUnit.MINUTES)
            .setInputData(workDataOf(ReminderWorker.KEY_KIND to ReminderWorker.KIND_APP))
            .build()
        // KEEP: уведомление отправляется один раз до следующего входа в приложение.
        work.enqueueUniqueWork(APP_WORK, ExistingWorkPolicy.KEEP, request)
    }

    override fun cancelAppInactivity() {
        work.cancelUniqueWork(APP_WORK)
    }

    private companion object {
        const val PROJECT_WORK = "project_inactivity"
        const val APP_WORK = "app_inactivity"
    }
}
