package com.example.deepsourcehorasclase.model.notificacion

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.deepsourcehorasclase.model.minutosHasta
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

//Este es el bloque del nombre del trabajo: con nombre, programarlo dos veces no duplica el aviso
private const val TRABAJO_RECORDATORIO = "recordatorio_diario"

//Este es el bloque que programa el recordatorio todos los días a las 18:00
fun programarRecordatorio(context: Context) {
    val pedido = PeriodicWorkRequestBuilder<RecordatorioWorker>(24, TimeUnit.HOURS)
        .setInitialDelay(minutosHasta(18, 0, LocalDateTime.now()), TimeUnit.MINUTES)
        .build()
    WorkManager.getInstance(context)
        .enqueueUniquePeriodicWork(TRABAJO_RECORDATORIO, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, pedido)
}

//Este es el bloque que apaga el recordatorio
fun cancelarRecordatorio(context: Context) {
    WorkManager.getInstance(context).cancelUniqueWork(TRABAJO_RECORDATORIO)
}

//Este es el bloque del botón Probar ahora: corre el trabajo de inmediato, sin esperar a las 18:00
fun probarRecordatorio(context: Context) {
    val pedido = OneTimeWorkRequestBuilder<RecordatorioWorker>()
        .setInputData(workDataOf(RecordatorioWorker.CLAVE_PROBAR to true))
        .build()
    WorkManager.getInstance(context).enqueue(pedido)
}
