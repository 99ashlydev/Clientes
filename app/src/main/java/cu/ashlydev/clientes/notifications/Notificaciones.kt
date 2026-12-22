package cu.ashlydev.clientes.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.app.NotificationCompat
import cu.ashlydev.clientes.ClientesApp
import cu.ashlydev.clientes.MainActivity

object Notificaciones {

    fun mostrarCitaProxima(context: Context, citaId: Long, clienteNombre: String, hora: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pending = PendingIntent.getActivity(
            context, citaId.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, ClientesApp.CHANNEL_ID)
            .setSmallIcon(iconoNotificacion())
            .setContentTitle("Cita mañana")
            .setContentText("$clienteNombre a las $hora")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1000 + citaId.toInt(), notif)
    }

    fun mostrarRellenosPendientes(context: Context, cantidad: Int, nombres: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pending = PendingIntent.getActivity(
            context, 2000, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, ClientesApp.CHANNEL_ID)
            .setSmallIcon(iconoNotificacion())
            .setContentTitle("Rellenos pendientes ($cantidad)")
            .setContentText(nombres)
            .setStyle(NotificationCompat.BigTextStyle().bigText(nombres))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(2000, notif)
    }

    private fun iconoNotificacion(): Int {
        return android.R.drawable.ic_dialog_info
    }
}