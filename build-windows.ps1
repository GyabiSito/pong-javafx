$ErrorActionPreference = "Stop"

$appName = "Pong"
$appVersion = "1.0.0"
$mainJar = "pong-1.0.0.jar"
$mainClass = "com.taller.pong.Main"

Write-Host "==> Limpiando y compilando proyecto..."
mvn clean package

Write-Host "==> Preparando carpeta para jpackage..."

$packageInput = "target/package-input"
$installerOutput = "target/installer"

Remove-Item -Recurse -Force $packageInput -ErrorAction SilentlyContinue
Remove-Item -Recurse -Force $installerOutput -ErrorAction SilentlyContinue

New-Item -ItemType Directory -Force -Path $packageInput | Out-Null
New-Item -ItemType Directory -Force -Path $installerOutput | Out-Null

Copy-Item "target/$mainJar" "$packageInput/$mainJar"

if (Test-Path "target/dependency") {
    Copy-Item "target/dependency/*.jar" $packageInput
}

Write-Host "==> Contenido de package-input:"
Get-ChildItem $packageInput | Select-Object Name

Write-Host "==> Generando EXE con jpackage..."

$jpackageArgs = @(
    "--type", "exe",
    "--name", $appName,
    "--app-version", $appVersion,
    "--vendor", "Taller Videojuego",
    "--description", "Pong JavaFX",
    "--input", $packageInput,
    "--main-jar", $mainJar,
    "--main-class", $mainClass,
    "--dest", $installerOutput,
    "--win-shortcut",
    "--win-menu",
    "--win-menu-group", "Taller Videojuego",
    "--java-options", "-Dfile.encoding=UTF-8"
)

$iconPath = "src/main/resources/icon.ico"
if (Test-Path $iconPath) {
    $jpackageArgs += @("--icon", $iconPath)
}

jpackage @jpackageArgs

Write-Host ""
Write-Host "==> Listo."
Write-Host "Instalador generado en:"
Get-ChildItem $installerOutput