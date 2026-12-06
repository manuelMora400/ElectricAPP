package com.example.electricapp.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.example.electricapp.R
import com.example.electricapp.model.Rol
import com.example.electricapp.ui.screens.CambiarClaveScreens
import com.example.electricapp.ui.screens.DetallesScreen
import com.example.electricapp.ui.screens.EditarPerfilScreens
import com.example.electricapp.ui.screens.MenuClienteScreens
import com.example.electricapp.ui.screens.PerfilScreens
import com.example.electricapp.ui.screens.ScreensLogin
import com.example.electricapp.ui.screens.VistaIngenieroScreens
import com.example.electricapp.ui.screens.VistaJefeScreens
import com.example.electricapp.ui.screens.VistaTecnicoScrees
import com.example.electricapp.ui.screens.buscarProtocolo
import com.example.electricapp.ui.screens.screensCrearContrasena
import com.example.electricapp.ui.screens.screensCrearProtocolos
import com.example.electricapp.ui.screens.screensEquipos
import com.example.electricapp.ui.screens.screensRegistrarEquipo
import com.example.electricapp.ui.screens.screensRegistrarCuentas
import com.example.electricapp.ui.screens.screensRegistro
import com.example.electricapp.ui.screens.screensFormularioInstrumento
import com.example.electricapp.ui.screens.screensRegistrosInstrumentos
import com.example.electricapp.ui.screens.PorRevisarScreens
import com.example.electricapp.ui.screens.RevisarProtocoloScreens
import com.example.electricapp.ui.screens.screensAnularProtocolos
import com.example.electricapp.ui.screens.screensMisProtocolos
import com.example.electricapp.viewModel.FormularioInstrumentosViewModel
import com.example.electricapp.viewModel.FormularioLoginViewModel
import com.example.electricapp.viewModel.TecnicoViewModel

