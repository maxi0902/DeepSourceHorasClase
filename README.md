# DeepSource Horas

App para que los trabajadores de DeepSource registren las horas que dedican a las tareas de sus proyectos.
DSY1105 Desarrollo de Aplicaciones Móviles · Grupo 2 · Socio formador: DeepSource.

DeepSource no nos entregó una API ni un sandbox de su base de datos, así que hicimos nuestro propio "sistema de DeepSource":
dos microservicios en Spring Boot y una plataforma web simple donde el líder crea proyectos y tareas.

```
 Plataforma web (líder)                     App Android (trabajadores)
 http://localhost:8082                      emulador → http://10.0.2.2:8081 y :8082
 crea proyectos y tareas,                   login, ve sus proyectos, toma tareas,
 asigna personas                            registra, corrige y borra horas
        │  fetch()                                    │  Retrofit
        ▼                                             ▼
 ┌──────────────────────────┐            ┌──────────────────────────┐
 │ ms-proyectos  :8082      │            │ ms-usuarios  :8081       │
 │ proyectos, integrantes,  │            │ usuarios, login, equipo  │
 │ tareas y registros       │            │ usuarios.db (SQLite)     │
 │ proyectos.db (SQLite)    │            └──────────────────────────┘
 │ + la página web          │
 └──────────────────────────┘
 La app además consume la API externa https://date.nager.at (feriados de Chile)
 y guarda una copia en Room.
```

## Qué hay que tener instalado

| Qué | Para qué |
|---|---|
| Android Studio (con un emulador, por ejemplo "Medium Phone API 36") | La app |
| JDK 21 | Los microservicios. Sirve el que trae Android Studio (`C:\Program Files\Android\Android Studio\jbr`) |
| IntelliJ IDEA o una terminal | Levantar los microservicios |

No hay que instalar MySQL: cada microservicio guarda sus datos en un archivo SQLite que se crea solo.

## Cómo levantar todo (en este orden)

1. **ms-usuarios** (puerto 8081). En una terminal:
   ```bash
   cd backend/ms-usuarios
   ./mvnw spring-boot:run
   ```
   En PowerShell o CMD de Windows: `mvnw.cmd spring-boot:run`. En IntelliJ: abrir `backend/ms-usuarios` y apretar Run en `MsUsuariosApplication`.
2. **ms-proyectos** (puerto 8082), en otra terminal:
   ```bash
   cd backend/ms-proyectos
   ./mvnw spring-boot:run
   ```
   La primera vez espera a que aparezca en la consola **"Datos de prueba: 7 proyectos, 27 tareas…"** antes de usar la app.
3. **La plataforma web**: abrir `http://localhost:8082` en el navegador.
4. **La app**: abrir esta carpeta en Android Studio, esperar a Gradle, elegir el emulador y apretar Run ▶.

Si `./mvnw` dice que no encuentra Java o que la versión no sirve, en esa terminal hay que apuntar `JAVA_HOME` al JDK de Android Studio:
- Git Bash: `export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"`
- PowerShell: `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"`

## Usuarios de prueba

La clave de todos es `horas123`.

| Usuario | Correo | Perfil |
|---|---|---|
| Luis Gómez | luis.gomez@deepsource.cl | DEV (está en los 7 proyectos) |
| **Ana Pérez** | ana.perez@deepsource.cl | **LEADER** (la única que ve la pestaña Equipo) |
| Camila Torres | camila.torres@deepsource.cl | DEV |
| Diego Fuentes | diego.fuentes@deepsource.cl | DEV |
| Javiera Muñoz | javiera.munoz@deepsource.cl | DEV |
| Matías Herrera | matias.herrera@deepsource.cl | DEV |

Las horas de prueba son de los últimos 10 días hábiles, contados desde el día en que se crea la base. Hoy Luis tiene 5h 30m, y Diego y Matías no han registrado (Equipo dice "3 de 5 registraron hoy").

**Para reiniciar los datos** (por ejemplo, la mañana de la presentación): detener los dos microservicios, borrar `backend/ms-usuarios/usuarios.db` y `backend/ms-proyectos/proyectos.db`, y volver a levantarlos.

## Pantallas de la app

- **Login**: valida el correo y la clave, y entra con ms-usuarios. La sesión queda guardada en DataStore.
- **Hoy**: el total del día, la barra por proyecto, las horas de la semana, el aviso si hoy es feriado y los registros (tocar uno lo corrige; el basurero lo borra).
- **Registrar horas / Corregir registro**: proyecto, tarea (solo tus tareas abiertas), día (Hoy, Ayer u Otro día con calendario), horas, minutos, tipo de hora y descripción.
- **Proyectos**: buscador, filtros En curso / Completado / Retrasado y horas de la semana por proyecto.
- **Detalle del proyecto**: datos, Mis tareas (con + para registrar) y Disponibles (botón Tomar).
- **Semana**: total, horas esperadas sin los feriados, gráfico de lunes a domingo, detalle del día y tabla por proyecto.
- **Equipo** (solo el líder): quién registró hoy y las horas de la semana de cada integrante.
- **Perfil**: foto con cámara o galería, modo oscuro (la app parte en oscuro y aquí se apaga), recordatorio de las 18:00 (una notificación si te faltan horas, con el botón Probar ahora) y cerrar sesión.

## Cómo está ordenado el código

