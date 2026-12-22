package cu.ashlydev.clientes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cu.ashlydev.clientes.data.local.entity.Material
import kotlinx.coroutines.flow.Flow

@Dao
interface MaterialDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(m: Material): Long

    @Update
    suspend fun update(m: Material)

    @Delete
    suspend fun delete(m: Material)

    @Query("SELECT * FROM materiales ORDER BY nombre COLLATE NOCASE ASC")
    fun getAll(): Flow<List<Material>>

    @Query("SELECT * FROM materiales WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Material?

    @Query("SELECT * FROM materiales WHERE cantidadActual <= cantidadMinima ORDER BY nombre ASC")
    fun getStockBajo(): Flow<List<Material>>

    @Query("UPDATE materiales SET cantidadActual = :cantidad WHERE id = :id")
    suspend fun setCantidad(id: Long, cantidad: Double)
}