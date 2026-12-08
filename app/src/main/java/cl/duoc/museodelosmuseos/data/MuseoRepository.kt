package cl.duoc.museodelosmuseos.data

import kotlinx.coroutines.flow.Flow

data class PublicCatalog(val museums: List<MuseumEntity>, val products: List<ProductEntity>)

interface MuseoRepository {
    suspend fun cachedCatalog(): PublicCatalog
    suspend fun refreshCatalog(): PublicCatalog
    suspend fun restore(): UserProfile?
    suspend fun login(input: LoginDto): UserProfile
    suspend fun register(input: RegisterDto): UserProfile
    fun logout()
    suspend fun rename(name: String): UserProfile
    suspend fun preferences(userId: Int): PreferenceEntity
    suspend fun updatePreferences(value: PreferenceEntity): PreferenceEntity
    suspend fun managedProducts(): List<ProductEntity>
    suspend fun museum(id: Int): MuseumEntity
    suspend fun saveMuseum(value: MuseumEntity): MuseumEntity
    suspend fun deleteMuseum(id: Int)
    suspend fun saveProduct(value: ProductEntity): ProductEntity
    suspend fun deleteProduct(id: Int)
    suspend fun favorites(): List<FavoriteEntity>
    suspend fun setFavorite(id: Int, favorite: Boolean)
    suspend fun cart(): List<CartEntity>
    suspend fun setQuantity(id: Int, quantity: Int)
    suspend fun requests(): List<RequestEntity>
    suspend fun checkout(input: CheckoutDto): RequestEntity
    suspend fun enroll(input: EnrollmentDto): RequestEntity
    suspend fun setStatus(id: Int, status: String): RequestEntity
    suspend fun notices(): List<NoticeEntity>
    suspend fun publish(title: String, message: String): NoticeEntity
    fun scans(userId: Int): Flow<List<ScanEntity>>
    suspend fun addScan(scan: ScanEntity)
}

class GatewayMuseoRepository(
    private val api: MuseoApi,
    private val storage: CatalogStore,
    private val session: Session
) : MuseoRepository {
    override suspend fun cachedCatalog() = storage.read()

    override suspend fun refreshCatalog(): PublicCatalog {
        val museums = api.museums().map(MuseumDto::toEntity)
        val products = api.catalog().map(ProductDto::toEntity)
        return PublicCatalog(museums, products).also { storage.replace(it) }
    }

    override suspend fun restore() = if (session.token == null) null else api.profile()
    override suspend fun login(input: LoginDto) = startSession(api.login(input))
    override suspend fun register(input: RegisterDto) = startSession(api.register(input))
    override fun logout() = session.update(null)
    override suspend fun rename(name: String) = api.rename(RenameDto(name))
    override suspend fun preferences(userId: Int) = api.preferences().forUser(userId)

    override suspend fun updatePreferences(value: PreferenceEntity): PreferenceEntity {
        val input = PreferencesDto(value.notifications, value.reduceMotion, value.language)
        return api.preferences(input).forUser(value.userId)
    }

    override suspend fun managedProducts() = api.managedProducts().map(ProductDto::toEntity)

    override suspend fun museum(id: Int) = api.museum(id).toEntity()

    override suspend fun saveMuseum(value: MuseumEntity): MuseumEntity {
        val input = MuseumInputDto.from(value)
        return if (value.id == 0) api.createMuseum(input).toEntity() else api.updateMuseum(value.id, input).toEntity()
    }

    override suspend fun deleteMuseum(id: Int) = api.deleteMuseum(id)

    override suspend fun saveProduct(value: ProductEntity): ProductEntity {
        val input = ProductInputDto.from(value)
        return if (value.id == 0) api.createProduct(input).toEntity() else api.updateProduct(value.id, input).toEntity()
    }

    override suspend fun deleteProduct(id: Int) = api.deleteProduct(id)
    override suspend fun favorites() = api.favorites()
    override suspend fun setFavorite(id: Int, favorite: Boolean) =
        if (favorite) api.addFavorite(id) else api.removeFavorite(id)
    override suspend fun cart() = api.cart()
    override suspend fun setQuantity(id: Int, quantity: Int) = api.quantity(id, QuantityDto(quantity))
    override suspend fun requests() = api.requests()
    override suspend fun checkout(input: CheckoutDto) = api.checkout(input)
    override suspend fun enroll(input: EnrollmentDto) = api.enroll(input)
    override suspend fun setStatus(id: Int, status: String) = api.status(id, StatusDto(status))
    override suspend fun notices() = api.notices()
    override suspend fun publish(title: String, message: String) = api.publish(NoticeInputDto(title, message))
    override fun scans(userId: Int) = storage.scans(userId)
    override suspend fun addScan(scan: ScanEntity) = storage.addScan(scan)

    private fun startSession(response: SessionDto): UserProfile {
        session.update(response.token)
        return response.user
    }
}
