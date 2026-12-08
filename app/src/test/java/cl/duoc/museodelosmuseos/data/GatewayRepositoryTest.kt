package cl.duoc.museodelosmuseos.data

import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

class GatewayRepositoryTest {
    private val server = MockWebServer()
    private val store = MemoryStore()
    private val session = MemorySession()
    private val gson = Gson()
    private lateinit var repository: GatewayMuseoRepository
    private val museum = MuseumDto(24, "Museo uno", "Chile", "Valparaíso", "Descripción", "Proyecto", -33.0, -70.0,
        "https://example.org", true)
    private val product = ProductDto(9, "Libro uno", "Libros", "Descripción", 5000, 3, .5, "book", true)
    private val profile = UserProfile(6, "Cliente", "cliente@demo.cl", "CLIENTE", 0)
    private val request = RequestEntity(7, 6, "Solicitud", "Producto", 8500, "Pendiente", 10, 10)
    private val notice = NoticeEntity(8, 0, "Nuevo horario", "A las 10", "notices", 11)

    @Before fun setup() {
        server.start()
        repository = GatewayMuseoRepository(createMuseoApi(server.url("/gateway/").toString()) { session.token }, store, session)
    }

    @After fun shutdown() = server.shutdown()

    @Test fun catalogoCompletoReemplazaCacheUnaVezYFalloParcialLaConserva() = runBlocking {
        assertTrue(repository.cachedCatalog().museums.isEmpty())
        respond(listOf(museum))
        respond(listOf(product))
        val expected = PublicCatalog(listOf(museum.toEntity()), listOf(product.toEntity()))
        assertEquals(expected, repository.refreshCatalog())
        assertEquals(expected, repository.cachedCatalog())
        respond(listOf(museum.copy(name = "Otra")))
        server.enqueue(MockResponse().setResponseCode(503))
        expectHttp(503) { repository.refreshCatalog() }
        assertEquals(expected, repository.cachedCatalog())
        assertEquals(1, store.replacements)
    }

    @Test fun loginRegistroPerfilYPreferenciasGestionanTokenYDto() = runBlocking {
        assertNull(repository.restore())
        assertEquals(0, server.requestCount)
        respond(SessionDto("entrada", profile))
        assertEquals(profile, repository.login(LoginDto(profile.email, "prueba-local", "CLIENTE")))
        assertNull(server.takeRequest().getHeader("Authorization"))
        respond(SessionDto("registro", profile))
        repository.register(RegisterDto(profile.displayName, profile.email, "prueba-local", 0))
        assertNull(server.takeRequest().getHeader("Authorization"))
        assertEquals("registro", session.token)
        respond(profile)
        assertEquals(profile, repository.restore())
        assertEquals("Bearer registro", server.takeRequest().getHeader("Authorization"))
        respond(profile.copy(displayName = "Nombre nuevo"))
        assertEquals("Nombre nuevo", repository.rename("Nombre nuevo").displayName)
        respond(PreferencesDto(true, false, "es"))
        assertEquals(PreferenceEntity(6, true, false, "es"), repository.preferences(6))
        respond(PreferencesDto(false, true, "es"))
        assertEquals(PreferenceEntity(6, false, true, "es"), repository.updatePreferences(PreferenceEntity(6, false, true, "es")))
        repository.logout()
        assertNull(session.token)
    }

    @Test fun altaYEdicionEligenRutaSegunIdYConservanRespuesta() = runBlocking {
        respond(museum)
        assertEquals(24, repository.saveMuseum(museum.toEntity().copy(id = 0)).id)
        assertEquals("POST", server.takeRequest().method)
        respond(museum.copy(name = "Editado"))
        assertEquals("Editado", repository.saveMuseum(museum.toEntity()).name)
        val update = server.takeRequest()
        assertEquals("PUT", update.method)
        assertEquals("/gateway/api/museums/24", update.path)
        respond(museum)
        assertEquals(24, repository.museum(24).id)
        noContent()
        repository.deleteMuseum(24)
        respond(product)
        assertEquals(9, repository.saveProduct(product.toEntity().copy(id = 0)).id)
        respond(product.copy(title = "Editado"))
        assertEquals("Editado", repository.saveProduct(product.toEntity()).title)
        noContent()
        repository.deleteProduct(9)
        respond(listOf(product.copy(active = false)))
        assertFalse(repository.managedProducts().single().active)
    }

    @Test fun favoritosCarritoSolicitudesYNoticesDeleganConTiposCorrectos() = runBlocking {
        respond(listOf(FavoriteEntity(6, 24)))
        assertEquals(24, repository.favorites().single().museumId)
        noContent()
        repository.setFavorite(24, true)
        noContent()
        repository.setFavorite(24, false)
        respond(listOf(CartEntity(6, 9, 2)))
        assertEquals(2, repository.cart().single().quantity)
        noContent()
        repository.setQuantity(9, 0)
        respond(listOf(request))
        assertEquals(request, repository.requests().single())
        respond(request)
        assertEquals(8500, repository.checkout(CheckoutDto("REGIONES", true, "op")).amount)
        respond(request.copy(category = "Curso"))
        assertEquals("Curso", repository.enroll(EnrollmentDto(9, "op2")).category)
        respond(request.copy(status = "Aprobada"))
        assertEquals("Aprobada", repository.setStatus(7, "Aprobada").status)
        respond(listOf(notice))
        assertEquals(notice, repository.notices().single())
        respond(notice)
        assertEquals(notice, repository.publish(notice.title, notice.message))
    }

    @Test fun historialQrDelegaEnPersistenciaLocal() = runBlocking {
        val scan = ScanEntity(userId = 6, code = "MUSEO:24", result = "Museo uno", createdAt = 10)
        repository.addScan(scan)
        assertEquals(listOf(scan), repository.scans(6).first())
    }

    private fun respond(value: Any) {
        server.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody(gson.toJson(value)))
    }
    private fun noContent() = server.enqueue(MockResponse().setResponseCode(204))
    private suspend fun expectHttp(code: Int, block: suspend () -> Unit) {
        try {
            block()
            fail("Se esperaba HTTP $code")
        } catch (error: HttpException) {
            assertEquals(code, error.code())
        }
    }

    private class MemorySession : Session {
        override var token: String? = null
        override fun update(value: String?) { token = value }
    }

    private class MemoryStore : CatalogStore {
        private var cache = PublicCatalog(emptyList(), emptyList())
        private val history = MutableStateFlow(emptyList<ScanEntity>())
        var replacements = 0
            private set

        override suspend fun read() = cache
        override suspend fun replace(catalog: PublicCatalog) {
            cache = catalog
            replacements++
        }
        override fun scans(userId: Int) = history
        override suspend fun addScan(scan: ScanEntity) { history.value = history.value + scan }
    }
}
