package cl.duoc.museodelosmuseos.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.museodelosmuseos.domain.Validators
import cl.duoc.museodelosmuseos.domain.money
import com.google.gson.JsonParser
import java.io.IOException
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class MuseoState(
    val loading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val person: UserProfile? = null,
    val museums: List<MuseumEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val favorites: List<FavoriteEntity> = emptyList(),
    val cart: List<CartEntity> = emptyList(),
    val requests: List<RequestEntity> = emptyList(),
    val notices: List<NoticeEntity> = emptyList(),
    val preferences: PreferenceEntity? = null,
    val scans: List<ScanEntity> = emptyList()
) {
    fun visibleNotices(): List<NoticeEntity> {
        val user = person ?: return emptyList()
        val activity = requests.filter { it.userId == user.id }.map {
            NoticeEntity(-it.id, user.id, if (it.updatedAt == it.createdAt) "Solicitud recibida" else "Estado actualizado",
                "${it.title} · ${it.status}", "requests", it.updatedAt)
        }
        return (notices + activity).sortedByDescending { it.createdAt }
    }
}

class MuseoViewModel(private val repo: MuseoRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(MuseoState())
    val state = mutableState.asStateFlow()
    private var scanJob: Job? = null
    private var actionJob: Job? = null
    private var pendingCheckout: CheckoutDto? = null
    private val pendingEnrollments = mutableMapOf<Int, String>()

    init {
        action(clearExpiredSession = true) {
            val cache = repo.cachedCatalog()
            update { it.copy(museums = cache.museums, products = cache.products) }
            repo.restore()?.let {
                startSession(it)
                refresh(it)
            }
        }
    }

    fun login(email: String, password: String, role: String, result: (Boolean) -> Unit) {
        val validation = Validators.email(email) ?: Validators.password(password)
        if (validation != null) {
            fail(validation)
            result(false)
            return
        }
        authenticate(result) { repo.login(LoginDto(email.trim(), password, role)) }
    }

    fun register(name: String, email: String, password: String, avatar: Int, result: (Boolean) -> Unit) {
        val validation = Validators.name(name) ?: Validators.email(email) ?: Validators.password(password)
        if (validation != null) {
            fail(validation)
            result(false)
            return
        }
        authenticate(result) { repo.register(RegisterDto(name.trim(), email.trim(), password, avatar)) }
    }

    private fun authenticate(result: (Boolean) -> Unit, login: suspend () -> UserProfile) {
        var authenticated = false
        action(onFailure = { if (!authenticated) result(false) }) {
            val user = login()
            startSession(user)
            authenticated = true
            result(true)
            refresh(user)
        }
    }

    fun signOut() {
        actionJob?.cancel()
        repo.logout()
        clearSession()
    }

    fun consumeMessage() = update { it.copy(message = null, error = null) }

    fun syncWithApi() = signedAction { user ->
        refresh(user)
        inform("Catálogo y datos actualizados desde el Gateway")
    }

    fun refreshActivity() = signedAction {
        val requests = repo.requests()
        val notices = repo.notices()
        update { it.copy(requests = requests, notices = notices) }
    }

    fun renameProfile(name: String) {
        val validation = Validators.name(name)
        if (validation != null) {
            fail(validation)
            return
        }
        signedAction {
            val user = repo.rename(name.trim())
            update { it.copy(person = user) }
            inform("Perfil actualizado")
        }
    }

    fun updatePreferences(value: PreferenceEntity) = signedAction { user ->
        if (value.userId == user.id) {
            val preferences = repo.updatePreferences(value)
            update { it.copy(preferences = preferences) }
        }
    }

    fun toggleFavorite(id: Int) = signedAction { user ->
        val present = state.value.favorites.any { it.museumId == id }
        repo.setFavorite(id, !present)
        update {
            val remaining = it.favorites.filterNot { favorite -> favorite.museumId == id }
            it.copy(favorites = if (present) remaining else remaining + FavoriteEntity(user.id, id))
        }
    }

    fun saveMuseum(value: MuseumEntity, result: (Boolean) -> Unit = {}) = signedAction(onFailure = { result(false) }) {
        val saved = repo.saveMuseum(value)
        val verified = verifyMuseum { repo.museum(saved.id) }
        val current = verified ?: saved
        update { it.copy(museums = (it.museums.filterNot { museum -> museum.id == current.id } + current).sortedBy { m -> m.name }) }
        inform(if (verified != null) "Ficha guardada y verificada" else "Ficha guardada. No se pudo volver a consultar.")
        result(true)
    }

    fun deleteMuseum(id: Int, result: (Boolean) -> Unit = {}) = signedAction(onFailure = { result(false) }) {
        repo.deleteMuseum(id)
        val missing = verifyMuseum {
            try {
                repo.museum(id)
                false
            } catch (error: HttpException) {
                if (error.code() == 404) true else throw error
            }
        }
        update { state ->
            state.copy(
                museums = state.museums.filterNot { it.id == id },
                favorites = state.favorites.filterNot { it.museumId == id }
            )
        }
        inform(if (missing == true) "Ficha eliminada y verificada" else "Ficha eliminada. No se pudo confirmar la consulta posterior.")
        result(true)
    }

    private suspend fun <T> verifyMuseum(read: suspend () -> T): T? =
        try {
            read()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // El Gateway ya confirmó la escritura. Evitar presentar un fallo de lectura como fallo de escritura.
            null
        }

    fun saveProduct(value: ProductEntity) = signedAction {
        val saved = repo.saveProduct(value)
        mergeProduct(saved)
        inform("Artículo guardado")
    }

    fun deleteProduct(id: Int) = signedAction {
        repo.deleteProduct(id)
        update { it.copy(products = it.products.filterNot { product -> product.id == id }) }
        inform("Artículo eliminado")
    }

    fun addCart(product: ProductEntity, quantity: Int = 1) = signedAction { user ->
        if (product.category == "Cursos") {
            val operation = pendingEnrollments.getOrPut(product.id, ::operationId)
            val request = retryable(
                request = { repo.enroll(EnrollmentDto(product.id, operation)) },
                clear = { pendingEnrollments.remove(product.id) }
            )
            mergeRequest(request)
            update { snapshot ->
                snapshot.copy(products = snapshot.products.map {
                    if (it.id == product.id) it.copy(stock = (it.stock - 1).coerceAtLeast(0)) else it
                })
            }
            inform("Inscripción registrada")
        } else {
            val original = state.value.cart.firstOrNull { it.productId == product.id }?.quantity ?: 0
            saveQuantity(user.id, product.id, original + quantity)
            inform("Agregado al carrito")
        }
    }

    fun changeQuantity(productId: Int, quantity: Int) = signedAction { user ->
        saveQuantity(user.id, productId, quantity.coerceAtLeast(0))
    }

    fun checkout(zone: String, express: Boolean) = signedAction {
        val input = pendingCheckout?.takeIf { it.zone == zone && it.express == express }
            ?: CheckoutDto(zone, express, operationId()).also { pendingCheckout = it }
        val request = retryable(request = { repo.checkout(input) }, clear = { pendingCheckout = null })
        mergeRequest(request)
        update { it.copy(cart = emptyList()) }
        inform("Solicitud guardada · Total ${money(request.amount)}")
    }

    fun setRequestStatus(id: Int, status: String) = signedAction {
        mergeRequest(repo.setStatus(id, status))
        inform("Estado actualizado a $status")
    }

    fun publishNotice(title: String, content: String) {
        if (title.isBlank() || content.isBlank()) {
            fail("Completa el título y el mensaje")
            return
        }
        signedAction {
            val notice = repo.publish(title.trim(), content.trim())
            update { it.copy(notices = listOf(notice) + it.notices) }
            inform("Aviso publicado")
        }
    }

    fun registerScan(raw: String) = signedAction { user ->
        val text = raw.trim().uppercase(Locale.ROOT)
        val snapshot = state.value
        val id = text.substringAfter(':', "").toIntOrNull()
        val label = when (text.substringBefore(':')) {
            "MUSEO" -> snapshot.museums.firstOrNull { it.id == id }?.name
            "PRODUCTO" -> snapshot.products.firstOrNull { it.id == id }?.title
            "CURSO" -> snapshot.products.firstOrNull { it.id == id && it.category == "Cursos" }?.title
            else -> null
        }
        if (label == null) {
            fail("Código no reconocido: usa MUSEO:1 o PRODUCTO:1")
        } else {
            repo.addScan(ScanEntity(userId = user.id, code = text, result = label))
            inform("Código identificado: $label")
        }
    }

    private suspend fun saveQuantity(userId: Int, productId: Int, quantity: Int) {
        repo.setQuantity(productId, quantity)
        pendingCheckout = null
        update {
            val other = it.cart.filterNot { line -> line.productId == productId }
            it.copy(cart = if (quantity == 0) other else (other + CartEntity(userId, productId, quantity)).sortedBy { line -> line.productId })
        }
    }

    private suspend fun refresh(user: UserProfile) {
        // Las listas personales se cargan por rol. La caché solo contiene publicaciones públicas.
        val catalog = repo.refreshCatalog()
        val products = if (user.role == "ADMIN") repo.managedProducts() else catalog.products
        update { it.copy(museums = catalog.museums, products = products) }
        val preferences = repo.preferences(user.id)
        val favorites = if (user.role == "CLIENTE") repo.favorites() else emptyList()
        val cart = if (user.role == "CLIENTE") repo.cart() else emptyList()
        val requests = repo.requests()
        val notices = repo.notices()
        update { it.copy(preferences = preferences, favorites = favorites, cart = cart, requests = requests, notices = notices) }
    }

    private fun startSession(user: UserProfile) {
        update { it.copy(person = user) }
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            repo.scans(user.id).collect { scans -> update { it.copy(scans = scans) } }
        }
    }

    private fun clearSession() {
        scanJob?.cancel()
        pendingCheckout = null
        pendingEnrollments.clear()
        update { MuseoState(museums = it.museums, products = it.products.filter(ProductEntity::active)) }
    }

    private fun mergeProduct(saved: ProductEntity) = update {
        it.copy(products = (it.products.filterNot { product -> product.id == saved.id } + saved).sortedBy { p -> p.title })
    }

    private fun mergeRequest(saved: RequestEntity) = update {
        it.copy(requests = (it.requests.filterNot { request -> request.id == saved.id } + saved).sortedByDescending { r -> r.createdAt })
    }

    private fun signedAction(onFailure: () -> Unit = {}, block: suspend (UserProfile) -> Unit) {
        val user = state.value.person
        if (user == null || state.value.loading) {
            onFailure()
            return
        }
        action(onFailure = onFailure) { block(user) }
    }

    private fun action(clearExpiredSession: Boolean = false, onFailure: () -> Unit = {}, block: suspend () -> Unit) {
        if (state.value.loading) return
        update { it.copy(loading = true, error = null, message = null) }
        actionJob = viewModelScope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                if (exception is HttpException && exception.code() == 401 &&
                    (state.value.person != null || clearExpiredSession)) {
                    repo.logout()
                    clearSession()
                }
                fail(errorMessage(exception))
                onFailure()
            } finally {
                update { it.copy(loading = false) }
            }
        }
    }

    private fun update(transform: (MuseoState) -> MuseoState) = mutableState.update(transform)
    private fun fail(text: String) = update { it.copy(error = text, message = text) }
    private fun inform(text: String) = update { it.copy(error = null, message = text) }
    private fun operationId() = UUID.randomUUID().toString()

    private suspend fun <T> retryable(request: suspend () -> T, clear: () -> Unit): T {
        return try {
            request().also { clear() }
        } catch (e: HttpException) {
            if (e.code() in 400..499) clear()
            throw e
        }
    }

    private fun errorMessage(exception: Exception): String {
        if (exception is IOException) return "Sin conexión con el Gateway"
        if (exception is HttpException) {
            val detail = runCatching {
                val body = exception.response()?.errorBody()?.string() ?: return@runCatching null
                JsonParser.parseString(body).asJsonObject.get("detail")?.asString
            }.getOrNull()
            return when (exception.code()) {
                401 -> "Credenciales incorrectas o sesión vencida"
                403 -> "Tu perfil no tiene permiso para esta operación"
                404 -> detail ?: "El recurso ya no está disponible"
                409 -> detail ?: "La operación entra en conflicto con los datos actuales"
                else -> detail ?: "El Gateway respondió con HTTP ${exception.code()}"
            }
        }
        return "No fue posible completar la operación"
    }

}
