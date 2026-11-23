# Evaluación 5: plan de implementación

> **Para agentes:** SUB-SKILL REQUERIDA: usar superpowers:subagent-driven-development (recomendado) o superpowers:executing-plans para ejecutar este plan tarea por tarea. Los pasos usan casillas (`- [ ]`) para el seguimiento.

**Objetivo:** que la app de clase llegue al ~80% de la app completa, conectada con 2 microservicios Spring Boot (y una web simple para el líder), más la API de feriados, las pruebas, el APK firmado y la documentación.

**Arquitectura:**
- `backend/ms-usuarios` (puerto 8081) y `backend/ms-proyectos` (puerto 8082), en Spring Boot con SQLite.
- La web es estática y la sirve `ms-proyectos`.
- La app Android sigue la estructura `model` / `viewmodel` / `view`, consume los dos servicios y `date.nager.at` con Retrofit, guarda los feriados en Room y la sesión y el modo oscuro en DataStore.

**Tecnologías:**
- **Microservicios:** Spring Boot 4.0.6, Java 21, JPA, SQLite, Flyway, Lombok, Validation, spring-security-crypto, y JUnit 5 + Mockito para las pruebas.
- **App:** Kotlin 2.2.10, Compose (BOM 2026.02.01), Retrofit 3.0.0 con Gson, Room 2.8.4, DataStore 1.1.0, y Kotest 6.2.5 + MockK 1.14.9 + coroutines-test 1.10.2 para las pruebas.

**Diseño:** `docs/diseno/2026-11-23-evaluacion-5-diseno.md` (léanlo antes de cada tarea; el plan argumenta desde ahí).

## Restricciones globales

- **Comentarios:** solo `//Este es el bloque de ...` encima de cada bloque, en Kotlin y en Java. En el HTML va `<!-- Este es el bloque de ... -->` y en el JS `//Este es el bloque de ...`. No van comentarios al final de una línea ni explicaciones largas.
- **Estructura de la app:**
  - `model/` guarda los datos: data classes, `local/` y `remote/` (nuevo), `repository/` y `CalculosHoras.kt`;
  - `viewmodel/`;
  - `view/`, con `screens/`, `components/`, `navigation/` y `theme/`.
- **Estilo de alumno:**
  - los ViewModel son `AndroidViewModel` y crean sus repositorios;
  - no hay Factory, Hilt ni DI;
  - Retrofit va como en la guía 14: `object RetrofitInstance` con `by lazy` y funciones `suspend` que devuelven el modelo;
  - las pruebas van como en la guía 15: Kotest `StringSpec`, `mockk`, `coEvery` y `runTest`.
- **Repositorios de la app:** `open class` que reciben la API por el constructor, con un valor por defecto (por ejemplo `class RegistroRepository(private val api: ApiProyectos = RetrofitInstance.proyectos)`). Así la prueba les pasa la API simulada, que es la misma idea del "Testable" de la guía 15.
- **Versiones Android:** AGP 9.0.1 y compileSdk/targetSdk 36. **minSdk pasa de 24 a 26**, para usar `java.time.LocalDate`. `versionCode = 2` y `versionName = "2.0"`.
- **Microservicios:** igual que `C:\Users\Maxit\Documents\Fullstack\MicroservicioMascotas _V2`:
  - copiar de ahí `mvnw`, `mvnw.cmd` y `.mvn/wrapper/maven-wrapper.properties`;
  - el mismo `pom.xml` base, más `spring-security-crypto` (solo en ms-usuarios) y `spring-boot-starter-test`;
  - `application.properties` con `spring.jpa.hibernate.ddl-auto=none`, `spring.flyway.enabled=true` y `spring.jpa.show-sql=true`;
  - las rutas `/api/v1/...`, `@CrossOrigin(origins = "*")` y `ResponseEntity`.
- **Paquetes Java:** `com.deepsource.usuarios` y `com.deepsource.proyectos`, con las subcarpetas `controller`, `service`, `repository`, `model`, `component` y `exception`.
- **Formato de los datos:**
  - fechas como texto ISO `yyyy-MM-dd`;
  - tiempo en minutos (`Int`);
  - tipo de hora `REGULAR`, `EXTRA` o `NO_FACTURABLE`, que en pantalla se ve como "Regular", "Extra" o "No facturable";
  - estados de proyecto `EN_CURSO`, `COMPLETADO` o `RETRASADO`, y de tarea `BACKLOG`, `TODO`, `DOING` o `DONE`;
  - perfil `LEADER` o `DEV`.
- **Datos de prueba:** clave `horas123` para todos. Los ids son 1 Luis Gómez, 2 Ana Pérez (LEADER), 3 Camila Torres, 4 Diego Fuentes, 5 Javiera Muñoz y 6 Matías Herrera. Todos los DEV tienen `liderId = 2`.
- **Pruebas manuales:** solo en `emulator-5554` (`adb -s emulator-5554 ...`). **Nunca** en el teléfono `RFCT31CP8PF`.
- **URLs:** en la app, `http://10.0.2.2:8081`, `http://10.0.2.2:8082` y `https://date.nager.at`. En la web, `/api/v1` (mismo servidor) para proyectos y `http://localhost:8081/api/v1` para usuarios.
- **Mensaje de error de red (texto exacto):** "No se pudo conectar con el servidor", con el botón "Reintentar". La app nunca se cae con los servicios apagados.
- **Git:**
  - cada grupo de tareas va en su rama `feature/...` desde `desarrollo` y se une con `git merge --no-ff`;
  - los commits van en español y terminan con la línea `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`;
  - **nada de `git push` sin el OK del usuario**;
  - `backend/**/target/` y `backend/**/*.db` van al `.gitignore`.
- **Ramas:** Tareas 1–3 `feature/microservicios` · 4 `feature/plataforma-web` · 5–6 `feature/retrofit-login` · 7–9 `feature/hoy-registrar-remoto` · 10 `feature/proyectos` · 11 `feature/semana` · 12 `feature/equipo` · 13 `feature/apk-firmado` · 14 `feature/exportar`.
- **Compilar siempre:** al terminar cada tarea, `./gradlew.bat assembleDebug` y `testDebugUnitTest` (o `./mvnw test`) tienen que compilar y pasar. No se deja código a medias entre tareas.
- **Estados de cada pantalla con datos remotos:**
  - mientras `cargando`, un `CircularProgressIndicator` centrado;
  - con `error != null`, `MensajeError(error, onReintentar)`;
  - con la lista vacía, un texto que explica qué pasa ("Aún no registras horas hoy.", "No tienes proyectos con este filtro.", "No hay tareas disponibles.", "No tienes integrantes a cargo.").

## Lo que más hay que vigilar

1. **Microservicios apagados con la app abierta en cualquier pantalla:** la app muestra "No se pudo conectar con el servidor" y "Reintentar", y nunca se cierra. Cada tarea de pantalla (6 y 9 a 12) tiene un paso de verificación con el servicio detenido.
2. **Doble toque en Registrar, Guardar cambios o Tomar:** se crearían dos registros o se harían dos PUT. Mientras `guardando`/`tomando` es true, la función del ViewModel retorna sin hacer nada (Tareas 9 y 10).
3. **Un registro cuyo proyecto o tarea ya no aparece** (la persona fue quitada del proyecto o el mapa no lo tiene): se muestra "Proyecto" o "Tarea" con color gris, sin `!!` ni excepción. La prueba `proyectoDe` y `nombreTarea` está en la Tarea 7.
4. **Horas o minutos con espacios, ceros a la izquierda o vacíos** ("08", " 2", "" con minutos "30"): se aceptan con `trim()`, y "" cuenta como 0. Las pruebas están en la Tarea 7.
5. **Fechas en el borde:** domingo (la semana empieza el lunes anterior), un feriado en fin de semana (no descuenta), no avanzar más allá de la semana actual y no registrar en días futuros. Las pruebas están en la Tarea 7 y la verificación en la 11.

---

## FASE A: microservicios y web

### Tarea 1: ms-usuarios

