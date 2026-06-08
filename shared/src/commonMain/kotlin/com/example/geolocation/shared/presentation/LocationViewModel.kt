package com.example.geolocation.shared.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.geolocation.shared.domain.LocationData
import dev.icerock.moko.geo.LocationTracker
import dev.icerock.moko.permissions.Permission
import dev.icerock.moko.permissions.PermissionsController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

sealed interface LocationUiState {
    object Idle : LocationUiState
    object Loading : LocationUiState
    object PermissionRequired : LocationUiState
    data class Success(val location: LocationData) : LocationUiState
    data class Error(val message: String) : LocationUiState
}

class LocationViewModel(
    val permissionsController: PermissionsController,
    private val locationTracker: LocationTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow<LocationUiState>(LocationUiState.Idle)
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    init {
        locationTracker.locations
            .onEach { location ->
                _uiState.value = LocationUiState.Success(
                    LocationData(
                        latitude = location.coordinates.latitude,
                        longitude = location.coordinates.longitude
                    )
                )
            }
            .launchIn(viewModelScope)
    }

    fun startTracking() {
        viewModelScope.launch {
            try {
                _uiState.value = LocationUiState.Loading
                permissionsController.providePermission(Permission.LOCATION)
                locationTracker.startTracking()
            } catch (e: Exception) {
                _uiState.value = LocationUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun stopTracking() {
        locationTracker.stopTracking()
        _uiState.value = LocationUiState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        locationTracker.stopTracking()
    }
}
