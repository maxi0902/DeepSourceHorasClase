package com.example.deepsourcehorasclase.view.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.deepsourcehorasclase.view.screens.DetalleProyectoScreen
import com.example.deepsourcehorasclase.view.screens.EquipoScreen
import com.example.deepsourcehorasclase.view.screens.HoyScreen
import com.example.deepsourcehorasclase.view.screens.ProyectosScreen
import com.example.deepsourcehorasclase.view.screens.LoginScreen
import com.example.deepsourcehorasclase.view.screens.PerfilScreen
import com.example.deepsourcehorasclase.view.screens.RegistroHorasScreen
import com.example.deepsourcehorasclase.view.screens.SemanaScreen
import com.example.deepsourcehorasclase.viewmodel.AjustesViewModel
import com.example.deepsourcehorasclase.viewmodel.EquipoViewModel
import com.example.deepsourcehorasclase.viewmodel.HorasViewModel
import com.example.deepsourcehorasclase.viewmodel.PerfilViewModel
import com.example.deepsourcehorasclase.viewmodel.ProyectosViewModel
import com.example.deepsourcehorasclase.viewmodel.SemanaViewModel
import com.example.deepsourcehorasclase.viewmodel.SesionViewModel

//Este es el bloque de la navegación entre pantallas
@Composable
fun AppNavigation(ajustesViewModel: AjustesViewModel) {
    val navController = rememberNavController()

    //Este es el bloque de los ViewModel compartidos
    val sesionViewModel: SesionViewModel = viewModel()
    val horasViewModel: HorasViewModel = viewModel()
    val perfilViewModel: PerfilViewModel = viewModel()
    val proyectosViewModel: ProyectosViewModel = viewModel()
    val semanaViewModel: SemanaViewModel = viewModel()
    val equipoViewModel: EquipoViewModel = viewModel()

    val usuario by sesionViewModel.usuario.collectAsState()
    val cargando by sesionViewModel.cargando.collectAsState()

    //Este es el bloque del loader mientras se lee la sesión guardada
    if (cargando) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    //Este es el bloque que elige la primera pantalla: Hoy si ya hay sesión, si no Login
    val inicio = remember { if (usuario != null) "hoy" else "login" }

    //Este es el bloque de las rutas
    NavHost(
        navController = navController,
        startDestination = inicio
    ) {
        composable("login") {
            LoginScreen(navController)
        }
        composable("hoy") {
            usuario?.let { HoyScreen(navController, horasViewModel, it) }
        }
        composable("registro") {
            usuario?.let { RegistroHorasScreen(navController, horasViewModel, it) }
        }
        composable("proyectos") {
            usuario?.let { ProyectosScreen(navController, proyectosViewModel, it) }
        }
        composable(
            route = "detalle/{proyectoId}",
            arguments = listOf(navArgument("proyectoId") { type = NavType.IntType })
        ) { entrada ->
            val proyectoId = entrada.arguments?.getInt("proyectoId") ?: 0
            usuario?.let { DetalleProyectoScreen(navController, proyectosViewModel, horasViewModel, it, proyectoId) }
        }
        composable("semana") {
            usuario?.let { SemanaScreen(navController, semanaViewModel, it) }
        }
        composable("equipo") {
            usuario?.let { EquipoScreen(navController, equipoViewModel, it) }
        }
        composable("perfil") {
            PerfilScreen(navController, perfilViewModel, ajustesViewModel, sesionViewModel)
        }
    }
}
