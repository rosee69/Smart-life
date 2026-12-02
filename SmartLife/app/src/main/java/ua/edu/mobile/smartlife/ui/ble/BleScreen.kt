package ua.edu.mobile.smartlife.ui.ble

import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ua.edu.mobile.smartlife.data.ble.BleDevice
import ua.edu.mobile.smartlife.ui.components.PermissionCard
import ua.edu.mobile.smartlife.ui.components.getBlePermissions
import ua.edu.mobile.smartlife.ui.components.rememberPermissionsState

@Composable
fun BleScreen(
    onSavePulse: (Int) -> Unit,
    viewModel: BleViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val permissionsState = rememberPermissionsState(getBlePermissions())

    val bluetoothManager = remember(context) {
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    }

    var bluetoothEnabled by remember {
        mutableStateOf(false)
    }

    var bluetoothError by remember {
        mutableStateOf<String?>(null)
    }

    val enableBluetoothLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        bluetoothEnabled = try {
            bluetoothManager.adapter?.isEnabled == true
        } catch (_: SecurityException) {
            false
        }

        if (!bluetoothEnabled) {
            bluetoothError = "Bluetooth не було ввімкнено."
        } else {
            bluetoothError = null
        }
    }

    LaunchedEffect(permissionsState.allGranted) {
        if (permissionsState.allGranted) {
            bluetoothEnabled = try {
                bluetoothManager.adapter?.isEnabled == true
            } catch (_: SecurityException) {
                false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Bluetooth LE",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Пошук і підключення до BLE-пристроїв",
            style = MaterialTheme.typography.bodyMedium
        )

        // Етап 1. Запит дозволів
        if (!permissionsState.allGranted) {
            PermissionCard(
                title = "Потрібен доступ до Bluetooth",
                description = "Дозвіл потрібен, щоб знайти поблизу фітнес-браслет або пульсометр і отримувати з нього дані.",
                onRequestPermission = permissionsState.requestPermissions
            )
        } else {
            // Етап 2. Перевірка та ввімкнення Bluetooth
            if (bluetoothManager.adapter == null) {
                Text(
                    text = "Цей пристрій не підтримує Bluetooth.",
                    color = MaterialTheme.colorScheme.error
                )
            } else if (!bluetoothEnabled) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Bluetooth вимкнено",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("Увімкніть Bluetooth, щоб почати пошук пристроїв.")

                        Button(
                            onClick = {
                                try {
                                    enableBluetoothLauncher.launch(
                                        Intent(
                                            android.bluetooth.BluetoothAdapter.ACTION_REQUEST_ENABLE
                                        )
                                    )
                                } catch (_: SecurityException) {
                                    bluetoothError =
                                        "Немає дозволу на керування Bluetooth."
                                }
                            }
                        ) {
                            Text("Увімкнути")
                        }
                    }
                }
            } else {
                // Етап 3. Сканування BLE-пристроїв
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = viewModel::startScan,
                        enabled = !state.isScanning && !state.isConnected
                    ) {
                        Text("Сканувати")
                    }

                    OutlinedButton(
                        onClick = viewModel::stopScan,
                        enabled = state.isScanning
                    ) {
                        Text("Зупинити")
                    }
                }

                if (state.isScanning) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Пошук пристроїв...")
                    }
                }
            }
        }

        bluetoothError?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        state.error?.let { error ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )

                    OutlinedButton(onClick = viewModel::clearError) {
                        Text("Закрити")
                    }
                }
            }
        }

        // Інформація про підключений пристрій
        if (state.isConnected) {
            ConnectionInfo(
                state = state,
                onDisconnect = viewModel::disconnect,
                onSavePulse = onSavePulse
            )
        }

        Text(
            text = "Знайдені пристрої (${state.devices.size})",
            style = MaterialTheme.typography.titleMedium
        )

        if (state.devices.isEmpty() && !state.isScanning) {
            Text(
                text = "Пристрої не знайдено. Натисніть «Сканувати».",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = state.devices,
                key = { it.address }
            ) { device ->
                BleDeviceCard(
                    device = device,
                    isConnected = state.connectedAddress == device.address,
                    enabled = permissionsState.allGranted && bluetoothEnabled,
                    onConnect = {
                        viewModel.connect(device.address)
                    }
                )
            }
        }
    }
}

@Composable
private fun BleDeviceCard(
    device: BleDevice,
    isConnected: Boolean,
    enabled: Boolean,
    onConnect: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = device.name ?: "Невідомий пристрій",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Адреса: ${device.address}",
                style = MaterialTheme.typography.bodySmall
            )

            Text("RSSI: ${device.rssi} dBm")
            Text("Рівень сигналу: ${signalDescription(device.rssi)}")
            Text("Приблизна відстань: ${device.distanceCategory}")

            Button(
                onClick = onConnect,
                enabled = enabled && !isConnected,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (isConnected) "Підключено"
                    else "Підключитися"
                )
            }
        }
    }
}

@Composable
private fun ConnectionInfo(
    state: BleUiState,
    onDisconnect: () -> Unit,
    onSavePulse: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Підключений пристрій",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Пульс: ${
                    state.heartRate?.let { "$it уд/хв" }
                        ?: "Очікування даних"
                }"
            )

            Text(
                text = "Заряд батареї: ${
                    state.batteryLevel?.let { "$it%" }
                        ?: "Недоступний"
                }"
            )

            Text("GATT-сервіси:")

            if (state.services.isEmpty()) {
                Text("Сервіси ще не отримані")
            } else {
                state.services.forEach { service ->
                    Text(
                        text = service,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Button(
                onClick = {
                    state.heartRate?.let(onSavePulse)
                },
                enabled = state.heartRate != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Зберегти пульс у журнал")
            }

            OutlinedButton(
                onClick = onDisconnect,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Відключитися")
            }
        }
    }
}

private fun signalDescription(rssi: Int): String {
    return when {
        rssi >= -60 -> "Сильний"
        rssi >= -75 -> "Середній"
        else -> "Слабкий"
    }
}