package cu.ashlydev.clientes.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import cu.ashlydev.clientes.data.repository.CitaRepository
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.util.Formatos
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class RecordatorioCitaWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val citaRepo: CitaRepository,
    private val clienteRepo: ClienteRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val citaId = inputData.getLong("citaId", -1L)
        if (citaId <= 0L) return Result.failure()

        val cita = citaRepo.getById(citaId) ?: return Result.failure()
        if (cita.recordatorioEnviado) return Result.success()
        if (cita.estado == "cancelada" || cita.estado == "completada") return Result.success()

        val cliente = clienteRepo.getById(cita.clienteId)
        val nombre = cliente?.nombre ?: "Clienta"
        Notificaciones.mostrarCitaProxima(
            applicationContext,
            cita.id,
            nombre,
            Formatos.hora(cita.fechaHoraInicio)
        )
        citaRepo.marcarRecordatorioEnviado(cita.id)
        return Result.success()
    }
}