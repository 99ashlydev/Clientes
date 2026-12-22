package cu.ashlydev.clientes.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import cu.ashlydev.clientes.data.local.entity.Cita
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgramadorRecordatorios @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun programarCita(cita: Cita) {
        if (cita.recordatorioEnviado) return
        if (cita.estado == "cancelada" || cita.estado == "completada") return

        val objetivo = cita.fechaHoraInicio - 24 * 60 * 60 * 1000L
        val ahora = System.currentTimeMillis()
        if (objetivo <= ahora) return

        val data = Data.Builder().putLong("citaId", cita.id).build()
        val request = OneTimeWorkRequestBuilder<RecordatorioCitaWorker>()
            .setInitialDelay(objetivo - ahora, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("recordatorio_cita_${cita.id}")
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    fun cancelarCita(citaId: Long) {
        WorkManager.getInstance(context).cancelAllWorkByTag("recordatorio_cita_$citaId")
    }

    fun programarAlertaDiariaRellenos() {
        val ahora = Calendar.getInstance()
        val proxima = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (before(ahora)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val retraso = proxima.timeInMillis - ahora.timeInMillis

        val request = PeriodicWorkRequestBuilder<AlertaRellenosWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(retraso, TimeUnit.MILLISECONDS)
            .addTag("alerta_rellenos_diaria")
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "alerta_rellenos_diaria",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}