package cu.ashlydev.clientes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deudas")
data class Deuda(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clienteId: Long,
    val monto: Double,
    val notas: String = "",
    val fechaCreacion: Long = System.currentTimeMillis(),
    val pagada: Boolean = false
)