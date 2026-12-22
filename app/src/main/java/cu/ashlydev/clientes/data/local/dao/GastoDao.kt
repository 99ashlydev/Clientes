package cu.ashlydev.clientes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cu.ashlydev.clientes.data.local.entity.Gasto
import kotlinx.coroutines.flow.Flow

@Dao
interface GastoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(g: Gasto): Long

    @Update
    suspend fun update(g: Gasto)

    @Delete
    suspend fun delete(g: Gasto)

    @Query("SELECT * FROM gastos ORDER BY fecha DESC")
    fun getAll(): Flow<List<Gasto>>

    @Query("SELECT * FROM gastos WHERE fecha BETWEEN :desde AND :hasta ORDER BY fecha DESC")
    fun getEntre(desde: Long, hasta: Long): Flow<List<Gasto>>

    @Query("SELECT IFNULL(SUM(monto), 0) FROM gastos WHERE fecha BETWEEN :desde AND :hasta")
    suspend fun totalEntre(desde: Long, hasta: Long): Double
}