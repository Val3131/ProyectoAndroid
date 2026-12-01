package com.example.conservacionambiental.ui.inventario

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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.conservacionambiental.data.DatabaseProvider
import com.example.conservacionambiental.data.model.Area
import com.example.conservacionambiental.data.model.Especie
import com.example.conservacionambiental.data.model.RegistroDetalle
import com.example.conservacionambiental.data.repository.InventarioRepository
import com.example.conservacionambiental.ui.components.Etiqueta
import com.example.conservacionambiental.ui.components.SelectorDesplegable
import java.time.LocalDate

@Composable
fun InventarioScreen() {

    val contexto = LocalContext.current.applicationContext

    val viewModel: InventarioViewModel = viewModel(
        factory = remember(contexto) {
            val baseDatos = DatabaseProvider.getDatabase(contexto)
            InventarioViewModelFactory(
                InventarioRepository(
                    registroDao = baseDatos.registroEspecieDao(),
                    areaDao = baseDatos.areaDao(),
                    especieDao = baseDatos.especieDao()
                )
            )
        }
    )

    val registros by viewModel.registros.collectAsStateWithLifecycle()
    val areas by viewModel.areas.collectAsStateWithLifecycle()
    val especies by viewModel.especies.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var registroEnEdicion by remember { mutableStateOf<RegistroDetalle?>(null) }
    var registroParaEliminar by remember { mutableStateOf<RegistroDetalle?>(null) }

    var areaSeleccionada by remember { mutableStateOf<Area?>(null) }
    var especieSeleccionada by remember { mutableStateOf<Especie?>(null) }
    var cantidad by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Inventario de especies",
            style = MaterialTheme.typography.headlineMedium
        )

        mensaje?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        if (!mostrarFormulario) {

            Button(
                onClick = {
                    viewModel.limpiarMensaje()
                    registroEnEdicion = null
                    areaSeleccionada = null
                    especieSeleccionada = null
                    cantidad = ""
                    fecha = LocalDate.now().toString()
                    mostrarFormulario = true
                }
            ) {
                Text("Agregar registro")
            }

        } else {

            Text(
                text = if (registroEnEdicion == null) "Registrar inventario" else "Editar inventario",
                style = MaterialTheme.typography.titleLarge
            )

            if (areas.isEmpty() || especies.isEmpty()) {
                Text(
                    "Para registrar un inventario primero debe haber al menos un área y una especie.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            SelectorDesplegable(
                etiqueta = "Área protegida",
                opciones = areas.map { it.nombre },
                seleccion = areaSeleccionada?.nombre,
                onSeleccion = { areaSeleccionada = areas[it] }
            )

            SelectorDesplegable(
                etiqueta = "Especie",
                opciones = especies.map { it.nombreComun },
                seleccion = especieSeleccionada?.nombreComun,
                onSeleccion = { especieSeleccionada = especies[it] }
            )

            OutlinedTextField(
                value = cantidad,
                onValueChange = { cantidad = it },
                label = { Text("Cantidad estimada") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = fecha,
                onValueChange = { fecha = it },
                label = { Text("Fecha (AAAA-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                Button(
                    onClick = {
                        val guardado = viewModel.guardar(
                            existente = registroEnEdicion,
                            area = areaSeleccionada,
                            especie = especieSeleccionada,
                            cantidad = cantidad,
                            fecha = fecha
                        )
                        if (guardado) {
                            mostrarFormulario = false
                            registroEnEdicion = null
                        }
                    }
                ) {
                    Text(if (registroEnEdicion == null) "Guardar" else "Actualizar")
                }

                OutlinedButton(
                    onClick = {
                        viewModel.limpiarMensaje()
                        mostrarFormulario = false
                        registroEnEdicion = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        }

        if (!mostrarFormulario && registros.isEmpty()) {
            Text("No hay registros en el inventario")
        }

        if (!mostrarFormulario) {
            registros.forEach { registro ->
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
                                text = registro.especieNombre,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Etiqueta(
                                texto = "${registro.cantidadEstimada} ejemplares",
                                colorFondo = MaterialTheme.colorScheme.primaryContainer,
                                colorTexto = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Text("Área protegida: ${registro.areaNombre}")
                        Text("Fecha: ${registro.fechaRegistro}")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    viewModel.limpiarMensaje()
                                    registroEnEdicion = registro
                                    areaSeleccionada = areas.firstOrNull { it.id == registro.areaId }
                                    especieSeleccionada = especies.firstOrNull { it.id == registro.especieId }
                                    cantidad = registro.cantidadEstimada.toString()
                                    fecha = registro.fechaRegistro
                                    mostrarFormulario = true
                                }
                            ) {
                                Text("Editar")
                            }

                            TextButton(onClick = { registroParaEliminar = registro }) {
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

    registroParaEliminar?.let { registro ->
        AlertDialog(
            onDismissRequest = { registroParaEliminar = null },
            title = { Text("Eliminar registro") },
            text = {
                Text("¿Seguro que deseas eliminar el registro de \"${registro.especieNombre}\" en \"${registro.areaNombre}\"?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminar(registro)
                        registroParaEliminar = null
                    }
                ) {
                    Text(
                        text = "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { registroParaEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
