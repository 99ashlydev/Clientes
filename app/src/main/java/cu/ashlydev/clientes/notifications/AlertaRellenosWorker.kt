package cu.ashlydev.clientes.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.util.Formatos
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class AlertaRellenosWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val clienteRepo: ClienteRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val ahora = System.currentTimeMillis()
        val hasta = Formatos.sumarDias(ahora, 3)
        val proximos = clienteRepo.getRellenosEntre(ahora, hasta).first()
        val atrasados = clienteRepo.getRellenosAtrasados(ahora).first()
        val todos = (atrasados + proximos).distinctBy { it.id }

        if (todos.isEmpty()) return Result.success()

        val nombres = todos.joinToString(", ") { it.nombre }
        Notificaciones.mostrarRellenosPendientes(applicationContext, todos.size, nombres)
        return Result.success()
    }
}