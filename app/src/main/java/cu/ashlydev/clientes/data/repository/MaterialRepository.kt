package cu.ashlydev.clientes.data.repository

import cu.ashlydev.clientes.data.local.dao.MaterialDao
import cu.ashlydev.clientes.data.local.entity.Material
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MaterialRepository @Inject constructor(
    private val dao: MaterialDao
) {
    fun getAll(): Flow<List<Material>> = dao.getAll()
    suspend fun getById(id: Long): Material? = dao.getById(id)
    fun getStockBajo(): Flow<List<Material>> = dao.getStockBajo()
    suspend fun insert(m: Material): Long = dao.insert(m)
    suspend fun update(m: Material) = dao.update(m)
    suspend fun delete(m: Material) = dao.delete(m)
    suspend fun setCantidad(id: Long, cantidad: Double) = dao.setCantidad(id, cantidad)
}