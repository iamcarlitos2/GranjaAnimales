package com.example.granjaanimales

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.granjaanimales.ui.theme.GranjaAnimalesTheme
import java.util.UUID


data class Animal(
    val id: String,
    val nombre: String,
    val especie: String,
    val edadMeses: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GranjaAnimalesTheme {
               PantallaGranja()
            }
        }
    }
}

@Preview
@Composable
fun PantallaGranja() {
    val animales = rememberSaveable(
        saver = listSaver<SnapshotStateList<Animal>, String>(
            save = { lista ->
                lista.flatMap { animal ->
                    listOf(
                        animal.id,
                        animal.nombre,
                        animal.especie,
                        animal.edadMeses.toString()
                    )
                }
            },
            restore = { datos ->
                datos.chunked(4).map { fila ->
                    Animal(
                        id = fila[0],
                        nombre = fila[1],
                        especie = fila[2],
                        edadMeses = fila[3].toInt()
                    )
                }.toMutableStateList()
            }
        )
    ) {
        mutableStateListOf<Animal>()
    }

    var nombre by rememberSaveable { mutableStateOf("") }
    var especie by rememberSaveable { mutableStateOf("") }
    var edad by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    val recintoCompleto = animales.size >= 8

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "formulario") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Mi granja",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text("Animales registrados: ${animales.size} / 8")

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = especie,
                        onValueChange = { especie = it },
                        label = { Text("Especie") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = edad,
                        onValueChange = { edad = it },
                        label = { Text("Edad en meses") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    error?.let { mensaje ->
                        Text(
                            text = mensaje,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (recintoCompleto) {
                        Text(
                            text = "Recinto completo",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    //boton
                    Button(
                        onClick = {
                            val nombreLimpio = nombre.trim()
                            val especieLimpia = especie.trim()
                            val edadMeses = edad.trim().toIntOrNull()

                            when {
                                nombreLimpio.isBlank() -> {
                                    error = "Introduce el nombre del animal."
                                }

                                especieLimpia.isBlank() -> {
                                    error = "Introduce la especie del animal."
                                }

                                edadMeses == null || edadMeses !in 0..360 -> {
                                    error = "La edad debe ser un número entero entre 0 y 360 meses."
                                }

                                animales.size >= 8 -> {
                                    error = "Recinto completo"
                                }

                                else -> {
                                    animales.add(
                                        Animal(
                                            id = UUID.randomUUID().toString(),
                                            nombre = nombreLimpio,
                                            especie = especieLimpia,
                                            edadMeses = edadMeses
                                        )
                                    )
                                    nombre = ""
                                    especie = ""
                                    edad = ""
                                    error = null
                                }
                            }
                        },
                        enabled = !recintoCompleto,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Registrar animal")
                    }
                }
            }

            if (animales.isEmpty()) {
                item(key = "lista_vacia") {
                    Text("No hay animales registrados")
                }
            }

            items(
                items = animales,
                key = { animal -> animal.id }
            ) { animal ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = animal.nombre,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Especie: ${animal.especie}")
                        Text("Edad: ${animal.edadMeses} meses")

                        TextButton(
                            onClick = {
                                animales.removeAll { it.id == animal.id }
                            }
                        ) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }
}
