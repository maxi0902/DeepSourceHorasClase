# Evaluación Parcial 5: diseño

Grupo 2 · DSY1105 · DeepSource Horas · escrito el 23 de noviembre de 2026

## 1. Para qué es

- **Cuándo:** el jueves 26 de noviembre de 2026. Vale un 24% y es una defensa individual de 15 minutos para cada uno de los 6 integrantes (Tomas, Rodrigo, Maxi, Cony, Jose y Camila).
- **Qué pide el profe:** tener cerca del **80% de la app completa** (`AndroidStudioProjects/AppDeepSourceHoras_Grupo2`, que es el "mapa" de cómo debe quedar) dentro de la **app de clase** (`AndroidStudioProjects/DeepSourceHorasClase`, la que se entrega).
- **Qué agrega la pauta de Duoc** (`Ev. Parcial 5_Estudiante_Presentación_ DSY1105.pdf`): microservicios propios en Spring Boot, consumo de una API externa con Retrofit, persistencia remota manejada desde la app (insertar, actualizar y eliminar), pruebas unitarias, APK firmado, documentación técnica, GitHub con commits y ramas, y Trello.
- **Cómo evalúa el profe** (se lo dijo directamente al grupo): no va a pedir modificar código en vivo. Se presenta lo nuevo y se responden preguntas técnicas. Si pide ver algo en el código, hay que saber en qué archivo y en qué parte está. La pauta de Duoc sí trae ese ítem (IE 3.1.3), pero el profe no la sigue al pie de la letra. Por si acaso, el código queda fácil de extender, y el material de estudio incluye 2 o 3 cambios de práctica (agregar un endpoint, agregar un campo y agregar una prueba).
- **Por qué hay una plataforma web:** DeepSource no le entregó al grupo una API ni un sandbox de su base de datos. Por eso se construye una plataforma web simple que hace de "sistema de DeepSource". Ahí el líder crea proyectos y tareas, y los trabajadores las ven y las toman desde la app.

## 2. Objetivos, lo que no se hace y lo que sería un fracaso

**Objetivos**
1. Dos microservicios en Spring Boot (`ms-usuarios` y `ms-proyectos`), cada uno con su propia base de datos.
2. Una plataforma web simple, servida por `ms-proyectos`. Desde ella el líder crea proyectos, asigna personas a cada proyecto y crea tareas.
3. Que la app de clase llegue a unas 13 de las 16 pantallas del prototipo, siguiendo su estructura actual (`model` / `viewmodel` / `view`).
4. Que la app consuma los microservicios con Retrofit, incluyendo insertar, actualizar y eliminar registros de horas, y tomar tareas.
5. Que la app consuma una API externa con Retrofit: los feriados de Chile desde `date.nager.at`, con una copia guardada en Room.
6. Pruebas unitarias en la app (Kotest + MockK, como en la guía 15) y en los microservicios (JUnit 5 + Mockito).
7. El APK firmado con una llave propia y el paso a paso documentado.
8. Un README con cómo levantar todo, la lista de endpoints y cómo correr las pruebas, además de ramas y commits ordenados en GitHub.

**Lo que no se hace (queda para el examen final)**
- El widget (pantallas 13 y 14), las notificaciones (pantalla 15) y los recordatorios del líder (la campana y el botón "Enviar recordatorio").
- Fijar proyectos, "Deshacer" en los Snackbar, el diseño para tablet (NavigationRail o Drawer) y exportar a PDF.
- El login en la plataforma web, crear usuarios desde la web, JWT, Eureka y el API Gateway.

**Sería un fracaso aunque el código funcione si:**
- La app **se cae** cuando los microservicios no están encendidos o no hay internet. La pauta dice que si la app no corre, no se evalúa nada de lo que viene después. Siempre debe mostrar un mensaje y nunca cerrarse.
- El código no sigue la estructura de la app de clase: las carpetas `model`, `viewmodel` y `view`, y los comentarios solo del tipo `//Este es el bloque de ...`.
- Hace falta instalar algo raro en el computador del laboratorio, como un servidor MySQL. La base de datos debe ser un archivo SQLite.
- Algo no se puede explicar: cada archivo nuevo tiene que poder encontrarse y explicarse en una frase.

## 3. Restricciones

