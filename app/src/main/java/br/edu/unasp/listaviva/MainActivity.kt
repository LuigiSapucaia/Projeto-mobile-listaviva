package br.edu.unasp.listaviva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.edu.unasp.listaviva.presentation.navigation.ListaVivaNavHost
import br.edu.unasp.listaviva.ui.theme.ListaVivaTheme

/**
 * Única Activity do app (arquitetura single-activity, Fase 13). Todo o
 * resto é Compose + Navigation Compose por baixo dela.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ListaVivaTheme {
                ListaVivaNavHost()
            }
        }
    }
}
