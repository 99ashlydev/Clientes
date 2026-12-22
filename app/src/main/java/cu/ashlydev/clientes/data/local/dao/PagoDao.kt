package cu.ashlydev.clientes.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cu.ashlydev.clientes.data.local.entity.Pago
import cu.ashlydev.clientes.data.local.entity.PagoDetalle
import kotlinx.coroutines.flow.Flow

@Dao
interface PagoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pago: Pago): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDetalle(detalle: PagoDetalle): Long

    @Query("SELECT * FROM pagos ORDER BY fechaHora DESC")
    fun getAll(): Flow<List<Pago>>

    @Query("SELECT * FROM pagos WHERE clienteId = :clienteId ORDER BY fechaHora DESC")
    fun getPorCliente(clienteId: Long): Flow<List<Pago>>

    @Query("SELECT * FROM pagos WHERE fechaHora BETWEEN :desde AND :hasta ORDER BY fechaHora DESC")
    fun getEntre(desde: Long, hasta: Long): Flow<List<Pago>>

    @Query("SELECT * FROM pagos WHERE fechaHora BETWEEN :desde AND :hasta ORDER BY fechaHora DESC")
    suspend fun getEntreLista(desde: Long, hasta: Long): List<Pago>

    @Query("SELECT * FROM pagos WHERE montoDeuda > 0 ORDER BY fechaHora DESC")
    fun getConDeuda(): Flow<List<Pago>>

    @Query("SELECT * FROM pago_detalle WHERE pagoId = :pagoId ORDER BY id ASC")
    suspend fun getDetalle(pagoId: Long): List<PagoDetalle>

    @Query("SELECT IFNULL(SUM(total), 0) FROM pagos WHERE fechaHora BETWEEN :desde AND :hasta")
    suspend fun totalEntre(desde: Long, hasta: Long): Double

    @Query("SELECT IFNULL(SUM(total - propina), 0) FROM pagos WHERE fechaHora BETWEEN :desde AND :hasta")
    suspend fun totalServiciosEntre(desde: Long, hasta: Long): Double

    @Query("SELECT IFNULL(SUM(propina), 0) FROM pagos WHERE fechaHora BETWEEN :desde AND :hasta")
    suspend fun totalPropinasEntre(desde: Long, hasta: Long): Double

    @Query("SELECT IFNULL(SUM(montoDeuda), 0) FROM pagos WHERE fechaHora BETWEEN :desde AND :hasta")
    suspend fun totalDeudasEntre(desde: Long, hasta: Long): Double
}