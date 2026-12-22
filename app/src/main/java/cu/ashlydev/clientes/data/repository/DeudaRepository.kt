package cu.ashlydev.clientes.data.repository

import cu.ashlydev.clientes.data.local.dao.DeudaDao
import cu.ashlydev.clientes.data.local.entity.Deuda
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeudaRepository @Inject constructor(
    private val dao: DeudaDao
) {
    fun getPendientes(): Flow<List<Deuda>> = dao.getPendientes()
    fun getPagadas(): Flow<List<Deuda>> = dao.getPagadas()
    fun getPendientesPorCliente(clienteId: Long): Flow<List<Deuda>> = dao.getPendientesPorCliente(clienteId)
    fun totalPendiente(): Flow<Double> = dao.totalPendiente()
    fun totalPendientePorCliente(clienteId: Long): Flow<Double> = dao.totalPendientePorCliente(clienteId)
    suspend fun insert(d: Deuda): Long = dao.insert(d)
    suspend fun update(d: Deuda) = dao.update(d)
    suspend fun delete(d: Deuda) = dao.delete(d)
    suspend fun marcarPagada(id: Long) = dao.marcarPagada(id)
}