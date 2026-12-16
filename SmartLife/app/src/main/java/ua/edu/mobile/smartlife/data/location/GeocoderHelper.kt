package ua.edu.mobile.smartlife.data.location

import android.content.Context
import android.location.Geocoder
import android.os.Build
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class GeocoderHelper(
    private val context: Context
) {
    @Suppress("DEPRECATION")
    suspend fun getPlaceName(
        latitude: Double,
        longitude: Double
    ): String? {
        if (!Geocoder.isPresent()) return null

        val geocoder = Geocoder(context)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { continuation ->
                geocoder.getFromLocation(
                    latitude,
                    longitude,
                    1
                ) { addresses ->
                    val address = addresses.firstOrNull()
                    val result = address?.locality
                        ?: address?.subAdminArea
                        ?: address?.adminArea

                    if (continuation.isActive) {
                        continuation.resume(result)
                    }
                }
            }
        } else {
            val address = geocoder.getFromLocation(
                latitude,
                longitude,
                1
            )?.firstOrNull()

            address?.locality
                ?: address?.subAdminArea
                ?: address?.adminArea
        }
    }
}