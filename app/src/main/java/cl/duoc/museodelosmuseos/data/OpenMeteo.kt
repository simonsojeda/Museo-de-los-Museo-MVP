package cl.duoc.museodelosmuseos.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

const val OPEN_METEO_URL = "https://api.open-meteo.com/"

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun current(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") fields: String = "temperature_2m,relative_humidity_2m",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse
}

data class WeatherResponse(
    val current: CurrentWeather?,
    @SerializedName("current_units") val units: WeatherUnits?,
    val timezone: String?
)

data class CurrentWeather(
    val time: String?,
    @SerializedName("temperature_2m") val temperature: Double?,
    @SerializedName("relative_humidity_2m") val humidity: Int?
)

data class WeatherUnits(
    @SerializedName("temperature_2m") val temperature: String?,
    @SerializedName("relative_humidity_2m") val humidity: String?
)

data class Coordinates(val latitude: Double, val longitude: Double)

data class WeatherReading(
    val temperature: Double,
    val humidity: Int,
    val temperatureUnit: String,
    val humidityUnit: String,
    val time: String,
    val timezone: String
)

fun createOpenMeteoApi(baseUrl: String = OPEN_METEO_URL): OpenMeteoApi =
    Retrofit.Builder().baseUrl(baseUrl).addConverterFactory(GsonConverterFactory.create())
        .build().create(OpenMeteoApi::class.java)

fun interface WeatherRepository {
    suspend fun current(coordinates: Coordinates): WeatherReading
}

class RetrofitWeatherRepository(private val api: OpenMeteoApi) : WeatherRepository {
    override suspend fun current(coordinates: Coordinates): WeatherReading {
        require(coordinates.latitude in -90.0..90.0 && coordinates.longitude in -180.0..180.0) {
            "Coordenadas fuera de rango"
        }
        val response = api.current(coordinates.latitude, coordinates.longitude)
        val current = requireNotNull(response.current)
        val units = requireNotNull(response.units)
        val temperature = requireNotNull(current.temperature)
        val humidity = requireNotNull(current.humidity)
        require(temperature.isFinite() && humidity in 0..100)
        return WeatherReading(
            temperature, humidity, requireNotNull(units.temperature), requireNotNull(units.humidity),
            requireNotNull(current.time), requireNotNull(response.timezone)
        )
    }
}
