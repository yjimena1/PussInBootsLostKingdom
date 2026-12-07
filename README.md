# Puss in Boots: The Lost Kingdom

Plataformas 2D de desplazamiento lateral hecho con **Java + LibGDX + Gradle** para Android.
El Gato con Botas (personaje felino **original**, inspirado en el concepto del gato espadachin; sin recursos protegidos)
atraviesa **3 niveles** (Bosque Magico, Cueva de Cristal y Castillo Perdido), derrota enemigos y a un **jefe por nivel**, y cruza el **portal** de cada uno.

## Estado real de la entrega (leer primero)
Se desarrollo en un entorno **sin Android SDK, sin Android Studio y sin acceso a Maven Central/Google Maven/Gradle**.
Por eso:

| Comprobacion | Resultado |
|---|---|
| Existencia de archivos, referencias a recursos (40 referenciados) | Hecho: todos existen, ninguno sin cargar |
| Compilacion del modulo `core` | Hecho **solo contra stubs minimos de LibGDX** escritos por mi (0 errores). **No** contra el LibGDX real |
| Logica del juego (`tools/headless-check`) | Hecho en los **3 niveles**: salto ~123 px, foso mortal, recorrido completo hasta el portal con un bot (con vida extra), jefe derrotable, portal cerrado hasta vencerlo, monedas/corazones al alcance de un salto y sin incrustar, decoracion sobre suelo |
| Compilacion Gradle / modulo android / APK de depuracion | **NO realizado** (sin SDK ni descarga de dependencias) |
| Ejecucion en emulador/dispositivo, render, audio, multitouch real | **NO probado** |
| Versiones Gradle (8.4), AGP (8.1.4), LibGDX (1.12.1), SDK 34 | Elegidas por compatibilidad conocida, **sin verificar en este entorno** |

Si Gradle muestra algun error al sincronizar, es lo primero que hay que revisar (ver "Problemas conocidos").

## Requisitos
- Android Studio (Hedgehog 2023.1 o superior) con **JDK 17** (el que trae por defecto).
- Android SDK Platform 34 (Android Studio lo ofrece al sincronizar).
- Conexion a internet la primera vez (descarga Gradle 8.4, AGP 8.1.4 y LibGDX 1.12.1).

## Abrir, sincronizar y ejecutar
1. Descomprime el ZIP.
2. Android Studio > **File > Open** > selecciona la carpeta `PUSS_IN_BOOTS_LOST_KINGDOM`.
3. Espera a la sincronizacion de Gradle (o **File > Sync Project with Gradle Files**). Android Studio creara `local.properties` con la ruta del SDK.
4. Elige el modulo **android** en la barra superior, un emulador o dispositivo (Android 5.0+) y pulsa **Run**.
5. Prueba rapida en PC con teclado: `./gradlew desktop:run` (o `gradlew.bat desktop:run` en Windows).

## Generar el APK
- Android Studio: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
- Terminal: `./gradlew android:assembleDebug` -> `android/build/outputs/apk/debug/android-debug.apk`.

## Controles
| Accion | Tactil | Teclado |
|---|---|---|
| Mover | botones izquierda / derecha | A / D o flechas |
| Saltar (mantener = salto mas alto) | boton de salto | Espacio (o W / flecha arriba) |
| Atacar | boton de espada | J |
| Pausa | boton II arriba a la derecha (tambien boton Atras) | P o Esc |
| Reiniciar en pausa / derrota / victoria | boton del panel | R |
| Elegir nivel en el menu | botones NIVEL 1/2/3 | teclas 1, 2, 3 |
| Sonido on/off | - | M |
| Mostrar hitboxes (depuracion) | - | F1 |

Los botones tactiles son multitouch: se puede mover, saltar y atacar a la vez. Al mantener una direccion ~0.45 s el gato pasa de **caminar a correr**.

## Niveles
| Nivel | Tema | Largo | Jefe |
|---|---|---|---|
| 1 | Bosque Magico (el original) | 170 tiles | Rey Troll (20 vidas) |
| 2 | Cueva de Cristal: tonos azules, mas murcielagos, fosos de 4 tiles con plataformas | 150 tiles | Guardian de Cristal (26 vidas) |
| 3 | Castillo Perdido: tonos rojizos, mas espinas y saltos encadenados, plataformas altas | 180 tiles | Rey Troll Oscuro (32 vidas) |

Los niveles 2 y 3 se desbloquean al ganar el anterior (se guarda en Preferences), con record por nivel y boton **SIGUIENTE NIVEL** en la victoria.
Los niveles se definen en `Level.java` (`buildForest/buildCave/buildCastle`); los temas reutilizan el mismo arte con tintes de color (no hay arte propio por tema todavia).

