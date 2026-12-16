CREATE DATABASE IF NOT EXISTS santa_delicia;
USE santa_delicia;

CREATE TABLE IF NOT EXISTS cliente (
    rut       VARCHAR(12) NOT NULL,
    nombre    VARCHAR(80) NOT NULL,
    telefono  CHAR(9)     NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_rut CHECK (rut REGEXP '^[0-9]{2}\\.[0-9]{3}\\.[0-9]{3}-[0-9K]$'), -- esto es restringuir a q el fromato sea del 0 al 9 de 2 digitos,. y asi con cada digito del rut(ej:21.328.081-8)
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$') -- lo mismo de arribita pero siendo 9 numeros del 0 al 9 para el telefono
);

CREATE TABLE IF NOT EXISTS reserva (
    codigo          CHAR(7)      NOT NULL,
    tipo            CHAR(1)      NOT NULL,
    descripcion     VARCHAR(100) NOT NULL,
    fecha           DATE         NOT NULL,
    personas        INT          NOT NULL,
    estado          VARCHAR(12)  NOT NULL DEFAULT 'PENDIENTE',
    rut_cliente     VARCHAR(12)  NOT NULL,
    numero_mesa     INT          NULL,
    zona            VARCHAR(20)  NULL,
    duracion_horas  INT          NULL,
    tipo_evento     VARCHAR(20)  NULL,
    nivel           VARCHAR(12)  NULL,
    sesiones        INT          NULL,
    CONSTRAINT pk_reserva PRIMARY KEY (codigo),
    CONSTRAINT fk_reserva_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_reserva_codigo   CHECK (codigo REGEXP '^R[MET]-[0-9]{4}$' AND SUBSTRING(codigo, 2, 1) = tipo),
    CONSTRAINT ck_reserva_tipo     CHECK (tipo IN ('M', 'E', 'T')),
    CONSTRAINT ck_reserva_personas CHECK (personas BETWEEN 1 AND 30),
    CONSTRAINT ck_reserva_estado   CHECK (estado IN ('PENDIENTE', 'CONFIRMADA', 'REALIZADA')),
    CONSTRAINT ck_reserva_mesa     CHECK (numero_mesa IS NULL OR numero_mesa BETWEEN 1 AND 15),
    CONSTRAINT ck_reserva_zona     CHECK (zona IS NULL OR zona IN ('COMEDOR_INTERIOR', 'TERRAZA', 'AFUERA')),
    CONSTRAINT ck_reserva_horas    CHECK (duracion_horas IS NULL OR duracion_horas BETWEEN 2 AND 8),
    CONSTRAINT ck_reserva_evento   CHECK (tipo_evento IS NULL OR tipo_evento IN ('CUMPLEANOS', 'REUNION_TRABAJO', 'CELEBRACION')),
    CONSTRAINT ck_reserva_nivel    CHECK (nivel IS NULL OR nivel IN ('BASICO', 'INTERMEDIO', 'AVANZADO')),
    CONSTRAINT ck_reserva_sesiones CHECK (sesiones IS NULL OR sesiones BETWEEN 1 AND 5)
);
