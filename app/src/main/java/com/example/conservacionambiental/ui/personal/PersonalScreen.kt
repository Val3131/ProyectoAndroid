package com.example.conservacionambiental.ui.personal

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
import com.example.conservacionambiental.data.model.Personal
import com.example.conservacionambiental.data.repository.PersonalRepository
import com.example.conservacionambiental.ui.components.Etiqueta

@Composable
fun PersonalScreen() {

    val contexto = LocalContext.current.applicationContext

    val viewModel: PersonalViewModel = viewModel(
        factory = remember(contexto) {
            PersonalViewModelFactory(
                PersonalRepository(
                    DatabaseProvider.getDatabase(contexto).personalDao()
                )
            )
        }
    )

    val personal by viewModel.personal.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var personaEnEdicion by remember { mutableStateOf<Personal?>(null) }
    var personaParaEliminar by remember { mutableStateOf<Personal?>(null) }

    var nombre by remember { mutableStateOf("") }
    var cargo by remember { mutableStateOf("") }
    var especialidad by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Personal responsable",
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
                    personaEnEdicion = null
                    nombre = ""
                    cargo = ""
                    especialidad = ""
                    telefono = ""
                    correo = ""
                    mostrarFormulario = true
                }
            ) {
                Text("Agregar responsable")
            }

        } else {

            Text(
                text = if (personaEnEdicion == null)
                    "Registrar responsable"
                else
                    "Editar responsable",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre completo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = cargo,
                onValueChange = { cargo = it },
                label = { Text("Cargo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = especialidad,
                onValueChange = { especialidad = it },
                label = { Text("Especialidad") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Teléfono") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo electrónico") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Button(
                    onClick = {
                        val guardado = viewModel.guardar(
                            existente = personaEnEdicion,
                            nombre = nombre,
                            cargo = cargo,
                            especialidad = especialidad,
                            telefono = telefono,
                            correo = correo
                        )

                        if (guardado) {
                            mostrarFormulario = false
                            personaEnEdicion = null
                        }
                    }
                ) {
                    Text(
                        if (personaEnEdicion == null)
                            "Guardar"
                        else
                            "Actualizar"
                    )
                }

                OutlinedButton(
                    onClick = {
                        viewModel.limpiarMensaje()
                        mostrarFormulario = false
                        personaEnEdicion = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        }

        if (!mostrarFormulario && personal.isEmpty()) {
            Text("No hay personal registrado")
        }

        if (!mostrarFormulario) {

            personal.forEach { persona ->

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {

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
                                text = persona.nombre,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(
                                modifier = Modifier.width(8.dp)
                            )

                            Etiqueta(
                                texto = persona.cargo,
                                colorFondo = MaterialTheme.colorScheme.primaryContainer,
                                colorTexto = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Text("Especialidad: ${persona.especialidad}")
                        Text("Teléfono: ${persona.telefono}")
                        Text("Correo: ${persona.correo}")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            TextButton(
                                onClick = {
                                    viewModel.limpiarMensaje()
                                    personaEnEdicion = persona
                                    nombre = persona.nombre
                                    cargo = persona.cargo
                                    especialidad = persona.especialidad
                                    telefono = persona.telefono
                                    correo = persona.correo
                                    mostrarFormulario = true
                                }
                            ) {
                                Text("Editar")
                            }

                            TextButton(
                                onClick = {
                                    personaParaEliminar = persona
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

    personaParaEliminar?.let { persona ->

        AlertDialog(
            onDismissRequest = {
                personaParaEliminar = null
            },
            title = {
                Text("Eliminar responsable")
            },
            text = {
                Text("¿Seguro que deseas eliminar a \"${persona.nombre}\"?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminar(persona)
                        personaParaEliminar = null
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
                        personaParaEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}