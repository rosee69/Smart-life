package ua.edu.mobile.smartlife.ui.location

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint
import ua.edu.mobile.smartlife.data.location.LocationData
import ua.edu.mobile.smartlife.data.location.LocationSource
import ua.edu.mobile.smartlife.data.model.HealthRecord
import ua.edu.mobile.smartlife.data.repository.RecordRepository

data class MapUiState(
    val records: List<HealthRecord> = emptyList(),
    val currentLocation: LocationData? = null,
    val selectedPoint: GeoPoint? = null,
    val isLoading: Boolean = false,
    val isTracking: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MapViewModel @Inject constructor(
    private val repository: RecordRepository,
    private val locationSource: LocationSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())

    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var trackingJob: Job? = null

    init {
        observeRecords()
    }

    // Отримання записів, які мають координати
    private fun observeRecords() {
        viewModelScope.launch {
            repository.observeRecords()
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        error = exception.message
                            ?: "Не вдалося завантажити записи"
                    )
                }
                .collect { records ->
                    _uiState.value = _uiState.value.copy(
                        records = records.filter {
                            it.latitude != null &&
                                    it.longitude != null
                        }
                    )
                }
        }
    }

    // Отримання поточного місцезнаходження
    fun getCurrentLocation() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val location = locationSource.getCurrentLocation()

                _uiState.value = _uiState.value.copy(
                    currentLocation = location,
                    isLoading = false,
                    error = if (location == null) {
                        "Не вдалося отримати місцезнаходження"
                    } else {
                        null
                    }
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message
                        ?: "Помилка отримання геолокації"
                )
            }
        }
    }

    // Вибір точки натисканням на карту
    fun selectPoint(point: GeoPoint) {
        _uiState.value = _uiState.value.copy(
            selectedPoint = point
        )
    }

    // Скасування вибору точки
    fun clearSelectedPoint() {
        _uiState.value = _uiState.value.copy(
            selectedPoint = null
        )
    }

    // Відстеження зміни місцезнаходження
    fun startTracking() {
        if (trackingJob?.isActive == true) return

        trackingJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isTracking = true,
                error = null
            )

            try {
                locationSource.locationUpdates()
                    .collect { location ->
                        _uiState.value = _uiState.value.copy(
                            currentLocation = location,
                            error = null
                        )
                    }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isTracking = false,
                    error = exception.message
                        ?: "Помилка відстеження геолокації"
                )
            }
        }
    }

    fun stopTracking() {
        trackingJob?.cancel()
        trackingJob = null

        _uiState.value = _uiState.value.copy(
            isTracking = false
        )
    }

    // Розрахунок відстані до вибраної точки в метрах
    fun calculateDistance(
        latitude: Double,
        longitude: Double
    ): Float? {
        val current = _uiState.value.currentLocation
            ?: return null

        val results = FloatArray(1)

        Location.distanceBetween(
            current.latitude,
            current.longitude,
            latitude,
            longitude,
            results
        )

        return results[0]
    }

    override fun onCleared() {
        stopTracking()
        super.onCleared()
    }
}
