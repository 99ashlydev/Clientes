package cu.ashlydev.clientes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "combos")
data class Combo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val precio: Double,
    val serviciosIds: String = "",        // coma-separados de servicioId
    val duracionMin: Int = 90,
    val activo: Boolean = true
)