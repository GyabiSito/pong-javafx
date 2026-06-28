# Pong

Videojuego desarrollado para el **Laboratorio 3: Pong Intervenido**.

<img width="899" height="668" alt="image" src="https://github.com/user-attachments/assets/7eb79ab2-05f2-4a12-b8c6-44753876bc1f" />


## Descripción

Este proyecto implementa una versión intervenida del clásico **Pong**, desarrollada en **Java 21** con **JavaFX Canvas**.

La intervención principal consiste en que cada vez que una paleta golpea la pelota:

* la paleta que golpeó se achica;
* la pelota aumenta gradualmente su velocidad.

Esto provoca que los rallies largos sean cada vez más difíciles, porque los jugadores tienen menos margen de error y la pelota vuelve más rápido después de cada intercambio.

Además, el juego incorpora efectos visuales, sonido, dash con cooldown, estados de partida, condición de victoria y empaquetado multiplataforma.

---

## Requisitos cumplidos

* El juego inicia pausado.
* El puntaje inicia en `0 - 0`.
* Se puede iniciar mediante botón o tecla `SPACE`.
* La pelota inicia en el centro.
* La pelota sale hacia la izquierda o derecha con ángulo aleatorio.
* Ambos jugadores controlan sus paletas.
* Hay flash visual al golpear la pelota.
* Hay flash visual al anotar un punto.
* El dash tiene cooldown visible sobre cada paleta.
* Se muestra `MATCH POINT` cuando un jugador está a un punto de ganar.
* El partido finaliza cuando un jugador llega a 10 puntos.
* No puede haber empate.
* El juego tiene una intervención mecánica propia.
* El juego usa Java 21 y JavaFX Canvas.
* Las mecánicas, físicas, colisiones y game loop fueron implementados manualmente.
* El proyecto incluye verificación automática de reglas mediante `GameRulesSelfCheck`.
* El proyecto puede empaquetarse como `.exe`, `.deb` y fat jar.

---

## Controles

### Jugador 1

| Acción            | Tecla     |
| ----------------- | --------- |
| Subir             | `W`       |
| Bajar             | `S`       |
| Dash hacia arriba | Doble `W` |
| Dash hacia abajo  | Doble `S` |

### Jugador 2

| Acción            | Tecla                 |
| ----------------- | --------------------- |
| Subir             | `Flecha arriba`       |
| Bajar             | `Flecha abajo`        |
| Dash hacia arriba | Doble `Flecha arriba` |
| Dash hacia abajo  | Doble `Flecha abajo`  |

### Generales

| Acción            | Tecla           |
| ----------------- | --------------- |
| Iniciar partida   | `SPACE`         |
| Reiniciar partida | `R`             |
| Iniciar desde UI  | Botón `Iniciar` |

El dash se activa con doble toque, mueve la paleta rápidamente durante un instante y muestra una barra de cooldown sobre cada paleta.

---

## Arquitectura

El proyecto está separado en tres capas principales:

```text
src/main/java/com/taller/pong
├── domain
│   ├── constants
│   ├── model
│   └── rules
├── application
└── infrastructure
    └── javafx
```

### `domain`

Contiene el núcleo del juego:

* entidades;
* reglas;
* configuración;
* colisiones;
* dificultad;
* scoring;
* spawn de pelota.

Esta capa no depende de JavaFX.

### `application`

Coordina el caso de uso principal del juego:

* estado de partida;
* input abstracto;
* puntaje;
* flujo de inicio/reinicio;
* timers visuales;
* cooldowns;
* efectos de sonido mediante abstracción.

Esta capa no dibuja en pantalla.

### `infrastructure/javafx`

Contiene la implementación visual y técnica:

* ventana JavaFX;
* `Canvas`;
* renderizado;
* teclado;
* botón de inicio;
* game loop con `AnimationTimer`;
* implementación de sonido;
* entrada del usuario.

La dependencia va desde infraestructura hacia aplicación, y desde aplicación hacia dominio.

```text
JavaFX Infrastructure → Application → Domain
```

---

## Tecnologías

* Java 21
* JavaFX 21
* JavaFX Canvas
* AnimationTimer
* Maven
* jpackage
* Maven Shade Plugin

---

## Ejecución en desarrollo

Para ejecutar el juego desde Maven:

```bash
mvn clean javafx:run
```

---

## Ejecutar tests y verificaciones

Ejecutar los tests del proyecto:

```bash
mvn clean test
```

Ejecutar la verificación manual de reglas con assertions activadas:

### Windows PowerShell

