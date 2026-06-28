#!/usr/bin/env bash
set -e

APP_NAME="pong"
APP_VERSION="1.0.0"
MAIN_JAR="pong-1.0.0.jar"
MAIN_CLASS="com.taller.pong.Main"

echo "==> Limpiando y compilando proyecto..."
mvn clean package

echo "==> Preparando carpeta para jpackage..."

PACKAGE_INPUT="target/package-input"
INSTALLER_OUTPUT="target/installer"

rm -rf "$PACKAGE_INPUT"
rm -rf "$INSTALLER_OUTPUT"

mkdir -p "$PACKAGE_INPUT"
mkdir -p "$INSTALLER_OUTPUT"

cp "target/$MAIN_JAR" "$PACKAGE_INPUT/$MAIN_JAR"

if [ -d "target/dependency" ]; then
  cp target/dependency/*.jar "$PACKAGE_INPUT/"
fi

echo "==> Contenido de package-input:"
ls -lah "$PACKAGE_INPUT"

echo "==> Generando DEB con jpackage..."

jpackage \
  --type deb \
  --name "$APP_NAME" \
  --app-version "$APP_VERSION" \
  --vendor "Taller Videojuego" \
  --description "Pong JavaFX" \
  --input "$PACKAGE_INPUT" \
  --main-jar "$MAIN_JAR" \
  --main-class "$MAIN_CLASS" \
  --dest "$INSTALLER_OUTPUT" \
  --java-options "-Dfile.encoding=UTF-8"

echo ""
echo "==> Listo."
echo "Instalador generado en:"
ls -lah "$INSTALLER_OUTPUT"