- **Android:** AGP 9.0.1, compileSdk 36, Kotlin 2.2.10 y Compose BOM 2026.02.01 (las versiones actuales del proyecto). El Android Studio del usuario no soporta versiones más nuevas.
- **Emulador:** se prueba solo en `emulator-5554`. Nunca se instala ni se corre nada en el teléfono físico RFCT31CP8PF.
- **Comentarios:** solo `//Este es el bloque de ...` encima de cada bloque, tanto en Kotlin como en Java. Nada de comentarios al final de una línea ni explicaciones largas.
- **Estilo de alumno:** los ViewModel crean sus propios repositorios, sin inyección de dependencias ni Factory. Los AndroidViewModel van como en el ejemplo AdoptaUnCompa del profe. Retrofit se usa como en la guía 14 (`object RetrofitInstance` con `by lazy` y funciones `suspend` que devuelven el modelo directo) y las pruebas como en la guía 15 (`StringSpec`, `mockk`, `coEvery` y un repositorio "Testable" que recibe la API simulada).
- **Microservicios:** igual que `Documents/Fullstack/MicroservicioMascotas _V2`, el del ramo Fullstack:
  - Spring Boot 4.0.6, Java 21 y Maven Wrapper (`mvnw`);
  - `spring-boot-starter-web`, `data-jpa`, `validation`, Lombok, `sqlite-jdbc`, `hibernate-community-dialects` y `spring-boot-starter-flyway`;
  - las carpetas `controller` / `service` / `repository` / `model` / `component`;
  - `@CrossOrigin(origins = "*")`, rutas `/api/v1/...` y `ResponseEntity`.
- **Red del emulador:** la app ve el computador en `10.0.2.2`. Como es HTTP sin cifrar, el manifest lleva `android:usesCleartextTraffic="true"`.
- **Plazo:** construir y verificar entre el lunes 23 y el miércoles 25, dejando tiempo para que el grupo estudie.

## 4. Enfoques considerados

| Enfoque | A favor | En contra | Decisión |
|---|---|---|---|
| **1. La app de clase como base y 2 microservicios** | Sigue la estructura que el grupo conoce y que el profe vio crecer. "Microservicios" en plural, como pide la pauta. | Para la demo hay que levantar 2 servicios. | **Elegido.** El usuario pidió que el código siga la estructura de la app de clase. No le importa la cantidad de código ("nos aprenderemos lo que sea necesario"). |
| 2. La app de clase y 1 solo microservicio | Más fácil de levantar. | La pauta habla de "cada microservicio desarrollado" y uno solo puede verse corto. | Descartado. |
| 3. La app completa como base, agregándole los microservicios | Llega más rápido al 80%. | Su estructura (`data/`, `ui/`, `logica/`, MainViewModel con eventos) no es la de clase, y el profe no la ha visto. | Descartado: no sigue la estructura de clase. |

Otras decisiones tomadas en la conversación:
- El **líder crea las tareas** en la web y **cada trabajador toma las suyas** en la app. Así se mantiene la pantalla Tomar tareas, que es otra escritura de la app en el microservicio.
- La plataforma es **simple**: solo existe porque no hay un sandbox de DeepSource.

## 5. Arquitectura

```
 Plataforma web (líder)                     App Android (trabajadores)
 http://localhost:8082                      emulador → http://10.0.2.2:8081 / :8082
 crea proyectos y tareas,                   login, ve sus proyectos y tareas,
 asigna personas                            toma tareas, registra/edita/borra horas
        │  fetch()                                    │  Retrofit
        ▼                                             ▼
 ┌──────────────────────────┐            ┌──────────────────────────┐
 │ ms-proyectos  :8082      │            │ ms-usuarios  :8081       │
 │ proyectos, integrantes,  │            │ usuarios, login, equipo  │
 │ tareas, registros        │            │ usuarios.db (SQLite)     │
 │ proyectos.db (SQLite)    │            └──────────────────────────┘
 │ + static/ (la web)       │
 └──────────────────────────┘
 La app además consume la API externa https://date.nager.at (feriados de Chile)
 y guarda una copia en Room.
```

- Los microservicios **no se llaman entre sí**: `ms-proyectos` guarda solo el `usuarioId`, y los nombres los pide la app (o la web) a `ms-usuarios`. Es más simple y cada uno se explica por separado.
- Todo queda en el mismo repositorio de GitHub: la app en la raíz (como hoy) y los microservicios en `backend/ms-usuarios` y `backend/ms-proyectos`.