**Archivos:**
- Crear: `backend/ms-usuarios/` con `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, `src/main/resources/application.properties`, `src/main/resources/db/migration/V1__crear_tabla_usuarios.sql`.
- Crear (en `src/main/java/com/deepsource/usuarios/`): `MsUsuariosApplication.java`, `model/Usuario.java`, `model/LoginRequest.java`, `repository/UsuarioRepository.java`, `service/UsuarioService.java`, `controller/UsuarioController.java`, `component/UsuarioDataInitializer.java`, `exception/GlobalExceptionHandler.java`.
- Prueba: `src/test/java/com/deepsource/usuarios/service/UsuarioServiceTest.java`.
- Modificar: `.gitignore` de la raíz (agregar `backend/**/target/` y `backend/**/*.db`).

**Interfaces:**
- Produce (JSON): `Usuario {id, nombre, correo, perfil, cargo, liderId}`. **Nunca** sale `clave` (`@JsonIgnore`).
- Endpoints (`/api/v1/usuarios`):
  - `POST /login` con `{correo, clave}`: 200 con el Usuario, 401 si no coincide o 400 si falta un campo;
  - `GET /` (todos);
  - `GET /{id}` (200 o 404);
  - `GET /{id}/equipo`.
- Tabla `usuarios(id INTEGER PK AUTOINCREMENT, nombre, correo UNIQUE NOT NULL, clave NOT NULL, perfil, cargo, lider_id INTEGER)`.

- [ ] **Paso 1: crear el proyecto y la rama.** `git checkout -b feature/microservicios desarrollo`. Copiar `mvnw`, `mvnw.cmd` y `.mvn/` desde Mascotas. El `pom.xml` es el de Mascotas con `groupId com.deepsource`, `artifactId ms-usuarios`, más `spring-security-crypto` y `spring-boot-starter-test` (scope test). `application.properties`: `server.port=8081`, `spring.datasource.url=jdbc:sqlite:usuarios.db`, más las 3 propiedades globales.
- [ ] **Paso 2: escribir la prueba que falla.** `UsuarioServiceTest` con `@ExtendWith(MockitoExtension.class)`, `@Mock UsuarioRepository` y `@InjectMocks UsuarioService`:
  ```java
  @Test void loginCorrectoDevuelveElUsuario()      // findByCorreo devuelve un Usuario con clave = BCrypt("horas123") → login("luis.gomez@deepsource.cl","horas123") no es null y su nombre es "Luis Gómez"
  @Test void loginConClaveIncorrectaDevuelveNull() // mismo usuario, login(..., "otra") == null
  @Test void loginConCorreoQueNoExisteDevuelveNull() // findByCorreo → Optional.empty() → null
  ```
- [ ] **Paso 3: correrla para verla fallar.** `cd backend/ms-usuarios && ./mvnw -q test`. Debe fallar porque `UsuarioService` no existe.
- [ ] **Paso 4: implementar el modelo, el repositorio y el servicio.**
  - `UsuarioRepository extends JpaRepository<Usuario,Integer>` con `Optional<Usuario> findByCorreo(String)` y `List<Usuario> findByLiderId(Integer)`.
  - `UsuarioService`: `Usuario login(String correo, String clave)` (usa `BCryptPasswordEncoder.matches`; el encoder es un campo `new BCryptPasswordEncoder()`), `List<Usuario> findAll()`, `Usuario findById(Integer)` (null si no existe) y `List<Usuario> equipoDe(Integer liderId)`.
  - `LoginRequest`: `correo` y `clave` con `@NotBlank`.
- [ ] **Paso 5: correr la prueba.** `./mvnw -q test` debe pasar las 3.
- [ ] **Paso 6: agregar el controller, el inicializador y el manejo de errores.**
  - `UsuarioController`, según los endpoints de arriba.
  - `UsuarioDataInitializer` (`CommandLineRunner`, si `count()==0`): crea los 6 usuarios en el orden de los ids, con la clave cifrada y estos cargos: Desarrollador, Líder de proyecto, Desarrolladora, QA, Desarrolladora y Desarrollador.
  - `GlobalExceptionHandler`: 400 con el mapa de campos, como en Mascotas.
  - Flyway V1 crea la tabla.
- [ ] **Paso 7: probarlo en vivo.** `./mvnw spring-boot:run` (en segundo plano) y luego:
  - `curl -s -X POST localhost:8081/api/v1/usuarios/login -H "Content-Type: application/json" -d '{"correo":"ana.perez@deepsource.cl","clave":"horas123"}'` → 200 con `"perfil":"LEADER"` y sin `clave`;
  - con `"clave":"x"` → 401;
  - `GET /api/v1/usuarios/2/equipo` → 5 usuarios.
- [ ] **Paso 8: commit.** `git add backend/ms-usuarios .gitignore` y `git commit -m "Microservicio de usuarios: login con BCrypt, equipo y datos de prueba"`.

### Tarea 2: ms-proyectos (proyectos, integrantes y tareas)

**Archivos:**
- Crear: `backend/ms-proyectos/` igual que en la Tarea 1 (`server.port=8082` y `jdbc:sqlite:proyectos.db`; sin `spring-security-crypto`), más `V1__crear_tablas.sql`, que crea `proyectos`, `proyecto_usuario`, `tareas` y `registros`.
- Crear (en `com/deepsource/proyectos/`): `MsProyectosApplication.java`, `model/Proyecto.java`, `model/ProyectoUsuario.java`, `model/Tarea.java`, `model/Registro.java`, `repository/` (uno por entidad), `service/ProyectoService.java`, `service/TareaService.java`, `controller/ProyectoController.java`, `controller/TareaController.java`, `exception/ConflictoException.java` y `exception/GlobalExceptionHandler.java`.
- Pruebas: `service/TareaServiceTest.java` y `service/ProyectoServiceTest.java`.

**Interfaces:**
- Produce (JSON):
  - `Proyecto {id, nombre, cliente, liderId, avance, estado, fechaFin, urgente, color}`;
  - `Tarea {id, proyectoId, nombre, estado, urgente, usuarioId}`;
  - `Registro {id, usuarioId, proyectoId, tareaId, fecha, minutos, tipoHora, descripcion}` (la entidad se crea aquí y su servicio en la Tarea 3).
- `ConflictoException(String mensaje)`: el handler la convierte en **409** con `{"mensaje": "..."}`.
- Endpoints: los de la tabla 6.2 del diseño para proyectos, integrantes y tareas. Además, en `GET /api/v1/tareas` el `proyectoId` es **opcional**: sin él devuelve todas, que la app usa para los nombres de las tareas.
- Validaciones:
  - `Proyecto`: `@NotBlank` en nombre, cliente y estado; `@NotNull` en liderId; avance `@Min(0) @Max(100)`.
  - `Tarea`: `@NotNull` en proyectoId y `@NotBlank` en nombre.

- [ ] **Paso 1: escribir las pruebas que fallan** (Mockito, con los repositorios simulados).
  ```java
  // TareaServiceTest
  @Test void tomarTareaLibreLeAsignaElUsuario()   // tarea {usuarioId=null, estado="TODO"} → tomar(7, 1).getUsuarioId() == 1
  @Test void tomarTareaEnBacklogLaPasaATodo()     // estado "BACKLOG" → después de tomar, estado == "TODO"
  @Test void tomarTareaConDuenoLanzaConflicto()   // usuarioId=3 → assertThrows(ConflictoException.class, () -> tomar(7, 1))
  @Test void tareaNuevaSinEstadoQuedaEnTodo()     // save(tarea con estado null) → estado guardado "TODO"
  // ProyectoServiceTest
  @Test void borrarProyectoConHorasLanzaConflicto()  // registroRepository.existsByProyectoId(1) == true → assertThrows(ConflictoException.class)
  @Test void quitarIntegranteLiberaSusTareas()      // quitar(1, 3): las tareas del proyecto 1 con usuarioId 3 quedan con usuarioId null (verify save)
  ```
- [ ] **Paso 2: correrlas para verlas fallar.** `cd backend/ms-proyectos && ./mvnw -q test`. Deben fallar.
- [ ] **Paso 3: implementar las entidades, los repositorios y los servicios.**
  - Repositorios:
    - `ProyectoUsuarioRepository`: `findByProyectoId`, `findByUsuarioId`, `findByProyectoIdAndUsuarioId` y `@Transactional deleteByProyectoId`.
    - `TareaRepository`: `findByProyectoId` y `findByProyectoIdAndUsuarioId`.
    - `RegistroRepository`: `existsByProyectoId`, `existsByTareaId`, `findByUsuarioId`.
  - `ProyectoService`:
    - `findAll()`, `findByUsuario(Integer usuarioId)` (los proyectos cuyos ids están en `proyecto_usuario` de esa persona), `findById`, `save` y `update(id, p)` (null si no existe);
    - `delete(id)`: lanza `ConflictoException("Tiene horas registradas")` si hay registros; si no, borra los integrantes, las tareas y el proyecto;
    - `List<Integer> integrantes(id)`, `asignar(id, usuarioId)` (sin duplicar) y `quitar(id, usuarioId)` (también libera sus tareas de ese proyecto).
  - `TareaService`:
    - `porProyecto(Integer proyectoId)` (null = todas) y `save(t)` (estado null o en blanco = "TODO");
    - `cambiarEstado(id, estado)` (null si no existe);
    - `tomar(id, usuarioId)`: null si no existe, `ConflictoException("Otra persona ya tomó esta tarea")` si ya tiene dueño; si no, asigna y pasa BACKLOG a TODO;
    - `delete(id)`: 409 si tiene registros.
- [ ] **Paso 4: correr las pruebas.** `./mvnw -q test` debe pasar las 6.
- [ ] **Paso 5: agregar los controllers y el handler.** Si el servicio devuelve null, responde 404. POST responde 201. El handler maneja 400 (validación) y 409 (`ConflictoException`).
- [ ] **Paso 6: commit.** `git commit -m "Microservicio de proyectos: proyectos, integrantes y tareas"`.

### Tarea 3: ms-proyectos (registros y datos de prueba)

**Archivos:**
- Crear: `service/RegistroService.java`, `controller/RegistroController.java` y `component/ProyectoDataInitializer.java`.
- Prueba: `service/RegistroServiceTest.java`.

**Interfaces:**
- Endpoints (`/api/v1/registros`):
  - `GET ?usuarioId&desde&hasta`, con los 3 opcionales;
  - `POST` (201);
  - `PUT /{id}` (200 o 404);
  - `DELETE /{id}` (204 o 404).
- Validación de `Registro`: `@NotNull` en usuarioId, proyectoId y tareaId; `@NotBlank` en fecha y tipoHora; minutos `@NotNull @Min(1) @Max(1440)`.

- [ ] **Paso 1: escribir las pruebas que fallan.**
  ```java
  @Test void buscarFiltraPorPersonaYFechas()   // findByUsuarioId(1) devuelve registros del 2026-11-20, 2026-11-23 y 2026-11-25 → buscar(1,"2026-11-21","2026-11-24") tiene 1 elemento con fecha "2026-11-23"
  @Test void buscarSinFiltrosDevuelveTodos()   // findAll() con 3 → buscar(null,null,null).size() == 3
  @Test void actualizarRegistroQueNoExisteDevuelveNull() // existsById(99)==false → update(99, r) == null
  @Test void actualizarConservaElId()          // existsById(5)==true → el registro guardado tiene id 5
  ```
- [ ] **Paso 2: correrlas para verlas fallar.** Deben fallar.
- [ ] **Paso 3: implementar `RegistroService`.** `buscar(Integer usuarioId, String desde, String hasta)` filtra en Java con `compareTo` sobre el texto ISO, ordenado por fecha y después por id. Además `save`, `update` y `boolean delete(id)`.
- [ ] **Paso 4: correr las pruebas.** Deben pasar todas las de `ms-proyectos` (10).
- [ ] **Paso 5: implementar `RegistroController` y `ProyectoDataInitializer`** (solo si `proyectoRepository.count()==0`).
  - **Proyectos:** los 7 de la app completa con `liderId=2`. Ids, nombres, clientes, avance, estado, `fechaFin`, urgente y color:
    - 1 Portal Cliente AFC / AFC / 35 / EN_CURSO / 2026-12-31 / urgente / `#9B87F5`;
    - 2 Integraciones Bambú / Bambú / 20 / EN_CURSO / 2026-11-30 / `#4FB7A8`;
    - 3 Soporte ELK 2025-2026 / TGR / 60 / EN_CURSO / 2026-12-31 / `#E07A97`;
    - 4 Proyecto Interno / DeepSource / 1 / EN_CURSO / 2026-12-31 / `#D9A54A`;
    - 5 Soporte NewGen / Vida Cámara / 10 / EN_CURSO / 2027-03-31 / `#8A93A6`;
    - 6 Migración SII 2025 / SII / 100 / COMPLETADO / 2026-06-30 / `#79BEEA`;
    - 7 App Móvil TPA / TPA / 70 / RETRASADO / 2026-09-15 / `#F4869A`.
  - **Integrantes:** Luis(1) en los 7; Camila(3) en 1 y 2; Diego(4) en 1 y 3; Javiera(5) en 2, 4 y 5; Matías(6) en 3 y 4.
  - **Tareas:** las 24 de `AppDeepSourceHoras_Grupo2/.../DatosDePrueba.kt` (líneas 102–125), con su estado y la 1 urgente. Reglas para asignarlas:
    - cada proyecto tiene al menos una tarea disponible (`usuarioId` null y no DONE), incluyendo las BACKLOG 5, 12 y 15;
    - Luis tiene al menos una TODO o DOING en cada proyecto no completado;
    - cada uno de los demás tiene al menos una TODO o DOING en cada proyecto donde está;
    - las DONE son de Luis.
  - **Registros:** los últimos 10 días hábiles hasta hoy (`LocalDate.now()`, sin sábado ni domingo). Cada persona tiene entre 420 y 540 minutos por día pasado, repartidos en 2 registros, siempre en tareas suyas.
    - **Hoy**, si es día hábil: Luis tiene 240 + 90 = 330 minutos (5h 30m), Camila 240, Javiera 180, y Diego y Matías 0.
    - Sin `Random`: los valores son fijos según el índice del día.
