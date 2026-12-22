package cu.ashlydev.clientes.ui.navigation

sealed class Route(val route: String, val label: String) {
    data object Inicio : Route("inicio", "Inicio")
    data object Agenda : Route("agenda", "Agenda")
    data object Clientes : Route("clientes", "Clientes")
    data object Servicios : Route("servicios", "Servicios")
    data object Caja : Route("caja", "Caja")
    data object Mas : Route("mas", "Más")

    data object ClienteForm : Route("cliente_form?clienteId={clienteId}", "Formulario cliente") {
        fun crear() = "cliente_form"
        fun editar(id: Long) = "cliente_form?clienteId=$id"
    }
    data object ClienteDetalle : Route("cliente_detalle/{clienteId}", "Detalle cliente") {
        fun forId(id: Long) = "cliente_detalle/$id"
    }

    data object ServicioForm : Route("servicio_form?servicioId={servicioId}", "Formulario servicio") {
        fun crear() = "servicio_form"
        fun editar(id: Long) = "servicio_form?servicioId=$id"
    }
    data object ComboForm : Route("combo_form?comboId={comboId}", "Formulario combo") {
        fun crear() = "combo_form"
        fun editar(id: Long) = "combo_form?comboId=$id"
    }
    data object Variantes : Route("variantes/{servicioId}", "Variantes") {
        fun forServicio(id: Long) = "variantes/$id"
    }
}

val bottomRoutes = listOf(
    Route.Inicio,
    Route.Agenda,
    Route.Clientes,
    Route.Servicios,
    Route.Caja,
    Route.Mas
)