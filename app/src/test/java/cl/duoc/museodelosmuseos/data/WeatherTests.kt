package cl.duoc.museodelosmuseos.data

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.*
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class WeatherRepositoryTest {
    private val coordinates = Coordinates(-33.4489, -70.6693)

    @Test fun retrofitEnviaCoordenadasCamposYZonaYLeeLaRespuesta() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("""
                {"current":{"time":"2026-11-29T14:00","temperature_2m":23.7,"relative_humidity_2m":48},
                "current_units":{"temperature_2m":"°C","relative_humidity_2m":"%"},"timezone":"America/Santiago"}
            """.trimIndent()))
            val reading = RetrofitWeatherRepository(createOpenMeteoApi(server.url("/").toString())).current(coordinates)
            assertEquals(WeatherReading(23.7, 48, "°C", "%", "2026-11-29T14:00", "America/Santiago"), reading)
            val request = server.takeRequest()
            assertEquals("/v1/forecast", request.requestUrl!!.encodedPath)
            assertEquals("-33.4489", request.requestUrl!!.queryParameter("latitude"))
            assertEquals("-70.6693", request.requestUrl!!.queryParameter("longitude"))
            assertEquals("auto", request.requestUrl!!.queryParameter("timezone"))
            assertEquals("temperature_2m,relative_humidity_2m", request.requestUrl!!.queryParameter("current"))
            assertNull(request.getHeader("Authorization"))
        }
    }

    @Test fun elRepositorioPropagaHttpYRedYRechazaDatosInvalidos() = runBlocking {
        MockWebServer().use { server ->
            val repo = RetrofitWeatherRepository(createOpenMeteoApi(server.url("/").toString()))
            expect<IllegalArgumentException> { repo.current(Coordinates(91.0, 0.0)) }
            expect<IllegalArgumentException> { repo.current(Coordinates(0.0, Double.NaN)) }
            assertEquals(0, server.requestCount)
            server.enqueue(MockResponse().setResponseCode(429))
            assertEquals(429, expect<HttpException> { repo.current(coordinates) }.code())
            server.enqueue(MockResponse().setBody("""{"current":{"temperature_2m":24.0}}"""))
            expect<IllegalArgumentException> { repo.current(coordinates) }
            // DISCONNECT_DURING_RESPONSE_BODY comprueba un corte después de recibir los headers.
            server.enqueue(MockResponse().setBody(" ".repeat(1024) + "{}").setSocketPolicy(SocketPolicy.DISCONNECT_DURING_RESPONSE_BODY))
            expect<IOException> { repo.current(coordinates) }
            Unit
        }
    }

    private suspend inline fun <reified T : Exception> expect(noinline call: suspend () -> Unit): T {
        try {
            call()
        } catch (error: Exception) {
            if (error is T) return error
            throw error
        }
        throw AssertionError("Se esperaba ${T::class.java.simpleName}")
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {
    private val reading = WeatherReading(24.0, 49, "°C", "%", "14:00", "UTC")
    private val first = Coordinates(1.0, 2.0)
    private val second = Coordinates(3.0, 4.0)

    @Test fun solicitaAlRepositorioLasCoordenadasSeleccionadas() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = mockk<WeatherRepository>()
            coEvery { repository.current(first) } returns reading
            val vm = WeatherViewModel(repository)
            vm.load(first)
            advanceUntilIdle()
            assertEquals(WeatherState(first, WeatherStatus.Ready(reading)), vm.state.value)
            coVerify(exactly = 1) { repository.current(first) }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test fun emiteCargaEvitaDuplicadosYCancelaConsultaQueYaNoCorresponde() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val pending = CompletableDeferred<WeatherReading>()
            val calls = mutableListOf<Coordinates>()
            val vm = WeatherViewModel { coordinates ->
                calls += coordinates
                if (coordinates == first) pending.await() else reading
            }
            vm.load(first)
            runCurrent()
            assertEquals(WeatherStatus.Loading, vm.state.value.status)
            vm.load(first)
            runCurrent()
            assertEquals(listOf(first), calls)
            vm.load(second)
            advanceUntilIdle()
            pending.complete(reading.copy(temperature = 99.0))
            advanceUntilIdle()
            assertEquals(WeatherState(second, WeatherStatus.Ready(reading)), vm.state.value)
            vm.load(second, refresh = true)
            advanceUntilIdle()
            assertEquals(listOf(first, second, second), calls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test fun distingueHttpRedDatosInvalidosYPermiteRecuperacion() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            var failure: Exception? = IOException()
            val vm = WeatherViewModel {
                failure?.let { throw it }
                reading
            }
            vm.load(first)
            advanceUntilIdle()
            assertEquals(WeatherStatus.Error("Sin conexión con Open-Meteo"), vm.state.value.status)
            failure = HttpException(Response.error<Any>(503, "{}".toResponseBody()))
            vm.load(first, refresh = true)
            advanceUntilIdle()
            assertEquals(WeatherStatus.Error("Open-Meteo respondió con HTTP 503"), vm.state.value.status)
            failure = IllegalArgumentException()
            vm.load(first, refresh = true)
            advanceUntilIdle()
            assertEquals(WeatherStatus.Error("Open-Meteo devolvió datos incompletos"), vm.state.value.status)
            failure = null
            vm.load(first, refresh = true)
            advanceUntilIdle()
            assertEquals(WeatherStatus.Ready(reading), vm.state.value.status)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
