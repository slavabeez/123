package ru.matule.app

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import ru.matule.app.data.system.Notifier

class MatuleApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        Notifier.createChannel(this)
        // Приложение свернули — через минуту напомнить о себе; вернулись — отменить напоминание.
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = container.reminders.cancelAppInactivity()
            override fun onStop(owner: LifecycleOwner) = container.reminders.scheduleAppInactivity()
        })
    }
}
