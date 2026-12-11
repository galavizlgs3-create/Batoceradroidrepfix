BATOCERADROID - QUE TE FALTA PARA JUGAR
======================================
Tu app es SOLO el menu (frontend). No emula nada por si sola. Para jugar YA necesitas 3 cosas:

1) INSTALA LOS EMULADORES (la app solo los abre por intent):
   - RetroArch AArch64 (com.retroarch.aarch64) -> para ARCADE (core fbneo) y SNES (core snes9x).
     Dentro de RetroArch: Actualizar en linea > Descarga de nucleos > FBNeo + Snes9x.
   - DuckStation (com.github.stenzek.duckstation) -> PS1. Necesita BIOS propia (scph1001.bin) que debes dumpear de tu consola.
   - PPSSPP (org.ppsspp.ppsspp) -> PSP.
   - NetherSX2 / AetherSX2 (xyz.aethersx2.android) -> PS2. Necesita BIOS de tu PS2.
   - Chiaki (com.chiaki.android) -> PS4 por streaming (no corre juegos local, es Remote Play de tu PS4).

2) PON TUS JUEGOS en /BatoceraDroid/roms/<sistema>/ :
   arcade / snes / ps1 / psp / ps2
   Ejemplo: /storage/emulated/0/BatoceraDroid/roms/snes/mi_juego.sfc
   Extensiones validas: arcade(zip,7z) snes(sfc,smc,zip) ps1(chd,bin,cue,pbp,iso) psp(iso,cso,chd,pbp) ps2(chd,iso,bin)
   SOLO usa dumps de juegos que poseas o homebrew legal. El catalog.json de ejemplo apunta a
   https://tu-servidor-homebrew.com/catalog.json que NO existe, por eso la pestana "Descargar Juegos" sale vacia.
   Para probar sin catalogo usa "Biblioteca Local".

3) COMPILA E INSTALA EL APK + DA PERMISO:
   OPCION FACIL (recomendada): sube este repo a GitHub (push) y el workflow .github/workflows/build.yml
   compila solo. Luego ve a Actions > Build APK > artifact "app-debug" > descarga el APK > instalalo.
   OPCION TERMUX: en Termux de F-Droid ejecuta: bash COMPILAR_EN_TERMUX.sh
   Al abrir la app acepta "Permitir acceso a todos los archivos", si no, no vera tus ROMs.

BUGS ARREGLADOS EN ESTE ZIP:
- Anadido app/proguard-rules.pro (faltaba, rompia build release).
- Anadido COMPILAR_EN_TERMUX.sh (README lo pedia pero no existia).
- Anadido res/xml/filepaths.xml + ejemplo FileProvider (Uri.fromFile peta en Android 7+).
  Lee NOTAS_PARCHE.txt para aplicar el cambio de 5 lineas en EmulatorLauncher.kt y AndroidManifest.xml.
