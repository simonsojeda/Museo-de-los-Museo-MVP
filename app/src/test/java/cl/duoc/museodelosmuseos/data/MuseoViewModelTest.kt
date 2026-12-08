package cl.duoc.museodelosmuseos.data

import java.io.IOException
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MuseoViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repo = FakeRepository()
    private lateinit var vm: MuseoViewModel

    @Before fun start() {
        Dispatchers.setMain(dispatcher)
        vm = MuseoViewModel(repo)
    }

    @After fun stop() {
        vm.signOut()
        Dispatchers.resetMain()
    }

    @Test fun loginPublicaCargaYSesionExitosa() = runTest(dispatcher) {
        advanceUntilIdle()
        val pending = CompletableDeferred<UserProfile>()
        repo.loginGate = pending
        var result: Boolean? = null
        vm.login("cliente@demo.cl", "clave-prueba", "CLIENTE") { result = it }
        runCurrent()
        assertTrue(vm.state.value.loading)
        assertNull(vm.state.value.person)
        pending.complete(repo.profile)
        advanceUntilIdle()
        assertEquals(true, result)
        assertEquals(repo.profile, vm.state.value.person)
        assertEquals(repo.museum, vm.state.value.museums.single())
        assertFalse(vm.state.value.loading)
        assertNull(vm.state.value.error)
    }

    @Test fun registroInvalidoNoLlamaAlRepositorio() = runTest(dispatcher) {
        advanceUntilIdle()
        var result: Boolean? = null
        vm.register("A", "incorrecto", "corta", 0) { result = it }
        advanceUntilIdle()
        assertEquals(false, result)
        assertEquals(0, repo.registerCalls)
        assertNotNull(vm.state.value.error)
    }

    @Test fun registroValidoEstableceSesion() = runTest(dispatcher) {
        advanceUntilIdle()
        vm.register("Cliente Prueba", "cliente@demo.cl", "clave-prueba", 0) { assertTrue(it) }
        advanceUntilIdle()
        assertEquals(1, repo.registerCalls)
        assertEquals(repo.profile, vm.state.value.person)
    }

    @Test fun falloDeRedTerminaLaCargaYPublicaError() = runTest(dispatcher) {
        advanceUntilIdle()
        repo.loginError = IOException()
        var result: Boolean? = null
        vm.login("cliente@demo.cl", "clave-prueba", "CLIENTE") { result = it }
        advanceUntilIdle()
        assertEquals(false, result)
        assertNull(vm.state.value.person)
        assertFalse(vm.state.value.loading)
        assertEquals("Sin conexión con el Gateway", vm.state.value.error)
    }

    @Test fun altaActualizaListaConElIdDelServidor() = runTest(dispatcher) {
        advanceUntilIdle()
        vm.login("investigador@demo.cl", "clave-prueba", "INVESTIGADOR") {}
        advanceUntilIdle()
        vm.saveMuseum(repo.museum.copy(id = 0, name = "Nueva ficha"))
        advanceUntilIdle()
        assertEquals(0, repo.saved?.id)
        assertEquals("Nueva ficha", vm.state.value.museums.single { it.id == 42 }.name)
        assertEquals("Ficha guardada y verificada", vm.state.value.message)
    }

    @Test fun escrituraFallidaConservaDatosYAdmiteReintento() = runTest(dispatcher) {
        advanceUntilIdle()
        vm.login("investigador@demo.cl", "clave-prueba", "INVESTIGADOR") {}
        advanceUntilIdle()
        repo.saveError = IOException()
        vm.saveMuseum(repo.museum.copy(name = "Cambio fallido"))
        advanceUntilIdle()
        assertEquals(listOf(repo.museum), vm.state.value.museums)
        assertFalse(vm.state.value.loading)
        assertNotNull(vm.state.value.error)
        repo.saveError = null
        vm.saveMuseum(repo.museum.copy(name = "Cambio guardado"))
        advanceUntilIdle()
        assertEquals("Cambio guardado", vm.state.value.museums.single().name)
        assertNull(vm.state.value.error)
    }

    @Test fun editarVerificaGetYEliminarConfirma404YQuitaFavorito() = runTest(dispatcher) {
        signIn()
        vm.toggleFavorite(1)
        advanceUntilIdle()
        assertEquals(setOf(1), repo.favoriteIds)
        vm.saveMuseum(repo.museum.copy(name = "Ficha corregida"))
        advanceUntilIdle()
        assertEquals("Ficha corregida", vm.state.value.museums.single().name)
        vm.deleteMuseum(1)
        advanceUntilIdle()
        assertEquals(listOf(1, 1), repo.museumReads)
        assertTrue(vm.state.value.museums.isEmpty())
        assertTrue(vm.state.value.favorites.isEmpty())
        assertEquals("Ficha eliminada y verificada", vm.state.value.message)
    }

    @Test fun falloDeGetPosteriorNoPideRepetirLaEscrituraConfirmada() = runTest(dispatcher) {
        signIn()
        repo.museumReadError = IOException()
        var saved: Boolean? = null
        vm.saveMuseum(repo.museum.copy(name = "Guardada")) { saved = it }
        advanceUntilIdle()
        assertEquals(true, saved)
        assertEquals("Guardada", vm.state.value.museums.single().name)
        assertEquals("Ficha guardada. No se pudo volver a consultar.", vm.state.value.message)
        var deleted: Boolean? = null
        vm.deleteMuseum(1) { deleted = it }
        advanceUntilIdle()
        assertEquals(true, deleted)
        assertTrue(vm.state.value.museums.isEmpty())
        assertEquals("Ficha eliminada. No se pudo confirmar la consulta posterior.", vm.state.value.message)
    }

    @Test fun validacionPerfilPreferenciasFavoritosYAvisos() = runTest(dispatcher) {
        signIn()
        vm.renameProfile("a")
        assertEquals("Ingresa al menos 3 caracteres", vm.state.value.error)
        vm.consumeMessage()
        assertNull(vm.state.value.error)
        vm.renameProfile("  Nombre Nuevo ")
        advanceUntilIdle()
        assertEquals("Nombre Nuevo", vm.state.value.person?.displayName)
        vm.updatePreferences(PreferenceEntity(100, false))
        advanceUntilIdle()
        assertEquals(0, repo.preferenceWrites)
        vm.updatePreferences(PreferenceEntity(3, false))
        advanceUntilIdle()
        assertFalse(vm.state.value.preferences!!.notifications)
        vm.toggleFavorite(1)
        advanceUntilIdle()
        vm.toggleFavorite(1)
        advanceUntilIdle()
        assertTrue(repo.favoriteIds.isEmpty())
        vm.publishNotice("  ", "Texto")
        assertNotNull(vm.state.value.error)
        vm.publishNotice(" Aviso ", " Texto ")
        advanceUntilIdle()
        assertEquals("Aviso", vm.state.value.notices.single().title)
        vm.refreshActivity()
        advanceUntilIdle()
        assertEquals(repo.notice, vm.state.value.notices.single())
    }

    @Test fun muestraQrsValidosSegunCategoriaYRechazaDesconocidos() = runTest(dispatcher) {
        signIn()
        for (value in listOf(" museo:1 ", "PRODUCTO:2", "CURSO:3", "CURSO:2", "DESCONOCIDO")) {
            vm.registerScan(value)
            advanceUntilIdle()
        }
        assertEquals(listOf("MUSEO:1", "PRODUCTO:2", "CURSO:3"), repo.scanCodes)
        assertTrue(vm.state.value.error!!.contains("no reconocido"))
    }

    @Test fun carritoActualizaCantidadesInscribeCursoYConservaIdAlReintentar() = runTest(dispatcher) {
        signIn()
        vm.addCart(repo.product)
        advanceUntilIdle()
        vm.addCart(repo.product, 2)
        advanceUntilIdle()
        assertEquals(3, vm.state.value.cart.single().quantity)
        vm.changeQuantity(repo.product.id, -1)
        advanceUntilIdle()
        assertTrue(vm.state.value.cart.isEmpty())
        vm.changeQuantity(repo.product.id, 1)
        advanceUntilIdle()
        repo.checkoutError = IOException()
        vm.checkout("REGIONES", true)
        advanceUntilIdle()
        assertEquals(1, vm.state.value.cart.single().quantity)
        repo.checkoutError = null
        vm.checkout("REGIONES", true)
        advanceUntilIdle()
        assertEquals(repo.checkouts[0].operationId, repo.checkouts[1].operationId)
        assertTrue(vm.state.value.cart.isEmpty())
        assertEquals(repo.request, vm.state.value.requests.single())
        vm.addCart(repo.course)
        advanceUntilIdle()
        assertEquals(2, vm.state.value.requests.size)
        assertEquals(repo.course.stock - 1, vm.state.value.products.single { it.id == repo.course.id }.stock)
        vm.setRequestStatus(repo.request.id, "Aprobada")
        advanceUntilIdle()
        assertEquals("Aprobada", vm.state.value.requests.single { it.id == repo.request.id }.status)
        assertTrue(vm.state.value.visibleNotices().any { it.title == "Estado actualizado" })
    }

    @Test fun modificaProductosComoAdminYSincronizaDatos() = runTest(dispatcher) {
        signIn("ADMIN")
        assertEquals(1, repo.managedReads)
        vm.saveProduct(repo.product.copy(title = "Producto actualizado"))
        advanceUntilIdle()
        assertEquals("Producto actualizado", vm.state.value.products.single { it.id == repo.product.id }.title)
        vm.deleteProduct(repo.product.id)
        advanceUntilIdle()
        assertTrue(vm.state.value.products.none { it.id == repo.product.id })
        vm.syncWithApi()
        advanceUntilIdle()
        assertEquals(2, repo.managedReads)
        assertTrue(vm.state.value.products.any { it.id == repo.product.id })
        vm.signOut()
        assertNull(vm.state.value.person)
        assertTrue(vm.state.value.requests.isEmpty())
        assertTrue(vm.state.value.visibleNotices().isEmpty())
    }

    @Test fun contratoDeErroresNoMuestraExitoDeEscritura() = runTest(dispatcher) {
        signIn()
        val expected = mapOf(
            403 to "Tu perfil no tiene permiso para esta operación",
            404 to "El recurso ya no está disponible",
            409 to "La operación entra en conflicto con los datos actuales",
            503 to "El Gateway respondió con HTTP 503"
        )
        for ((code, message) in expected) {
            repo.saveError = httpError(code)
            var confirmed: Boolean? = null
            vm.saveMuseum(repo.museum) { confirmed = it }
            advanceUntilIdle()
            assertEquals(false, confirmed)
            assertEquals(message, vm.state.value.error)
        }
        repo.saveError = httpError(422, """{"detail":"Verifica el campo"}""")
        vm.saveMuseum(repo.museum)
        advanceUntilIdle()
        assertEquals("Verifica el campo", vm.state.value.error)
        repo.saveError = httpError(401)
        vm.saveMuseum(repo.museum)
        advanceUntilIdle()
        assertNull(vm.state.value.person)
        assertEquals("Credenciales incorrectas o sesión vencida", vm.state.value.error)
    }

    @Test fun bajaRechazadaMantieneMuseoYDevuelveFalloAlFormulario() = runTest(dispatcher) {
        signIn("INVESTIGADOR")
        repo.deleteError = httpError(403)
        var confirmed: Boolean? = null
        vm.deleteMuseum(repo.museum.id) { confirmed = it }
        advanceUntilIdle()
        assertEquals(false, confirmed)
        assertEquals(listOf(repo.museum), vm.state.value.museums)
        assertTrue(repo.museumReads.isEmpty())
        assertEquals("Tu perfil no tiene permiso para esta operación", vm.state.value.error)
    }

    @Test fun carritoConStockInsuficienteConservaContenidoYCheckout4xxRenuevaOperacion() = runTest(dispatcher) {
        signIn()
        vm.addCart(repo.product)
        advanceUntilIdle()
        repo.quantityError = httpError(409)
        vm.changeQuantity(repo.product.id, 50)
        advanceUntilIdle()
        assertEquals(1, vm.state.value.cart.single().quantity)
        repo.checkoutError = httpError(409)
        vm.checkout("METROPOLITANA", false)
        advanceUntilIdle()
        assertEquals(1, vm.state.value.cart.single().quantity)
        repo.checkoutError = null
        vm.checkout("METROPOLITANA", false)
        advanceUntilIdle()
        assertNotEquals(repo.checkouts[0].operationId, repo.checkouts[1].operationId)
    }

    @Test fun restauraPerfilDesdeCacheYRecargaRemota() = runTest(dispatcher) {
        repo.restored = repo.profile
        vm.signOut()
        vm = MuseoViewModel(repo)
        advanceUntilIdle()
        assertEquals(repo.profile, vm.state.value.person)
        assertEquals(listOf(repo.museum), vm.state.value.museums)
        assertEquals(PreferenceEntity(repo.profile.id), vm.state.value.preferences)
    }

    private fun TestScope.signIn(role: String = "CLIENTE") {
        advanceUntilIdle()
        vm.login("cliente@demo.cl", "clave-prueba", role) {}
        advanceUntilIdle()
    }

    private class FakeRepository : MuseoRepository {
        val profile = UserProfile(3, "Cliente Demo", "cliente@demo.cl", "CLIENTE", 0)
        val museum = MuseumEntity(1, "Un museo", "Chile", "Santiago", "Demo", "Demo", 0.0, 0.0)
        var loginGate: CompletableDeferred<UserProfile>? = null
        var loginError: IOException? = null
        var saveError: Exception? = null
        var museumReadError: Exception? = null
        val museumReads = mutableListOf<Int>()
        var deletedMuseum: Int? = null
        val favoriteIds = mutableSetOf<Int>()
        val scanCodes = mutableListOf<String>()
        val checkouts = mutableListOf<CheckoutDto>()
        var checkoutError: Exception? = null
        var deleteError: Exception? = null
        var quantityError: Exception? = null
        var preferenceWrites = 0
        var managedReads = 0
        var restored: UserProfile? = null
        val notice = NoticeEntity(8, 0, "Aviso", "Texto", "notices", 11)
        val product = ProductEntity(2,"Libro","Libros","Demo",1000,10,.5,"book",true)
        val course = product.copy(id = 3, category = "Cursos", stock = 2)
        val request = RequestEntity(7, 3, "Solicitud", "Producto", 8500, "Pendiente", 10, 10)
        var registerCalls = 0
        var saved: MuseumEntity? = null

        override suspend fun cachedCatalog() = PublicCatalog(emptyList(), emptyList())
        override suspend fun refreshCatalog() = PublicCatalog(listOf(museum), listOf(product, course))
        override suspend fun restore(): UserProfile? = restored
        override suspend fun login(input: LoginDto): UserProfile {
            loginError?.let { throw it }
            return loginGate?.await() ?: profile.copy(role = input.role)
        }
        override suspend fun register(input: RegisterDto) = profile.also { registerCalls++ }
        override fun logout() = Unit
        override suspend fun rename(name: String) = profile.copy(displayName = name)
        override suspend fun preferences(userId: Int) = PreferenceEntity(userId)
        override suspend fun updatePreferences(value: PreferenceEntity) = value.also { preferenceWrites++ }
        override suspend fun managedProducts() = listOf(product, course).also { managedReads++ }
        override suspend fun museum(id: Int): MuseumEntity {
            museumReads += id
            museumReadError?.let { throw it }
            if (deletedMuseum == id) throw httpError(404)
            return saved?.copy(id = id) ?: museum
        }
        override suspend fun saveMuseum(value: MuseumEntity): MuseumEntity {
            saveError?.let { throw it }
            saved = value
            return if (value.id == 0) value.copy(id = 42) else value
        }
        override suspend fun deleteMuseum(id: Int) {
            deleteError?.let { throw it }
            deletedMuseum = id
        }
        override suspend fun saveProduct(value: ProductEntity) = value
        override suspend fun deleteProduct(id: Int) = Unit
        override suspend fun favorites() = emptyList<FavoriteEntity>()
        override suspend fun setFavorite(id: Int, favorite: Boolean) {
            if (favorite) favoriteIds.add(id) else favoriteIds.remove(id)
        }
        override suspend fun cart() = emptyList<CartEntity>()
        override suspend fun setQuantity(id: Int, quantity: Int) {
            quantityError?.let { throw it }
        }
        override suspend fun requests() = emptyList<RequestEntity>()
        override suspend fun checkout(input: CheckoutDto): RequestEntity {
            checkouts += input
            checkoutError?.let { throw it }
            return request
        }
        override suspend fun enroll(input: EnrollmentDto) = request.copy(id = 8, category = "Curso")
        override suspend fun setStatus(id: Int, status: String) = request.copy(id = id, status = status, updatedAt = 20)
        override suspend fun notices() = if (published) listOf(notice) else emptyList()
        private var published = false
        override suspend fun publish(title: String, message: String): NoticeEntity {
            published = true
            return notice.copy(title = title, message = message)
        }
        override fun scans(userId: Int) = flowOf(emptyList<ScanEntity>())
        override suspend fun addScan(scan: ScanEntity) { scanCodes += scan.code }
    }
}

private fun httpError(code: Int, body: String = "{}") = HttpException(Response.error<Any>(code, body.toResponseBody()))
