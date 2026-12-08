-- Crea primero 'museo_app'@'127.0.0.1' con una contraseña propia en phpMyAdmin.
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES, DROP
ON museo_usuarios.* TO 'museo_app'@'127.0.0.1';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES, DROP
ON museo_catalogo.* TO 'museo_app'@'127.0.0.1';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES, DROP
ON museo_productos.* TO 'museo_app'@'127.0.0.1';
