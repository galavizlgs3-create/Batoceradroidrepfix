#!/bin/bash
# BATOCERADROID - Compilar en Termux (F-Droid, NO Play Store)
# Uso: bash COMPILAR_EN_TERMUX.sh
# Tiempo: 10-25 min primera vez (descarga SDK+Gradle ~800MB). Paciencia.
set -e

echo "=== 1/6 Dependencias ==="
pkg update -y
pkg install -y openjdk-17 wget unzip zip termux-tools
# termux-setup-storage pide permiso para ver /sdcard (para copiar el APK al final)
termux-setup-storage || true
export JAVA_HOME=$PREFIX/lib/jvm/java-17-openjdk
java -version

echo "=== 2/6 Gradle 8.7 (manual, el de pkg esta viejo) ==="
cd ~
if [ ! -d gradle-8.7 ]; then
  wget -c https://services.gradle.org/distributions/gradle-8.7-bin.zip
  unzip -q -o gradle-8.7-bin.zip
fi
export PATH=$HOME/gradle-8.7/bin:$PATH
gradle --version

echo "=== 3/6 Android SDK ==="
export ANDROID_HOME=$HOME/android-sdk
export ANDROID_SDK_ROOT=$ANDROID_HOME
mkdir -p $ANDROID_HOME/cmdline-tools
cd ~
if [ ! -f commandlinetools-linux-11076708_latest.zip ]; then
  wget -c https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
fi
# Reinstala limpio para evitar carpetas duplicadas
rm -rf $ANDROID_HOME/cmdline-tools/latest
unzip -q -o commandlinetools-linux-11076708_latest.zip -d $ANDROID_HOME/cmdline-tools
mv $ANDROID_HOME/cmdline-tools/cmdline-tools $ANDROID_HOME/cmdline-tools/latest
export PATH=$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH

echo "=== 4/6 Paquetes SDK + licencias ==="
yes | sdkmanager --licenses || true
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"

echo "=== 5/6 Proyecto ==="
# Encuentra donde esta este script (ahi esta el proyecto)
PROJ="$(cd "$(dirname "$0")" && pwd)"
echo "Proyecto: $PROJ"
# sdk.dir para que Gradle encuentre el SDK
echo "sdk.dir=$ANDROID_HOME" > "$PROJ/local.properties"
# En moviles baja la RAM de Gradle o lo mata el sistema (2g -> 1536m)
if grep -q "org.gradle.jvmargs" "$PROJ/gradle.properties"; then
  sed -i 's/org.gradle.jvmargs=.*/org.gradle.jvmargs=-Xmx1536m -Dfile.encoding=UTF-8/' "$PROJ/gradle.properties"
else
  echo "org.gradle.jvmargs=-Xmx1536m -Dfile.encoding=UTF-8" >> "$PROJ/gradle.properties"
fi

echo "=== 6/6 Compilar (10-20 min, no cierres Termux) ==="
cd "$PROJ"
gradle assembleDebug --no-daemon --stacktrace

APK="$PROJ/app/build/outputs/apk/debug/app-debug.apk"
echo ""
echo "=== LISTO ==="
ls -lh "$APK"
# Copia a Descargas para instalar facil
cp -f "$APK" /sdcard/Download/BatoceraDroid-debug.apk 2>/dev/null && echo "Copiado a: /sdcard/Download/BatoceraDroid-debug.apk" || true
echo "Instala el APK y dale permiso 'Todos los archivos' al abrir."
