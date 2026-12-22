package cu.ashlydev.clientes.data.repository

import cu.ashlydev.clientes.data.local.dao.PagoDao
import cu.ashlydev.clientes.data.local.entity.Pago
import cu.ashlydev.clientes.data.local.entity.PagoDetalle
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PagoRepository @Inject constructor(
    private val dao: PagoDao
) {
    fun getAll(): Flow<List<Pago>> = dao.getAll()
    fun getPorCliente(clienteId: Long): Flow<List<Pago>> = dao.getPorCliente(clienteId)
    fun getEntre(desde: Long, hasta: Long): Flow<List<Pago>> = dao.getEntre(desde, hasta)
    suspend fun getEntreLista(desde: Long, hasta: Long): List<Pago> = dao.getEntreLista(desde, hasta)
    fun getConDeuda(): Flow<List<Pago>> = dao.getConDeuda()
    suspend fun getDetalle(pagoId: Long): List<PagoDetalle> = dao.getDetalle(pagoId)
    suspend fun insert(p: Pago): Long = dao.insert(p)
    suspend fun insertDetalle(d: PagoDetalle): Long = dao.insertDetalle(d)
    suspend fun totalEntre(desde: Long, hasta: Long): Double = dao.totalEntre(desde, hasta)
    suspend fun totalServiciosEntre(desde: Long, hasta: Long): Double = dao.totalServiciosEntre(desde, hasta)
    suspend fun totalPropinasEntre(desde: Long, hasta: Long): Double = dao.totalPropinasEntre(desde, hasta)
    suspend fun totalDeudasEntre(desde: Long, hasta: Long): Double = dao.totalDeudasEntre(desde, hasta)
}