## 6. Microservicios

### 6.1 ms-usuarios (puerto 8081, `usuarios.db`)

**Entidad `Usuario`:** `id`, `nombre`, `correo` (único), `clave` (hash BCrypt), `perfil` (`LEADER` o `DEV`), `cargo` y `liderId` (puede ser null).
- La clave se guarda con BCrypt (`spring-security-crypto`, solo el `BCryptPasswordEncoder`, como en MiPatita), nunca en texto.
- Las respuestas **nunca** devuelven la clave. Se usa un DTO o `@JsonIgnore`, a elección del constructor.

| Método | Ruta | Para qué | Respuestas |
|---|---|---|---|
| POST | `/api/v1/usuarios/login` | Cuerpo `{correo, clave}`. Lo usa el login de la app. | 200 con el usuario · 401 si no coincide · 400 si faltan datos |
| GET | `/api/v1/usuarios` | Todos los usuarios. La web los usa para asignar personas. | 200 |
| GET | `/api/v1/usuarios/{id}` | Un usuario (por ejemplo, el líder en Detalle de proyecto). | 200 · 404 |
| GET | `/api/v1/usuarios/{id}/equipo` | Los usuarios cuyo `liderId` es `{id}`. Lo usa la pantalla Equipo. | 200 |

**Datos de prueba:** los 6 usuarios de la app completa (Luis, Ana como `LEADER`, Camila, Diego, Javiera y Matías) con la clave `horas123`. Los crea un `UsuarioDataInitializer` (un `CommandLineRunner`, como `MascotaDataInitializer`) si la tabla está vacía. Flyway (`V1__crear_tabla_usuarios.sql`) crea la tabla.

### 6.2 ms-proyectos (puerto 8082, `proyectos.db`)

**Entidades**
- `Proyecto`: `id`, `nombre`, `cliente`, `liderId`, `avance` (0 a 100), `estado` (`EN_CURSO`, `COMPLETADO` o `RETRASADO`), `fechaFin` (texto ISO), `urgente` (boolean) y `color` (por ejemplo `#9B87F5`).
- `ProyectoUsuario`: `id`, `proyectoId` y `usuarioId`. Dice quién está en cada proyecto.
- `Tarea`: `id`, `proyectoId`, `nombre`, `estado` (`BACKLOG`, `TODO`, `DOING` o `DONE`), `urgente` y `usuarioId` (null quiere decir disponible). Cada tarea tiene un solo responsable.
- `Registro`: `id`, `usuarioId`, `proyectoId`, `tareaId`, `fecha` (texto ISO `2026-11-23`), `minutos` (Int), `tipoHora` (`REGULAR`, `EXTRA` o `NO_FACTURABLE`) y `descripcion` (puede ser null).

**Endpoints**

| Método | Ruta | Para qué |
|---|---|---|
| GET | `/api/v1/proyectos` | Todos. Opcional `?usuarioId=1`, que devuelve solo los proyectos donde está esa persona. |
| GET | `/api/v1/proyectos/{id}` | Uno. |
| POST | `/api/v1/proyectos` | Crear (web). |
| PUT | `/api/v1/proyectos/{id}` | Editar, por ejemplo el estado o el avance (web). |
| DELETE | `/api/v1/proyectos/{id}` | Borrar el proyecto, con sus integrantes y tareas (web). |
| GET | `/api/v1/proyectos/{id}/integrantes` | Los `usuarioId` del proyecto (web). |
| POST | `/api/v1/proyectos/{id}/integrantes/{usuarioId}` | Asignar una persona (web). |
| DELETE | `/api/v1/proyectos/{id}/integrantes/{usuarioId}` | Quitar una persona (web). |
| GET | `/api/v1/tareas?proyectoId=1` | Las tareas de un proyecto. |
| POST | `/api/v1/tareas` | Crear una tarea (web). |
| PUT | `/api/v1/tareas/{id}` | Cambiar el estado de una tarea, por ejemplo a Completada (web). |
| PUT | `/api/v1/tareas/{id}/tomar/{usuarioId}` | **El trabajador toma la tarea (app).** Si la tarea ya tiene dueño, responde 409. |
| DELETE | `/api/v1/tareas/{id}` | Borrar (web). |
| GET | `/api/v1/registros?usuarioId=1&desde=2026-11-17&hasta=2026-11-23` | Los registros entre dos fechas. Los 3 filtros son opcionales: la app siempre manda `usuarioId`, y la web los pide todos para la sección "Horas registradas". |
| POST | `/api/v1/registros` | **Crear un registro (app).** |
| PUT | `/api/v1/registros/{id}` | **Corregir un registro (app).** |
| DELETE | `/api/v1/registros/{id}` | **Borrar un registro (app).** |

