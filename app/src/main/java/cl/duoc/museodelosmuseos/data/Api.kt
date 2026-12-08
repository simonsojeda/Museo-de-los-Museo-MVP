package cl.duoc.museodelosmuseos.data

import okhttp3.OkHttpClient
import okhttp3.HttpUrl.Companion.toHttpUrl
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

data class LoginDto(val email: String, val password: String, val role: String)
data class RegisterDto(val displayName: String, val email: String, val password: String, val avatar: Int)
data class SessionDto(val token: String, val user: UserProfile)
data class RenameDto(val displayName: String)
data class PreferencesDto(val notifications: Boolean, val reduceMotion: Boolean, val language: String) {
    fun forUser(id: Int) = PreferenceEntity(id, notifications, reduceMotion, language)
}
data class NoticeInputDto(val title: String, val message: String)
data class QuantityDto(val quantity: Int)
data class CheckoutDto(val zone: String, val express: Boolean, val operationId: String)
data class EnrollmentDto(val productId: Int, val operationId: String)
data class StatusDto(val status: String)

data class MuseumInputDto(
    val name: String, val country: String, val city: String, val description: String,
    val project: String, val lat: Double, val lon: Double, val virtualUrl: String, val featured: Boolean
) {
    companion object {
        fun from(value: MuseumEntity) = with(value) {
            MuseumInputDto(name, country, city, description, project, lat, lon, virtualUrl, featured)
        }
    }
}

data class MuseumDto(
    val id: Int, val name: String, val country: String, val city: String, val description: String,
    val project: String, val lat: Double, val lon: Double, val virtualUrl: String, val featured: Boolean
) {
    fun toEntity() = MuseumEntity(id, name, country, city, description, project, lat, lon, virtualUrl, featured)
}

data class ProductInputDto(
    val title: String, val category: String, val description: String, val price: Int,
    val stock: Int, val weightKg: Double, val imageKind: String, val active: Boolean
) {
    companion object {
        fun from(value: ProductEntity) = with(value) {
            ProductInputDto(title, category, description, price, stock, weightKg, imageKind, active)
        }
    }
}

data class ProductDto(
    val id: Int, val title: String, val category: String, val description: String, val price: Int,
    val stock: Int, val weightKg: Double, val imageKind: String, val active: Boolean
) {
    fun toEntity() = ProductEntity(id, title, category, description, price, stock, weightKg, imageKind, active)
}

interface MuseoApi {
    @POST("api/auth/login") suspend fun login(@Body input: LoginDto): SessionDto
    @POST("api/auth/register") suspend fun register(@Body input: RegisterDto): SessionDto
    @GET("api/profile") suspend fun profile(): UserProfile
    @PUT("api/profile") suspend fun rename(@Body input: RenameDto): UserProfile
    @GET("api/profile/preferences") suspend fun preferences(): PreferencesDto
    @PUT("api/profile/preferences") suspend fun preferences(@Body input: PreferencesDto): PreferencesDto

    @GET("api/museums") suspend fun museums(): List<MuseumDto>
    @GET("api/museums/{id}") suspend fun museum(@Path("id") id: Int): MuseumDto
    @POST("api/museums") suspend fun createMuseum(@Body input: MuseumInputDto): MuseumDto
    @PUT("api/museums/{id}") suspend fun updateMuseum(@Path("id") id: Int, @Body input: MuseumInputDto): MuseumDto
    @DELETE("api/museums/{id}") suspend fun deleteMuseum(@Path("id") id: Int)

    @GET("api/catalog") suspend fun catalog(): List<ProductDto>
    @GET("api/products/{id}") suspend fun product(@Path("id") id: Int): ProductDto
    @GET("api/products/manage") suspend fun managedProducts(): List<ProductDto>
    @POST("api/products") suspend fun createProduct(@Body input: ProductInputDto): ProductDto
    @PUT("api/products/{id}") suspend fun updateProduct(@Path("id") id: Int, @Body input: ProductInputDto): ProductDto
    @DELETE("api/products/{id}") suspend fun deleteProduct(@Path("id") id: Int)

    @GET("api/favorites") suspend fun favorites(): List<FavoriteEntity>
    @PUT("api/favorites/{id}") suspend fun addFavorite(@Path("id") id: Int)
    @DELETE("api/favorites/{id}") suspend fun removeFavorite(@Path("id") id: Int)
    @GET("api/cart") suspend fun cart(): List<CartEntity>
    @PUT("api/cart/{productId}") suspend fun quantity(@Path("productId") id: Int, @Body input: QuantityDto)
    @GET("api/requests") suspend fun requests(): List<RequestEntity>
    @POST("api/requests/checkout") suspend fun checkout(@Body input: CheckoutDto): RequestEntity
    @POST("api/requests/enrollments") suspend fun enroll(@Body input: EnrollmentDto): RequestEntity
    @PATCH("api/requests/{id}/status") suspend fun status(@Path("id") id: Int, @Body input: StatusDto): RequestEntity
    @GET("api/notices") suspend fun notices(): List<NoticeEntity>
    @POST("api/notices") suspend fun publish(@Body input: NoticeInputDto): NoticeEntity
}

fun createMuseoApi(baseUrl: String, token: () -> String? = { null }): MuseoApi {
    val authPath = baseUrl.toHttpUrl().encodedPath + "api/auth/"
    val client = OkHttpClient.Builder()
        .followRedirects(false)
        .followSslRedirects(false)
        .addInterceptor { chain ->
            val request = chain.request()
            val credential = token()
            if (credential == null || request.url.encodedPath.startsWith(authPath)) {
                chain.proceed(request)
            } else {
                chain.proceed(request.newBuilder().header("Authorization", "Bearer $credential").build())
            }
        }.build()
    return Retrofit.Builder().baseUrl(baseUrl).client(client)
        .addConverterFactory(GsonConverterFactory.create()).build().create(MuseoApi::class.java)
}