- [ ] **Paso 6: probarlo en vivo.** Borrar `proyectos.db` y ejecutar `./mvnw spring-boot:run`. Luego:
  - `GET /api/v1/proyectos?usuarioId=1` devuelve 7;
  - `GET /api/v1/registros?usuarioId=1&desde=<hoy>&hasta=<hoy>` suma 330 minutos;
  - un POST de registro con minutos 0 da 400;
  - `DELETE /api/v1/proyectos/1` da 409;
  - `PUT /api/v1/tareas/5/tomar/1` da 200, y repetirlo da 409.
- [ ] **Paso 7: commit y merge.** `git commit -m "Microservicio de proyectos: registros de horas y datos de prueba"`, luego `git checkout desarrollo && git merge --no-ff feature/microservicios -m "Merge feature/microservicios"`.

### Tarea 4: plataforma web

**Archivos:**
- Crear: `backend/ms-proyectos/src/main/resources/static/index.html`, `estilos.css` y `app.js`.

**Interfaces:**
- Consume: los endpoints de las Tareas 1–3. Para proyectos usa `const API = "/api/v1"` y para usuarios `const API_USUARIOS = "http://localhost:8081/api/v1"`.
- Funciones de `app.js`: `cargarTodo()` (pide usuarios, proyectos, tareas, integrantes y registros, y dibuja), `crearProyecto(evento)`, `guardarEstadoProyecto(id)`, `borrarProyecto(id)`, `cambiarIntegrante(proyectoId, usuarioId, marcado)`, `crearTarea(evento)`, `cambiarEstadoTarea(id, estado)`, `borrarTarea(id)`, `mostrarAviso(texto)`.

- [ ] **Paso 1: crear la rama.** `git checkout -b feature/plataforma-web desarrollo`.
- [ ] **Paso 2: armar `index.html`.** Es en español y se ve con los colores de la app (acento `#5B48C2` y fondo `#FBF8FF`). Tiene:
  - el encabezado "DeepSource · Plataforma de proyectos" con el botón "Actualizar" (llama a `cargarTodo`);
  - el formulario **Nuevo proyecto**: nombre, cliente, líder (`<select>` con los `LEADER`), fecha de entrega, estado, avance, urgente y color;
  - la lista de proyectos: cada uno con su color, cliente, líder, entrega, un selector de estado, el avance y "Guardar" (PUT), las casillas de integrantes (los 6 usuarios), sus tareas (nombre, dueño o "Disponible", y un selector de estado con PUT `/tareas/{id}`) y los botones "Borrar tarea" y "Borrar proyecto";
  - el formulario **Nueva tarea**: proyecto, nombre, estado inicial (Abierta = TODO o Backlog) y urgente;
  - la sección **Horas registradas**: las últimas 20 (`GET /registros` sin filtros, ordenadas por id descendente) con quién, proyecto, tarea, día, tipo y tiempo en formato "2h 30m", más el total por proyecto.
  - **Sin `setInterval` ni actualización automática.**
- [ ] **Paso 3: manejar los errores.**
  - Un 409 muestra el `mensaje` (por ejemplo "Tiene horas registradas").
  - Un 400 muestra los campos con error.
  - Si `ms-usuarios` está apagado, el aviso es "No se pudo conectar con ms-usuarios (puerto 8081)" y la web sigue funcionando para proyectos y tareas.
- [ ] **Paso 4: probarla en el navegador** (`http://localhost:8082`, con los dos servicios encendidos):
  - crear el proyecto "Prueba Web" con Luis de integrante y la tarea "Tarea desde la web";
  - hacer `curl PUT /tareas/{id}/tomar/1` y "Actualizar": la tarea aparece a nombre de Luis Gómez;
  - borrar un proyecto con horas: se ve el aviso 409;
  - apagar `ms-usuarios` y recargar: se ve el aviso y no se rompe la página.
