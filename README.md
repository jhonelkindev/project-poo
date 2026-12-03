# Project Reactor

Juego en 2D con vista isométrica, hecho en Java con Swing para la materia de
Programación Orientada a Objetos (Universidad Autónoma de Manizales).

En la planta nuclear Helix, un experimento del Doctor Uranio desestabilizó el
reactor 7. El jugador es el agente que debe entrar a la planta, reparar las
máquinas y estabilizar el núcleo antes de que se acabe el tiempo.

## Integrantes

- Mariana Ocampo
- Jhon Elkin Candamil
- Dylan Osorio

## Requisitos

- Java 17
- IntelliJ IDEA
- Maven (viene incluido en IntelliJ)
- Opcional: un control (gamepad) tipo Xbox

## Cómo ejecutarlo

1. Clonar el repositorio y abrir la carpeta en IntelliJ.
2. Recargar Maven para que descargue la librería del control (Jamepad).
3. Ejecutar la clase `Main` (`src/main/java/Main.java`).

> Hay que ejecutarlo desde IntelliJ, porque las ventanas están hechas con
> formularios `.form` del diseñador de IntelliJ.

## Cómo se juega

Al iniciar se pide el nombre del jugador, se muestra la historia y empieza el
nivel 1. Cada nivel tiene 5 minutos. El jugador empieza con 3 vidas; si las
pierde todas o se acaba el tiempo, es Game Over.

| Nivel | Zona | Enemigo | Objetivo |
|---|---|---|---|
| 1 | Sala de calderas | Nubes de vapor | Reparar las calderas y los tubos con tuercas y tubos |
| 2 | Sala de máquinas | Ratas radiactivas | Limpiar 6 tuercas y 4 cables en la mesa e instalarlos en el generador |
| 3 | Núcleo del reactor | Dr. Uranio | Meter las 3 barras en orden, poner el seguro y abrir las 3 válvulas |

En los tres niveles hay ayudas:

- **Pastilla de yodo:** devuelve una vida.
- **Traje de plomo:** da inmunidad por unos segundos.

## Controles

| Acción | Teclado | Control |
|---|---|---|
| Moverse | WASD o flechas | Cruz o palanca izquierda |
| Recoger | F | X |
| Acción (mantener) | E | A |
| Soltar | Q | B |
| Atacar | Espacio | Y |
| Pausa | Esc | Start |
| Siguiente nivel | N | Select |

En los menús, con el control: la cruz se mueve entre opciones, A entra y B vuelve.
En la historia se avanza con Enter o Espacio (o A en el control).

## Ranking

Cada partida se guarda en `src/main/java/resourses/historial.txt`. El ranking
muestra el historial y el Top 3 de las victorias más rápidas.

## Estructura del proyecto (MVC)

```
src/main/java
├── model        lógica y datos: jugador, enemigos, objetos, zonas, ranking
├── view         ventanas y paneles de Swing (formularios .form)
├── controller   teclado, control, hilos del juego, tiempo e historia
└── Main.java    inicia el juego
src/main/resources   imágenes, sprites, fondos y sonidos
docs                 javadoc y diagrama UML
```

Algunas clases importantes:

- `GameLoopThread`: hilo principal de la partida. Mueve al jugador, revisa el
  tiempo, las vidas y el cambio de nivel.
- `EnemyThread`: hilo que mueve a los enemigos.
- `MainFrame`: ventana principal, cambia entre pantallas con `CardLayout`.
- `Zone`: clase abstracta de la que heredan las tres zonas.
- `Entity`: clase abstracta de la que heredan el jugador, los enemigos y los proyectiles.

## Librerías

- [Jamepad](https://github.com/libgdx/Jamepad) `2.30.0.0`, para leer el control.
