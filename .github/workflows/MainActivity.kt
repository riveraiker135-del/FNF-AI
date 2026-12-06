package com.riveraiker.fnfai

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF10121B)
private val Panel = Color(0xFF1B2030)
private val Accent = Color(0xFFAA83FF)
private val Muted = Color(0xFFADB3C5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FnfAiApp() }
    }
}

data class ChatMessage(val text: String, val fromUser: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FnfAiApp() {
    var input by remember { mutableStateOf("") }
    var selectedFile by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableStateOf("Chat") }
    val messages = remember {
        mutableStateListOf(
            ChatMessage("¡Hola! Soy FNF AI. Puedo ayudarte con Psych Engine, Lua, Haxe, XML, JSON, charts y shaders. Adjunta un archivo para preparar su análisis.", false)
        )
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            selectedFile = it.lastPathSegment ?: "Archivo seleccionado"
            messages.add(ChatMessage("Archivo seleccionado: ${selectedFile}. En esta versión inicial todavía no se sube ni analiza; esa función se conectará al backend en la siguiente etapa.", false))
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            background = Bg,
            surface = Panel,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Bg,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("FNF AI", color = Color.White)
                            Text("Asistente especializado en Friday Night Funkin'", color = Muted, fontSize = 11.sp)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Panel)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf("Chat", "Proyectos").forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Icon(if (item == "Chat") Icons.Default.Send else Icons.Default.Folder, contentDescription = null) },
                            label = { Text(item) }
                        )
                    }
                }
            }
        ) { padding ->
            if (tab == "Chat") {
                Column(
                    Modifier.fillMaxSize().padding(padding).padding(14.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(messages) { msg ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    color = if (msg.fromUser) Color(0xFF343052) else Panel,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.widthIn(max = 310.dp)
                                ) {
                                    Text(msg.text, modifier = Modifier.padding(13.dp), color = Color.White, fontSize = 14.sp)
                                }
                            }
                        }
                    }

                    if (selectedFile != null) {
                        Text("Adjunto: $selectedFile", color = Accent, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { filePicker.launch(arrayOf("*/*")) }) {
                            Icon(Icons.Default.AttachFile, contentDescription = "Adjuntar archivo", tint = Accent)
                        }
                        Box(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                            if (input.isEmpty()) Text("Pregunta algo sobre FNF...", color = Muted, fontSize = 14.sp)
                            BasicTextField(
                                value = input,
                                onValueChange = { input = it },
                                textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 14.sp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        IconButton(onClick = {
                            if (input.isNotBlank()) {
                                messages.add(ChatMessage(input.trim(), true))
                                messages.add(ChatMessage("La interfaz está lista. El motor de IA todavía no está conectado; en la siguiente etapa añadiremos el backend especializado en FNF.", false))
                                input = ""
                            }
                        }) {
                            Icon(Icons.Default.Send, contentDescription = "Enviar", tint = Accent)
                        }
                    }
                }
            } else {
                Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
                    Text("Mis proyectos", color = Color.White, fontSize = 23.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Aquí aparecerán los mods que importes y analices.", color = Muted)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = { filePicker.launch(arrayOf("*/*")) }) {
                        Icon(Icons.Default.Folder, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Seleccionar archivo")
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Nota: esta versión solo permite seleccionar archivos. La subida por partes y el análisis se implementarán después.", color = Muted, fontSize = 12.sp)
                }
            }
        }
    }
}
