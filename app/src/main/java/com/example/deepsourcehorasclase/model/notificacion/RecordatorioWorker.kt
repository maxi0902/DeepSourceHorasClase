package com.example.deepsourcehorasclase.model.notificacion

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.deepsourcehorasclase.model.esDiaHabil
import com.example.deepsourcehorasclase.model.fechaDeHoy
import com.example.deepsourcehorasclase.model.local.AppDatabase
import com.example.deepsourcehorasclase.model.local.leerSesion
import com.example.deepsourcehorasclase.model.repository.FeriadoRepository
import com.example.deepsourcehorasclase.model.repository.RegistroRepository
import com.example.deepsourcehorasclase.model.textoRecordatorio
import com.example.deepsourcehorasclase.model.totalMinutos
import kotlinx.coroutines.flow.first

//Este es el bloque del trabajo que WorkManager ejecuta a las 18:00, aunque la app esté cerrada
class RecordatorioWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val hoy = fechaDeHoy()
        val probando = inputData.getBoolean(CLAVE_PROBAR, false)

        //Este es el bloque que no avisa si nadie inició sesión
        val usuario = leerSesion(applicationContext).first() ?: return Result.success()

        //Este es el bloque que no avisa los fines de semana ni los feriados (al probar, avisa igual)
        val feriados = FeriadoRepository(AppDatabase.get(applicationContext).feriadoDao())
            .feriadosDelAnio(hoy.substring(0, 4).toInt())
            .map { it.fecha }
        if (!probando && !esDiaHabil(hoy, feriados)) {
            return Result.success()
        }

        //Este es el bloque que suma las horas de hoy en ms-proyectos; sin conexión, avisa con un texto general
        val texto = try {
            textoRecordatorio(totalMinutos(RegistroRepository().registros(usuario.id, hoy, hoy)))
        } catch (e: Exception) {
            "No olvides registrar tus horas de hoy"
        }

        //Este es el bloque que muestra el aviso; si la jornada está completa, solo avisa al probar
        if (texto != null) {
            mostrarRecordatorio(applicationContext, texto)
        } else if (probando) {
            mostrarRecordatorio(applicationContext, "Ya completaste la jornada de hoy")
        }
        return Result.success()
    }

    //Este es el bloque de la clave que manda el botón Probar ahora
    companion object {
        const val CLAVE_PROBAR = "probar"
    }
}
