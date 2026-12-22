package cu.ashlydev.clientes.data.repository

import cu.ashlydev.clientes.data.local.dao.GastoDao
import cu.ashlydev.clientes.data.local.entity.Gasto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GastoRepository @Inject constructor(
    private val dao: GastoDao
) {
    fun getAll(): Flow<List<Gasto>> = dao.getAll()
    fun getEntre(desde: Long, hasta: Long): Flow<List<Gasto>> = dao.getEntre(desde, hasta)
    suspend fun insert(g: Gasto): Long = dao.insert(g)
    suspend fun update(g: Gasto) = dao.update(g)
    suspend fun delete(g: Gasto) = dao.delete(g)
    suspend fun totalEntre(desde: Long, hasta: Long): Double = dao.totalEntre(desde, hasta)
}