@Composable
fun AppNavegacion(){

    val loginViewModel: FormularioLoginViewModel = viewModel()
    val uiState by loginViewModel.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val contexto = LocalContext.current

    fun enDesarrollo(){
        Toast.makeText(contexto, contexto.getString(R.string.en_desarrollo), Toast.LENGTH_SHORT).show()
    }

    fun cerrarSesion(rutaActual : String){
        loginViewModel.onCerrarSesion()
        navController.navigate(Rutas.Login.rutas){
            popUpTo(rutaActual){inclusive = true}
        }
    }

    fun navegacionRol(rol: Rol) : String{
        return when(rol){
            Rol.JEFE_TECNICO -> Rutas.VistaJefe.rutas
            Rol.TECNICO -> Rutas.TecnicoTerreno.rutas
            Rol.CLIENTE -> Rutas.MenuCliente.rutas
            Rol.INGENIERO -> Rutas.VistaIngeniero.rutas
            else -> Rutas.Login.rutas
        }
    }

    NavHost(navController = navController, startDestination = Rutas.Login.rutas){

        composable(Rutas.Login.rutas){
            ScreensLogin(
                viewModel = loginViewModel,
                onLogeado = { rol ->
                    val destino = if(loginViewModel.uiState.value.cambiarClave){
                        Rutas.CrearContrasema.rutas
                    }else{
                        navegacionRol(rol)
                    }
                    navController.navigate(destino){
                        popUpTo(Rutas.Login.rutas){inclusive = true}
                    }
                }
            )
        }
        composable(Rutas.VistaJefe.rutas) {
            VistaJefeScreens (
                onGestionUsuarios = {
                    navController.navigate(Rutas.Registros.rutas)
                },
                onInstrumentos = {
                    navController.navigate(Rutas.Instrumentos.rutas)
                },
                onHistorial = {
                    navController.navigate(Rutas.Consulta.rutas)
                },
                onCrearProtocolos = {
                    navController.navigate(Rutas.CrearProtocolos.rutas)
                },
                onAnularProtocolos = {
                    navController.navigate(Rutas.AnularProtocolos.rutas)
                },
                onPerfil = {
                    navController.navigate(Rutas.Perfil.rutas)
                },
                onEquipos = {
                    navController.navigate(Rutas.Equipos.rutas)
                }
            )
        }

        composable(Rutas.AnularProtocolos.rutas) {
            screensAnularProtocolos(
                idUsuario = uiState.idUsuario.toLong(),
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.Equipos.rutas) {
            screensEquipos(
                onAgregarEquipo = {
                    navController.navigate(Rutas.RegistrarEquipo.rutas)
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.RegistrarEquipo.rutas) {
            screensRegistrarEquipo(
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.Registros.rutas) {
            screensRegistro(

                onAgregarCuenta = {
                    navController.navigate(Rutas.RegistrarCuentas.rutas)
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable (Rutas.RegistrarCuentas.rutas){
            screensRegistrarCuentas(
                onRegistroExitoso = {},
                onVolver = {navController.popBackStack()}
            )
        }

        composable(Rutas.CrearContrasema.rutas){
            screensCrearContrasena(
                 viewModel = loginViewModel,
                onClaveGuardada = {
                    val destino = navegacionRol(loginViewModel.uiState.value.rol)
                    navController.navigate(destino){
                        popUpTo(Rutas.CrearContrasema.rutas){inclusive = true}
                    }

                }
            )
        }

        composable(Rutas.Instrumentos.rutas) {
            screensRegistrosInstrumentos(
                onAbrirFormulario = {
                    navController.navigate(Rutas.FormularioInstrumento.rutas)
                },
                onVolver = { navController.popBackStack() },
                soloLectura = uiState.rol != Rol.JEFE_TECNICO
            )
        }

        composable(Rutas.FormularioInstrumento.rutas) { entrada ->
            val entradaLista = remember(entrada) {
                navController.getBackStackEntry(Rutas.Instrumentos.rutas)
            }
            val instrumentosViewModel: FormularioInstrumentosViewModel =
                viewModel(viewModelStoreOwner = entradaLista)

            screensFormularioInstrumento(
                viewModel = instrumentosViewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.Consulta.rutas){
            buscarProtocolo(
                onVolver = {
                    navController.popBackStack()
                },
                rol = uiState.rol,
                Buscado = {
                },
                onProtocoloClick = { protocolo ->
                    navController.navigate(Rutas.DetalleProtocolo.crear(protocolo.idProtocolo))
                }
            )
        }

        composable(
            route = Rutas.DetalleProtocolo.rutas,
            arguments = listOf(navArgument("idProtocolo") { type = NavType.LongType })
        ) { entrada ->
            DetallesScreen(
                idProtocolo = entrada.arguments?.getLong("idProtocolo") ?: 0L,
                onDescargar = {},
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(Rutas.CrearProtocolos.rutas) {
            screensCrearProtocolos(
                idTecnico = uiState.idUsuario,
                nombreTecnico = uiState.nombre,
                onRegistrado = {
                }
            )
        }

        composable(Rutas.MenuCliente.rutas) {
            MenuClienteScreens(
                onClick = {
                    navController.navigate(Rutas.Consulta.rutas)
                },
                onPerfil = {
                    navController.navigate(Rutas.Perfil.rutas)
                },
                onCerrarSesion = {
                    cerrarSesion(Rutas.MenuCliente.rutas)
                }
            )
        }

        composable(Rutas.TecnicoTerreno.rutas) {
            val tecnicoViewModel: TecnicoViewModel = viewModel()
            val contadores by tecnicoViewModel.uistate.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.idUsuario) {
                tecnicoViewModel.cargarResumenes(uiState.idUsuario)
            }

            VistaTecnicoScrees(
                estado = contadores,
                nombreTecnico = uiState.nombre.substringBefore(" "),

                onCrearProtocolos = {
                    navController.navigate(Rutas.CrearProtocolos.rutas)
                },
                onCerrarSesion = {
                    cerrarSesion(Rutas.TecnicoTerreno.rutas)
                },
                onMisProtocolos = {
                    navController.navigate(Rutas.MisProtocolos.rutas)
                },
                onPerfil = {
                    navController.navigate(Rutas.Perfil.rutas)
                },
                onHistorialDeEquipo = {
                    navController.navigate(Rutas.Consulta.rutas)
                },
                onInstrumentos = {
                    navController.navigate(Rutas.Instrumentos.rutas)
                }
            )
    }
        composable(Rutas.MisProtocolos.rutas) {
            screensMisProtocolos(
                idTecnico = uiState.idUsuario,
                onProtocoloClick = { id ->
                    navController.navigate(Rutas.DetalleProtocolo.crear(id))
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.VistaIngeniero.rutas) {
            VistaIngenieroScreens(
                nombreIngeniero = uiState.nombre.substringBefore(" "),
                onRevisarProtocolos = {
                    navController.navigate(Rutas.PorRevisar.rutas)
                },
                onHistorial = {
                    navController.navigate(Rutas.Consulta.rutas)
                },
                onInstrumentos = {
                    navController.navigate(Rutas.Instrumentos.rutas)
                },
                onPerfil = {
                    navController.navigate(Rutas.Perfil.rutas)
                },
                onFormalizados = {
                    enDesarrollo()
                },
                onCerrarSesion = {
                    cerrarSesion(Rutas.VistaIngeniero.rutas)
                }
            )
        }

        composable(Rutas.PorRevisar.rutas) {
            PorRevisarScreens(
                onVolver = {
                    navController.navigateUp()
                },
                onRevisar = { idProtocolo ->
                    navController.navigate(Rutas.RevisarProtocolo.crear(idProtocolo))
                }
            )
        }

        composable(
            route = Rutas.RevisarProtocolo.rutas,
            arguments = listOf(navArgument("idProtocolo") { type = NavType.IntType })
        ) { entrada ->
            RevisarProtocoloScreens(
                idProtocolo = entrada.arguments?.getInt("idProtocolo") ?: 0,
                onVolver = {
                    navController.navigateUp()
                },
                onObservar = {
                    enDesarrollo()
                },
                onFormalizado = {
                    Toast.makeText(contexto, contexto.getString(R.string.ing_protocolo_formalizado), Toast.LENGTH_SHORT).show()
                    navController.navigateUp()
                }
            )
        }

        composable(Rutas.Perfil.rutas) {
            PerfilScreens(
                idUsuario = uiState.idUsuario,
                onVolver = {
                    navController.navigateUp()
                },
                onEditarDatos = {
                    navController.navigate(Rutas.EditarPerfil.crear(uiState.idUsuario))
                },
                onCambiarClave = {
                    navController.navigate(Rutas.CambiarClave.crear(uiState.idUsuario))
                },
                onCerrarSesion = {
                    loginViewModel.onCerrarSesion()
                    navController.navigate(Rutas.Login.rutas) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(
            route = Rutas.EditarPerfil.rutas,
            arguments = listOf(navArgument("idUsuario") { type = NavType.LongType })
        ) { entrada ->
            val idUsuario = entrada.arguments?.getLong("idUsuario") ?: 0L
            EditarPerfilScreens(
                idUsuario = idUsuario,
                rolSesion = uiState.rol,
                onVolver = {
                    navController.navigateUp()
                },
                onGuardado = { nombre ->
                    if (idUsuario == uiState.idUsuario) {
                        loginViewModel.onNombreActualizado(nombre)
                    }
                    Toast.makeText(contexto, contexto.getString(R.string.perfil_datos_actualizados), Toast.LENGTH_SHORT).show()
                    navController.navigateUp()
                }
            )
        }

        composable(
            route = Rutas.CambiarClave.rutas,
            arguments = listOf(navArgument("idUsuario") { type = NavType.LongType })
        ) { entrada ->
            CambiarClaveScreens(
                idUsuario = entrada.arguments?.getLong("idUsuario") ?: 0L,
                onVolver = {
                    navController.navigateUp()
                },
                onClaveGuardada = {
                    Toast.makeText(contexto, contexto.getString(R.string.perfil_clave_actualizada), Toast.LENGTH_SHORT).show()
                    navController.navigateUp()
                }
            )
        }

}}
