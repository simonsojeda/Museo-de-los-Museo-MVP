CREATE TABLE museos (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL, country VARCHAR(80) NOT NULL, city VARCHAR(80) NOT NULL,
    description VARCHAR(1500) NOT NULL, project VARCHAR(120) NOT NULL,
    lat DOUBLE NOT NULL, lon DOUBLE NOT NULL, virtual_url VARCHAR(300) NOT NULL, featured BIT NOT NULL
);

CREATE TABLE favoritos (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL, museum_id INT NOT NULL,
    UNIQUE (user_id, museum_id),
    FOREIGN KEY (museum_id) REFERENCES museos(id) ON DELETE CASCADE
);

INSERT INTO museos (id, name, country, city, description, project, lat, lon, virtual_url, featured) VALUES
(1,'Archivo de Arte Colonial (Demo)','Colombia','Bogotá','Colección académica de arte colonial y mediación digital.','Patrimonio digital',4.711,-74.072,'https://example.org/visita-demo',1),
(2,'Galería Virtual Andina (Demo)','Chile','Santiago','Experiencia introductoria a patrimonio y culturas del territorio andino.','Rutas iberoamericanas',-33.4489,-70.6693,'https://example.org/visita-demo',1),
(3,'Centro de Memoria Digital (Demo)','México','Ciudad de México','Recorrido de exposiciones museológicas de investigación.','Patrimonio digital',19.4326,-99.1332,'https://example.org/visita-demo',0),
(4,'Museo de Artes Iberoamericanas (Demo)','España','Madrid','Muestra interactiva de materiales culturales ficticios.','Rutas iberoamericanas',40.4168,-3.7038,'https://example.org/visita-demo',0),
(5,'Museo Virtual de Ciencias (Demo)','Perú','Lima','Colección simulada de patrimonio científico y conservación.','Educación museológica',-12.0464,-77.0428,'https://example.org/visita-demo',0),
(6,'Museo de Nuevas Narrativas (Demo)','Argentina','Buenos Aires','Explora prácticas de creación, educación y participación cultural.','Educación museológica',-34.6037,-58.3816,'https://example.org/visita-demo',0);
