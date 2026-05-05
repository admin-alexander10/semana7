package com.example.semana7

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Semana7", "MainActivity onCreate")
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "formulario") {
                        composable("formulario") { 
                            Log.d("Semana7", "Rendering Formulario")
                            Formulario(navController) 
                        }
                        composable("lista") { 
                            Log.d("Semana7", "Rendering Lista")
                            Lista(navController) 
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Formulario(navController: androidx.navigation.NavController) {
    var nombre by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    val db = FirebaseFirestore.getInstance()

    Column(modifier = Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Registro de Usuario", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = nombre, 
            onValueChange = { nombre = it }, 
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = mensaje, 
            onValueChange = { mensaje = it }, 
            label = { Text("Mensaje") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (nombre.isNotBlank() && mensaje.isNotBlank()) {
                    val data = mapOf("nombre" to nombre, "mensaje" to mensaje)
                    db.collection("usuarios").add(data)
                        .addOnSuccessListener { Log.d("Semana7", "Documento guardado") }
                        .addOnFailureListener { e -> Log.w("Semana7", "Error al guardar", e) }
                    nombre = ""; mensaje = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar en Firestore") }
        
        Button(
            onClick = { navController.navigate("lista") }, 
            modifier = Modifier.fillMaxWidth()
        ) { Text("Ver Lista") }
    }
}

@Composable
fun Lista(navController: androidx.navigation.NavController) {
    val db = FirebaseFirestore.getInstance()
    var usuarios by remember { mutableStateOf(listOf<Map<String, Any>>()) }

    LaunchedEffect(Unit) {
        db.collection("usuarios").addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.w("Semana7", "Listen failed.", e)
                return@addSnapshotListener
            }
            usuarios = snapshot?.documents?.map { it.data ?: emptyMap() } ?: emptyList()
            Log.d("Semana7", "Usuarios actualizados: ${usuarios.size}")
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Button(onClick = { navController.popBackStack() }) { Text("Volver") }
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(usuarios) { user ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("Nombre: ${user["nombre"]}", style = MaterialTheme.typography.bodyLarge)
                        Text("Mensaje: ${user["mensaje"]}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
