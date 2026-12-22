package cu.ashlydev.clientes

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import cu.ashlydev.clientes.notifications.ProgramadorRecordatorios
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ClientesApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var programador: ProgramadorRecordatorios

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        programador.programarAlertaDiariaRellenos()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Clientes",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones de citas y rellenos"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "clientes_channel"
    }
}