package cu.ashlydev.clientes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "materiales")
data class Material(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val cantidadActual: Double = 0.0,
    val cantidadMinima: Double = 0.0,
    val unidad: String = "unidad",        // unidad, ml, g, etc.
    val precioUnitario: Double = 0.0,
    val notas: String = ""
)