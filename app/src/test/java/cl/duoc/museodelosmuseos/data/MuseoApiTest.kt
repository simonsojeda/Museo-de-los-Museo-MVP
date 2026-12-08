package cl.duoc.museodelosmuseos.data

import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

class MuseoApiTest {
    private val server = MockWebServer()
    private val gson = Gson()
    private lateinit var api: MuseoApi
    private val museum = MuseumDto(82, "Ficha de prueba", "Chile", "Santiago", "Descripción",
        "Investigación", -33.4, -70.6, "https://example.org/demo", false)
    private val product = ProductDto(41, "Libro inicial", "Libros", "Descripción", 1200, 2, 0.5, "book", true)

    @Before fun start() {
        server.start()
        api = createMuseoApi(server.url("/").toString()) { "test-token" }
    }

    @After fun stop() = server.shutdown()

    @Test fun loginDeserializaPerfilYOmitelTokenAnterior() = runBlocking {
        respond(200, SessionDto("new-token", UserProfile(3, "Cliente Demo", "cliente@demo.cl", "CLIENTE", 1)))
        val result = api.login(LoginDto("cliente@demo.cl", "clave-prueba", "CLIENTE"))
        assertEquals(3, result.user.id)
        assertEquals("CLIENTE", result.user.role)
        assertEquals("new-token", result.token)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/auth/login", request.path)
        assertNull(request.getHeader("Authorization"))
    }

    @Test fun catalogoDeserializaCursoPublicado() = runBlocking {
        respond(200, listOf(product.copy(id = 3, category = "Cursos", title = "Curso de curaduría")))
        val result = api.catalog().single()
        assertEquals(3, result.id)
        assertEquals("Cursos", result.category)
        assertTrue(result.active)
        assertEquals("/api/catalog", server.takeRequest().path)
    }

    @Test fun crudMuseoRespetaIdAsignadoPorServidor() = runBlocking {
        val input = MuseumInputDto.from(museum.toEntity())
        respond(201, museum)
        respond(200, museum)
        respond(200, museum.copy(name = "Ficha editada"))
        server.enqueue(MockResponse().setResponseCode(204))
        val id = api.createMuseum(input).id
        assertEquals(82, id)
        assertEquals("Santiago", api.museum(id).city)
        assertEquals("Ficha editada", api.updateMuseum(id, input.copy(name = "Ficha editada")).name)
        api.deleteMuseum(id)
        val create = server.takeRequest()
        assertEquals("POST", create.method)
        assertEquals("/api/museums", create.path)
        assertEquals("Bearer test-token", create.getHeader("Authorization"))
        assertFalse(JsonParser.parseString(create.body.readUtf8()).asJsonObject.has("id"))
        for (method in listOf("GET", "PUT", "DELETE")) {
            val request = server.takeRequest()
            assertEquals(method, request.method)
            assertEquals("/api/museums/82", request.path)
        }
    }

    @Test fun crudProductoTransmiteCambiosYAceptaBaja204() = runBlocking {
        val input = ProductInputDto.from(product.toEntity())
        respond(201, product)
        respond(200, product)
        respond(200, product.copy(title = "Libro actualizado"))
        server.enqueue(MockResponse().setResponseCode(204))
        val id = api.createProduct(input).id
        assertEquals(41, id)
        assertEquals("Libro inicial", api.product(id).title)
        assertEquals("Libro actualizado", api.updateProduct(id, input.copy(title = "Libro actualizado")).title)
        api.deleteProduct(id)
        assertEquals("/api/products", server.takeRequest().path)
        assertEquals("GET", server.takeRequest().method)
        val update = server.takeRequest()
        assertEquals("PUT", update.method)
        assertEquals("Libro actualizado", JsonParser.parseString(update.body.readUtf8()).asJsonObject["title"].asString)
        assertEquals("DELETE", server.takeRequest().method)
    }

    @Test fun distingueErroresHttp() = runBlocking {
        for (status in listOf(400, 401, 403, 404, 409, 503)) {
            respond(status, mapOf("detail" to "Error de prueba"))
            try {
                api.museums()
                fail("Se esperaba HttpException para $status")
            } catch (expected: HttpException) {
                assertEquals(status, expected.code())
            }
        }
    }

    @Test fun checkoutEnviaZonaYOperacionSinPrecioDelCliente() = runBlocking {
        respond(201, RequestEntity(5, 3, "Pedido", "Producto", 22960, "Pendiente", 10, 10))
        val operation = "bdc3d02c-eabb-48fc-8085-4c8e6d064850"
        assertEquals(22960, api.checkout(CheckoutDto("METROPOLITANA", false, operation)).amount)
        val request = server.takeRequest()
        assertEquals("/api/requests/checkout", request.path)
        val sent = JsonParser.parseString(request.body.readUtf8()).asJsonObject
        assertEquals(operation, sent["operationId"].asString)
        assertFalse(sent.has("amount"))
    }

    private fun respond(status: Int, body: Any) {
        server.enqueue(MockResponse().setResponseCode(status).setHeader("Content-Type", "application/json").setBody(gson.toJson(body)))
    }
}
