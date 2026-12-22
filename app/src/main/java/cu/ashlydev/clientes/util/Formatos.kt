package cu.ashlydev.clientes.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Formatos {

    private val locale = Locale("es", "ES")

    fun fecha(ts: Long?): String {
        if (ts == null) return "—"
        val sdf = SimpleDateFormat("dd/MM/yyyy", locale)
        return sdf.format(Date(ts))
    }

    fun fechaHora(ts: Long?): String {
        if (ts == null) return "—"
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", locale)
        return sdf.format(Date(ts))
    }

    fun hora(ts: Long?): String {
        if (ts == null) return "—"
        val sdf = SimpleDateFormat("HH:mm", locale)
        return sdf.format(Date(ts))
    }

    fun diaMes(ts: Long?): String {
        if (ts == null) return "—"
        val sdf = SimpleDateFormat("dd MMM", locale)
        return sdf.format(Date(ts))
    }

    fun inicioDelDia(ts: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = ts
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun finDelDia(ts: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = ts
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    fun inicioDeSemana(ts: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = ts
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        return inicioDelDia(cal.timeInMillis)
    }

    fun inicioDeMes(ts: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = ts
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return inicioDelDia(cal.timeInMillis)
    }

    fun finDeMes(ts: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = ts
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        return finDelDia(cal.timeInMillis)
    }

    fun sumarDias(ts: Long, dias: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = ts
        cal.add(Calendar.DAY_OF_YEAR, dias)
        return cal.timeInMillis
    }

    fun diasEntre(desde: Long, hasta: Long): Long {
        val d = (hasta - desde) / (1000L * 60 * 60 * 24)
        return d
    }
}