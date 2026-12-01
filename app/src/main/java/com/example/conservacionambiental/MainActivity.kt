package com.example.conservacionambiental

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.conservacionambiental.ui.actividades.ActividadesScreen
import com.example.conservacionambiental.ui.amenazas.AmenazasScreen
import com.example.conservacionambiental.ui.areas.AreasScreen
import com.example.conservacionambiental.ui.especies.EspeciesScreen
import com.example.conservacionambiental.ui.inventario.InventarioScreen
import com.example.conservacionambiental.ui.monitoreos.MonitoreosScreen
import com.example.conservacionambiental.ui.personal.PersonalScreen
import com.example.conservacionambiental.ui.theme.ConservacionAmbientalTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ConservacionAmbientalTheme {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PantallaPrincipal()
                }
            }
        }
    }
}

private data class SeccionNav(
    val ruta: String,
    val icono: String,
    val etiqueta: String
)

private val SECCIONES = listOf(
    SeccionNav("areas", "A", "Áreas"),
    SeccionNav("monitoreos", "M", "Monitoreos"),
    SeccionNav("amenazas", "T", "Amenazas"),
    SeccionNav("especies", "E", "Especies"),
    SeccionNav("inventario", "I", "Inventario"),
    SeccionNav("personal", "P", "Personal"),
    SeccionNav("actividades", "Ac", "Actividades")
)

@Composable
fun PantallaPrincipal() {

    var indiceActual by remember {
        mutableIntStateOf(0)
    }

    Scaffold(
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = indiceActual,
                    edgePadding = 8.dp,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    SECCIONES.forEachIndexed { indice, seccion ->
                        Tab(
                            selected = indiceActual == indice,
                            onClick = { indiceActual = indice },
                            icon = { Text(seccion.icono) },
                            text = { Text(seccion.etiqueta) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            when (SECCIONES[indiceActual].ruta) {

                "areas" -> AreasScreen()

                "monitoreos" -> MonitoreosScreen()

                "amenazas" -> AmenazasScreen()

                "especies" -> EspeciesScreen()

                "inventario" -> InventarioScreen()

                "personal" -> PersonalScreen()

                "actividades" -> ActividadesScreen()
            }
        }
    }
}