- **Validaciones con `@Valid`:** `minutos` entre 1 y 1440, y `proyectoId`, `tareaId`, `usuarioId` y `fecha` obligatorios. Cualquier error responde 400 con un mensaje. Se agrega un `GlobalExceptionHandler`, como en Mascotas.
- **Estados de una tarea:**
  - Una tarea creada en la web parte en `TODO` (Abierta), a menos que el líder elija `BACKLOG`.
  - **Tomar** le pone el `usuarioId`. Si la tarea estaba en `BACKLOG`, además la pasa a `TODO`, para que se pueda registrar horas en ella altiro. Esto es lo que se muestra en la demo en vivo.
  - En la web, cada tarea tiene un selector de estado (Backlog, Abierta, En curso o Completada) que hace el `PUT /tareas/{id}`.
  - En la app, **Disponibles** muestra las tareas sin dueño que no están completadas, y **Registrar** solo deja elegir las tuyas en `TODO` o `DOING`.
- **Borrar sin perder horas:**
  - No se puede borrar un proyecto ni una tarea que ya tenga horas registradas: responde 409 con "Tiene horas registradas" y la web muestra el aviso.
  - Si se quita a una persona de un proyecto, sus horas se mantienen y las tareas que tenía en ese proyecto quedan disponibles (`usuarioId = null`).
  - En la app, los nombres y colores de los proyectos salen de `GET /proyectos` (todos). Así un registro siempre encuentra su proyecto aunque la persona ya no esté en él. Si igual no lo encuentra, muestra "Proyecto" y un color gris, nunca se cae.
- **Datos de prueba** (`ProyectoDataInitializer`, solo si las tablas están vacías):
  - los 7 proyectos de la app completa, con sus colores, y las tareas con los nombres del prototipo;
  - Luis está en los 7 proyectos y los demás en 2 o 3 cada uno;
  - cada proyecto tiene tareas asignadas a alguien y tareas disponibles;
  - registros de las **últimas 2 semanas hábiles calculadas desde el día en que se crea la base**. Luis tiene horas "hoy" y Diego y Matías no registraron hoy, para que Equipo diga "3 de 5 registraron hoy".
  - Para reiniciar los datos (por ejemplo, la mañana de la defensa) se borra `proyectos.db` y se vuelve a levantar el servicio. Esto queda en el README.

### 6.3 Plataforma web

- Son archivos estáticos dentro de `ms-proyectos/src/main/resources/static/`: `index.html`, `estilos.css` y `app.js`. Al levantar `ms-proyectos` se abre en `http://localhost:8082`.
- Usa JavaScript simple con `fetch()`, sin frameworks. Se ve en español, con los colores de la app.
- Muestra la lista de proyectos con su estado, sus integrantes y sus tareas (quién tiene cada una o si está disponible).
- Tiene tres formularios:
  - **Nuevo proyecto:** nombre, cliente, líder (selector con los usuarios `LEADER`; por defecto Ana), fecha de entrega, estado, avance, si es urgente y color.
  - **Integrantes:** casillas con los usuarios que trae `ms-usuarios`.
  - **Nueva tarea:** proyecto, nombre, estado inicial (Abierta o Backlog) y si es urgente.
- **Editar, en simple:**
  - cada proyecto tiene un selector de estado y un campo de avance con un botón "Guardar" (`PUT /proyectos/{id}`);
  - cada tarea tiene su selector de estado (`PUT /tareas/{id}`).
  - No hay un formulario aparte para editar.
- Botones para borrar una tarea y borrar un proyecto. Si tienen horas registradas, se muestra el aviso del 409.
- **Sección "Horas registradas"**, para que se vea en la web lo que los trabajadores registran desde la app:
  - las últimas 20 horas registradas, de la más nueva a la más antigua, con quién, proyecto, tarea, día, tipo y tiempo;
  - el total de horas de cada proyecto.
  - Los datos vienen de `GET /registros` sin filtros. Los nombres salen de `ms-usuarios` y de las listas de proyectos y tareas.
