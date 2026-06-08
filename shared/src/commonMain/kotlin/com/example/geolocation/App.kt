package com.example.geolocation

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.geolocation.shared.presentation.LocationViewModel
import com.example.geolocation.shared.ui.LocationScreen
import dev.icerock.moko.geo.LocationTracker
import dev.icerock.moko.permissions.compose.rememberPermissionsControllerFactory

@Composable
fun App() {
    MaterialTheme {
        val factory = rememberPermissionsControllerFactory()
        val permissionsController = remember(factory) { factory.createPermissionsController() }
        
        // No mundo real, você usaria DI (como Koin ou Kodein) para prover o LocationTracker.
        // Aqui criamos manualmente para simplificar o exemplo.
        val locationTracker = remember(permissionsController) {
            LocationTracker(permissionsController)
        }

        val viewModel: LocationViewModel = viewModel {
            LocationViewModel(permissionsController, locationTracker)
        }

        LocationScreen(viewModel)
    }
}
