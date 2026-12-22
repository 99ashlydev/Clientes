package cu.ashlydev.clientes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cu.ashlydev.clientes.data.local.entity.Combo
import cu.ashlydev.clientes.data.local.entity.Promocion
import cu.ashlydev.clientes.data.local.entity.Recargo
import cu.ashlydev.clientes.data.local.entity.Servicio
import cu.ashlydev.clientes.data.local.entity.Variante
import kotlinx.coroutines.flow.Flow

@Dao
interface ServicioDao {

    // --- Servicios ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServicio(s: Servicio): Long

    @Update
    suspend fun updateServicio(s: Servicio)

    @Delete
    suspend fun deleteServicio(s: Servicio)

    @Query("SELECT * FROM servicios ORDER BY nombre COLLATE NOCASE ASC")
    fun getAllServicios(): Flow<List<Servicio>>

    @Query("SELECT * FROM servicios WHERE activo = 1 ORDER BY nombre COLLATE NOCASE ASC")
    fun getServiciosActivos(): Flow<List<Servicio>>

    @Query("SELECT * FROM servicios WHERE id = :id LIMIT 1")
    suspend fun getServicioById(id: Long): Servicio?

    @Query("UPDATE servicios SET activo = :activo WHERE id = :id")
    suspend fun setServicioActivo(id: Long, activo: Boolean)

    // --- Variantes ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVariante(v: Variante): Long

    @Update
    suspend fun updateVariante(v: Variante)

    @Delete
    suspend fun deleteVariante(v: Variante)

    @Query("SELECT * FROM variantes WHERE servicioId = :servicioId ORDER BY nombre ASC")
    fun getVariantesDeServicio(servicioId: Long): Flow<List<Variante>>

    @Query("SELECT * FROM variantes WHERE servicioId = :servicioId ORDER BY nombre ASC")
    suspend fun getVariantesDeServicioList(servicioId: Long): List<Variante>

    @Query("SELECT * FROM variantes WHERE activa = 1")
    fun getVariantesActivas(): Flow<List<Variante>>

    // --- Combos ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCombo(c: Combo): Long

    @Update
    suspend fun updateCombo(c: Combo)

    @Delete
    suspend fun deleteCombo(c: Combo)

    @Query("SELECT * FROM combos ORDER BY nombre ASC")
    fun getAllCombos(): Flow<List<Combo>>

    @Query("SELECT * FROM combos WHERE activo = 1 ORDER BY nombre ASC")
    fun getCombosActivos(): Flow<List<Combo>>

    @Query("SELECT * FROM combos WHERE id = :id LIMIT 1")
    suspend fun getComboById(id: Long): Combo?

    // --- Promociones ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromocion(p: Promocion): Long

    @Update
    suspend fun updatePromocion(p: Promocion)

    @Delete
    suspend fun deletePromocion(p: Promocion)

    @Query("SELECT * FROM promociones ORDER BY nombre ASC")
    fun getAllPromociones(): Flow<List<Promocion>>

    @Query("SELECT * FROM promociones WHERE activa = 1")
    fun getPromocionesActivas(): Flow<List<Promocion>>

    // --- Recargos ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecargo(r: Recargo): Long

    @Update
    suspend fun updateRecargo(r: Recargo)

    @Delete
    suspend fun deleteRecargo(r: Recargo)

    @Query("SELECT * FROM recargos ORDER BY nombre ASC")
    fun getAllRecargos(): Flow<List<Recargo>>

    @Query("SELECT * FROM recargos WHERE activo = 1")
    fun getRecargosActivos(): Flow<List<Recargo>>
}