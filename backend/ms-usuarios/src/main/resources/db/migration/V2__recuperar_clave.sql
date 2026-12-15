-- Este es el bloque que agrega el código para recuperar la contraseña y su vencimiento (en milisegundos)
ALTER TABLE usuarios ADD COLUMN codigo_recuperacion VARCHAR(6);
ALTER TABLE usuarios ADD COLUMN codigo_vence INTEGER;
