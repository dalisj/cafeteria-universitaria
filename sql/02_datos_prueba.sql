SET client_encoding = 'UTF8';

TRUNCATE consumo_plato, consumo, cola_espera, menu_dia, bandeja, plato, estudiante, facultad RESTART IDENTITY CASCADE;

INSERT INTO facultad (nombre) VALUES ('Informática'), ('Economía'), ('Ciencias Técnicas');

INSERT INTO estudiante (matricula, nombre, id_facultad, becado)
SELECT 'E' || lpad(i::text, 3, '0'),
       (ARRAY['Ana','Luis','María','Carlos','Elena','Jorge','Lucía','Pedro','Sofía','Raúl'])[(i-1) % 10 + 1] || ' ' ||
       (ARRAY['Pérez','García','Rodríguez','López','Díaz','Torres','Valdés'])[(i-1) % 7 + 1],
       (i-1) % 3 + 1, TRUE
  FROM generate_series(1, 30) AS i;

INSERT INTO estudiante VALUES ('E031', 'Marta Suárez', 1, TRUE),
                              ('E032', 'Iván Cruz', 2, FALSE);

INSERT INTO plato VALUES
 ('A01','Arroz blanco','ARROZ'), ('P01','Pollo asado','PROTEINA'), ('P02','Huevo hervido','PROTEINA'),
 ('G01','Frijoles negros','GUARNICION'), ('E01','Ensalada de col','ENSALADA'), ('D01','Dulce de guayaba','POSTRE');

INSERT INTO menu_dia (fecha, codigo_plato, preparadas) VALUES
 (CURRENT_DATE,'A01',40), (CURRENT_DATE,'P01',12), (CURRENT_DATE,'P02',15),
 (CURRENT_DATE,'G01',40), (CURRENT_DATE,'E01',40), (CURRENT_DATE,'D01',40);

INSERT INTO bandeja (numero, estado, posicion_pila)
SELECT i, 'LIMPIA', 6 - i FROM generate_series(1, 5) AS i;
INSERT INTO bandeja (numero, estado) SELECT i, 'SUCIA' FROM generate_series(6, 13) AS i;

INSERT INTO cola_espera (fecha, matricula)
SELECT CURRENT_DATE, 'E' || lpad(i::text, 3, '0') FROM generate_series(1, 30) AS i ORDER BY i;
