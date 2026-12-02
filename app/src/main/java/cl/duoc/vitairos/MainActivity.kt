package cl.duoc.vitairos

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.duoc.vitairos.data.SesionPrefs
import cl.duoc.vitairos.ui.*
import cl.duoc.vitairos.util.Notificaciones
import cl.duoc.vitairos.viewmodel.AuthViewModel
import cl.duoc.vitairos.viewmodel.ChatViewModel
import cl.duoc.vitairos.viewmodel.CheckInViewModel
import cl.duoc.vitairos.viewmodel.CitasViewModel
import cl.duoc.vitairos.viewmodel.ClimaViewModel
import cl.duoc.vitairos.viewmodel.FabricaVM

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notificaciones.canal(this)
        setContent { TemaVitairos { Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { AppNav() } } }
    }
}

@Composable
fun AppNav() {
    val ctx = LocalContext.current
    val nav = rememberNavController()
    val fabrica = remember { FabricaVM(SesionPrefs(ctx.applicationContext.getSharedPreferences("vitairos_sesion", Context.MODE_PRIVATE))) }
    val auth: AuthViewModel = viewModel(factory = fabrica)
    val ci: CheckInViewModel = viewModel(factory = fabrica)
    val cv: CitasViewModel = viewModel(factory = fabrica)
    val clima: ClimaViewModel = viewModel(factory = fabrica)
    val chat: ChatViewModel = viewModel(factory = fabrica)

    LaunchedEffect(auth.usuario?.email) {
        val e = auth.usuario?.email ?: ""
        ci.setUsuario(e); cv.setUsuario(e)
        if (e.isNotEmpty()) auth.reprogramar(ctx)
    }
    if (auth.cargando) return

    val inicio = remember {
        when {
            auth.usuario == null -> "onboarding"
            auth.usuario?.pinHash != null -> "pin"
            auth.usuario?.rol == "PROFESIONAL" -> "profesional"
            else -> "home"
        }
    }
    val destino = { if (auth.usuario?.rol == "PROFESIONAL") "profesional" else "home" }
    val ayuda = { nav.navigate("ayuda") }
    val atras: () -> Unit = { nav.popBackStack() }
    val alSalir: () -> Unit = {
        auth.cerrarSesion()
        nav.navigate("onboarding") { popUpTo(0) }
    }

    NavHost(
        navController = nav, startDestination = inicio,
        enterTransition = { slideInHorizontally { it } + fadeIn() },
        exitTransition = { slideOutHorizontally { -it / 3 } + fadeOut() },
        popEnterTransition = { slideInHorizontally { -it / 3 } + fadeIn() },
        popExitTransition = { slideOutHorizontally { it } + fadeOut() }
    ) {
        composable("onboarding") {
            OnboardingScreen(auth, { nav.navigate("registro") }, { nav.navigate("login") },
                { auth.demo { nav.navigate(destino()) { popUpTo("onboarding") { inclusive = true } } } })
        }
        composable("login") {
            LoginScreen(auth, atras, { nav.navigate("registro") }) { nav.navigate(destino()) { popUpTo("onboarding") { inclusive = true } } }
        }
        composable("registro") {
            RegistroScreen(auth, atras) { nav.navigate(destino()) { popUpTo("onboarding") { inclusive = true } } }
        }
        composable("pin") {
            PinScreen(auth, { nav.navigate(destino()) { popUpTo("pin") { inclusive = true } } }, alSalir)
        }
        composable("home") { HomeScreen(auth, ci, cv, clima, nav) }
        composable("profesional") { ProfesionalHomeScreen(cv, auth, alSalir, { nav.navigate("ayuda") }) }
        composable("checkin") {
            CheckInScreen(ci, atras, { nav.navigate("crisis") { popUpTo("home") } }, { nav.navigate("respiracion") },
                { nav.navigate("historial") }, { ayuda() })
        }
        composable("historial") {
            HistorialScreen(ci, atras, { ci.nuevo(); nav.navigate("checkin") }, { ci.editar(it); nav.navigate("checkin") }, { ayuda() })
        }
        composable("chat") {
            ChatScreen(chat, atras, { ayuda() }, { nav.navigate("crisis") }) { d ->
                when (d) {
                    "respiracion" -> nav.navigate("respiracion")
                    "profesionales" -> nav.navigate("profesionales")
                    "checkin" -> { ci.nuevo(); nav.navigate("checkin") }
                }
            }
        }
        composable("respiracion") { RespiracionScreen(atras) { ayuda() } }
        composable("profesionales") {
            ProfesionalesScreen(cv, atras, { nav.navigate("agendar") }, { nav.navigate("citas") }) { ayuda() }
        }
        composable("agendar") {
            AgendarScreen(cv, auth, atras, { nav.navigate("citas") { popUpTo("profesionales") } }) { ayuda() }
        }
        composable("citas") { MisCitasScreen(cv, atras, { nav.navigate("agendar") }) { ayuda() } }
        composable("ayuda") { AyudaScreen(false, auth, atras) { nav.navigate("profesionales") } }
        composable("crisis") { AyudaScreen(true, auth, atras) { nav.navigate("profesionales") } }
        composable("ajustes") { AjustesScreen(auth, atras, alSalir) { ayuda() } }
    }
}
