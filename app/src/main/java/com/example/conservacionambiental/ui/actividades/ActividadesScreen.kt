package com.example.conservacionambiental.ui.actividades

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.conservacionambiental.data.DatabaseProvider
import com.example.conservacionambiental.data.model.ActividadDetalle
import com.example.conservacionambiental.data.model.Area
import com.example.conservacionambiental.data.model.Personal
import com.example.conservacionambiental.data.repository.ActividadRepository
import com.example.conservacionambiental.ui.components.Etiqueta
import com.example.conservacionambiental.ui.components.SelectorDesplegable
import java.time.LocalDate

@Composable
fun ActividadesScreen() {

    val contexto = LocalContext.current.applicationContext

    val viewModel: ActividadesViewModel = viewModel(
        factory = remember(contexto) {
            val baseDatos = DatabaseProvider.getDatabase(contexto)
            ActividadesViewModelFactory(
                ActividadRepository(
                    actividadDao = baseDatos.actividadDao(),
                    areaDao = baseDatos.areaDao(),
                    personalDao = baseDatos.personalDao()
                )
            )
        }
    )

    val actividades by viewModel.actividades.collectAsStateWithLifecycle()
    val areas by viewModel.areas.collectAsStateWithLifecycle()
    val personal by viewModel.personal.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var actividadEnEdicion by remember { mutableStateOf<ActividadDetalle?>(null) }
    var actividadParaEliminar by remember { mutableStateOf<ActividadDetalle?>(null) }

    var nombre by remember { mutableStateOf("") }
    var areaSeleccionada by remember { mutableStateOf<Area?>(null) }
    var responsableSeleccionado by remember { mutableStateOf<Personal?>(null) }
    var fechaInicio by remember { mutableStateOf("") }
    var fechaFin by remember { mutableStateOf("") }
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
            text = "Actividades",
            style = MaterialTheme.typography.headlineMedium
        )

        mensaje?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (!mostrarFormulario) {

            Button(
                onClick = {
                    viewModel.limpiarMensaje()
                    actividadEnEdicion = null
                    nombre = ""
                    areaSeleccionada = null
                    responsableSeleccionado = null
                    val hoy = LocalDate.now().toString()
                    fechaInicio = hoy
                    fechaFin = hoy
                    descripcion = ""
                    mostrarFormulario = true
                }
            ) {
                Text("Agregar actividad")
            }

        } else {

            Text(
                text = if (actividadEnEdicion == null)
                    "Registrar actividad"
                else
                    "Editar actividad",
                style = MaterialTheme.typography.titleLarge
            )

            if (areas.isEmpty() || personal.isEmpty()) {
                Text(
                    "Para registrar una actividad primero debe haber al menos un área y un responsable.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de la actividad") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            SelectorDesplegable(
                etiqueta = "Área protegida",
                opciones = areas.map { it.nombre },
                seleccion = areaSeleccionada?.nombre,
                onSeleccion = {
                    areaSeleccionada = areas[it]
                }
            )

            SelectorDesplegable(
                etiqueta = "Personal asignado",
                opciones = personal.map {
                    "${it.nombre} (${it.cargo})"
                },
                seleccion = responsableSeleccionado?.let {
                    "${it.nombre} (${it.cargo})"
                },
                onSeleccion = {
                    responsableSeleccionado = personal[it]
                }
            )

            OutlinedTextField(
                value = fechaInicio,
                onValueChange = { fechaInicio = it },
                label = { Text("Fecha de inicio (AAAA-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = fechaFin,
                onValueChange = { fechaFin = it },
                label = { Text("Fecha de fin (AAAA-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Button(
                    onClick = {

                        val guardada = viewModel.guardar(
                            existente = actividadEnEdicion,
                            nombre = nombre,
                            area = areaSeleccionada,
                            responsable = responsableSeleccionado,
                            fechaInicio = fechaInicio,
                            fechaFin = fechaFin,
                            descripcion = descripcion
                        )

                        if (guardada) {
                            mostrarFormulario = false
                            actividadEnEdicion = null
                        }
                    }
                ) {
                    Text(
                        if (actividadEnEdicion == null)
                            "Guardar"
                        else
                            "Actualizar"
                    )
                }

                OutlinedButton(
                    onClick = {
                        viewModel.limpiarMensaje()
                        mostrarFormulario = false
                        actividadEnEdicion = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        }

        if (!mostrarFormulario && actividades.isEmpty()) {
            Text("No hay actividades registradas")
        }

        if (!mostrarFormulario) {

            actividades.forEach { actividad ->

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        val etiquetaFechas =
                            if (actividad.fechaInicio == actividad.fechaFin) {
                                actividad.fechaInicio
                            } else {
                                "${actividad.fechaInicio} → ${actividad.fechaFin}"
                            }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Text(
                                text = actividad.nombre,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(
                                modifier = Modifier.width(8.dp)
                            )

                            Etiqueta(
                                texto = etiquetaFechas,
                                colorFondo = MaterialTheme.colorScheme.secondaryContainer,
                                colorTexto = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        Text("Área: ${actividad.areaNombre}")

                        Text(
                            "Responsable: ${actividad.personalNombre} (${actividad.personalCargo})"
                        )

                        Text("Descripción: ${actividad.descripcion}")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            TextButton(
                                onClick = {
                                    viewModel.limpiarMensaje()
                                    actividadEnEdicion = actividad
                                    nombre = actividad.nombre

                                    areaSeleccionada =
                                        areas.firstOrNull {
                                            it.id == actividad.areaId
                                        }

                                    responsableSeleccionado =
                                        personal.firstOrNull {
                                            it.id == actividad.personalId
                                        }

                                    fechaInicio = actividad.fechaInicio
                                    fechaFin = actividad.fechaFin
                                    descripcion = actividad.descripcion
                                    mostrarFormulario = true
                                }
                            ) {
                                Text("Editar")
                            }

                            TextButton(
                                onClick = {
                                    actividadParaEliminar = actividad
                                }
                            ) {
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

    actividadParaEliminar?.let { actividad ->

        AlertDialog(
            onDismissRequest = {
                actividadParaEliminar = null
            },
            title = {
                Text("Eliminar actividad")
            },
            text = {
                Text(
                    "¿Seguro que deseas eliminar la actividad \"${actividad.nombre}\"?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminar(actividad)
                        actividadParaEliminar = null
                    }
                ) {
                    Text(
                        text = "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        actividadParaEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}