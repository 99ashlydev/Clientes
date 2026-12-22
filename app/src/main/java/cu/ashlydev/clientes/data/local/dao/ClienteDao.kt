package cu.ashlydev.clientes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cu.ashlydev.clientes.data.local.entity.Cliente
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cliente: Cliente): Long

    @Update
    suspend fun update(cliente: Cliente)

    @Delete
    suspend fun delete(cliente: Cliente)

    @Query("SELECT * FROM clientes ORDER BY nombre COLLATE NOCASE ASC")
    fun getAll(): Flow<List<Cliente>>

    @Query("SELECT * FROM clientes WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Cliente?

    @Query("SELECT * FROM clientes WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<Cliente?>

    @Query("SELECT * FROM clientes WHERE nombre LIKE '%' || :q || '%' OR telefono LIKE '%' || :q || '%' ORDER BY nombre COLLATE NOCASE ASC")
    fun search(q: String): Flow<List<Cliente>>

    @Query("SELECT * FROM clientes WHERE etiquetas LIKE '%' || :tag || '%' ORDER BY nombre COLLATE NOCASE ASC")
    fun filterByTag(tag: String): Flow<List<Cliente>>

    @Query("SELECT * FROM clientes WHERE activa = 1 ORDER BY nombre COLLATE NOCASE ASC")
    fun getActivas(): Flow<List<Cliente>>

    @Query("SELECT * FROM clientes WHERE fechaUltimoServicio IS NOT NULL AND fechaUltimoServicio < :corte")
    fun getInactivas(corte: Long): Flow<List<Cliente>>

    @Query("SELECT * FROM clientes WHERE fechaProximoRelleno IS NOT NULL AND fechaProximoRelleno BETWEEN :desde AND :hasta ORDER BY fechaProximoRelleno ASC")
    fun getRellenosEntre(desde: Long, hasta: Long): Flow<List<Cliente>>

    @Query("SELECT * FROM clientes WHERE fechaProximoRelleno IS NOT NULL AND fechaProximoRelleno < :ahora ORDER BY fechaProximoRelleno ASC")
    fun getRellenosAtrasados(ahora: Long): Flow<List<Cliente>>

    @Query("UPDATE clientes SET fechaUltimoServicio = :fechaUltimo, fechaProximoRelleno = :fechaProximo WHERE id = :id")
    suspend fun actualizarFechas(id: Long, fechaUltimo: Long, fechaProximo: Long?)

    @Query("DELETE FROM clientes")
    suspend fun deleteAll()
}