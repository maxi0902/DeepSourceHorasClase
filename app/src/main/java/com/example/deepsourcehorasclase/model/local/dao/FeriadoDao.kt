package com.example.deepsourcehorasclase.model.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.deepsourcehorasclase.model.local.entity.FeriadoEntity

//Este es el bloque de las operaciones de la tabla de feriados
@Dao
interface FeriadoDao {

    //Este es el bloque que lee los feriados de un año (las fechas empiezan con el año)
    @Query("SELECT * FROM feriados WHERE fecha LIKE :anio || '%'")
    suspend fun delAnio(anio: String): List<FeriadoEntity>

    //Este es el bloque que guarda los feriados que llegaron de la API
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(feriados: List<FeriadoEntity>)
}
