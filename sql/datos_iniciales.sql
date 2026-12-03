-- Datos de prueba (valen para SQLite y MariaDB). Ejecutar DESPUES del esquema.

INSERT INTO cuidadores (nombre, telefono) VALUES ('Lucia Romero', '600111222');
INSERT INTO cuidadores (nombre, telefono) VALUES ('Carlos Vega', '600333444');
INSERT INTO cuidadores (nombre, telefono) VALUES ('Marta Gil', NULL);

INSERT INTO animales (nombre, especie, estado, id_cuidador) VALUES ('Boby', 'Canino', 'EN_REFUGIO', 1);
INSERT INTO animales (nombre, especie, estado, id_cuidador) VALUES ('Luna', 'Felino', 'EN_REFUGIO', 1);
INSERT INTO animales (nombre, especie, estado, id_cuidador) VALUES ('Nala', 'Felino', 'ADOPTADO', 2);
INSERT INTO animales (nombre, especie, estado, id_cuidador) VALUES ('Rocky', 'Canino', 'EN_TRATAMIENTO', 2);
INSERT INTO animales (nombre, especie, estado, id_cuidador) VALUES ('Pipo', 'Ave', 'EN_REFUGIO', 3);
