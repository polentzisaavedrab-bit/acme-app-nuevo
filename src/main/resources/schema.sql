CREATE TABLE IF NOT EXISTS usuarios (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre_completo VARCHAR(100) NOT NULL,
    correo          VARCHAR(150) NOT NULL UNIQUE,
    password        VARCHAR(100) NOT NULL,
    cargo           VARCHAR(80)  NOT NULL
);

CREATE TABLE IF NOT EXISTS logros (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    titulo      VARCHAR(100) NOT NULL,
    fecha       DATE         NOT NULL,
    descripcion VARCHAR(500) NOT NULL,
    usuario_id  INTEGER      NOT NULL,
    FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
);

CREATE INDEX IF NOT EXISTS idx_logros_usuario ON logros (usuario_id);
