package cu.ashlydev.clientes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "citas")
data class Cita(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clienteId: Long,
    val fechaHoraInicio: Long,
    val duracionMin: Int = 60,
    val servicioId: Long? = null,
    val comboId: Long? = null,
    val notas: String = "",
    val estado: String = "pendiente",     // pendiente / confirmada / completada / cancelada
    val recordatorioEnviado: Boolean = false
)