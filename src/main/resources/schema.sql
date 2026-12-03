-- DDL: modelo normalizado (3FN). El rol se separa en su propia tabla.
CREATE TABLE IF NOT EXISTS roles (
    id          SMALLINT     PRIMARY KEY,
    nombre      VARCHAR(30)  NOT NULL UNIQUE,
    descripcion VARCHAR(150) NOT NULL
);

CREATE TABLE IF NOT EXISTS usuarios (
    id                  BIGSERIAL     PRIMARY KEY,
    nombres             VARCHAR(100)  NOT NULL,
    apellidos           VARCHAR(100)  NOT NULL,
    fecha_nacimiento    DATE,
    direccion           VARCHAR(200),
    telefono            VARCHAR(20),
    correo_electronico  VARCHAR(120)  NOT NULL UNIQUE,
    documento_identidad VARCHAR(20)   NOT NULL UNIQUE,
    salario_base        NUMERIC(15,2) NOT NULL CHECK (salario_base BETWEEN 0 AND 15000000),
    clave               VARCHAR(100)  NOT NULL,
    id_rol              SMALLINT      NOT NULL REFERENCES roles (id)
);

-- DML: datos maestros
INSERT INTO roles (id, nombre, descripcion) VALUES
    (1, 'ADMIN',   'Administrador del sistema'),
    (2, 'ASESOR',  'Asesor que revisa solicitudes de credito'),
    (3, 'CLIENTE', 'Solicitante de prestamos')
ON CONFLICT (id) DO NOTHING;