- **La web no se actualiza sola** (el usuario no lo quiere). Tiene un botón "Actualizar" arriba que vuelve a pedir todo, y F5 también sirve.
- Si `ms-usuarios` está apagado, muestra un aviso en vez de la lista de personas.

## 7. La app

### 7.1 Carpetas (lo nuevo marcado con +)

```
com/example/deepsourcehorasclase/
├── MainActivity.kt
├── model/
│   ├── Usuario.kt, Proyecto.kt, Tarea.kt, Registro.kt, Feriado.kt, LoginRequest.kt   + (data classes del JSON)
│   ├── Utilidades.kt                       (fechaDeHoy, formatearHoras; se suman fechas de la semana)
│   ├── CalculosHoras.kt                    + funciones puras: totales, esperado de la semana, validaciones
│   ├── local/
│   │   ├── AppDatabase.kt                  (ahora con la tabla de feriados)
│   │   ├── entity/FeriadoEntity.kt         + reemplaza a RegistroEntity
│   │   ├── dao/FeriadoDao.kt               + reemplaza a RegistroDao
│   │   ├── AjustesDataStore.kt             (modo oscuro)
│   │   └── SesionDataStore.kt              + id, nombre, correo, cargo y perfil de quien inició sesión
│   ├── remote/                             + Retrofit (guía 14)
│   │   ├── ApiUsuarios.kt, ApiProyectos.kt, ApiFeriados.kt
│   │   └── RetrofitInstance.kt             object con tres `by lazy`
│   └── repository/
│       ├── UsuarioRepository.kt            + reemplaza a AuthRepository
│       ├── ProyectoRepository.kt           + proyectos y tareas
│       ├── RegistroRepository.kt           (ahora remoto)
│       └── FeriadoRepository.kt            + API externa + copia en Room
├── viewmodel/  LoginViewModel, HorasViewModel (Hoy y Registrar), ProyectosViewModel (Proyectos y Detalle) +,
│               SemanaViewModel +, EquipoViewModel +, PerfilViewModel, AjustesViewModel, SesionViewModel +,
│               RegistroUiState, RegistroErrores
└── view/
    ├── navigation/AppNavigation.kt
    ├── components/ BarraInferior (5 pestañas), CampoTexto, BotonOpcion, BotonRegistrar, ImagenInteligente,
    │               FilaRegistro +, MarcaProyecto +, GraficoSemana +, MensajeError +
    ├── screens/    LoginScreen, HoyScreen, RegistroHorasScreen, ProyectosScreen +, DetalleProyectoScreen +,
    │               SemanaScreen +, EquipoScreen +, PerfilScreen
    └── theme/
```

- `RegistroEntity`, `RegistroDao`, `AuthRepository` y `DatosDePrueba.kt` se **borran**, porque sus datos ahora vienen de los microservicios. Room sigue en uso con los feriados.
- Los repositorios son `open class` con funciones `open`, para poder hacer el "Testable" de la guía 15.
- Si el constructor prefiere separar `HorasViewModel` en uno para Hoy y otro para Registrar, puede hacerlo.

### 7.2 Pantallas

