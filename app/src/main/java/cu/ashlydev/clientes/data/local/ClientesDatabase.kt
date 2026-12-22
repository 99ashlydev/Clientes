package cu.ashlydev.clientes.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import cu.ashlydev.clientes.data.local.dao.CitaDao
import cu.ashlydev.clientes.data.local.dao.ClienteDao
import cu.ashlydev.clientes.data.local.dao.DeudaDao
import cu.ashlydev.clientes.data.local.dao.GastoDao
import cu.ashlydev.clientes.data.local.dao.MaterialDao
import cu.ashlydev.clientes.data.local.dao.PagoDao
import cu.ashlydev.clientes.data.local.dao.ServicioDao
import cu.ashlydev.clientes.data.local.entity.Cita
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.data.local.entity.Combo
import cu.ashlydev.clientes.data.local.entity.Deuda
import cu.ashlydev.clientes.data.local.entity.Gasto
import cu.ashlydev.clientes.data.local.entity.ListaEspera
import cu.ashlydev.clientes.data.local.entity.Material
import cu.ashlydev.clientes.data.local.entity.Pago
import cu.ashlydev.clientes.data.local.entity.PagoDetalle
import cu.ashlydev.clientes.data.local.entity.Promocion
import cu.ashlydev.clientes.data.local.entity.Recargo
import cu.ashlydev.clientes.data.local.entity.Servicio
import cu.ashlydev.clientes.data.local.entity.Variante

@Database(
    entities = [
        Cliente::class,
        Servicio::class,
        Variante::class,
        Combo::class,
        Promocion::class,
        Recargo::class,
        Cita::class,
        ListaEspera::class,
        Pago::class,
        PagoDetalle::class,
        Gasto::class,
        Material::class,
        Deuda::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ClientesDatabase : RoomDatabase() {
    abstract fun clienteDao(): ClienteDao
    abstract fun servicioDao(): ServicioDao
    abstract fun citaDao(): CitaDao
    abstract fun pagoDao(): PagoDao
    abstract fun gastoDao(): GastoDao
    abstract fun materialDao(): MaterialDao
    abstract fun deudaDao(): DeudaDao
}