- [ ] **Paso 5: commit y merge.** `git commit -m "Plataforma web del líder: proyectos, integrantes, tareas y horas registradas"`, luego el merge `--no-ff` a `desarrollo`.

---

## FASE B: app

### Tarea 5: Retrofit, modelos y UsuarioRepository

**Archivos:**
- Modificar:
  - `app/build.gradle.kts`: minSdk 26, versionCode 2, versionName "2.0"; las dependencias `com.squareup.retrofit2:retrofit:3.0.0`, `com.squareup.retrofit2:converter-gson:3.0.0`, `testImplementation("io.kotest:kotest-runner-junit5:6.2.5")`, `kotest-assertions-core:6.2.5`, `io.mockk:mockk:1.14.9` y `org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2`; y `tasks.withType<Test>().configureEach { useJUnitPlatform() }` en la raíz del archivo.
  - `AndroidManifest.xml`: el permiso `INTERNET` y `android:usesCleartextTraffic="true"`.
  - `model/LoginResult.kt`: pasa a ser `Success(val usuario: Usuario)` y `Error(val mensaje: String)`.
  - `viewmodel/LoginViewModel.kt`: usa `UsuarioRepository` en vez de `AuthRepository`. Si el resultado es `Error`, `loginMessage = mensaje` e `isError = true`; si es `Success`, `loginExitoso = true` (la sesión llega en la Tarea 6).
- Crear:
  - `model/Usuario.kt`, `model/LoginRequest.kt`, `model/Proyecto.kt`, `model/Tarea.kt`, `model/Registro.kt` y `model/Feriado.kt`;
  - `model/remote/ApiUsuarios.kt`, `ApiProyectos.kt`, `ApiFeriados.kt` y `RetrofitInstance.kt`;
  - `model/repository/UsuarioRepository.kt`.
- Borrar:
  - `model/repository/AuthRepository.kt`;
  - `app/src/test/.../ExampleUnitTest.kt` (es JUnit 4 y no corre sobre la plataforma JUnit 5).
- Prueba: `app/src/test/java/com/example/deepsourcehorasclase/UsuarioRepositoryTest.kt`.

**Interfaces (las usan todas las tareas siguientes):**
```kotlin
data class Usuario(val id: Int, val nombre: String, val correo: String, val perfil: String, val cargo: String, val liderId: Int?)
data class LoginRequest(val correo: String, val clave: String)
data class Proyecto(val id: Int, val nombre: String, val cliente: String, val liderId: Int, val avance: Int, val estado: String, val fechaFin: String, val urgente: Boolean, val color: String)
data class Tarea(val id: Int, val proyectoId: Int, val nombre: String, val estado: String, val urgente: Boolean, val usuarioId: Int?)
data class Registro(val id: Int? = null, val usuarioId: Int, val proyectoId: Int, val tareaId: Int, val fecha: String, val minutos: Int, val tipoHora: String, val descripcion: String?)
data class Feriado(val date: String, val localName: String, val global: Boolean)

interface ApiUsuarios {
    @POST("/api/v1/usuarios/login") suspend fun login(@Body datos: LoginRequest): Usuario
    @GET("/api/v1/usuarios/{id}") suspend fun usuario(@Path("id") id: Int): Usuario
    @GET("/api/v1/usuarios/{id}/equipo") suspend fun equipo(@Path("id") id: Int): List<Usuario>
}
interface ApiProyectos {
    @GET("/api/v1/proyectos") suspend fun proyectos(@Query("usuarioId") usuarioId: Int? = null): List<Proyecto>
    @GET("/api/v1/proyectos/{id}") suspend fun proyecto(@Path("id") id: Int): Proyecto
    @GET("/api/v1/tareas") suspend fun tareas(@Query("proyectoId") proyectoId: Int? = null): List<Tarea>
    @PUT("/api/v1/tareas/{id}/tomar/{usuarioId}") suspend fun tomarTarea(@Path("id") id: Int, @Path("usuarioId") usuarioId: Int): Tarea
    @GET("/api/v1/registros") suspend fun registros(@Query("usuarioId") usuarioId: Int, @Query("desde") desde: String, @Query("hasta") hasta: String): List<Registro>
    @POST("/api/v1/registros") suspend fun crearRegistro(@Body registro: Registro): Registro
    @PUT("/api/v1/registros/{id}") suspend fun corregirRegistro(@Path("id") id: Int, @Body registro: Registro): Registro
    @DELETE("/api/v1/registros/{id}") suspend fun borrarRegistro(@Path("id") id: Int): Response<Unit>
}
interface ApiFeriados { @GET("/api/v3/PublicHolidays/{anio}/CL") suspend fun feriados(@Path("anio") anio: Int): List<Feriado> }
object RetrofitInstance { val usuarios: ApiUsuarios; val proyectos: ApiProyectos; val feriados: ApiFeriados }   // cada una by lazy, GsonConverterFactory

open class UsuarioRepository(private val api: ApiUsuarios = RetrofitInstance.usuarios) {
    open suspend fun login(correo: String, clave: String): LoginResult   // HttpException → Error("Correo o contraseña incorrectos"); otra Exception → Error("No se pudo conectar con el servidor")
    open suspend fun usuario(id: Int): Usuario
    open suspend fun equipo(liderId: Int): List<Usuario>
}
```

- [ ] **Paso 1: crear la rama.** `git checkout -b feature/retrofit-login desarrollo`.
- [ ] **Paso 2: escribir la prueba que falla.** Es un `StringSpec` con `mockk<ApiUsuarios>()`:
  ```kotlin
  "login correcto devuelve Success con el usuario" { coEvery { api.login(LoginRequest("luis.gomez@deepsource.cl","horas123")) } returns luis; runTest { (UsuarioRepository(api).login("luis.gomez@deepsource.cl","horas123") as LoginResult.Success).usuario.nombre shouldBe "Luis Gómez" } }
  "clave incorrecta devuelve el mensaje de credenciales" { coEvery { api.login(any()) } throws HttpException(Response.error<Usuario>(401, "".toResponseBody())); ... (resultado as LoginResult.Error).mensaje shouldBe "Correo o contraseña incorrectos" }
  "sin servidor devuelve el mensaje de conexión" { coEvery { api.login(any()) } throws IOException("sin red"); ... mensaje shouldBe "No se pudo conectar con el servidor" }
  ```
- [ ] **Paso 3: correrla para verla fallar.** `./gradlew.bat testDebugUnitTest --tests "*UsuarioRepositoryTest"` debe fallar porque falta `UsuarioRepository`.
- [ ] **Paso 4: implementar.** Gradle, el manifest, los modelos, las API, `RetrofitInstance` y `UsuarioRepository`, según las interfaces de arriba. Además, el cambio en `LoginResult` y en `LoginViewModel`, y borrar `AuthRepository`.
- [ ] **Paso 5: correr la prueba.** Debe pasar las 3. `./gradlew.bat assembleDebug` debe compilar.
- [ ] **Paso 6: verificar en el emulador.** Entrar con `luis.gomez@deepsource.cl` / `horas123` con `ms-usuarios` encendido: pasa a Hoy. Con la clave mala: "Correo o contraseña incorrectos". Con el servicio apagado: "No se pudo conectar con el servidor".
- [ ] **Paso 7: commit.** `git commit -m "Retrofit con los microservicios y la API de feriados, y login con ms-usuarios"`.

### Tarea 6: sesión, login real, barra de 5 pestañas y Perfil

**Archivos:**
- Crear: `model/local/SesionDataStore.kt` y `viewmodel/SesionViewModel.kt`.
- Modificar:
  - `viewmodel/LoginViewModel.kt`: pasa a ser `AndroidViewModel` y guarda la sesión al tener éxito;
  - `view/navigation/AppNavigation.kt`, `view/components/BarraInferior.kt` y `view/screens/PerfilScreen.kt`.