## Mecanicas
- **Jugador**: 5 de vida, gravedad, colisiones AABB, "coyote time" y buffer de salto, ataque con ventana de dano (solo en el centro de la animacion), invulnerabilidad 1.2 s con parpadeo tras recibir dano, muerte y reinicio.
- **Enemigos** (3 vidas / 2 vidas): *Limo* patrulla y persigue si te acercas; *Murcielago* levita y se lanza en picado al detectarte. Tinte rojo y retroceso al golpearlos; se desvanecen al morir.
- **Jefes** (mismo comportamiento, distinta vida y tinte; ejemplo Rey Troll, 20 vidas): se activa al acercarte; camina hacia ti y alterna *embestida* (con aviso parpadeante) o *bolas de fuego*; por debajo de la mitad de vida se enfurece. Al derrotarlo se **abre el portal**.
- **Peligros**: espinas (1 de dano) y fosos (muerte). **Objetos**: monedas (+10) y corazones (+1 vida).
- **Puntuacion final**: puntos + 100 por vida restante + bonus por tiempo (< 180 s). Se guarda el record (Preferences).
- **Victoria**: derrotar al jefe y entrar al portal. **Derrota**: vida 0 o caer al vacio.
- Camara con seguimiento suave, adelanto segun la direccion, sacudida al recibir dano y parallax de 3 capas (cielo, montanas con castillo, bosque).

## Estructura (`core/src/main/java/com/lostkingdom/puss`)
| Clase | Funcion |
|---|---|
| `MainGame` | `Game` de LibGDX; posee `SpriteBatch` y `Assets`; cambia pantallas y guarda el record |
| `Assets` | Envoltorio de `com.badlogic.gdx.assets.AssetManager` (se llama asi para no chocar con la clase de LibGDX): carga texturas/sonidos/musica, crea animaciones, fuentes y `dispose()` |
| `MenuScreen` / `GameScreen` | Pantallas (`Screen`): inicio con boton JUGAR; juego con estados PLAYING / PAUSED / DEAD / WON |
| `Player`, `Enemy` (abstracta), `Slime`, `Bat`, `Boss`, `Projectile` | Entidades |
| `Level`, `Platform`, `Collectible` | Nivel construido por codigo (suelo, plataformas de un solo sentido, rocas, espinas, monedas, decoracion) |
| `Physics` | Movimiento y colision AABB por ejes |
| `TouchControls` | Botones tactiles multitouch + teclado (polling por fotograma) |
| `GameHUD` | Barra de vida, monedas, puntos, indicador de nivel, barra del jefe, paneles de pausa/derrota/victoria |
| `Effects`, `Background`, `Constants` | Particulas/textos flotantes/tajo, fondo parallax, ajustes |

Modulos: `core` (logica), `android` (`AndroidLauncher`, manifest en horizontal `sensorLandscape`, recursos), `desktop` (lanzador LWJGL3 para pruebas).
`ExtendViewport` (800x480 minimo) en mundo y HUD; `OrthographicCamera`; `ShapeRenderer` solo para el modo depuracion (F1).

## Recursos
Todo el arte y el sonido es **original y generado por codigo** con `python3 tools/generate_assets.py` (requiere Pillow y numpy);
no hay material con licencia de terceros. Los PNG/WAV ya estan en `assets/` (compartida por android y desktop).
La musica es un bucle sintetico de 16 s (`music.wav`).

## Problemas conocidos / pruebas pendientes
- **Nunca se ha compilado con Gradle ni ejecutado en dispositivo** (ver tabla). Pueden aparecer errores de version al sincronizar; si ocurre, ajusta `gdxVersion` (build.gradle raiz), el plugin de Android (`8.1.4`) o el Gradle del wrapper.
- El **balance de dificultad y la sensacion de control** no se han jugado: valores en `Constants.java` y `Level.java`.
- Los niveles 2 y 3 **no se han jugado**: su dificultad es una estimacion (el bot de prueba solo confirma que se pueden completar).
- Los textos de la interfaz no llevan tildes ni enie porque la fuente por defecto de LibGDX no garantiza esos caracteres.
- El mapeo de la tecla Atras de Android (pausa) no esta probado en dispositivo.
- La musica es WAV sin comprimir (~700 KB) por no disponer de codificador OGG en el entorno.
- Comprobacion sin LibGDX: `sh tools/headless-check/run.sh` (valida logica, no graficos ni audio).
