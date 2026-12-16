
package ua.edu.mobile.smartlife.ui.ble

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import ua.edu.mobile.smartlife.data.ble.BleConnectionListener
import ua.edu.mobile.smartlife.data.ble.BleDevice
import ua.edu.mobile.smartlife.data.ble.BleManager
import javax.inject.Inject

data class BleUiState(
    val devices: List<BleDevice> = emptyList(),
    val isScanning: Boolean = false,
    val isConnected: Boolean = false,
    val connectedAddress: String? = null,
    val services: List<String> = emptyList(),
    val heartRate: Int? = null,
    val batteryLevel: Int? = null,
    val error: String? = null
)

@HiltViewModel
class BleViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application) {

    private val bleManager = BleManager(application)

    private val _uiState = MutableStateFlow(BleUiState())
    val uiState: StateFlow<BleUiState> = _uiState.asStateFlow()

    private var scanningJob: Job? = null

    fun startScan() {
        if (_uiState.value.isScanning || _uiState.value.isConnected) {
            return
        }

        scanningJob?.cancel()

        _uiState.update {
            it.copy(
                devices = emptyList(),
                isScanning = true,
                error = null
            )
        }

        scanningJob = viewModelScope.launch {
            try {
                withTimeoutOrNull(10_000L) {
                    bleManager.scan().collect { device ->
                        _uiState.update { state ->
                            val updatedDevices =
                                (
                                        state.devices.filterNot {
                                            it.address == device.address
                                        } + device
                                        ).sortedByDescending { it.rssi }

                            state.copy(devices = updatedDevices)
                        }
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        error = exception.message
                            ?: "Помилка BLE-сканування"
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isScanning = false)
                }
            }
        }
    }

    fun stopScan() {
        scanningJob?.cancel()
        scanningJob = null

        _uiState.update {
            it.copy(isScanning = false)
        }
    }

    fun connect(address: String) {
        stopScan()

        _uiState.update {
            it.copy(
                error = null,
                connectedAddress = address,
                isConnected = false,
                heartRate = null,
                batteryLevel = null,
                services = emptyList()
            )
        }

        bleManager.connect(
            address = address,
            listener = object : BleConnectionListener {

                override fun onConnectionStateChanged(
                    connected: Boolean
                ) {
                    _uiState.update {
                        it.copy(
                            isConnected = connected,
                            connectedAddress = if (connected) {
                                address
                            } else {
                                null
                            }
                        )
                    }
                }

                override fun onServicesDiscovered(
                    services: List<String>
                ) {
                    _uiState.update {
                        it.copy(services = services)
                    }
                }

                override fun onHeartRateReceived(
                    heartRate: Int
                ) {
                    _uiState.update {
                        it.copy(heartRate = heartRate)
                    }
                }

                override fun onBatteryLevelReceived(
                    level: Int
                ) {
                    _uiState.update {
                        it.copy(batteryLevel = level)
                    }
                }

                override fun onError(message: String) {
                    _uiState.update {
                        it.copy(error = message)
                    }
                }
            }
        )
    }

    fun disconnect() {
        bleManager.closeConnection()

        _uiState.update {
            it.copy(
                isConnected = false,
                connectedAddress = null,
                services = emptyList(),
                heartRate = null,
                batteryLevel = null
            )
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(error = null)
        }
    }

    override fun onCleared() {
        stopScan()
        bleManager.closeConnection()
        super.onCleared()
    }
}
