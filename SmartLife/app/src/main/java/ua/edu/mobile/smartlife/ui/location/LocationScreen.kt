package ua.edu.mobile.smartlife.ui.location

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.edu.mobile.smartlife.ui.components.PermissionCard
import ua.edu.mobile.smartlife.ui.components.rememberPermissionsState

@Composable
fun LocationScreen(
    viewModel: LocationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val permissions = rememberPermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Геолокація",
            style = MaterialTheme.typography.headlineMedium
        )

        if (!permissions.allGranted) {
            PermissionCard(
                title = "Доступ до місцезнаходження",
                description = "Для отримання координат необхідно надати доступ до геолокації.",
                onRequestPermission = permissions.requestPermissions
            )
        } else {
            Button(
                onClick = viewModel::getCurrentLocation,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Отримати поточне місцезнаходження")
            }

            OutlinedButton(
                onClick = {
                    if (state.isTracking) {
                        viewModel.stopTracking()
                    } else {
                        viewModel.startTracking()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (state.isTracking) {
                        "Зупинити відстеження"
                    } else {
                        "Почати відстеження"
                    }
                )
            }

            if (state.isLoading) {
                CircularProgressIndicator()
            }

            state.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }

            state.location?.let { location ->
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Поточні координати",
                    style = MaterialTheme.typography.titleMedium
                )

                Text("Широта: ${location.latitude}")
                Text("Довгота: ${location.longitude}")
                Text("Точність: ${location.accuracy} м")
                Text("Висота: ${location.altitude} м")

                state.distanceFromFirstMeters?.let { distance ->
                    Text(
                        text = "Відстань від першого вимірювання: " +
                                String.format("%.2f м", distance)
                    )
                }
            }

            Text(
                text = if (state.isTracking) {
                    "Відстеження активне"
                } else {
                    "Відстеження не активне"
                }
            )
        }
    }
}