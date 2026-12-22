package cu.ashlydev.clientes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cu.ashlydev.clientes.data.local.entity.Deuda
import kotlinx.coroutines.flow.Flow

@Dao
interface DeudaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(d: Deuda): Long

    @Update
    suspend fun update(d: Deuda)

    @Delete
    suspend fun delete(d: Deuda)

    @Query("SELECT * FROM deudas WHERE pagada = 0 ORDER BY fechaCreacion DESC")
    fun getPendientes(): Flow<List<Deuda>>

    @Query("SELECT * FROM deudas WHERE pagada = 1 ORDER BY fechaCreacion DESC")
    fun getPagadas(): Flow<List<Deuda>>

    @Query("SELECT * FROM deudas WHERE clienteId = :clienteId AND pagada = 0 ORDER BY fechaCreacion DESC")
    fun getPendientesPorCliente(clienteId: Long): Flow<List<Deuda>>

    @Query("SELECT IFNULL(SUM(monto), 0) FROM deudas WHERE pagada = 0")
    fun totalPendiente(): Flow<Double>

    @Query("SELECT IFNULL(SUM(monto), 0) FROM deudas WHERE clienteId = :clienteId AND pagada = 0")
    fun totalPendientePorCliente(clienteId: Long): Flow<Double>

    @Query("UPDATE deudas SET pagada = 1 WHERE id = :id")
    suspend fun marcarPagada(id: Long)
}