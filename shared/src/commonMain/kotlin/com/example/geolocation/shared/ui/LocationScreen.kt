package com.example.geolocation.shared.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.geolocation.shared.presentation.LocationUiState
import com.example.geolocation.shared.presentation.LocationViewModel
import dev.icerock.moko.permissions.compose.BindPermissionController
import dev.icerock.moko.permissions.compose.rememberPermissionsControllerFactory

@Composable
fun LocationScreen(viewModel: LocationViewModel) {
    val factory = rememberPermissionsControllerFactory()
    val controller = remember(factory) { factory.createPermissionsController() }
    
    // Vincula o controlador de permissões ao ciclo de vida do Compose
    BindPermissionController(viewModel.permissionsController)

    val uiState by viewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Geolocalização em Tempo Real",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            when (val state = uiState) {
                is LocationUiState.Idle -> {
                    Button(onClick = { viewModel.startTracking() }) {
                        Text("Iniciar Rastreamento")
                    }
                }
                is LocationUiState.Loading -> {
                    CircularProgressIndicator()
                }
                is LocationUiState.Success -> {
                    DashboardView(
                        latitude = state.location.latitude,
                        longitude = state.location.longitude,
                        onStop = { viewModel.stopTracking() }
                    )
                }
                is LocationUiState.Error -> {
                    Text("Erro: ${state.message}", color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.startTracking() }) {
                        Text("Tentar Novamente")
                    }
                }
                is LocationUiState.PermissionRequired -> {
                    Text("Permissão de localização é necessária.")
                    Button(onClick = { viewModel.startTracking() }) {
                        Text("Conceder Permissão")
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardView(latitude: Double, longitude: Double, onStop: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CoordinateRow(label = "Latitude", value = latitude.toString())
            CoordinateRow(label = "Longitude", value = longitude.toString())
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = onStop,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Parar Rastreamento")
            }
        }
    }
}

@Composable
fun CoordinateRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
    }
}