```powershell
mvn clean test-compile
java -ea -cp "target/classes;target/test-classes" com.taller.pong.GameRulesSelfCheck
```

### Linux / Ubuntu

```bash
mvn clean test-compile
java -ea -cp "target/classes:target/test-classes" com.taller.pong.GameRulesSelfCheck
```

Si todo está correcto, debería imprimirse:

```text
GameRulesSelfCheck OK
```

---

## Generar el proyecto

Compilar y empaquetar:

```bash
mvn clean package
```

Esto genera, entre otros archivos:

```text
target/pong-1.0.0.jar
target/pong-1.0.0-all.jar
target/dependency/
```

---

## Fat jar

El proyecto puede generar un fat jar con las dependencias incluidas:

```text
target/pong-1.0.0-all.jar
```

Ejecutar:

```bash
java -jar target/pong-1.0.0-all.jar
```

En Windows PowerShell:

```powershell
java -jar .\target\pong-1.0.0-all.jar
```

> Nota: el fat jar incluye las dependencias JavaFX, pero no incluye el runtime de Java. Para ejecutarlo, la máquina debe tener Java 21 instalado.

---

## Instalador para Windows

El proyecto puede generar un instalador `.exe` usando `jpackage`.

Script recomendado:

```text
build-windows.ps1
```

Ejecutar desde PowerShell:

```powershell
.\build-windows.ps1
```

Si PowerShell bloquea la ejecución del script:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
.\build-windows.ps1
```

El instalador queda en:

```text
target/installer/
```

Ejemplo:

```text
target/installer/Pong-1.0.0.exe
```

Este instalador incluye:

* la aplicación;
* JavaFX;
* runtime de Java;
* launcher ejecutable.

El usuario final no necesita instalar Java.

---

## Instalador para Ubuntu

El proyecto puede generar un paquete `.deb` usando `jpackage`.

Script recomendado:

```text
build-linux.sh
```

Dar permisos de ejecución:

```bash
chmod +x build-linux.sh
```

Generar el instalador:

```bash
./build-linux.sh
```

El paquete queda en:

```text
target/installer/pong_1.0.0_amd64.deb
```

Instalar en Ubuntu:

```bash
sudo apt install ./target/installer/pong_1.0.0_amd64.deb
```

Ejecutar:

```bash
/opt/pong/bin/pong
```

Opcionalmente, se puede crear un comando global:

```bash
sudo ln -sf /opt/pong/bin/pong /usr/local/bin/pong
pong
```

Desinstalar:

```bash
sudo apt remove pong
```

> Nota: para máxima compatibilidad, el paquete `.deb` se generó sin `--linux-shortcut`, evitando problemas con entornos como WSL donde no existe un menú de aplicaciones de escritorio escribible.

---

## Artefactos recomendados para entrega

La entrega puede incluir:

```text
dist/
├── linux/
│   └── pong_1.0.0_amd64.deb
├── windows/
│   └── Pong-1.0.0.exe
└── jar/
    └── pong-1.0.0-all.jar
```

Para Ubuntu, la opción principal recomendada es:

```text
pong_1.0.0_amd64.deb
```

Para Windows, la opción principal recomendada es:

```text
Pong-1.0.0.exe
```

El fat jar queda como opción adicional.

---

## Sonido

El juego incluye efectos de sonido para eventos como:

* golpe de paleta;
* rebote contra pared;
* punto anotado;
* inicio de partida.

Los archivos se ubican en:

```text
src/main/resources/sounds/
```

Si en Linux aparece un warning relacionado con formato de audio, los `.wav` deben estar exportados en un formato compatible, por ejemplo:

```text
WAV
PCM signed
44100 Hz
16-bit
little-endian
mono o stereo
```

---

## Limpieza del proyecto

Para limpiar archivos generados:

```bash
mvn clean
```

Se recomienda no versionar:

```text
target/
dist/
*.deb
*.exe
*.msi
*.rpm
*.dmg
```

Ejemplo de `.gitignore`:

```gitignore
target/
*.log

dist/
*.deb
*.exe
*.msi
*.rpm
*.dmg
```

---

## Clase principal

La entrada principal del proyecto es:

```java
com.taller.pong.Main
```

Esta clase delega en la aplicación JavaFX:

```java
com.taller.pong.infrastructure.javafx.JavaFxGameApp
```

---

## Estado final

El juego quedó preparado para:

* ejecución en desarrollo con Maven;
* verificación automática de reglas;
* generación de fat jar;
* instalación en Windows mediante `.exe`;
* instalación en Ubuntu mediante `.deb`;
* entrega sin requerir que el usuario final instale Java manualmente.
