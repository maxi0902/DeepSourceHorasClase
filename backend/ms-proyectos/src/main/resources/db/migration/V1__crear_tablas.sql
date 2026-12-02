-- Este es el bloque que crea la tabla de proyectos
CREATE TABLE proyectos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre VARCHAR(255) NOT NULL,
    cliente VARCHAR(255) NOT NULL,
    lider_id INTEGER NOT NULL,
    avance INTEGER NOT NULL DEFAULT 0,
    estado VARCHAR(20) NOT NULL,
    fecha_fin VARCHAR(10),
    urgente BOOLEAN NOT NULL DEFAULT 0,
    color VARCHAR(7)
);

-- Este es el bloque que crea la tabla de quién está en cada proyecto
CREATE TABLE proyecto_usuario (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    proyecto_id INTEGER NOT NULL,
    usuario_id INTEGER NOT NULL
);

-- Este es el bloque que crea la tabla de tareas
CREATE TABLE tareas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    proyecto_id INTEGER NOT NULL,
    nombre VARCHAR(255) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    urgente BOOLEAN NOT NULL DEFAULT 0,
    usuario_id INTEGER
);

-- Este es el bloque que crea la tabla de registros de horas
CREATE TABLE registros (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    proyecto_id INTEGER NOT NULL,
    tarea_id INTEGER NOT NULL,
    fecha VARCHAR(10) NOT NULL,
    minutos INTEGER NOT NULL,
    tipo_hora VARCHAR(20) NOT NULL,
    descripcion VARCHAR(200)
);
