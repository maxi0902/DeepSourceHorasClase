# DeepSource Horas

App para que los trabajadores de DeepSource registren las horas que dedican a las tareas de sus proyectos.
DSY1105 Desarrollo de Aplicaciones Móviles · Grupo 2 · Socio formador: DeepSource.

## Integrantes

| Integrante | Tema a cargo |
|---|---|
| Constanza Sarmiento | Entorno de desarrollo y cómo levantar el proyecto |
| Camila Cornejo | La app funcionando y el APK firmado |
| Tomás Sebach | Arquitectura MVVM y microservicio ms-usuarios |
| Maximiliano Morales ([@maxi0902](https://github.com/maxi0902)) | Microservicio ms-proyectos: tablas, endpoints y reglas |
| Rodrigo Valdivia | Consumo de los microservicios en tiempo real y API externa |
| José Salas | Persistencia remota y pruebas unitarias |

El trabajo se organizó en ramas `feature/...` que se unen a `desarrollo` y luego a `main` (ver el historial de ramas del repositorio).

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
   La primera vez espera a que aparezca en la consola **"Datos de prueba: 7 proyectos, 29 tareas…"** antes de usar la app.
3. **La plataforma web**: abrir `http://localhost:8082` en el navegador.
4. **La app**: abrir esta carpeta en Android Studio, esperar a Gradle, elegir el emulador y apretar Run ▶.

Si `./mvnw` dice que no encuentra Java o que la versión no sirve, en esa terminal hay que apuntar `JAVA_HOME` al JDK de Android Studio:
- Git Bash: `export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"`
- PowerShell: `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"`

## Usuarios de prueba

La clave de todos es `horas123`.

| Usuario | Correo | Rol |
|---|---|---|
| Luis Gómez | luis.gomez@deepsource.cl | Trabajador (`DEV`, está en los 7 proyectos) |
| **Ana Pérez** | ana.perez@deepsource.cl | **Líder** (`LEADER`) |
| Camila Torres | camila.torres@deepsource.cl | Trabajador |
| Diego Fuentes | diego.fuentes@deepsource.cl | Trabajador |
| Javiera Muñoz | javiera.munoz@deepsource.cl | Trabajador |
| Matías Herrera | matias.herrera@deepsource.cl | Trabajador |
| **Sofía Rojas** | sofia.rojas@deepsource.cl | **Practicante** (`PRACTICANTE`) |
| **Pedro Soto** | pedro.soto@deepsource.cl | **Administrador** (`ADMIN`) |

Las horas de prueba son de los últimos 10 días hábiles, contados desde el día en que se crea la base. Hoy Luis tiene 5h 30m, y Diego, Matías y Sofía no han registrado (Equipo dice "3 de 6 registraron hoy").

### Los 4 roles

| Rol | Pestañas | Qué puede hacer |
|---|---|---|
| Practicante | Hoy, Proyectos, Semana, Perfil | Registra horas solo en las tareas que le asignan (no ve el botón Tomar). Toda cuenta nueva parte con este rol |
| Trabajador | Hoy, Proyectos, Semana, Perfil | Registra horas y toma tareas disponibles |
| Líder | + Equipo | Lo mismo que el trabajador, más las horas de su equipo |
| Administrador | Usuarios, Perfil | No registra horas: lista las cuentas, les cambia el rol y las borra |

En el código cada rol es una clase (`model/Rol.kt`): `Rol` es abstracta, `Practicante`, `Trabajador` y `Administrador` heredan de ella, y `Lider` hereda de `Trabajador`. Cada una sobrescribe sus permisos y `pestanas()`, y la app solo le pregunta al rol (polimorfismo), sin `if` por perfil.

**Para reiniciar los datos** (por ejemplo, la mañana de la presentación): detener los dos microservicios, borrar `backend/ms-usuarios/usuarios.db` y `backend/ms-proyectos/proyectos.db`, y volver a levantarlos.

## Pantallas de la app

- **Login**: valida el correo y la clave, y entra con ms-usuarios a la primera pantalla de su rol. La sesión queda guardada en DataStore.
- **Crear cuenta**: nombre, correo, cargo, contraseña y confirmación. Crea la cuenta como Practicante (409 si el correo ya existe).
- **Recuperar contraseña**: paso 1 pide el correo y ms-usuarios crea un código de 6 números que vence en 15 minutos; paso 2 pide el código y la contraseña nueva. Como no tenemos servidor de correo, el microservicio devuelve el código y la app lo muestra en pantalla (en una app publicada llegaría por correo).
- **Editar perfil** (desde Perfil): cambia el nombre y el cargo en ms-usuarios y actualiza la sesión local.
- **Usuarios** (solo el administrador): filtros por rol, cambiar el rol de cada persona y borrar cuentas (con confirmación).
- **Hoy**: el total del día, la barra por proyecto, las horas de la semana, el aviso si hoy es feriado y los registros (tocar uno lo corrige; el basurero lo borra).
- **Registrar horas / Corregir registro**: proyecto, tarea (solo tus tareas abiertas), día (Hoy, Ayer u Otro día con calendario), horas, minutos, tipo de hora y descripción.
- **Proyectos**: buscador, filtros En curso / Completado / Retrasado y horas de la semana por proyecto.
- **Detalle del proyecto**: datos, Mis tareas (con + para registrar) y Disponibles (botón Tomar).
- **Semana**: total, horas esperadas sin los feriados, gráfico de lunes a domingo, detalle del día y tabla por proyecto.
- **Equipo** (solo el líder): quién registró hoy y las horas de la semana de cada integrante.
- **Perfil**: botón Editar perfil, foto con cámara o galería, modo oscuro (la app parte en oscuro y aquí se apaga), recordatorio de las 18:00 (una notificación si te faltan horas, con el botón Probar ahora) y cerrar sesión.

## Cómo está ordenado el código

**App** (`app/src/main/java/com/example/deepsourcehorasclase`, MVVM):
- `model/`: los datos.
  - Data classes del JSON: `Usuario`, `Proyecto`, `Tarea`, `Registro`, `Feriado`.
  - `Rol.kt`: los 4 roles con herencia y polimorfismo. `Resultado.kt` y `LoginResult.kt`: clases selladas para el resultado de cada llamada.
  - `CalculosHoras.kt` y `ValidacionesUsuario.kt`: cálculos y validaciones como funciones puras (los ViewModel las usan, la pantalla solo muestra el error).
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
  - Cobertura (JaCoCo): `./gradlew createDebugUnitTestCoverageReport` y abrir `app/build/reports/coverage/test/debug/index.html`. Cubren el 94,5% del código lógico (model 98,6%, repository 98,2% y viewmodel 92,7%).
- **Microservicios** (JUnit 5 + Mockito), en cada carpeta:
  - Terminal: `./mvnw test`.
  - IntelliJ: clic derecho en `src/test/java` → Run.

| Dónde | Pruebas | Qué revisan |
|---|---|---|
| App | 141 | Repositorios con la API simulada (login, cuentas, registros, proyectos, feriados con Room primero), los ViewModel (Login, Crear cuenta, Recuperar contraseña, Editar perfil, Usuarios, Hoy y Registrar, Proyectos y Detalle, Semana, Equipo y Perfil, como PostViewModelTest de la guía 15), los 4 roles, el CSV, el recordatorio y todos los cálculos y validaciones |
| ms-usuarios | 14 | Login con BCrypt, registro (409 si el correo existe), editar perfil, cambiar rol, borrar, y el código de recuperación (correcto, incorrecto y vencido) |
| ms-proyectos | 11 | Tomar tareas (409 si ya tienen dueño), no borrar lo que tiene horas, liberar tareas, filtros, crear y corregir registros |

## APK firmado

El APK firmado está en **`entregables/DeepSourceHoras-firmado.apk`**.

**Para qué sirve firmarlo.** Android solo instala apps firmadas, y la firma prueba quién hizo la app. Para publicar o actualizar la app siempre hay que usar la misma llave.

**La llave.** Está en `firma/deepsource-horas.jks`, con el alias `deepsource` (las contraseñas están en el `signingConfigs` de `app/build.gradle.kts`). La llave está aquí para que todo el grupo pueda generar el APK. En una app real, la llave y sus contraseñas **nunca** se suben a GitHub, y si se pierde la llave ya no se puede actualizar la app en Play Store.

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
| POO: clases, herencia, polimorfismo y excepciones | App: `model/Rol.kt`, `Resultado`, `LoginResult` y el `try/catch` de los repositorios. Microservicio: `UsuarioException` abstracta con `NoEncontradoException`, `CorreoDuplicadoException` y `CodigoInvalidoException`, que el `GlobalExceptionHandler` responde según su código |
| 4 roles con privilegios distintos | Practicante, Trabajador, Líder y Administrador (ver "Los 4 roles") |
| Login, registro, recuperar contraseña y editar perfil | `LoginScreen`, `RegistroUsuarioScreen`, `RecuperarClaveScreen`, `EditarPerfilScreen` |
| Formularios validados con íconos y mensajes | `view/components/CampoTexto` (ícono rojo y mensaje con ícono si hay error, ícono verde si está bien), validaciones en `model/ValidacionesUsuario.kt` y `CalculosHoras.kt` |
| Animaciones y transiciones | Transiciones entre pantallas en `AppNavigation`, pasos de Recuperar contraseña con `AnimatedContent`, check con resorte en `MensajeExito`, filas animadas en Usuarios, gráfico de Semana y botones |
| Material 3, navegación y estado desacoplado | Todas las pantallas (`view/`) con su ViewModel y StateFlow (`viewmodel/`) |
| Almacenamiento local | Room (`model/local/AppDatabase`, feriados) y DataStore (`AjustesDataStore`, `SesionDataStore`) |
| Recursos nativos | Cámara y galería en Perfil (permiso CAMERA), recordatorio con notificación (permiso POST_NOTIFICATIONS y WorkManager) y compartir el CSV de Semana |
| Consumo de API externa | `model/remote/ApiFeriados` + `FeriadoRepository` (date.nager.at) |
| Microservicios en Spring Boot | `backend/ms-usuarios` y `backend/ms-proyectos` |
| Persistencia remota desde la app (CRUD) | Horas: Registrar (POST), Corregir (PUT), Borrar (DELETE) y Tomar tarea (PUT). Cuentas: Crear (POST), Editar perfil y rol (PUT), Listar (GET) y Borrar (DELETE) |
| Pruebas unitarias | `app/src/test` y `backend/*/src/test` |
| APK firmado | `entregables/DeepSourceHoras-firmado.apk` |
| GitHub | Ramas `main`, `desarrollo` y una `feature/...` por cada parte |
