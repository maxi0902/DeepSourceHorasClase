package com.example.deepsourcehorasclase

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.deepsourcehorasclase.view.navigation.AppNavigation
import com.example.deepsourcehorasclase.view.theme.DeepSourceHorasTheme
import com.example.deepsourcehorasclase.viewmodel.AjustesViewModel

//Este es el bloque que abre la app
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            //Este es el bloque que lee el modo oscuro guardado
            val ajustesViewModel: AjustesViewModel = viewModel()
            val modoOscuro by ajustesViewModel.modoOscuro.collectAsState()

            //Este es el bloque que pone la hora y la batería claras en modo oscuro y oscuras en modo claro
            LaunchedEffect(modoOscuro) {
                val estilo = if (modoOscuro) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = estilo, navigationBarStyle = estilo)
            }

            DeepSourceHorasTheme(darkTheme = modoOscuro) {

                Surface(modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background) {
                    AppNavigation(ajustesViewModel)
                }
            }
        }
    }
}
