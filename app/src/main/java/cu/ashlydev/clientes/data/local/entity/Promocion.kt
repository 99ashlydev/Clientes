package cu.ashlydev.clientes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "promociones")
data class Promocion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val porcentajeDescuento: Double = 0.0,  // 0-100
    val montoFijoDescuento: Double = 0.0,   // monto en moneda
    val activa: Boolean = true,
    val fechaInicio: Long? = null,
    val fechaFin: Long? = null
)