| # prototipo | Pantalla | Qué hace | De dónde salen los datos |
|---|---|---|---|
| 01 | Login | Correo y clave con validación (ya existe). Ingresar llama a `POST /login`. Si sale bien, guarda la sesión en DataStore y va a Hoy. Muestra "Correo o contraseña incorrectos" o "No se pudo conectar con el servidor". Al abrir la app, si ya hay sesión, entra directo a Hoy. | ms-usuarios |
| 02 · 05 | Hoy | El total del día y "de 9h de jornada · faltan…" (ya existe). Se agregan: una barra dividida por proyecto con su color, la lista de registros de hoy (tocar una fila la abre para corregirla y el basurero la borra), la fila "Esta semana Xh de Yh ›" que lleva a Semana, y el aviso "Hoy es feriado: …" si corresponde. El Snackbar "Registraste…" se mantiene. | ms-proyectos y feriados |
| 03 · 04 | Registrar horas / Corregir registro | El usuario aparece fijo ("Luis Gómez (tú)"). Los **proyectos** salen como botones `BotonOpcion` (como hoy): solo los del usuario y no completados. Las **tareas** son solo las del usuario en ese proyecto con estado `TODO` o `DOING`. El **día** se elige con chips Hoy / Ayer / Otro día; "Otro día" abre el `DatePickerDialog` de Material 3 con los días futuros bloqueados, y si el día es feriado se muestra su nombre. Siguen las horas y minutos, el tipo de hora (Regular, Extra o No facturable) y la descripción opcional. El `BotonRegistrar` animado se mantiene. En modo corregir el título es "Corregir registro", el botón dice "Guardar cambios" (PUT) y aparece un botón Eliminar (DELETE). | ms-proyectos y feriados |
| 06 | Proyectos | Buscador por nombre o cliente, chips En curso / Completado / Retrasado, y una fila por proyecto con su color, "Cliente · avance 35%", "⚠ Ticket urgente" y las horas del usuario esta semana. Tocar un proyecto abre el Detalle. | ms-proyectos |
| 07 · 08 | Detalle del proyecto / Tomar tareas | Cliente, líder (su nombre viene de ms-usuarios), fecha de entrega, avance, aviso de urgente y "Tus horas esta semana". Pestañas **Mis tareas** (estado, horas registradas en esa tarea y un botón + que abre Registrar con el proyecto y la tarea ya elegidos) y **Disponibles** (botón "Tomar", que hace el PUT y muestra un Snackbar "Tomaste «…»"). | ms-proyectos y ms-usuarios |
| 09 · 09b | Semana | Flechas para cambiar de semana (no se puede pasar de la actual), el total, "de 45h esperadas · 67%" (lo esperado es 9h por cada día hábil menos los feriados) y un gráfico de barras de lunes a domingo hecho con `Box` y alturas animadas. Tocar un día muestra su detalle por proyecto. Abajo va la tabla "Por proyecto" con horas, % y total. | ms-proyectos y feriados |
| 10 | Exportar | **Última prioridad.** El botón "Exportar" de Semana arma un CSV de la semana y lo comparte. Si no alcanza el tiempo, es lo primero que se saca. | lo que ya tiene Semana |
| 11 | Equipo (solo `LEADER`) | "3 de 5 registraron hoy", "Faltan Diego Fuentes y Matías Herrera." y la lista de integrantes con sus iniciales, nombre, cargo, horas de la semana y "hoy 5h 30m" o "hoy sin registros". | ms-usuarios (equipo) y ms-proyectos (los registros de cada uno) |
| 12 | Perfil | Foto con cámara o galería y el Switch de modo oscuro (ya existen). Se agregan el nombre, el correo y "Cargo · PERFIL" de la sesión, y el botón "Cerrar sesión", que borra la sesión y vuelve al Login. | DataStore |
| 16 | Estados | Cada pantalla tiene un estado cargando (`CircularProgressIndicator`), uno vacío (un mensaje que explica qué pasa) y uno de error del servidor ("No se pudo conectar con el servidor" con un botón "Reintentar"). | — |

**Barra de abajo:** Hoy, Proyectos, Semana, Equipo (solo si el perfil es `LEADER`) y Perfil, con `popUpTo("hoy")` y `launchSingleTop`, como ahora.

### 7.3 Datos locales y remotos

- **Retrofit (guía 14):**
  - `RetrofitInstance` es un `object` con tres APIs `by lazy`: `usuarios` (`http://10.0.2.2:8081`), `proyectos` (`http://10.0.2.2:8082`) y `feriados` (`https://date.nager.at`);
  - las funciones son `suspend` y devuelven el modelo, y para borrar se usa `Response<Unit>`;
  - el manifest lleva el permiso `INTERNET` y `usesCleartextTraffic`.
- **Feriados (primero Room, después la API):** `FeriadoRepository.feriadosDelAnio(anio)`:
  1. Si Room ya tiene los feriados de ese año, devuelve esos y **no llama a la API**.
  2. Si no, los pide a la API, guarda en Room los que son `global = true` y los devuelve.
  3. Si la API falla y Room está vacío, devuelve una lista vacía, y Semana muestra "Sin conexión: la meta no descuenta feriados". Nunca se cae.
- **DataStore:**
  - `ajustes` guarda el modo oscuro (ya existe);
  - `sesion` guarda el id, nombre, correo, cargo y perfil.
