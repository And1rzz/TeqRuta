package com.example.teqruta

import com.example.teqruta.data.TeqRutaDataStore
import com.example.teqruta.data.local.DestinoDao
import com.example.teqruta.data.local.TrasladoDao
import com.example.teqruta.data.local.VehiculoDao
import com.example.teqruta.data.remote.MindicadorApiService
import com.example.teqruta.data.remote.MindicadorItemDto
import com.example.teqruta.data.remote.MindicadorResponseDto
import com.example.teqruta.data.remote.OpenMeteoApiService
import com.example.teqruta.data.remote.OpenMeteoCurrentDto
import com.example.teqruta.data.remote.OpenMeteoResponseDto
import com.example.teqruta.data.repository.TeqRutaRepositoryImpl
import com.example.teqruta.model.IndicadoresEconomicos
import com.example.teqruta.model.Traslado
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

/**
 * Pruebas unitarias de TeqRutaRepositoryImpl con Kotest + MockK (Guía 15 DSY1105).
 */
class TeqRutaRepositoryTest : StringSpec({

    "consultarIndicadoresExternos() debe retornar valores en vivo desde mindicador.cl y guardar caché" {
        val trasladoDao = mockk<TrasladoDao>(relaxed = true)
        val destinoDao = mockk<DestinoDao>(relaxed = true)
        val vehiculoDao = mockk<VehiculoDao>(relaxed = true)
        val dataStore = mockk<TeqRutaDataStore>(relaxed = true)
        val mockMindicador = mockk<MindicadorApiService>()
        val mockOpenMeteo = mockk<OpenMeteoApiService>(relaxed = true)

        coEvery { mockMindicador.obtenerIndicadores() } returns MindicadorResponseDto(
            fecha = "2026-11-28",
            uf = MindicadorItemDto("uf", "UF", 41426.11),
            dolar = MindicadorItemDto("dolar", "Dólar", 1037.91),
            utm = MindicadorItemDto("utm", "UTM", 69000.0)
        )

        val repo = TeqRutaRepositoryImpl(
            trasladoDao = trasladoDao,
            destinoDao = destinoDao,
            vehiculoDao = vehiculoDao,
            dataStore = dataStore,
            mindicadorApi = mockMindicador,
            openMeteoApi = mockOpenMeteo
        )

        runTest {
            val res = repo.consultarIndicadoresExternos()
            res.indicadores.esEnVivo shouldBe true
            res.indicadores.ufValor shouldBe 41426.11
            res.indicadores.dolarValor shouldBe 1037.91
            coVerify(exactly = 1) { dataStore.guardarIndicadores(any()) }
        }
    }

    "consultarIndicadoresExternos() hace fallback a caché DataStore si falla la red" {
        val dataStore = mockk<TeqRutaDataStore>(relaxed = true)
        val mockMindicador = mockk<MindicadorApiService>()
        coEvery { mockMindicador.obtenerIndicadores() } throws RuntimeException("Sin conexión")
        every { dataStore.obtenerIndicadoresCache() } returns flowOf(
            IndicadoresEconomicos(ufValor = 39000.0, dolarValor = 960.0, esEnVivo = false)
        )

        val repo = TeqRutaRepositoryImpl(
            trasladoDao = mockk(relaxed = true),
            destinoDao = mockk(relaxed = true),
            vehiculoDao = mockk(relaxed = true),
            dataStore = dataStore,
            mindicadorApi = mockMindicador,
            openMeteoApi = mockk(relaxed = true)
        )

        runTest {
            val res = repo.consultarIndicadoresExternos()
            res.indicadores.esEnVivo shouldBe false
            res.indicadores.ufValor shouldBe 39000.0
        }
    }

    "consultarClimaDestino() mapea la respuesta de Open-Meteo correctamente" {
        val mockOpenMeteo = mockk<OpenMeteoApiService>()
        coEvery { mockOpenMeteo.obtenerClimaActual(any(), any(), any(), any()) } returns OpenMeteoResponseDto(
            latitude = -36.82,
            longitude = -73.05,
            current = OpenMeteoCurrentDto(temperature2m = 23.5, windSpeed10m = 11.2, weatherCode = 0)
        )

        val repo = TeqRutaRepositoryImpl(
            trasladoDao = mockk(relaxed = true),
            destinoDao = mockk(relaxed = true),
            vehiculoDao = mockk(relaxed = true),
            dataStore = mockk(relaxed = true),
            mindicadorApi = mockk(relaxed = true),
            openMeteoApi = mockOpenMeteo
        )

        runTest {
            val clima = repo.consultarClimaDestino(-36.82, -73.05, "Concepción")
            clima.esEnVivo shouldBe true
            clima.temperaturaC shouldBe 23.5
            clima.descripcion shouldBe "Despejado"
        }
    }

    "registrarTraslado() en modo offline guarda en Room con sincronizado = false" {
        val trasladoDao = mockk<TrasladoDao>(relaxed = true)
        val repo = TeqRutaRepositoryImpl(
            trasladoDao = trasladoDao,
            destinoDao = mockk(relaxed = true),
            vehiculoDao = mockk(relaxed = true),
            dataStore = mockk(relaxed = true),
            mindicadorApi = mockk(relaxed = true),
            openMeteoApi = mockk(relaxed = true)
        )
        val viaje = Traslado(
            id = 777L,
            tecnico = "Nicolás Ruiz",
            vehiculo = "Citroën Berlingo",
            tipoVehiculo = "Empresa",
            destino = "Clínica Biobío",
            ciudad = "Concepción",
            horaInicio = "09:00",
            horaFin = "10:30",
            kmOficiales = 16,
            kmDeclarados = 18,
            peaje = 0,
            tarifaCombustible = 1320,
            costoCombustible = 1639,
            costoTotal = 1639,
            tieneDesviacion = false,
            ubicacionGps = "Lat: -36.79, Lon: -73.06",
            fotoUri = "",
            sincronizado = false,
            estadoValidacion = "Pendiente"
        )

        runTest {
            val (guardado, _) = repo.registrarTraslado(viaje, modoOnline = false)
            guardado.sincronizado shouldBe false
            coVerify(exactly = 1) { trasladoDao.insertar(any()) }
        }
    }
})
