package com.retro.batoceradroid

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.retro.batoceradroid.data.LibraryRepository
import com.retro.batoceradroid.launcher.EmulatorLauncher
import com.retro.batoceradroid.model.ConsoleSystem
import com.retro.batoceradroid.model.GameItem
import com.retro.batoceradroid.model.LaunchType
import com.retro.batoceradroid.model.SystemPresets
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                data = Uri.parse("package:" + packageName)
            }
            startActivity(intent)
        }
        val repo = LibraryRepository(this)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                BatoceraFrontendScreen(repo)
            }
        }
    }
}

@Composable
fun BatoceraFrontendScreen(repo: LibraryRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedSystem by remember { mutableStateOf(SystemPresets.systems.first()) }
    var showStoreTab by remember { mutableStateOf(false) }
    var localGames by remember { mutableStateOf<List<GameItem>>(emptyList()) }
    var remoteCatalog by remember { mutableStateOf<List<GameItem>>(emptyList()) }
    var catalogUrl by remember { mutableStateOf("https://tu-servidor-homebrew.com/catalog.json") }
    var downloadProgress by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val bgAccent by animateColorAsState(selectedSystem.accentColor.copy(alpha = 0.28f))

    LaunchedEffect(selectedSystem) {
        localGames = repo.getLocalGames(selectedSystem)
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(bgAccent, Color(0xFF0D0F14), Color(0xFF07080B))))
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text = "BATOCERA DROID", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.White, letterSpacing = 2.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !showStoreTab, onClick = { showStoreTab = false }, label = { Text("Biblioteca Local (" + localGames.size + ")") })
                FilterChip(selected = showStoreTab, onClick = {
                    showStoreTab = true
                    scope.launch { if (remoteCatalog.isEmpty()) { remoteCatalog = repo.fetchRemoteCatalog(catalogUrl) } }
                }, label = { Text("Descargar Juegos") })
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(SystemPresets.systems) { system ->
                val isSelected = system.id == selectedSystem.id
                SystemCard(system = system, isSelected = isSelected, onClick = { selectedSystem = system })
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF161922)).padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(selectedSystem.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = selectedSystem.accentColor)
                Text(selectedSystem.shortDescription, fontSize = 13.sp, color = Color.LightGray)
            }
            if (selectedSystem.launchType == LaunchType.APP_ONLY) {
                Button(onClick = { EmulatorLauncher.launch(context, selectedSystem, null) }) { Text("Abrir Stream PS4") }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (!showStoreTab) {
            if (localGames.isEmpty() && selectedSystem.launchType != LaunchType.APP_ONLY) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay ROMs en /BatoceraDroid/roms/" + selectedSystem.id + "/\nCopia tus archivos o ve a 'Descargar Juegos'.", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(localGames) { game ->
                        GameRow(game = game, accent = selectedSystem.accentColor, actionLabel = "JUGAR", progress = null,
                            onAction = { EmulatorLauncher.launch(context, selectedSystem, game) })
                    }
                }
            }
        } else {
            val filteredCatalog = remoteCatalog.filter { it.systemId == selectedSystem.id }
            Column {
                OutlinedTextField(
                    value = catalogUrl, onValueChange = { catalogUrl = it },
                    label = { Text("URL de Catalogo JSON (Homebrew / Servidor propio)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    trailingIcon = { TextButton(onClick = { scope.launch { remoteCatalog = repo.fetchRemoteCatalog(catalogUrl) } }) { Text("Cargar") } }
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredCatalog) { game ->
                        val prog = downloadProgress[game.id]
                        GameRow(
                            game = game, accent = selectedSystem.accentColor,
                            actionLabel = if (prog != null && prog < 100) prog.toString() + "%" else "DESCARGAR",
                            progress = prog,
                            onAction = {
                                scope.launch {
                                    repo.downloadGame(game).collect { p ->
                                        downloadProgress = downloadProgress + (game.id to p)
                                        if (p == 100) { localGames = repo.getLocalGames(selectedSystem) }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SystemCard(system: ConsoleSystem, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.width(175.dp).height(78.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) system.accentColor.copy(alpha = 0.25f) else Color(0xFF181B24))
            .border(width = if (isSelected) 2.dp else 1.dp, color = if (isSelected) system.accentColor else Color(0xFF2B3040), shape = RoundedCornerShape(14.dp))
            .clickable { onClick() }.padding(12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(text = system.name, fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (isSelected) Color.White else Color(0xFFB0B6C4), fontSize = 14.sp)
    }
}

@Composable
fun GameRow(game: GameItem, accent: Color, actionLabel: String, progress: Int?, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF161923)).padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(game.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(game.description.ifEmpty { game.sizeMb }, color = Color.Gray, fontSize = 12.sp)
            if (progress != null && progress in 1..99) {
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Button(onClick = onAction, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
            Text(actionLabel, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
