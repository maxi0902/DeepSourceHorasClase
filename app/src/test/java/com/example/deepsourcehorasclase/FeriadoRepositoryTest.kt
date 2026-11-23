package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.Feriado
import com.example.deepsourcehorasclase.model.local.dao.FeriadoDao
import com.example.deepsourcehorasclase.model.local.entity.FeriadoEntity
import com.example.deepsourcehorasclase.model.remote.ApiFeriados
import com.example.deepsourcehorasclase.model.repository.FeriadoRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import java.io.IOException

//Este es el bloque de las pruebas de los feriados: primero Room y después la API
class FeriadoRepositoryTest : StringSpec({

    "si Room tiene feriados no llama a la API" {
        val dao = mockk<FeriadoDao>()
        val api = mockk<ApiFeriados>()
        coEvery { dao.delAnio("2026") } returns listOf(FeriadoEntity("2026-12-08", "Inmaculada Concepción"))

        runTest {
            FeriadoRepository(dao, api).feriadosDelAnio(2026).size shouldBe 1
        }
        coVerify(exactly = 0) { api.feriados(any()) }
    }

    "si Room está vacío pide a la API y guarda solo los global" {
        val dao = mockk<FeriadoDao>(relaxed = true)
        val api = mockk<ApiFeriados>()
        coEvery { dao.delAnio("2026") } returns emptyList()
        coEvery { api.feriados(2026) } returns listOf(
            Feriado("2026-12-08", "Inmaculada Concepción", true),
            Feriado("2026-06-07", "Asalto y Toma del Morro de Arica", false)
        )

        runTest {
            val resultado = FeriadoRepository(dao, api).feriadosDelAnio(2026)
            resultado.size shouldBe 1
            resultado[0].nombre shouldBe "Inmaculada Concepción"
        }
        coVerify { dao.insertar(match { it.size == 1 }) }
    }

    "si la API falla devuelve lista vacía" {
        val dao = mockk<FeriadoDao>()
        val api = mockk<ApiFeriados>()
        coEvery { dao.delAnio("2026") } returns emptyList()
        coEvery { api.feriados(2026) } throws IOException("sin internet")

        runTest {
            FeriadoRepository(dao, api).feriadosDelAnio(2026) shouldBe emptyList()
        }
    }
})
