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
    data object PromocionForm : Route("promocion_form?promoId={promoId}", "Formulario promoción") {
        fun crear() = "promocion_form"
        fun editar(id: Long) = "promocion_form?promoId=$id"
    }
    data object RecargoForm : Route("recargo_form?recargoId={recargoId}", "Formulario recargo") {
        fun crear() = "recargo_form"
        fun editar(id: Long) = "recargo_form?recargoId=$id"
    }
    data object CitaForm : Route("cita_form?citaId={citaId}", "Formulario cita") {
        fun crear() = "cita_form"
        fun editar(id: Long) = "cita_form?citaId=$id"
    }
    data object EsperaForm : Route("espera_form", "Lista de espera")
    data object Rellenos : Route("rellenos", "Rellenos")
    data object Finanzas : Route("finanzas", "Finanzas")
    data object Inventario : Route("inventario", "Inventario")
    data object Ajustes : Route("ajustes", "Ajustes")
    data object Deudas : Route("deudas", "Deudas")
    data object GastoForm : Route("gasto_form?gastoId={gastoId}", "Nuevo gasto") {
        fun crear() = "gasto_form"
        fun editar(id: Long) = "gasto_form?gastoId=$id"
    }
    data object MaterialForm : Route("material_form?materialId={materialId}", "Formulario material") {
        fun crear() = "material_form"
        fun editar(id: Long) = "material_form?materialId=$id"
    }
    data object EditarPago : Route("editar_pago/{pagoId}", "Editar pago") {
        fun forId(id: Long) = "editar_pago/$id"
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