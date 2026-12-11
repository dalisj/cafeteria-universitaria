SET client_encoding = 'UTF8';

DROP TABLE IF EXISTS consumo_plato, consumo, cola_espera, menu_dia, bandeja, plato, estudiante, facultad CASCADE;

CREATE TABLE facultad (
    id_facultad SERIAL PRIMARY KEY,
    nombre      VARCHAR(80) NOT NULL UNIQUE CHECK (btrim(nombre) <> '')
);

CREATE TABLE estudiante (
    matricula   VARCHAR(15) PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL CHECK (btrim(nombre) <> ''),
    id_facultad INTEGER NOT NULL REFERENCES facultad,
    becado      BOOLEAN NOT NULL
);

CREATE TABLE plato (
    codigo VARCHAR(10) PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL CHECK (btrim(nombre) <> ''),
    tipo   VARCHAR(12) NOT NULL CHECK (tipo IN ('ARROZ','PROTEINA','GUARNICION','ENSALADA','POSTRE'))
);

CREATE TABLE menu_dia (
    fecha        DATE NOT NULL,
    codigo_plato VARCHAR(10) NOT NULL REFERENCES plato,
    preparadas   INTEGER NOT NULL CHECK (preparadas > 0),
    servidas     INTEGER NOT NULL DEFAULT 0 CHECK (servidas >= 0),
    retirado     BOOLEAN NOT NULL DEFAULT FALSE,
    orden        SERIAL,
    PRIMARY KEY (fecha, codigo_plato),
    CHECK (servidas <= preparadas),
    CHECK (retirado OR servidas < preparadas)
);

CREATE TABLE bandeja (
    numero        INTEGER PRIMARY KEY CHECK (numero > 0),
    estado        VARCHAR(8) NOT NULL CHECK (estado IN ('LIMPIA','EN_USO','SUCIA')),
    posicion_pila INTEGER UNIQUE,
    CHECK ((estado = 'LIMPIA') = (posicion_pila IS NOT NULL))
);

CREATE TABLE cola_espera (
    turno     SERIAL PRIMARY KEY,
    fecha     DATE NOT NULL,
    matricula VARCHAR(15) NOT NULL REFERENCES estudiante,
    UNIQUE (fecha, matricula)
);

CREATE TABLE consumo (
    numero         SERIAL PRIMARY KEY,
    matricula      VARCHAR(15) NOT NULL REFERENCES estudiante,
    fecha          DATE NOT NULL,
    hora           TIME NOT NULL,
    numero_bandeja INTEGER NOT NULL REFERENCES bandeja,
    CONSTRAINT un_almuerzo_diario UNIQUE (matricula, fecha)
);

CREATE TABLE consumo_plato (
    numero_consumo INTEGER NOT NULL REFERENCES consumo ON DELETE CASCADE,
    codigo_plato   VARCHAR(10) NOT NULL REFERENCES plato,
    PRIMARY KEY (numero_consumo, codigo_plato)
);
