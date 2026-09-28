package br.edu.unasp.listaviva.presentation.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun SplashScreen() {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("ListaViva", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
    }
    // A navegação (Fase 13) sai desta tela assim que SplashViewModel decide o destino.
}