**Interfaces:**
```kotlin
// SesionDataStore.kt (archivo de preferencias "sesion")
suspend fun guardarSesion(context: Context, usuario: Usuario)
fun leerSesion(context: Context): Flow<Usuario?>          // null si no hay id guardado
suspend fun borrarSesion(context: Context)
// SesionViewModel
val usuario: StateFlow<Usuario?>;  val cargando: StateFlow<Boolean>  // true hasta la primera lectura
fun cerrarSesion()
// BarraInferior
@Composable fun BarraInferior(navController: NavController, rutaActual: String, esLider: Boolean)
```
- **Rutas:** `"login"`, `"hoy"`, `"registro"`, `"proyectos"`, `"detalle/{proyectoId}"`, `"semana"`, `"equipo"` y `"perfil"`.
- **Pantalla de inicio:** se ve un `CircularProgressIndicator` mientras `cargando`. Si hay usuario, parte en `"hoy"`, y si no, en `"login"`.
- **ViewModels compartidos:** `SesionViewModel` se crea en `AppNavigation`, junto a los demás. Cada pantalla recibe el `Usuario` (no null) desde ahí.
- **Pestañas:** Hoy (`Icons.Default.Home`), Proyectos (`Icons.Default.List`), Semana (`Icons.Default.DateRange`), Equipo (`Icons.Default.Face`) **solo si `esLider`**, y Perfil (`Icons.Default.Person`). Todos estos íconos vienen en `material-icons-core`, que ya está en el proyecto. La navegación usa `popUpTo("hoy")` y `launchSingleTop`.
- **Pantallas en construcción:** las rutas que todavía no existen (proyectos, detalle, semana y equipo) muestran un `Text("En construcción")` dentro de un Scaffold con la barra, hasta su tarea.

- [ ] **Paso 1: implementar.**
  - **Login:** con `Success`, además de `loginExitoso = true`, se llama a `guardarSesion(getApplication(), usuario)`.
  - **Perfil:** muestra el nombre, el correo y "Cargo · PERFIL" de la sesión, y abajo el botón "Cerrar sesión" (color `error`), que llama a `cerrarSesion()` y navega a `"login"` con `popUpTo(0)`.
- [ ] **Paso 2: verificar en el emulador** (con los 2 servicios encendidos). Ejecutar `./gradlew.bat assembleDebug` y luego `adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk`.
  - Entrar con Ana: aparece la pestaña Equipo.
  - Cerrar sesión y entrar con Luis: no aparece Equipo.
  - Cerrar la app y abrirla: entra directo a Hoy.
  - Con la clave mala: "Correo o contraseña incorrectos".
  - Con `ms-usuarios` apagado: "No se pudo conectar con el servidor" y no se cae.
- [ ] **Paso 3: commit y merge.** `git commit -m "Login con el microservicio, sesión en DataStore y barra de 5 pestañas"`, luego el merge a `desarrollo`.

### Tarea 7: CalculosHoras (funciones puras)

**Archivos:**
- Crear: `model/CalculosHoras.kt`.
- Modificar: `viewmodel/RegistroErrores.kt`: agregar `fecha: String? = null`. Es solo un agregado con valor por defecto, así que sigue compilando.
- Prueba: `app/src/test/java/com/example/deepsourcehorasclase/CalculosHorasTest.kt`.
- En esta tarea **no** se cambian `RegistroUiState` ni `HorasViewModel` (eso es la Tarea 9).

**Interfaces:**
```kotlin
fun calcularMinutos(horas: String, minutos: String): Int            // trim; "" = 0; fuera de rango o no número no suma
fun validarRegistro(proyectoId: Int?, tareaId: Int?, horas: String, minutos: String, fecha: String, hoy: String, minutosYaEseDia: Int): RegistroErrores
fun hayErrores(errores: RegistroErrores): Boolean
fun totalMinutos(registros: List<Registro>): Int
fun registrosDelDia(registros: List<Registro>, fecha: String): List<Registro>
fun minutosPorProyecto(registros: List<Registro>): Map<Int, Int>
fun lunesDeLaSemana(fecha: String): String
fun diasDeLaSemana(lunes: String): List<String>                     // 7 fechas, de lunes a domingo
fun minutosPorDia(registros: List<Registro>, dias: List<String>): List<Int>
fun esperadoDeLaSemana(lunes: String, feriados: List<String>, jornadaMinutos: Int = 540): Int
fun proyectoDe(proyectos: Map<Int, Proyecto>, id: Int): Proyecto     // si no está: Proyecto(id, "Proyecto", "", 0, 0, "EN_CURSO", "", false, "#8A93A6")
fun nombreTarea(tareas: Map<Int, Tarea>, id: Int): String           // si no está: "Tarea"
fun textoTipoHora(codigo: String): String                           // REGULAR→"Regular", EXTRA→"Extra", NO_FACTURABLE→"No facturable"
fun filtrarProyectos(proyectos: List<Proyecto>, busqueda: String, estado: String): List<Proyecto>  // busca en nombre o cliente sin importar mayúsculas
fun textoFaltan(nombres: List<String>): String                      // ["Diego Fuentes","Matías Herrera"] → "Faltan Diego Fuentes y Matías Herrera."; 1 → "Falta X."; 0 → ""
fun fechaDesdeMillis(millis: Long): String                          // UTC
fun millisDesdeFecha(fecha: String): Long                           // UTC, medianoche
```
- **Mensajes exactos de `validarRegistro`:**
  - proyecto: "Elige un proyecto";
  - tarea: "Elige una tarea";
  - horas: "Escribe solo números" o "Usa un valor entre 0 y 24";
  - minutos: "Escribe solo números" o "Usa un valor entre 0 y 59";
  - duración: "Registra al menos 1 minuto", "No puedes registrar más de 24 horas" o "Con este registro superarías 24h en el día" (si `minutosYaEseDia + total > 1440`);
  - fecha: "No puedes registrar horas en días futuros" (si `fecha > hoy`).

- [ ] **Paso 1: crear la rama.** `git checkout -b feature/hoy-registrar-remoto desarrollo`.
- [ ] **Paso 2: escribir las pruebas que fallan** (un `StringSpec` con `shouldBe`):
  ```kotlin
  "calcularMinutos acepta ceros, espacios y vacío" { calcularMinutos(" 2","05") shouldBe 125; calcularMinutos("","30") shouldBe 30 }
  "totalMinutos suma" { totalMinutos(listOf(r(240), r(90))) shouldBe 330 }
  "el lunes de un jueves" { lunesDeLaSemana("2026-11-26") shouldBe "2026-11-23" }
  "el lunes de un domingo es el anterior" { lunesDeLaSemana("2026-11-29") shouldBe "2026-11-23" }
  "diasDeLaSemana entrega 7 días" { diasDeLaSemana("2026-11-23").let { it.size shouldBe 7; it.first() shouldBe "2026-11-23"; it.last() shouldBe "2026-11-29" } }
  "esperado sin feriados es 45h" { esperadoDeLaSemana("2026-11-23", emptyList()) shouldBe 2700 }
  "un feriado en día hábil descuenta 9h" { esperadoDeLaSemana("2026-12-07", listOf("2026-12-08")) shouldBe 2160 }
  "un feriado en sábado no descuenta" { esperadoDeLaSemana("2026-11-23", listOf("2026-11-28")) shouldBe 2700 }
  "minutosPorDia ubica cada registro en su día" { minutosPorDia(listOf(r(60,"2026-11-24")), diasDeLaSemana("2026-11-23")) shouldBe listOf(0,60,0,0,0,0,0) }
  "formulario vacío pide proyecto y tarea" { validarRegistro(null, null, "", "", "2026-11-23", "2026-11-23", 0).let { it.proyecto shouldBe "Elige un proyecto"; it.tarea shouldBe "Elige una tarea" } }
  "horas 25 fuera de rango" { validarRegistro(1, 2, "25", "0", hoy, hoy, 0).horas shouldBe "Usa un valor entre 0 y 24" }
  "minutos 75 fuera de rango" { validarRegistro(1, 2, "0", "75", hoy, hoy, 0).minutos shouldBe "Usa un valor entre 0 y 59" }
  "letras en horas" { validarRegistro(1, 2, "abc", "", hoy, hoy, 0).horas shouldBe "Escribe solo números" }
  "cero minutos" { validarRegistro(1, 2, "0", "0", hoy, hoy, 0).duracion shouldBe "Registra al menos 1 minuto" }
  "día futuro" { validarRegistro(1, 2, "1", "0", "2026-11-24", "2026-11-23", 0).fecha shouldBe "No puedes registrar horas en días futuros" }
  "superar 24h en el día" { validarRegistro(1, 2, "2", "0", hoy, hoy, 1380).duracion shouldBe "Con este registro superarías 24h en el día" }
  "formulario correcto no tiene errores" { hayErrores(validarRegistro(1, 2, "1", "30", hoy, hoy, 0)) shouldBe false }   // hoy = "2026-11-23"
  "proyecto desconocido no se cae" { proyectoDe(emptyMap(), 9).nombre shouldBe "Proyecto"; nombreTarea(emptyMap(), 9) shouldBe "Tarea" }
  "filtrar por texto y estado" { filtrarProyectos(lista, "bambú", "EN_CURSO").map { it.id } shouldBe listOf(2) }
  "texto de los que faltan" { textoFaltan(listOf("Diego Fuentes","Matías Herrera")) shouldBe "Faltan Diego Fuentes y Matías Herrera." }
  "fechas y millis ida y vuelta" { fechaDesdeMillis(millisDesdeFecha("2026-11-23")) shouldBe "2026-11-23" }
  ```
  (`r(minutos, fecha = "2026-11-23", proyectoId = 1)` es un ayudante del archivo de prueba que arma un `Registro`).
