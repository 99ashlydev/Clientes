package cu.ashlydev.clientes.data.repository

import cu.ashlydev.clientes.data.local.dao.ClienteDao
import cu.ashlydev.clientes.data.local.entity.Cliente
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClienteRepository @Inject constructor(
    private val dao: ClienteDao
) {
    fun getAll(): Flow<List<Cliente>> = dao.getAll()
    fun getActivas(): Flow<List<Cliente>> = dao.getActivas()
    fun search(q: String): Flow<List<Cliente>> = dao.search(q)
    fun filterByTag(tag: String): Flow<List<Cliente>> = dao.filterByTag(tag)
    fun getInactivas(corte: Long): Flow<List<Cliente>> = dao.getInactivas(corte)
    fun getRellenosEntre(desde: Long, hasta: Long): Flow<List<Cliente>> = dao.getRellenosEntre(desde, hasta)
    fun getRellenosAtrasados(ahora: Long): Flow<List<Cliente>> = dao.getRellenosAtrasados(ahora)
    fun observeById(id: Long): Flow<Cliente?> = dao.observeById(id)
    suspend fun getById(id: Long): Cliente? = dao.getById(id)
    suspend fun insert(c: Cliente): Long = dao.insert(c)
    suspend fun update(c: Cliente) = dao.update(c)
    suspend fun delete(c: Cliente) = dao.delete(c)
    suspend fun actualizarFechas(id: Long, fechaUltimo: Long, fechaProximo: Long?) =
        dao.actualizarFechas(id, fechaUltimo, fechaProximo)
    suspend fun deleteAll() = dao.deleteAll()
}