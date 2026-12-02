package com.example.deepsourcehorasclase.model.notificacion

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.deepsourcehorasclase.MainActivity
import com.example.deepsourcehorasclase.R

//Este es el bloque del nombre del canal de los recordatorios
const val CANAL_RECORDATORIO = "recordatorio"

//Este es el bloque que crea el canal: Android pide un canal para mostrar notificaciones
fun crearCanalRecordatorio(context: Context) {
    val canal = NotificationChannel(CANAL_RECORDATORIO, "Recordatorio de horas", NotificationManager.IMPORTANCE_DEFAULT)
    canal.description = "Aviso a las 18:00 si te faltan horas por registrar"
    context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
}

//Este es el bloque que muestra el recordatorio; tocarlo abre la app
fun mostrarRecordatorio(context: Context, texto: String) {
    //Este es el bloque que revisa el permiso: sin él, Android no deja mostrar la notificación
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }
    crearCanalRecordatorio(context)

    val abrirApp = PendingIntent.getActivity(
        context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
    )
    val notificacion = NotificationCompat.Builder(context, CANAL_RECORDATORIO)
        .setSmallIcon(R.drawable.ic_logo)
        .setContentTitle(texto)
        .setContentText("Puedes registrarlas ahora o más tarde.")
        .setContentIntent(abrirApp)
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(context).notify(1, notificacion)
}
