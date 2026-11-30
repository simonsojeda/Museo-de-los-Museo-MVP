CREATE TABLE usuarios (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    display_name VARCHAR(100) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role ENUM('CLIENTE','ADMIN','INVESTIGADOR') NOT NULL,
    avatar INT NOT NULL,
    notifications BIT NOT NULL,
    reduce_motion BIT NOT NULL,
    language VARCHAR(30) NOT NULL
);

CREATE TABLE avisos (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    created_at BIGINT NOT NULL
);

INSERT INTO avisos (title, message, created_at)
VALUES ('Bienvenido', 'Explora el catálogo y el mapa de museos ficticios.', UNIX_TIMESTAMP() * 1000);
