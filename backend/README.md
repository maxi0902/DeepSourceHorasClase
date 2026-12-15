# Microservicios de DeepSource Horas

Dos microservicios en Spring Boot 4.0.6 con Java 21. Cada uno tiene su propia base de datos SQLite, que crea Flyway, y carga datos de prueba la primera vez (con un `DataInitializer`, igual que el microservicio de Mascotas del ramo Fullstack).

| Microservicio | Puerto | Base de datos | Qué guarda |
|---|---|---|---|
| `ms-usuarios` | 8081 | `usuarios.db` | Las personas, con su clave cifrada con BCrypt |
| `ms-proyectos` | 8082 | `proyectos.db` | Proyectos, integrantes, tareas y registros de horas, más la plataforma web |

Los dos no se llaman entre sí: `ms-proyectos` solo guarda el `usuarioId`, y los nombres los pide la app (o la web) a `ms-usuarios`.

Carpetas de cada uno: `controller` (endpoints), `service` (lógica), `repository` (JPA), `model` (entidades), `component` (datos de prueba) y `exception` (errores 400, 404 y 409; en ms-usuarios son subclases de `UsuarioException`, cada una con su código HTTP).

## ms-usuarios · `http://localhost:8081/api/v1/usuarios`

| Método | Ruta | Para qué | Respuestas |
|---|---|---|---|
| POST | `/login` | Cuerpo `{"correo": "...", "clave": "..."}`. Lo usa el login de la app | 200 con el usuario (sin la clave) · 401 si no coincide · 400 si falta un campo |
| GET | `/` | Todos los usuarios (la web los usa para asignar personas) | 200 |
| GET | `/{id}` | Un usuario (por ejemplo, el líder en el Detalle del proyecto) | 200 · 404 |
| GET | `/{id}/equipo` | Los usuarios cuyo líder es `{id}` (pantalla Equipo) | 200 |
| POST | `/` | Crear cuenta: `{"nombre", "correo", "clave", "cargo"}`. Parte como `PRACTICANTE` | 201 · 409 si el correo ya existe · 400 si falta un dato |
| PUT | `/{id}` | Editar perfil: `{"nombre", "cargo"}` | 200 · 404 · 400 |
| PUT | `/{id}/rol` | El administrador cambia el rol: `{"perfil": "DEV"}` (DEV, LEADER, PRACTICANTE o ADMIN) | 200 · 404 · 400 si el rol no existe |
| DELETE | `/{id}` | Borrar una cuenta | 204 · 404 |
| POST | `/recuperar` | `{"correo"}`: crea un código de 6 números que vence en 15 minutos. Como no hay servidor de correo, lo devuelve en la respuesta | 200 `{"mensaje", "codigo"}` · 404 |
| POST | `/restablecer` | `{"correo", "codigo", "claveNueva"}`: cambia la clave y borra el código | 204 · 400 si el código no coincide o venció |

## ms-proyectos · `http://localhost:8082/api/v1`

| Método | Ruta | Para qué | Quién lo usa |
|---|---|---|---|
| GET | `/proyectos` | Todos, o solo los de una persona con `?usuarioId=1` | App y web |
| GET | `/proyectos/{id}` | Un proyecto | App |
| POST | `/proyectos` | Crear un proyecto (201) | Web |
| PUT | `/proyectos/{id}` | Cambiar el estado o el avance | Web |
| DELETE | `/proyectos/{id}` | Borrar (409 "Tiene horas registradas" si tiene horas) | Web |
| GET | `/proyectos/{id}/integrantes` | Ids de las personas del proyecto | Web |
| POST | `/proyectos/{id}/integrantes/{usuarioId}` | Asignar una persona | Web |
| DELETE | `/proyectos/{id}/integrantes/{usuarioId}` | Quitar una persona (sus tareas quedan disponibles) | Web |
| GET | `/tareas` | Todas, o las de un proyecto con `?proyectoId=1` | App y web |
| POST | `/tareas` | Crear una tarea; parte como Abierta (`TODO`) si no trae estado | Web |
| PUT | `/tareas/{id}` | Cambiar el estado (cuerpo `{"estado": "DONE"}`) | Web |
| PUT | `/tareas/{id}/tomar/{usuarioId}` | El trabajador toma la tarea; si estaba en Backlog pasa a Abierta. 409 si ya tiene dueño | **App** |
| DELETE | `/tareas/{id}` | Borrar (409 si tiene horas) | Web |
| GET | `/registros?usuarioId=1&desde=2026-11-23&hasta=2026-11-29` | Registros entre dos fechas (los 3 filtros son opcionales) | App y web |
| POST | `/registros` | Crear un registro (201) | **App** |
| PUT | `/registros/{id}` | Corregir un registro | **App** |
| DELETE | `/registros/{id}` | Borrar un registro (204 o 404) | **App** |

**Validaciones** (`@Valid`): un registro necesita usuario, proyecto, tarea, fecha y tipo de hora, y entre 1 y 1440 minutos. Si algo falla, responde 400 con el campo y el mensaje, por ejemplo `{"minutos":"Registra al menos 1 minuto"}`.

## Probarlo sin la app

```bash
curl -X POST http://localhost:8081/api/v1/usuarios/login -H "Content-Type: application/json" -d '{"correo":"ana.perez@deepsource.cl","clave":"horas123"}'
curl "http://localhost:8082/api/v1/proyectos?usuarioId=1"
curl -X PUT http://localhost:8082/api/v1/tareas/5/tomar/1
```

## Pruebas

En cada carpeta: `./mvnw test` (o `mvnw.cmd test` en Windows).
- `ms-usuarios`: `UsuarioServiceTest` (14 pruebas: login, registro, perfil, rol, borrar y recuperar la clave).
- `ms-proyectos`: `TareaServiceTest`, `ProyectoServiceTest` y `RegistroServiceTest` (11 pruebas).

Usan JUnit 5 y Mockito: el repositorio se simula con `@Mock`, así que no hace falta la base de datos.
