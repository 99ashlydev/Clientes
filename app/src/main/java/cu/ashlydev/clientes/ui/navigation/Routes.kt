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
}

val bottomRoutes = listOf(
    Route.Inicio,
    Route.Agenda,
    Route.Clientes,
    Route.Servicios,
    Route.Caja,
    Route.Mas
)