- [ ] **Paso 3: correrlas para verlas fallar.** `./gradlew.bat testDebugUnitTest --tests "*CalculosHorasTest"` debe fallar.
- [ ] **Paso 4: implementar `CalculosHoras.kt`.** Usa `java.time.LocalDate` para las fechas. Para los millis usa `LocalDate.parse(f).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()` y su inversa.
- [ ] **Paso 5: correr las pruebas.** Deben pasar todas.
- [ ] **Paso 6: commit.** `git commit -m "Cálculos de horas y validaciones como funciones puras, con pruebas"`.

### Tarea 8: feriados (API externa con una copia en Room)

**Archivos:**
- Crear: `model/local/entity/FeriadoEntity.kt`, `model/local/dao/FeriadoDao.kt` y `model/repository/FeriadoRepository.kt`.
- Modificar: `model/local/AppDatabase.kt`: `entities = [RegistroEntity::class, FeriadoEntity::class]`, `version = 2`, `.fallbackToDestructiveMigration(true)`, y agregar `feriadoDao()`. `RegistroEntity`, `RegistroDao` y `registroDao()` se quedan **hasta la Tarea 9**, para que todo siga compilando.
- Prueba: `FeriadoRepositoryTest.kt`.

**Interfaces:**
```kotlin
@Entity(tableName = "feriados") data class FeriadoEntity(@PrimaryKey val fecha: String, val nombre: String)
@Dao interface FeriadoDao {
    @Query("SELECT * FROM feriados WHERE fecha LIKE :anio || '%'") suspend fun delAnio(anio: String): List<FeriadoEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertar(feriados: List<FeriadoEntity>)
}
open class FeriadoRepository(private val dao: FeriadoDao, private val api: ApiFeriados = RetrofitInstance.feriados) {
    open suspend fun feriadosDelAnio(anio: Int): List<FeriadoEntity>  // 1) Room si tiene; 2) API → filtra global → guarda → devuelve; 3) si falla, emptyList()
}
```

- [ ] **Paso 1: escribir las pruebas que fallan** (MockK con `dao` y `api`):
  ```kotlin
  "si Room tiene feriados no llama a la API" { coEvery { dao.delAnio("2026") } returns listOf(FeriadoEntity("2026-12-08","Inmaculada Concepción")); runTest { repo.feriadosDelAnio(2026).size shouldBe 1 }; coVerify(exactly = 0) { api.feriados(any()) } }
  "si Room está vacío pide a la API y guarda solo los global" { dao.delAnio → emptyList(); api.feriados(2026) → [global true, global false]; resultado.size shouldBe 1; coVerify { dao.insertar(match { it.size == 1 }) } }
  "si la API falla devuelve lista vacía" { dao.delAnio → emptyList(); api.feriados throws IOException(); resultado shouldBe emptyList() }
  ```
- [ ] **Paso 2: correrlas para verlas fallar.** Deben fallar.
- [ ] **Paso 3: implementar.** `FeriadoEntity`, `FeriadoDao`, el cambio en `AppDatabase` y `FeriadoRepository`.
- [ ] **Paso 4: correr las pruebas.** Deben pasar, y `assembleDebug` debe compilar.
- [ ] **Paso 5: commit.** `git commit -m "Feriados de Chile con Retrofit y copia en Room"`.

### Tarea 9: registros remotos (repositorios, Hoy, Registrar y Corregir)

Es una sola tarea porque `HorasViewModel` maneja tanto Hoy como el formulario: si se cambia por partes, deja de compilar.

**Archivos:**
- Modificar:
  - `model/repository/RegistroRepository.kt`, que ahora es remoto;
  - `viewmodel/RegistroUiState.kt`, `viewmodel/HorasViewModel.kt`, `view/screens/HoyScreen.kt` y `view/screens/RegistroHorasScreen.kt`;
  - `model/local/AppDatabase.kt`: `entities = [FeriadoEntity::class]`, `version = 3`, y se quita `registroDao()`.
- Crear: `model/repository/ProyectoRepository.kt`, `view/components/MarcaProyecto.kt`, `view/components/FilaRegistro.kt` y `view/components/MensajeError.kt`.
- Borrar: `model/local/entity/RegistroEntity.kt`, `model/local/dao/RegistroDao.kt` y `model/DatosDePrueba.kt`.
- Pruebas: `RegistroRepositoryTest.kt` y `ProyectoRepositoryTest.kt`.

**Interfaces:**
```kotlin
open class RegistroRepository(private val api: ApiProyectos = RetrofitInstance.proyectos) {
    open suspend fun registros(usuarioId: Int, desde: String, hasta: String): List<Registro>
    open suspend fun crear(registro: Registro): Registro
    open suspend fun corregir(registro: Registro): Registro          // usa registro.id
    open suspend fun borrar(id: Int): Boolean                        // response.isSuccessful
}
open class ProyectoRepository(private val api: ApiProyectos = RetrofitInstance.proyectos) {
    open suspend fun todos(): List<Proyecto>
    open suspend fun delUsuario(usuarioId: Int): List<Proyecto>
    open suspend fun proyecto(id: Int): Proyecto
    open suspend fun tareas(proyectoId: Int? = null): List<Tarea>
    open suspend fun tomar(tareaId: Int, usuarioId: Int): Tarea      // deja pasar la HttpException (409) al ViewModel
}
data class RegistroUiState(val registroId: Int? = null, val proyectoId: Int? = null, val tareaId: Int? = null, val fecha: String = "",
    val horas: String = "", val minutos: String = "", val tipoHora: String = "REGULAR", val descripcion: String = "",
    val proyectos: List<Proyecto> = emptyList(), val tareas: List<Tarea> = emptyList(), val feriadoDelDia: String? = null,
    val guardando: Boolean = false, val guardado: Boolean = false, val errorServidor: String? = null,
    val errores: RegistroErrores = RegistroErrores())
data class HoyUiState(val cargando: Boolean = true, val error: String? = null, val registrosHoy: List<Registro> = emptyList(),
    val totalHoy: Int = 0, val totalSemana: Int = 0, val esperadoSemana: Int = 2700,
    val proyectos: Map<Int, Proyecto> = emptyMap(), val tareas: Map<Int, Tarea> = emptyMap(), val feriadoHoy: String? = null)
// HorasViewModel (crea RegistroRepository(), ProyectoRepository() y FeriadoRepository(AppDatabase.get(application).feriadoDao()))
val hoy: StateFlow<HoyUiState>;  fun cargarHoy(usuarioId: Int)      // proyectos (todos), tareas (todas), registros de la semana actual, feriados del año
val estado: StateFlow<RegistroUiState>
fun nuevoRegistro(usuarioId: Int, proyectoId: Int? = null, tareaId: Int? = null)  // limpia, fecha = hoy, carga proyectos (delUsuario, sin COMPLETADO) y tareas (todas; la pantalla filtra)
fun editarRegistro(registro: Registro)                                             // llena el formulario, registroId = registro.id
fun onProyectoChange(id: Int); fun onTareaChange(id: Int); fun onFechaChange(fecha: String)
fun onHorasChange(v: String); fun onMinutosChange(v: String); fun onTipoHoraChange(codigo: String); fun onDescripcionChange(v: String)
fun guardarRegistro(usuarioId: Int)        // si guardando → return; validarRegistro(...) con minutosYaEseDia sin contarse a sí mismo; crear o corregir; luego cargarHoy y guardado = true
fun eliminarRegistro(id: Int, usuarioId: Int)
fun limpiarGuardado(); val mensaje: StateFlow<String>; fun limpiarMensaje()
// componentes
fun colorDeProyecto(hex: String): Color                              // android.graphics.Color.parseColor; si falla, gris
@Composable fun MarcaProyecto(hex: String)                           // barrita vertical de 4.dp x 32.dp
@Composable fun FilaRegistro(registro: Registro, proyecto: Proyecto, tarea: String, onClick: () -> Unit, onBorrar: () -> Unit)
@Composable fun MensajeError(texto: String, onReintentar: () -> Unit)
```
- **Hoy** muestra, en orden:
  - la cifra grande del total y el texto de la jornada (ya existen);
  - la **barra dividida por proyecto**: un `Row` de `Box` con `weight(minutos)` y el color de cada proyecto;
  - "Esta semana Xh de Yh ›", que navega a `"semana"`;
  - el aviso `"Hoy es feriado: {nombre}"` si corresponde;
  - "Registros de hoy" con `FilaRegistro`: tocar una fila llama a `editarRegistro` y navega a `"registro"`, y el basurero llama a `eliminarRegistro`;
  - el botón "Registrar horas", que llama a `nuevoRegistro(usuario.id)` y navega a `"registro"`.
  - Al entrar se llama `LaunchedEffect(usuario.id) { cargarHoy(usuario.id) }`.
