package com.example.conservacionambiental.ui.especies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.conservacionambiental.data.DatabaseProvider
import com.example.conservacionambiental.data.model.Especie
import com.example.conservacionambiental.data.repository.EspecieRepository
import com.example.conservacionambiental.ui.components.Etiqueta
import com.example.conservacionambiental.ui.components.SelectorDesplegable

private val TIPOS = listOf("Flora", "Fauna")

private val ESTADOS_CONSERVACION = listOf(
    "Preocupación menor",
    "Casi amenazada",
    "Vulnerable",
    "En peligro",
    "En peligro crítico",
    "Extinta en estado silvestre"
)

private fun esEstadoDeRiesgo(estado: String): Boolean =
    estado in listOf("Vulnerable", "En peligro", "En peligro crítico", "Extinta en estado silvestre")

@Composable
fun EspeciesScreen() {

    val contexto = LocalContext.current.applicationContext

    val viewModel: EspeciesViewModel = viewModel(
        factory = remember(contexto) {
            EspeciesViewModelFactory(
                EspecieRepository(DatabaseProvider.getDatabase(contexto).especieDao())
            )
        }
    )

    val especies by viewModel.especies.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var especieEnEdicion by remember { mutableStateOf<Especie?>(null) }
    var especieParaEliminar by remember { mutableStateOf<Especie?>(null) }

    var nombreCientifico by remember { mutableStateOf("") }
    var nombreComun by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf(TIPOS[0]) }
    var estadoConservacion by remember { mutableStateOf(ESTADOS_CONSERVACION[0]) }
    var descripcion by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Especies",
            style = MaterialTheme.typography.headlineMedium
        )

        mensaje?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        if (!mostrarFormulario) {

            Button(
                onClick = {
                    viewModel.limpiarMensaje()
                    especieEnEdicion = null
                    nombreCientifico = ""
                    nombreComun = ""
                    tipo = TIPOS[0]
                    estadoConservacion = ESTADOS_CONSERVACION[0]
                    descripcion = ""
                    mostrarFormulario = true
                }
            ) {
                Text("Agregar especie")
            }

        } else {

            Text(
                text = if (especieEnEdicion == null) "Registrar especie" else "Editar especie",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = nombreCientifico,
                onValueChange = { nombreCientifico = it },
                label = { Text("Nombre científico") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = nombreComun,
                onValueChange = { nombreComun = it },
                label = { Text("Nombre común") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Tipo", style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TIPOS.forEach { opcion ->
                    RadioButton(
                        selected = tipo == opcion,
                        onClick = { tipo = opcion }
                    )
                    Text(opcion)
                }
            }

            SelectorDesplegable(
                etiqueta = "Estado de conservación",
                opciones = ESTADOS_CONSERVACION,
                seleccion = estadoConservacion,
                onSeleccion = { estadoConservacion = ESTADOS_CONSERVACION[it] }
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                Button(
                    onClick = {
                        val guardada = viewModel.guardar(
                            existente = especieEnEdicion,
                            nombreCientifico = nombreCientifico,
                            nombreComun = nombreComun,
                            tipo = tipo,
                            estadoConservacion = estadoConservacion,
                            descripcion = descripcion
                        )
                        if (guardada) {
                            mostrarFormulario = false
                            especieEnEdicion = null
                        }
                    }
                ) {
                    Text(if (especieEnEdicion == null) "Guardar" else "Actualizar")
                }

                OutlinedButton(
                    onClick = {
                        viewModel.limpiarMensaje()
                        mostrarFormulario = false
                        especieEnEdicion = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        }

        if (!mostrarFormulario && especies.isEmpty()) {
            Text("No hay especies registradas")
        }

        if (!mostrarFormulario) {
            especies.forEach { especie ->
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = especie.nombreComun,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            if (especie.tipo == "Flora") {
                                Etiqueta(
                                    texto = especie.tipo,
                                    colorFondo = MaterialTheme.colorScheme.primaryContainer,
                                    colorTexto = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else {
                                Etiqueta(
                                    texto = especie.tipo,
                                    colorFondo = MaterialTheme.colorScheme.tertiaryContainer,
                                    colorTexto = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }

                        Text(
                            text = especie.nombreCientifico,
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (esEstadoDeRiesgo(especie.estadoConservacion)) {
                            Etiqueta(
                                texto = especie.estadoConservacion,
                                colorFondo = MaterialTheme.colorScheme.errorContainer,
                                colorTexto = MaterialTheme.colorScheme.onErrorContainer
                            )
                        } else {
                            Etiqueta(
                                texto = especie.estadoConservacion,
                                colorFondo = MaterialTheme.colorScheme.secondaryContainer,
                                colorTexto = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        if (especie.descripcion.isNotEmpty()) {
                            Text(especie.descripcion)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    viewModel.limpiarMensaje()
                                    especieEnEdicion = especie
                                    nombreCientifico = especie.nombreCientifico
                                    nombreComun = especie.nombreComun
                                    tipo = especie.tipo
                                    estadoConservacion = especie.estadoConservacion
                                    descripcion = especie.descripcion
                                    mostrarFormulario = true
                                }
                            ) {
                                Text("Editar")
                            }

                            TextButton(onClick = { especieParaEliminar = especie }) {
                                Text(
                                    text = "Eliminar",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    especieParaEliminar?.let { especie ->
        AlertDialog(
            onDismissRequest = { especieParaEliminar = null },
            title = { Text("Eliminar especie") },
            text = { Text("¿Seguro que deseas eliminar \"${especie.nombreComun}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminar(especie)
                        especieParaEliminar = null
                    }
                ) {
                    Text(
                        text = "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { especieParaEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
