package cu.ashlydev.clientes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pagos")
data class Pago(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val citaId: Long? = null,
    val clienteId: Long,
    val fechaHora: Long = System.currentTimeMillis(),
    val subtotal: Double,
    val recargos: Double = 0.0,
    val descuentos: Double = 0.0,
    val propina: Double = 0.0,
    val total: Double,
    val metodoPago: String = "efectivo",  // efectivo / transferencia / tarjeta / mixto
    val montoPagado: Double,
    val montoDeuda: Double = 0.0,
    val notas: String = ""
)