- **Registrar o Corregir:**
  - el título es "Registrar horas" o, si `registroId != null`, "Corregir registro", y en ese caso hay un `IconButton` Eliminar arriba;
  - "Usuario: {nombre} (tú)" con un ícono de candado y la ayuda "Las horas siempre quedan a tu nombre.";
  - los proyectos como `BotonOpcion`;
  - las tareas del usuario en ese proyecto con estado TODO o DOING, como `BotonOpcion`; si no hay, "No tienes tareas abiertas en este proyecto. Tómalas en Proyectos.";
  - el **día** con los chips `FilterChip` "Hoy", "Ayer" y "Otro día", donde "Otro día" abre un `DatePickerDialog` con `SelectableDates` (`utcTimeMillis <= millisDesdeFecha(hoy)`); debajo, "Feriado: {nombre}" si corresponde, y el error de fecha;
  - horas y minutos (ya existen);
  - el tipo de hora con 3 `BotonOpcion` (Regular, Extra y No facturable);
  - la descripción, en un `OutlinedTextField` de varias líneas con máximo 200 caracteres;
  - el `BotonRegistrar`, que dice "Guardar cambios" en modo corregir;
  - el error del servidor sale en un Snackbar.
- **Mensaje en Hoy:** al crear, "Registraste {formatearHoras} en {proyecto}" (ya existe); al corregir, "Guardaste los cambios"; al eliminar, "Eliminaste el registro".

- [ ] **Paso 1: escribir las pruebas que fallan.**
  ```kotlin
  "registros pasa la persona y las fechas a la API" { coEvery { api.registros(1,"2026-11-23","2026-11-29") } returns listOf(reg); repo.registros(1,"2026-11-23","2026-11-29") shouldContainExactly listOf(reg) }
  "crear envía el registro y devuelve el creado" { coEvery { api.crearRegistro(nuevo) } returns nuevo.copy(id = 10); repo.crear(nuevo).id shouldBe 10 }
  "corregir usa el id del registro" { repo.corregir(reg.copy(id = 5)); coVerify { api.corregirRegistro(5, any()) } }
  "borrar devuelve true con 204 y false con 404" { api.borrarRegistro(5) returns Response.success(Unit) → true; api.borrarRegistro(6) returns Response.error(404, "".toResponseBody()) → false }
  "tomar llama al endpoint con la tarea y la persona" { coEvery { api.tomarTarea(7,1) } returns tarea.copy(usuarioId = 1); repo.tomar(7,1).usuarioId shouldBe 1 }
  ```
- [ ] **Paso 2: correrlas para verlas fallar.** `./gradlew.bat testDebugUnitTest --tests "*RegistroRepositoryTest" --tests "*ProyectoRepositoryTest"` deben fallar.
- [ ] **Paso 3: implementar los repositorios.** Son llamadas directas a la API, sin `try/catch` (eso lo hace el ViewModel).
- [ ] **Paso 4: implementar el ViewModel, los componentes y las pantallas,** y borrar los archivos de Room de los registros y `DatosDePrueba.kt`. Todo lo remoto va en `viewModelScope.launch { try { ... } catch (e: Exception) { error = "No se pudo conectar con el servidor" } }`.
- [ ] **Paso 5: correr todas las pruebas** (`./gradlew.bat testDebugUnitTest`) y `assembleDebug`.
- [ ] **Paso 6: verificar en el emulador con Luis** (servicios encendidos y la base recién creada).
  - Hoy: 5h 30m, 2 filas con el color de su proyecto y "Esta semana …".
  - Registrar 1h 30m: aparece en Hoy y el total sube.
  - Tocar la fila, cambiar a 2h y guardar: se actualiza.
  - Eliminar desde Corregir: desaparece.
  - El basurero de Hoy borra.
  - Un día futuro no se puede elegir.
  - 0h 0m: "Registra al menos 1 minuto".
  - Tocar Registrar dos veces seguidas: se crea **un solo** registro (revisar con `curl GET /registros`).
  - Con `ms-proyectos` apagado: Hoy muestra el error con Reintentar, el formulario muestra el Snackbar y no se cae.
- [ ] **Paso 7: commit y merge.** `git commit -m "Registros de horas en el microservicio: Hoy, registrar, corregir y borrar"`, luego `git checkout desarrollo && git merge --no-ff feature/hoy-registrar-remoto`.

### Tarea 10: Proyectos, Detalle y Tomar tareas

**Archivos:**
- Crear: `viewmodel/ProyectosViewModel.kt`, `view/screens/ProyectosScreen.kt` y `view/screens/DetalleProyectoScreen.kt`.
- Modificar: `AppNavigation.kt` (rutas `"proyectos"` y `"detalle/{proyectoId}"` con `navArgument` de tipo Int).

**Interfaces:**
```kotlin
data class ProyectosUiState(val cargando: Boolean = true, val error: String? = null, val proyectos: List<Proyecto> = emptyList(),
    val horasSemana: Map<Int, Int> = emptyMap(), val busqueda: String = "", val filtro: String = "EN_CURSO")
data class DetalleUiState(val cargando: Boolean = true, val error: String? = null, val proyecto: Proyecto? = null, val lider: String = "",
    val misTareas: List<Tarea> = emptyList(), val disponibles: List<Tarea> = emptyList(), val horasPorTarea: Map<Int, Int> = emptyMap(),
    val horasSemana: Int = 0, val tomando: Boolean = false, val mensaje: String = "")
// ProyectosViewModel
val lista: StateFlow<ProyectosUiState>; val detalle: StateFlow<DetalleUiState>
fun cargarProyectos(usuarioId: Int); fun onBusquedaChange(t: String); fun onFiltroChange(estado: String)
fun cargarDetalle(proyectoId: Int, usuarioId: Int)   // horasPorTarea: registros del usuario desde "2000-01-01" hasta hoy en ese proyecto
fun tomarTarea(tareaId: Int, usuarioId: Int)         // si tomando → return; HttpException 409 → mensaje "Otra persona ya tomó esta tarea"; éxito → "Tomaste «{nombre}»" y recarga
fun limpiarMensaje()
```
- **Proyectos:**
  - un buscador (`OutlinedTextField` con un ícono de lupa);
  - `FilterChip` En curso, Completado y Retrasado;
  - una fila por proyecto con `MarcaProyecto`, nombre, "{cliente} · avance {avance}%", "⚠ Ticket urgente" si corresponde, y las horas de la semana a la derecha;
  - tocar una fila navega a `"detalle/{id}"`.
- **Detalle:**
  - `TopAppBar` con un botón para volver;
  - Cliente, Líder (`usuario(liderId).nombre` desde `UsuarioRepository`), Entrega, Avance, el aviso urgente y "Tus horas esta semana";
  - `TabRow` con "Mis tareas N" y "Disponibles N":
    - **Mis tareas:** estado ("Backlog", "Abierta", "En curso" o "Completada"), horas y un botón + que, si la tarea es TODO o DOING, llama a `horasViewModel.nuevoRegistro(usuario.id, proyectoId, tareaId)` y navega a `"registro"`;
    - **Disponibles:** el texto "Al tomar una tarea también quedas asignado en la plataforma web." y el botón "Tomar" en cada una;
  - un Snackbar con el `mensaje`.
  - Detalle recibe `horasViewModel` desde `AppNavigation`.

- [ ] **Paso 1: crear la rama.** `git checkout -b feature/proyectos desarrollo`.
- [ ] **Paso 2: implementar.**
- [ ] **Paso 3: verificar en el emulador** (como Luis, con la web abierta).
  - Crear en la web la tarea "Tarea en vivo" en Portal Cliente AFC.
  - En la app, Detalle → Disponibles: aparece la tarea. Tocar Tomar: pasa a Mis tareas.
  - En la web, "Actualizar": aparece a nombre de Luis Gómez.
  - El botón + abre Registrar con ese proyecto y esa tarea ya elegidos.
  - Tomar desde dos lugares: aparece "Otra persona ya tomó esta tarea".
  - Con `ms-proyectos` apagado: no se cae.
