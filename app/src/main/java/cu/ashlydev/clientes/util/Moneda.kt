package cu.ashlydev.clientes.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object Moneda {

    fun formatear(monto: Double, moneda: String): String {
        val simbolo = if (moneda == "CUP") "CUP" else "USD"
        val symbols = DecimalFormatSymbols(Locale("es", "ES"))
        val df = DecimalFormat("#,##0.00", symbols)
        return if (moneda == "CUP") "${df.format(monto)} $simbolo"
        else "\$${df.format(monto)}"
    }
}