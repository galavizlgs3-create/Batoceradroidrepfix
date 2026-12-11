package com.retro.batoceradroid.player

// TU reproductor propio estilo Batocera.
// Fase 1 (esta version): abre el juego con el nucleo interno descargado.
// El puente JNI completo libretro (video/audio/input) es lo unico "dificil";
// aqui queda el esqueleto listo para conectar tu motor C/C++ en src/main/cpp.
//
// De momento: verifica core + rom y muestra estado. Asi ya puedes compilar,
// probar el flujo "sin RetroArch" y luego solo falta enchufar el render.
//
// Siguiente paso NDK (ver src/main/cpp/retro_bridge.cpp.stub):
//   System.load(coreFile) + System.loadLibrary("retro_bridge")
//   retro_bridge_run(corePath, romPath, surface)

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.retro.batoceradroid.data.CoreManager
import java.io.File

class PlayerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val systemId = intent.getStringExtra("systemId") ?: ""
        val systemName = intent.getStringExtra("systemName") ?: systemId
        val romPath = intent.getStringExtra("romPath") ?: ""
        val coreFile = intent.getStringExtra("coreFile") ?: ""
        val accent = intent.getIntExtra("accent", 0xFFFF9800.toInt())

        val core = if (coreFile.isNotEmpty()) File(coreFile) else null
        val rom = if (romPath.isNotEmpty()) File(romPath) else null
        val coreOk = core != null && core.exists() && core.length() > 100_000
        val romOk = rom != null && rom.exists()

        if (!coreOk || !romOk) {
            Toast.makeText(this, "Falta nucleo o ROM", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Box(
                    Modifier.fillMaxSize().background(Color(0xFF0D0F14)).padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("BATOCERA DROID PLAYER", color = Color.Gray, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(systemName, color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(rom?.name ?: "", color = Color.LightGray, fontSize = 14.sp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Nucleo interno listo:\n" + (core?.name ?: "") +
                            "\n\nMotor JNI pendiente de conectar.\nVer src/main/cpp/retro_bridge.cpp.stub",
                            color = Color.Gray, fontSize = 13.sp
                        )
                        Spacer(Modifier.height(24.dp))
                        Button(onClick = { finish() }) { Text("Volver") }
                    }
                }
            }
        }
    }
}
