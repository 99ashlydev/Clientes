package cu.ashlydev.clientes.data.repository

import cu.ashlydev.clientes.data.local.dao.CitaDao
import cu.ashlydev.clientes.data.local.entity.Cita
import cu.ashlydev.clientes.data.local.entity.ListaEspera
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CitaRepository @Inject constructor(
    private val dao: CitaDao
) {
    fun getAll(): Flow<List<Cita>> = dao.getAll()
    suspend fun getById(id: Long): Cita? = dao.getById(id)
    fun getEntre(desde: Long, hasta: Long): Flow<List<Cita>> = dao.getEntre(desde, hasta)
    suspend fun getEntreLista(desde: Long, hasta: Long): List<Cita> = dao.getEntreLista(desde, hasta)
    fun getPorCliente(clienteId: Long): Flow<List<Cita>> = dao.getPorCliente(clienteId)
    suspend fun getParaRecordatorio(desde: Long, hasta: Long): List<Cita> = dao.getParaRecordatorio(desde, hasta)
    suspend fun marcarRecordatorioEnviado(id: Long) = dao.marcarRecordatorioEnviado(id)
    suspend fun actualizarEstado(id: Long, estado: String) = dao.actualizarEstado(id, estado)
    suspend fun insert(c: Cita): Long = dao.insert(c)
    suspend fun update(c: Cita) = dao.update(c)
    suspend fun delete(c: Cita) = dao.delete(c)

    fun getAllEspera(): Flow<List<ListaEspera>> = dao.getAllEspera()
    suspend fun insertEspera(e: ListaEspera): Long = dao.insertEspera(e)
    suspend fun deleteEspera(e: ListaEspera) = dao.deleteEspera(e)
}