package ua.edu.mobile.smartlife.data.location

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationSource @Inject constructor(
    private val locationClient: LocationClient
) {
    suspend fun getCurrentLocation(): LocationData? {
        return locationClient.getCurrentLocation()
    }

    fun locationUpdates(): Flow<LocationData> {
        return locationClient.locationUpdates()
    }
}