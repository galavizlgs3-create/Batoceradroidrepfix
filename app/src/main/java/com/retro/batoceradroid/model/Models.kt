package com.retro.batoceradroid.model

import androidx.compose.ui.graphics.Color

enum class LaunchType {
    INTERNAL_CORE,      // nucleo .so dentro de TU app (ya no necesitas RetroArch instalado)
    STANDALONE_INTENT,  // abre otro emulador por intent (PS1/PSP/PS2 de momento)
    APP_ONLY            // solo abre app (PS4 streaming)
}

data class ConsoleSystem(
    val id: String,
    val name: String,
    val shortDescription: String,
    val accentColor: Color,
    val extensions: List<String>,
    val launchType: LaunchType,
    // Solo para STANDALONE / APP_ONLY:
    val packageName: String = "",
    // Solo para INTERNAL_CORE:
    val coreFileName: String? = null,
    val coreDownloadUrl: String? = null
)

data class GameItem(
    val id: String,
    val title: String,
    val systemId: String,
    val localPath: String? = null,
    val downloadUrl: String? = null,
    val coverUrl: String? = null,
    val description: String = "",
    val sizeMb: String = ""
) {
    val isInstalled: Boolean get() = !localPath.isNullOrEmpty()
}

object SystemPresets {
    val systems = listOf(
        ConsoleSystem(
            id = "arcade",
            name = "ARCADE / MAME",
            shortDescription = "Nucleo interno FBNeo (sin RetroArch)",
            accentColor = Color(0xFFFF9800),
            extensions = listOf("zip", "7z"),
            launchType = LaunchType.INTERNAL_CORE,
            coreFileName = "fbneo_libretro_android.so",
            coreDownloadUrl = "https://buildbot.libretro.com/nightly/android/latest/arm64-v8a/fbneo_libretro_android.so.z"
        ),
        ConsoleSystem(
            id = "snes",
            name = "SUPER NINTENDO",
            shortDescription = "Nucleo interno Snes9x (sin RetroArch)",
            accentColor = Color(0xFF9C27B0),
            extensions = listOf("sfc", "smc", "zip"),
            launchType = LaunchType.INTERNAL_CORE,
            coreFileName = "snes9x_libretro_android.so",
            coreDownloadUrl = "https://buildbot.libretro.com/nightly/android/latest/arm64-v8a/snes9x_libretro_android.so.z"
        ),
        ConsoleSystem(
            id = "ps1",
            name = "PLAYSTATION 1",
            shortDescription = "DuckStation / SwanStation",
            accentColor = Color(0xFF2196F3),
            extensions = listOf("chd", "bin", "cue", "pbp", "iso"),
            launchType = LaunchType.STANDALONE_INTENT,
            packageName = "com.github.stenzek.duckstation"
        ),
        ConsoleSystem(
            id = "psp",
            name = "PSP",
            shortDescription = "PlayStation Portable (PPSSPP)",
            accentColor = Color(0xFF00BCD4),
            extensions = listOf("iso", "cso", "chd", "pbp"),
            launchType = LaunchType.STANDALONE_INTENT,
            packageName = "org.ppsspp.ppsspp"
        ),
        ConsoleSystem(
            id = "ps2",
            name = "PLAYSTATION 2",
            shortDescription = "NetherSX2 / AetherSX2",
            accentColor = Color(0xFF3F51B5),
            extensions = listOf("chd", "iso", "bin"),
            launchType = LaunchType.STANDALONE_INTENT,
            packageName = "xyz.aethersx2.android"
        ),
        ConsoleSystem(
            id = "ps4",
            name = "PLAYSTATION 4",
            shortDescription = "Remote Play / Streaming PC (Chiaki / Moonlight)",
            accentColor = Color(0xFF0055D4),
            extensions = listOf("lnk"),
            launchType = LaunchType.APP_ONLY,
            packageName = "com.chiaki.android"
        )
    )
}
