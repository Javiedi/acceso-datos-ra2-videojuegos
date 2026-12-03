-- Criterio e: estructura de la base de datos (MariaDB)
-- La base de datos y el usuario se crean ANTES, con un cliente (ver el manual, apartado 2).
-- Este script solo crea las tablas dentro de la base de datos a la que te conectes.

DROP TABLE IF EXISTS animales;
DROP TABLE IF EXISTS cuidadores;

CREATE TABLE cuidadores (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    nombre   VARCHAR(80) NOT NULL,
    telefono VARCHAR(20)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE animales (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(60) NOT NULL,
    especie     VARCHAR(40) NOT NULL,
    estado      VARCHAR(20) NOT NULL DEFAULT 'EN_REFUGIO',
    id_cuidador INT NOT NULL,
    CONSTRAINT ck_animales_estado CHECK (estado IN ('EN_REFUGIO', 'ADOPTADO', 'EN_TRATAMIENTO')),
    CONSTRAINT fk_animales_cuidador FOREIGN KEY (id_cuidador) REFERENCES cuidadores (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