- [ ] **Paso 4: commit y merge.** `git commit -m "Proyectos, detalle y tomar tareas desde la app"`, luego el merge.

### Tarea 11: Semana con el detalle del día

**Archivos:**
- Crear: `viewmodel/SemanaViewModel.kt`, `view/screens/SemanaScreen.kt` y `view/components/GraficoSemana.kt`.

**Interfaces:**
```kotlin
data class SemanaUiState(val cargando: Boolean = true, val error: String? = null, val lunes: String = "", val dias: List<String> = emptyList(),
    val minutosPorDia: List<Int> = emptyList(), val total: Int = 0, val esperado: Int = 2700, val porProyecto: Map<Int, Int> = emptyMap(),
    val registros: List<Registro> = emptyList(), val proyectos: Map<Int, Proyecto> = emptyMap(), val tareas: Map<Int, Tarea> = emptyMap(),
    val diaElegido: String? = null, val sinFeriados: Boolean = false, val esSemanaActual: Boolean = true)
// SemanaViewModel
val semana: StateFlow<SemanaUiState>
fun cargarSemana(usuarioId: Int, lunes: String = lunesDeLaSemana(hoy)); fun semanaAnterior(usuarioId: Int); fun semanaSiguiente(usuarioId: Int)  // siguiente no hace nada si esSemanaActual
fun elegirDia(fecha: String?)
// GraficoSemana
@Composable fun GraficoSemana(dias: List<String>, minutos: List<Int>, hoy: String, jornada: Int = 540, diaElegido: String?, onDia: (String) -> Unit)
```
- **Pantalla:**
  - flechas con "23 nov – 29 nov", donde la siguiente está deshabilitada en la semana actual;
  - la cifra grande del total y "de {esperado} esperadas · {porcentaje}%";
  - el aviso "Sin conexión: la meta no descuenta feriados" si `sinFeriados`;
  - el gráfico: 7 barras `Box` con el alto proporcional a `max(jornada, mayor del día)` (animado con `animateDpAsState`), la barra de hoy en `primary`, las letras L M X J V S D y el valor "8:30" o "–" debajo, y tocar una barra elige ese día;
  - con un día elegido, la lista de sus registros (proyecto, tarea y tiempo);
  - la tabla "Por proyecto" con nombre, horas, % y una fila Total;
  - el botón "Exportar" (se conecta en la Tarea 14; antes va oculto).

- [ ] **Paso 1: crear la rama.** `git checkout -b feature/semana desarrollo`.
- [ ] **Paso 2: implementar.**
- [ ] **Paso 3: verificar en el emulador.**
  - La semana actual de Luis cuadra con Hoy.
  - La semana anterior tiene 5 días con barras.
  - No se puede avanzar más allá de la actual.
  - Al tocar un día se ve su detalle.
  - Con internet cortado en el emulador y Room vacío (`adb shell pm clear` y luego login): aparece el aviso de sin feriados y no se cae.
- [ ] **Paso 4: commit y merge.** `git commit -m "Semana con gráfico, detalle del día y resumen por proyecto"`, luego el merge.

### Tarea 12: Equipo (solo el líder)

**Archivos:**
- Crear: `viewmodel/EquipoViewModel.kt` y `view/screens/EquipoScreen.kt`.

**Interfaces:**
```kotlin
data class FilaEquipo(val usuario: Usuario, val minutosSemana: Int, val minutosHoy: Int)
data class EquipoUiState(val cargando: Boolean = true, val error: String? = null, val filas: List<FilaEquipo> = emptyList())
// EquipoViewModel
val equipo: StateFlow<EquipoUiState>;  fun cargarEquipo(liderId: Int)   // equipo(liderId) y luego registros de la semana actual de cada integrante
```
- **Pantalla:**
  - "{N} de {total} registraron hoy" y `textoFaltan(...)`;
  - "Integrantes" con el encabezado "Horas de esta semana";
  - una fila por integrante: un círculo con sus iniciales, el nombre, "{perfil} · {cargo}", las horas de la semana a la derecha, y debajo "hoy 5h 30m" o "hoy sin registros" (en `tertiary`, no en rojo).

- [ ] **Paso 1: crear la rama.** `git checkout -b feature/equipo desarrollo`.
- [ ] **Paso 2: implementar.**
- [ ] **Paso 3: verificar en el emulador con Ana.** Debe decir "3 de 5 registraron hoy" y "Faltan Diego Fuentes y Matías Herrera.". Registrar como Diego, volver a Ana y entrar a Equipo: "4 de 5". Con un servicio apagado: no se cae.
- [ ] **Paso 4: commit y merge.** `git commit -m "Equipo del líder: quién registró hoy y horas de la semana"`, luego el merge.

### Tarea 13: APK firmado, README y documentación

**Archivos:**
- Crear: `firma/deepsource-horas.jks`, `entregables/DeepSourceHoras-firmado.apk` y `backend/README.md` (endpoints).
- Modificar: `app/build.gradle.kts` (`signingConfigs` y `release`) y `README.md`.

- [ ] **Paso 1: crear la rama.** `git checkout -b feature/apk-firmado desarrollo`.
- [ ] **Paso 2: crear la llave.** `keytool -genkeypair -v -keystore firma/deepsource-horas.jks -alias deepsource -keyalg RSA -keysize 2048 -validity 10000 -storepass DeepSource2026 -keypass DeepSource2026 -dname "CN=Grupo 2, OU=DSY1105, O=Duoc UC, L=Santiago, C=CL"`. `keytool` viene en el `jbr/bin` de Android Studio.
- [ ] **Paso 3: configurar Gradle.** `signingConfigs { create("release") { storeFile = file("../firma/deepsource-horas.jks"); storePassword = "DeepSource2026"; keyAlias = "deepsource"; keyPassword = "DeepSource2026" } }` y `buildTypes.release.signingConfig = signingConfigs.getByName("release")`.
- [ ] **Paso 4: generar y verificar.** `./gradlew.bat assembleRelease`, copiar el APK a `entregables/` y revisar con `apksigner verify --print-certs entregables/DeepSourceHoras-firmado.apk` que diga `CN=Grupo 2`. Instalarlo en `emulator-5554` y entrar con Luis.
- [ ] **Paso 5: escribir el README.** Sigue la sección 11 del diseño. Incluye el paso a paso del asistente **Build → Generate Signed App Bundle or APK**, la nota de que en una app real la llave no se sube, los usuarios de prueba, cómo reiniciar los datos (borrar los `.db`) y cómo correr las pruebas (`./mvnw test` en cada servicio y `./gradlew testDebugUnitTest`). `backend/README.md` lleva la tabla de endpoints de los 2 servicios.
- [ ] **Paso 6: correr todas las pruebas.** Las de los 2 servicios y las de la app deben pasar.
- [ ] **Paso 7: commit y merge.** `git commit -m "APK firmado, README y documentación de los microservicios"`, luego el merge.

### Tarea 14: exportar a CSV (solo si sobra tiempo)

**Archivos:**
- Modificar: `model/CalculosHoras.kt` (agregar `csvDeLaSemana`), `SemanaScreen.kt` y `res/xml/file_paths.xml` (agregar `<cache-path name="informes" path="informes/"/>`).
- Prueba: agregar en `CalculosHorasTest`.

**Interfaces:** `fun csvDeLaSemana(registros: List<Registro>, proyectos: Map<Int, Proyecto>, tareas: Map<Int, Tarea>): String`. Empieza con el BOM `﻿`, el separador es `;` y la cabecera es `Fecha;Proyecto;Tarea;Tipo;Minutos;Horas`.

- [ ] **Paso 1: prueba que falla.** `"el CSV tiene cabecera y una fila por registro" { csvDeLaSemana(listOf(r(90)), mapOf(1 to afc), mapOf(2 to tarea)).lines().let { it[0] shouldBe "﻿Fecha;Proyecto;Tarea;Tipo;Minutos;Horas"; it[1] shouldBe "2026-11-23;Portal Cliente AFC;Daily;Regular;90;1h 30m" } }`. Correrla para verla fallar.
- [ ] **Paso 2: implementar.** El botón "Exportar" de Semana escribe `cacheDir/informes/semana-{lunes}.csv` y abre el menú de compartir con `FileProvider` (`${applicationId}.provider`) e `Intent.ACTION_SEND` de tipo `text/csv`.
- [ ] **Paso 3: correr las pruebas y verificar en el emulador** que se abre el menú de compartir.
- [ ] **Paso 4: commit y merge**, y al final `git checkout main && git merge --no-ff desarrollo`. **Pedir el OK antes de `git push`.**
