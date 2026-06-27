# Shrink Speed Pong

Videojuego desarrollado para el Laboratorio 3: Pong Intervenido.

## Descripcion

Shrink Speed Pong es una variante del Pong clasico. La intervencion consiste en
que cada vez que una paleta golpea la pelota, esa paleta se achica. Ademas, la
pelota aumenta gradualmente su velocidad durante el intercambio.

Esto hace que los rallies largos sean mas dificiles: los jugadores tienen menos
margen de error y la pelota vuelve cada vez mas rapido.

## Requisitos cumplidos

- El juego inicia pausado.
- El puntaje inicia en 0 - 0.
- Se puede iniciar mediante boton o SPACE.
- La pelota inicia en el centro.
- La pelota sale hacia izquierda o derecha y con angulo aleatorio.
- Ambos jugadores controlan sus paletas.
- Hay flash visual al golpear la pelota y al anotar un punto.
- El dash tiene cooldown visible sobre cada paleta.
- Se muestra MATCH POINT cuando un jugador esta a un punto de ganar.
- El partido finaliza cuando un jugador llega a 10 puntos.
- No puede haber empate.
- El juego tiene una intervencion mecanica propia.
- El juego usa Java 21 y JavaFX Canvas.
- Las mecanicas, fisicas, colisiones y gameloop fueron implementados manualmente.

## Controles

Jugador 1:

- W: subir
- S: bajar
- Doble W/S: dash vertical

Jugador 2:

- Flecha arriba: subir
- Flecha abajo: bajar
- Doble flecha arriba/abajo: dash vertical

Generales:

- SPACE: iniciar
- R: reiniciar

El dash se activa con doble toque, mueve la paleta muy rapido durante un instante
y muestra una barra de cooldown sobre cada paleta.

## Arquitectura

El proyecto esta separado en tres capas:

- `domain`: entidades y reglas del juego.
- `application`: coordina estado, input abstracto, puntaje y flujo de partida.
- `infrastructure/javafx`: ventana, Canvas, teclado, boton, loop y renderizado.

La dependencia va de infraestructura a aplicacion y de aplicacion a dominio. El
dominio no importa JavaFX, y la aplicacion no dibuja nada.

## Ejecucion

```bash
mvn clean javafx:run
```

## Verificacion rapida

```bash
mvn test
java -ea -cp "target/classes;target/test-classes" com.taller.pong.GameRulesSelfCheck
```

## Tecnologias

- Java 21
- JavaFX
- Canvas
- AnimationTimer
- Maven
