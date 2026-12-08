-- Crea primero 'museo_app'@'localhost' con una contraseña propia en Workbench.
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES, DROP
ON museo_usuarios.* TO 'museo_app'@'localhost';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES, DROP
ON museo_catalogo.* TO 'museo_app'@'localhost';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES, DROP
ON museo_productos.* TO 'museo_app'@'localhost';
