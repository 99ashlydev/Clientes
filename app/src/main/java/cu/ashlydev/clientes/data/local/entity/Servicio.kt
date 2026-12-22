package cu.ashlydev.clientes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "servicios")
data class Servicio(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val precioBase: Double = 0.0,
    val duracionMin: Int = 60,
    val diasRelleno: Int = 21,            // días hasta el próximo relleno
    val activo: Boolean = true,
    val notas: String = ""
)