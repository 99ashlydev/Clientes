package cu.ashlydev.clientes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cu.ashlydev.clientes.data.local.entity.Cita
import cu.ashlydev.clientes.data.local.entity.ListaEspera
import kotlinx.coroutines.flow.Flow

@Dao
interface CitaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cita: Cita): Long

    @Update
    suspend fun update(cita: Cita)

    @Delete
    suspend fun delete(cita: Cita)

    @Query("SELECT * FROM citas ORDER BY fechaHoraInicio ASC")
    fun getAll(): Flow<List<Cita>>

    @Query("SELECT * FROM citas WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Cita?

    @Query("SELECT * FROM citas WHERE fechaHoraInicio BETWEEN :desde AND :hasta ORDER BY fechaHoraInicio ASC")
    fun getEntre(desde: Long, hasta: Long): Flow<List<Cita>>

    @Query("SELECT * FROM citas WHERE fechaHoraInicio >= :desde AND fechaHoraInicio <= :hasta AND estado != 'cancelada' ORDER BY fechaHoraInicio ASC")
    suspend fun getEntreLista(desde: Long, hasta: Long): List<Cita>

    @Query("SELECT * FROM citas WHERE clienteId = :clienteId ORDER BY fechaHoraInicio DESC")
    fun getPorCliente(clienteId: Long): Flow<List<Cita>>

    @Query("SELECT * FROM citas WHERE fechaHoraInicio BETWEEN :desde AND :hasta AND recordatorioEnviado = 0 AND estado IN ('pendiente','confirmada') ORDER BY fechaHoraInicio ASC")
    suspend fun getParaRecordatorio(desde: Long, hasta: Long): List<Cita>

    @Query("UPDATE citas SET recordatorioEnviado = 1 WHERE id = :id")
    suspend fun marcarRecordatorioEnviado(id: Long)

    @Query("UPDATE citas SET estado = :estado WHERE id = :id")
    suspend fun actualizarEstado(id: Long, estado: String)

    // --- Lista de espera ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEspera(e: ListaEspera): Long

    @Delete
    suspend fun deleteEspera(e: ListaEspera)

    @Query("SELECT * FROM lista_espera ORDER BY fechaAgregado ASC")
    fun getAllEspera(): Flow<List<ListaEspera>>
}