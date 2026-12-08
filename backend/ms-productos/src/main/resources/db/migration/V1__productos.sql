CREATE TABLE productos (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(120) NOT NULL, category VARCHAR(30) NOT NULL, description VARCHAR(1500) NOT NULL,
    price INT NOT NULL, stock INT NOT NULL, weight_kg DOUBLE NOT NULL, image_kind VARCHAR(20) NOT NULL,
    active BIT NOT NULL, deleted BIT NOT NULL
);

CREATE TABLE carritos (user_id INT NOT NULL PRIMARY KEY);
CREATE TABLE carrito_lineas (
    user_id INT NOT NULL, product_id INT NOT NULL, quantity INT NOT NULL,
    PRIMARY KEY (user_id, product_id),
    FOREIGN KEY (user_id) REFERENCES carritos(user_id),
    FOREIGN KEY (product_id) REFERENCES productos(id)
);

CREATE TABLE solicitudes (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, operation_id VARCHAR(36) NOT NULL,
    title VARCHAR(160) NOT NULL, category VARCHAR(30) NOT NULL, amount INT NOT NULL, status VARCHAR(30) NOT NULL,
    created_at BIGINT NOT NULL, updated_at BIGINT NOT NULL,
    UNIQUE (user_id, operation_id)
);
CREATE TABLE solicitud_lineas (
    request_id INT NOT NULL, line_number INT NOT NULL, product_id INT NOT NULL, product_title VARCHAR(120) NOT NULL,
    unit_price INT NOT NULL, quantity INT NOT NULL,
    PRIMARY KEY (request_id, line_number),
    FOREIGN KEY (request_id) REFERENCES solicitudes(id),
    FOREIGN KEY (product_id) REFERENCES productos(id)
);

INSERT INTO productos (id, title, category, description, price, stock, weight_kg, image_kind, active, deleted) VALUES
(1,'Historia del arte iberoamericano','Libros','Publicación ficticia, tapa dura, 180 páginas.',18500,12,0.8,'book',1,0),
(2,'Kit de conservación documental','Materiales','Kit didáctico para prácticas de conservación.',24500,8,1.2,'kit',1,0),
(3,'Curso de curaduría virtual','Cursos','Introducción a herramientas y criterios curatoriales.',39000,20,0,'course',1,0),
(4,'Taller de museología digital','Cursos','Formación simulada con materiales de consulta.',29000,12,0,'course',1,0),
(5,'Bolso patrimonio cultural','Merchandising','Bolso de tela con ilustración de arquitectura museal.',9800,19,0.35,'merch',1,0),
(6,'Cuaderno del investigador','Publicaciones','Bitácora para fichas de investigación museográfica.',6900,14,0.4,'book',1,0);