- **Manejo de errores:** toda llamada remota va dentro de `try/catch` en el ViewModel (como el `fetchPosts` de la guía 14) y deja `error = "No se pudo conectar con el servidor"` en el estado de la pantalla.

### 7.4 Cálculos y validaciones (en `model/CalculosHoras.kt`, funciones puras que se prueban)

- **El total del día y el total de la semana.**
- **Las horas esperadas de la semana:** 9 horas por cada día hábil, menos los feriados.
- **Los días de la semana de una fecha,** de lunes a domingo.
- **Las validaciones del formulario:**
  - las mismas que hoy: falta proyecto, falta tarea, horas entre 0 y 24, minutos entre 0 y 59 y al menos 1 minuto;
  - y dos nuevas: "No puedes registrar horas en días futuros" y "Con este registro superarías 24h en el día" (suma lo ya registrado ese día; si se está corrigiendo un registro, no se cuenta a sí mismo).

## 8. Pruebas

**App** (`app/src/test`): Kotest `StringSpec`, MockK y `kotlinx-coroutines-test`, con las mismas versiones que funcionaron en la app completa con AGP 9.0.1. JUnit 5 se activa con `useJUnitPlatform()`.
- `UsuarioRepositoryTest`: el login correcto y el login con error, con la `ApiUsuarios` simulada.
- `RegistroRepositoryTest`: listar, crear, corregir y borrar con la `ApiProyectos` simulada (`coEvery` y `coVerify`).
- `ProyectoRepositoryTest`: tomar una tarea.
- `FeriadoRepositoryTest`: la API y el DAO se simulan. Revisa tres casos:
  - si Room ya tiene feriados, no se llama a la API (`coVerify(exactly = 0)`);
  - si Room está vacío, se pide a la API y se guarda solo lo `global`;
  - si la API falla y Room está vacío, devuelve una lista vacía sin caerse.
- `CalculosHorasTest`: los totales, lo esperado con feriados y cada regla de validación.

**Microservicios** (`src/test`, con `spring-boot-starter-test`): JUnit 5 y Mockito sobre los service, con el repository simulado.
- `UsuarioServiceTest`: login correcto, clave incorrecta y correo que no existe.
- `TareaServiceTest`: tomar una tarea libre y tomar una que ya tiene dueño (409).
- `RegistroServiceTest`: crear y corregir un registro.

Todas tienen que pasar, y el README explica cómo correrlas, tanto en Android Studio e IntelliJ como en la terminal.

## 9. APK firmado

1. El constructor crea la llave `firma/deepsource-horas.jks` con el alias `deepsource`. Usa `keytool`, que viene con el JDK de Android Studio y hace lo mismo que el asistente.
2. Agrega un `signingConfigs { create("release") { ... } }` en `app/build.gradle.kts`, con las contraseñas, y se lo asigna al `buildType` `release`. Así `./gradlew assembleRelease` genera el APK firmado igual en cualquier computador del grupo, y el constructor puede generarlo y verificarlo.
3. El APK queda en `app/build/outputs/apk/release/app-release.apk` y se copia a `entregables/DeepSourceHoras-firmado.apk`.
4. El README explica las **dos formas**, que dan el mismo resultado: el asistente **Build → Generate Signed App Bundle or APK → APK** (la que se muestra en la defensa) y el `signingConfigs` con Gradle.
3. El README explica cada paso: qué es la llave, el alias y las contraseñas, por qué no se pierde, `release` comparado con `debug`, y cómo verificar la firma con `apksigner verify --print-certs`.
- La versión pasa a `versionCode = 2` y `versionName = "2.0"`.
- **Ojo:** el APK apunta a `10.0.2.2`, así que solo funciona en el emulador del mismo computador donde están corriendo los microservicios.

## 10. GitHub y Trello

- Se crea una rama `desarrollo` a partir de `main`, y una rama por cada parte (`feature/microservicios`, `feature/plataforma-web`, `feature/retrofit-login`, `feature/hoy-registrar-remoto`, `feature/proyectos`, `feature/semana`, `feature/equipo`, `feature/pruebas`, `feature/apk-firmado`). Cada una se une a `desarrollo` con `--no-ff`, para que en GitHub se vean las ramas, y al final `desarrollo` se une a `main`.
- Hay un commit por paso, en español, siguiendo el estilo de los 7 que ya existen.
- Subir a GitHub (`git push`) se hace **solo después de que el usuario dé el OK**.
- **Lo hace el grupo:** invitar a los otros 5 como colaboradores, que cada uno haga al menos un commit propio y armar el tablero de Trello. Se les entrega la lista de tarjetas, que son las partes de este diseño.

