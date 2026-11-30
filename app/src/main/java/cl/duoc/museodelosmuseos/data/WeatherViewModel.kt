package cl.duoc.museodelosmuseos.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface WeatherStatus {
    data object Idle : WeatherStatus
    data object Loading : WeatherStatus
    data class Ready(val reading: WeatherReading) : WeatherStatus
    data class Error(val message: String) : WeatherStatus
}

data class WeatherState(val coordinates: Coordinates? = null, val status: WeatherStatus = WeatherStatus.Idle)

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(WeatherState())
    val state = mutableState.asStateFlow()
    private var request: Job? = null

    fun load(coordinates: Coordinates, refresh: Boolean = false) {
        if (!refresh && state.value.coordinates == coordinates) return
        request?.cancel()
        mutableState.value = WeatherState(coordinates, WeatherStatus.Loading)
        request = viewModelScope.launch {
            val status = try {
                WeatherStatus.Ready(repository.current(coordinates))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (offline: IOException) {
                WeatherStatus.Error("Sin conexión con Open-Meteo")
            } catch (http: HttpException) {
                WeatherStatus.Error("Open-Meteo respondió con HTTP ${http.code()}")
            } catch (invalid: Exception) {
                WeatherStatus.Error("Open-Meteo devolvió datos incompletos")
            }
            mutableState.value = WeatherState(coordinates, status)
        }
    }
}
