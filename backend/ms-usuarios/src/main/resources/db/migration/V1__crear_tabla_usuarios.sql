-- Este es el bloque que crea la tabla de usuarios
CREATE TABLE usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre VARCHAR(255) NOT NULL,
    correo VARCHAR(255) NOT NULL UNIQUE,
    clave VARCHAR(255) NOT NULL,
    perfil VARCHAR(20),
    cargo VARCHAR(255),
    lider_id INTEGER
);