**App** (`app/src/main/java/com/example/deepsourcehorasclase`, MVVM):
- `model/`: los datos.
  - Data classes del JSON: `Usuario`, `Proyecto`, `Tarea`, `Registro`, `Feriado`.
  - `CalculosHoras.kt`: cálculos y validaciones como funciones puras.
  - `remote/`: Retrofit (`ApiUsuarios`, `ApiProyectos`, `ApiFeriados`, `RetrofitInstance`).
  - `local/`: Room (feriados) y DataStore (modo oscuro y sesión).
  - `repository/`: un repositorio por tema.
  - `notificacion/`: el recordatorio de las 18:00 (canal, notificación y trabajo de WorkManager).
- `viewmodel/`: un ViewModel por pantalla, con su estado en StateFlow.
- `view/`: `screens`, `components`, `navigation` y `theme`.

**Microservicios** (`backend/`): cada uno tiene `controller`, `service`, `repository`, `model`, `component` (datos de prueba) y `exception`. Los endpoints están en [backend/README.md](backend/README.md).

## Cómo correr las pruebas

- **App** (Kotest + MockK, sin emulador):
  - En Android Studio: clic derecho en `app/src/test/java` → Run 'Tests in…'.
  - En la terminal: `./gradlew testDebugUnitTest` (Windows: `./gradlew.bat testDebugUnitTest`).
  - Cobertura (JaCoCo): `./gradlew createDebugUnitTestCoverageReport` y abrir `app/build/reports/coverage/test/debug/index.html`. Cubren el 94% del código lógico (model, repository y viewmodel).
- **Microservicios** (JUnit 5 + Mockito), en cada carpeta:
  - Terminal: `./mvnw test`.
  - IntelliJ: clic derecho en `src/test/java` → Run.

| Dónde | Pruebas | Qué revisan |
|---|---|---|
| App | 90 | Repositorios con la API simulada (login, registros, proyectos, feriados con Room primero), los ViewModel (Login, Hoy y Registrar, Proyectos y Detalle, Semana, Equipo y Perfil, como PostViewModelTest de la guía 15), el CSV, el texto y la hora del recordatorio, y todos los cálculos y validaciones |
| ms-usuarios | 3 | Login con BCrypt: correcto, clave mala y correo que no existe |
| ms-proyectos | 11 | Tomar tareas (409 si ya tienen dueño), no borrar lo que tiene horas, liberar tareas, filtros, crear y corregir registros |

## APK firmado

El APK firmado está en **`entregables/DeepSourceHoras-firmado.apk`**.

**Para qué sirve firmarlo.** Android solo instala apps firmadas, y la firma prueba quién hizo la app. Para publicar o actualizar la app siempre hay que usar la misma llave.

**La llave.** Está en `firma/deepsource-horas.jks`, con el alias `deepsource` (las contraseñas están en el `signingConfigs` de `app/build.gradle.kts`). Este repositorio es privado y la llave está aquí para que todo el grupo pueda generar el APK. En una app real, la llave y sus contraseñas **nunca** se suben a GitHub, y si se pierde la llave ya no se puede actualizar la app en Play Store.

**Forma 1: el asistente de Android Studio.**
1. Build → Generate Signed App Bundle or APK → **APK** → Next.
2. Key store path: elegir `firma/deepsource-horas.jks` (o "Create new…" para hacer una llave nueva), escribir la contraseña, el alias `deepsource` y la contraseña de la llave → Next.
3. Elegir la variante **release** → Create.
4. El APK queda en `app/release/app-release.apk`.

**Forma 2: Gradle.** En `app/build.gradle.kts` está el bloque `signingConfigs`, que se asigna al `buildType` `release`. Después, en la terminal:
```bash
./gradlew assembleRelease
```
El APK queda en `app/build/outputs/apk/release/app-release.apk`.

**`debug` comparado con `release`.** El APK `debug` lo firma Android Studio con una llave de prueba y sirve solo para desarrollar. El `release` se firma con nuestra llave y es el que se entrega.

**Verificar la firma:**
```bash
apksigner verify --print-certs entregables/DeepSourceHoras-firmado.apk
```
Tiene que decir `CN=Grupo 2, OU=DSY1105, O=Duoc UC`. `apksigner` está en `Android/Sdk/build-tools/<versión>/`.

**Ojo:** la app se conecta a `10.0.2.2`, que es el computador visto desde el emulador. Por eso el APK funciona en el emulador del mismo computador donde están corriendo los microservicios. Si el emulador ya tenía la versión debug, primero hay que desinstalarla, porque tiene otra firma.

## Qué cubre de la evaluación

| Requisito | Dónde |
|---|---|
| Material 3, formularios validados, navegación y estado | Todas las pantallas (`view/`, `viewmodel/`) |
| Almacenamiento local | Room (`model/local/AppDatabase`, feriados) y DataStore (`AjustesDataStore`, `SesionDataStore`) |
| Recursos nativos | Cámara y galería en Perfil (permiso CAMERA), recordatorio con notificación (permiso POST_NOTIFICATIONS y WorkManager) y compartir el CSV de Semana |
| Consumo de API externa | `model/remote/ApiFeriados` + `FeriadoRepository` (date.nager.at) |
| Microservicios en Spring Boot | `backend/ms-usuarios` y `backend/ms-proyectos` |
| Persistencia remota desde la app | Registrar (POST), Corregir (PUT), Borrar (DELETE) y Tomar tarea (PUT) |
| Pruebas unitarias | `app/src/test` y `backend/*/src/test` |
| APK firmado | `entregables/DeepSourceHoras-firmado.apk` |
| GitHub | Ramas `main`, `desarrollo` y una `feature/...` por cada parte |
