package cu.ashlydev.clientes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pago_detalle")
data class PagoDetalle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pagoId: Long,
    val servicioId: Long? = null,
    val comboId: Long? = null,
    val varianteId: Long? = null,
    val nombre: String,
    val precio: Double,
    val cantidad: Int = 1
)