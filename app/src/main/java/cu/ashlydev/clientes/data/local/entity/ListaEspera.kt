package cu.ashlydev.clientes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lista_espera")
data class ListaEspera(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clienteId: Long,
    val servicioId: Long? = null,
    val notas: String = "",
    val fechaAgregado: Long = System.currentTimeMillis()
)