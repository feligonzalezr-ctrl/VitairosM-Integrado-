package cl.duoc.vitairos.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.Calendar

object Recursos {
    /** Recurso nativo 1: marcador telefónico (llamada de un toque a canales de ayuda). */
    fun llamar(ctx: Context, numero: String) {
        val limpio = numero.filter { it.isDigit() || it == '+' || it == '*' }
        try {
            ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(limpio))))
        } catch (e: Exception) {
            Toast.makeText(ctx, "No se pudo abrir el marcador del teléfono", Toast.LENGTH_SHORT).show()
        }
    }
}

/** Recurso nativo 2: notificaciones de recordatorio (programadas con AlarmManager). */
object Notificaciones {
    const val CANAL = "recordatorios"

    fun canal(ctx: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel(CANAL, "Recordatorios", NotificationManager.IMPORTANCE_DEFAULT))
        }
    }

    fun tienePermiso(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun mostrar(ctx: Context, id: Int, titulo: String, texto: String) {
        if (!tienePermiso(ctx)) return
        canal(ctx)
        val n = NotificationCompat.Builder(ctx, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo).setContentText(texto).setAutoCancel(true).build()
        NotificationManagerCompat.from(ctx).notify(id, n)
    }

    private fun pendiente(ctx: Context, codigo: Int, titulo: String, texto: String, h: Int, m: Int): PendingIntent {
        val i = Intent(ctx, RecordatorioReceiver::class.java)
            .putExtra("t", titulo).putExtra("x", texto).putExtra("id", codigo).putExtra("h", h).putExtra("m", m)
        return PendingIntent.getBroadcast(ctx, codigo, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun programar(ctx: Context, codigo: Int, enMs: Long, titulo: String, texto: String, h: Int = -1, m: Int = 0) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.set(AlarmManager.RTC_WAKEUP, enMs, pendiente(ctx, codigo, titulo, texto, h, m))
    }

    fun cancelar(ctx: Context, codigo: Int) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pendiente(ctx, codigo, "", "", -1, 0))
    }

    fun proximaHora(hora: Int, minuto: Int): Long {
        val c = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hora); set(Calendar.MINUTE, minuto); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        if (c.timeInMillis <= System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR, 1)
        return c.timeInMillis
    }
}

class RecordatorioReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val id = i.getIntExtra("id", 1)
        val titulo = i.getStringExtra("t") ?: "VITAIROS-M"
        val texto = i.getStringExtra("x") ?: ""
        Notificaciones.mostrar(c, id, titulo, texto)
        val h = i.getIntExtra("h", -1)
        if (h >= 0) Notificaciones.programar(c, id, Notificaciones.proximaHora(h, i.getIntExtra("m", 0)), titulo, texto, h, i.getIntExtra("m", 0))
    }
}
