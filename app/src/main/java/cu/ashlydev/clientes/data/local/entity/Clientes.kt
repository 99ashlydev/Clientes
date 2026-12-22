package cu.ashlydev.clientes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clientes")
data class Cliente(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val telefono: String = "",
    val notas: String = "",
    val etiquetas: String = "",           // coma-separadas: "VIP,frecuente"
    val diasRelleno: Int = 21,            // configurable por clienta
    val fechaUltimoServicio: Long? = null,
    val fechaProximoRelleno: Long? = null,
    val fechaRegistro: Long = System.currentTimeMillis(),
    val activa: Boolean = true
)