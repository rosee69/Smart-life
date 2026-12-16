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
import kotlinx.coroutines.launch
import ua.edu.mobile.smartlife.data.location.LocationData
import ua.edu.mobile.smartlife.data.location.LocationSource

data class LocationUiState(
    val location: LocationData? = null,
    val firstLocation: LocationData? = null,
    val distanceFromFirstMeters: Float? = null,
    val isLoading: Boolean = false,
    val isTracking: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class LocationViewModel @Inject constructor(
    private val locationSource: LocationSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    private var trackingJob: Job? = null

    fun getCurrentLocation() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val location = locationSource.getCurrentLocation()

                if (location != null) {
                    updateLocation(location)
                    _uiState.value = _uiState.value.copy(isLoading = false)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Не вдалося отримати місцезнаходження"
                    )
                }
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Помилка отримання геолокації"
                )
            }
        }
    }

    fun startTracking() {
        if (trackingJob?.isActive == true) return

        trackingJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isTracking = true,
                error = null
            )

            try {
                locationSource.locationUpdates().collect { location ->
                    updateLocation(location)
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

    private fun updateLocation(location: LocationData) {
        val firstLocation = _uiState.value.firstLocation ?: location

        _uiState.value = _uiState.value.copy(
            location = location,
            firstLocation = firstLocation,
            distanceFromFirstMeters = calculateDistance(
                firstLocation,
                location
            ),
            error = null
        )
    }

    private fun calculateDistance(
        start: LocationData,
        end: LocationData
    ): Float {
        val results = FloatArray(1)

        Location.distanceBetween(
            start.latitude,
            start.longitude,
            end.latitude,
            end.longitude,
            results
        )

        return results[0]
    }

    override fun onCleared() {
        stopTracking()
        super.onCleared()
    }
}