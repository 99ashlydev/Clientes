package cu.ashlydev.clientes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "variantes")
data class Variante(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val servicioId: Long,
    val nombre: String,                   // ej: "Diseño sencillo"
    val precioExtra: Double = 0.0,
    val activa: Boolean = true
)