## 11. Documentación y material de estudio

- **`README.md` en la raíz:**
  - qué es la app;
  - qué hay que tener instalado (JDK 21, IntelliJ o la terminal, y Android Studio);
  - cómo levantar los 2 microservicios (`mvnw spring-boot:run`, o Run en IntelliJ);
  - cómo abrir la web, la app y las pruebas;
  - la tabla de endpoints;
  - el APK firmado;
  - los usuarios de prueba y cómo reiniciar los datos.
- **Después del código** (otra etapa, que no es parte de este diseño): el material de estudio para los 6, con qué se presenta como nuevo, dónde está cada cosa (archivo y líneas) y las preguntas técnicas con su respuesta.

## 12. Orden de trabajo (por prioridad)

1. `ms-usuarios` y `ms-proyectos`, con sus datos de prueba, probados con peticiones reales.
2. La plataforma web.
3. En la app: Retrofit, el login real, la sesión y la barra de 5 pestañas.
4. Hoy y Registrar remotos (crear, corregir y borrar) y los feriados (API más Room).
5. Proyectos, Detalle y Tomar tareas.
6. Semana, con el detalle del día.
7. Equipo.
8. Las pruebas de la app y de los microservicios.
9. El APK firmado, el README y las ramas.
10. Exportar CSV, solo si sobra tiempo.

Al terminar cada paso se prueba en `emulator-5554`, con los microservicios encendidos y también apagados para revisar que la app no se caiga.

## 13. Lo que queda a criterio del constructor

- Los nombres exactos de las funciones, de los DTO y de los archivos de Flyway.
- Si la clave se oculta con un DTO o con `@JsonIgnore`.
- La forma exacta de las rutas con argumentos en la navegación. Por ejemplo, `registro?registroId=5&proyectoId=2&tareaId=7` o rutas separadas.
- Cómo armar el gráfico de Semana, siempre que sea con Compose simple (`Box` o `Canvas`).
- Los nombres de las tareas y la cantidad exacta de registros de prueba, mientras se cumplan los casos de la sección 6.2.
- El diseño visual de la web, siempre que sea simple y en español.

## 14. Decisiones que tomé yo (para que el usuario las revise)

1. **2 microservicios** (`ms-usuarios` y `ms-proyectos`). Fue mi recomendación y el usuario no la objetó.
2. **SQLite con Flyway y un DataInitializer**, igual que el microservicio de Mascotas, para que nadie tenga que instalar MySQL.
3. **Room deja de guardar los registros** (ahora están en el servidor) y pasa a guardar la copia de los feriados. DataStore guarda el modo oscuro y la sesión.
4. **La web la sirve el mismo `ms-proyectos`** y no tiene login.
5. **El día se elige con el `DatePickerDialog` de Material 3** y no con el calendario propio de la app completa: es más simple. Lo que se pierde es la marca de "día con horas" en el calendario.
6. **Exportar es la última prioridad** y solo en CSV.
7. **La llave del APK (`.jks`) se sube al repositorio privado** y sus contraseñas van en el `signingConfigs` de `build.gradle.kts`, para que cualquiera del grupo pueda generar el APK. En una app real la llave y las contraseñas nunca se suben; esto se dice en el README.
8. **Todo va en el mismo repositorio**, con los microservicios en `backend/`.
9. **Los estados de las tareas:** se crean como Abierta, Tomar pasa una tarea de Backlog a Abierta, y la web cambia el estado con un selector.
10. **No se borra lo que tiene horas:** responde 409. Quitar a una persona de un proyecto mantiene sus horas y libera sus tareas.
11. **La web tiene un selector de líder** al crear un proyecto, y para editar solo el estado y el avance (sin un formulario aparte).
12. **Feriados:** primero Room y después la API.

**Lo que confirmó el usuario el 23 de noviembre:**
- 13 de las 16 pantallas (el widget y las notificaciones quedan fuera).
- SQLite.
- La web y la app comparten los mismos microservicios y la misma base de datos, para mostrarlo en vivo.
- Se agrega la sección "Horas registradas" en la web, **sin** que la página se actualice sola.
