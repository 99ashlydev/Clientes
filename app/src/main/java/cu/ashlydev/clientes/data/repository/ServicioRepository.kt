package cu.ashlydev.clientes.data.repository

import cu.ashlydev.clientes.data.local.dao.ServicioDao
import cu.ashlydev.clientes.data.local.entity.Combo
import cu.ashlydev.clientes.data.local.entity.Promocion
import cu.ashlydev.clientes.data.local.entity.Recargo
import cu.ashlydev.clientes.data.local.entity.Servicio
import cu.ashlydev.clientes.data.local.entity.Variante
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServicioRepository @Inject constructor(
    private val dao: ServicioDao
) {
    fun getAllServicios(): Flow<List<Servicio>> = dao.getAllServicios()
    fun getServiciosActivos(): Flow<List<Servicio>> = dao.getServiciosActivos()
    suspend fun getServicioById(id: Long): Servicio? = dao.getServicioById(id)
    suspend fun insertServicio(s: Servicio): Long = dao.insertServicio(s)
    suspend fun updateServicio(s: Servicio) = dao.updateServicio(s)
    suspend fun deleteServicio(s: Servicio) = dao.deleteServicio(s)
    suspend fun setServicioActivo(id: Long, activo: Boolean) = dao.setServicioActivo(id, activo)

    fun getVariantesDeServicio(servicioId: Long): Flow<List<Variante>> = dao.getVariantesDeServicio(servicioId)
    suspend fun getVariantesDeServicioList(servicioId: Long): List<Variante> = dao.getVariantesDeServicioList(servicioId)
    fun getVariantesActivas(): Flow<List<Variante>> = dao.getVariantesActivas()
    suspend fun insertVariante(v: Variante): Long = dao.insertVariante(v)
    suspend fun updateVariante(v: Variante) = dao.updateVariante(v)
    suspend fun deleteVariante(v: Variante) = dao.deleteVariante(v)

    fun getAllCombos(): Flow<List<Combo>> = dao.getAllCombos()
    fun getCombosActivos(): Flow<List<Combo>> = dao.getCombosActivos()
    suspend fun getComboById(id: Long): Combo? = dao.getComboById(id)
    suspend fun insertCombo(c: Combo): Long = dao.insertCombo(c)
    suspend fun updateCombo(c: Combo) = dao.updateCombo(c)
    suspend fun deleteCombo(c: Combo) = dao.deleteCombo(c)

    fun getAllPromociones(): Flow<List<Promocion>> = dao.getAllPromociones()
    fun getPromocionesActivas(): Flow<List<Promocion>> = dao.getPromocionesActivas()
    suspend fun insertPromocion(p: Promocion): Long = dao.insertPromocion(p)
    suspend fun updatePromocion(p: Promocion) = dao.updatePromocion(p)
    suspend fun deletePromocion(p: Promocion) = dao.deletePromocion(p)

    fun getAllRecargos(): Flow<List<Recargo>> = dao.getAllRecargos()
    fun getRecargosActivos(): Flow<List<Recargo>> = dao.getRecargosActivos()
    suspend fun insertRecargo(r: Recargo): Long = dao.insertRecargo(r)
    suspend fun updateRecargo(r: Recargo) = dao.updateRecargo(r)
    suspend fun deleteRecargo(r: Recargo) = dao.deleteRecargo(r)
}