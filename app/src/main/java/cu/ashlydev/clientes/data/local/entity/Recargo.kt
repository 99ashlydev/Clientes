package cu.ashlydev.clientes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recargos")
data class Recargo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,                   // ej: "Uña rota", "Diseño extra"
    val monto: Double = 0.0,
    val activo: Boolean = true
)