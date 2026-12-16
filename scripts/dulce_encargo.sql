DROP TABLE galleta CASCADE CONSTRAINTS;
DROP TABLE cupcake CASCADE CONSTRAINTS;
DROP TABLE torta CASCADE CONSTRAINTS;
DROP TABLE pedido CASCADE CONSTRAINTS;
DROP TABLE estado CASCADE CONSTRAINTS;
DROP TABLE cliente CASCADE CONSTRAINTS;

CREATE TABLE cliente (
                         rut              VARCHAR2(12)  NOT NULL,
                         nombre_completo  VARCHAR2(100) NOT NULL,
                         telefono         NUMBER(9)     NOT NULL,
                         CONSTRAINT pk_cliente PRIMARY KEY (rut));

CREATE TABLE estado (
                        id_estado  NUMBER(10)   NOT NULL,
                        nombre     VARCHAR2(20) NOT NULL,
                        orden      NUMBER(10)   NOT NULL,
                        CONSTRAINT pk_estado PRIMARY KEY (id_estado),
                        CONSTRAINT uq_estado_nombre UNIQUE (nombre),
                        CONSTRAINT uq_estado_orden UNIQUE (orden));

CREATE TABLE pedido (
                        id_pedido      NUMBER(10)   GENERATED ALWAYS AS IDENTITY NOT NULL,
                        codigo         VARCHAR2(8)  NOT NULL,
                        fecha_entrega  DATE         NOT NULL,
                        id_estado      NUMBER(10)   NOT NULL,
                        rut_cliente    VARCHAR2(12) NOT NULL,
                        CONSTRAINT pk_pedido PRIMARY KEY (id_pedido),
                        CONSTRAINT uq_pedido_codigo UNIQUE (codigo),
                        CONSTRAINT fk_pedido_estado FOREIGN KEY (id_estado) REFERENCES estado (id_estado),
                        CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
                        CONSTRAINT ck_pedido_codigo CHECK (REGEXP_LIKE(codigo, '^PED-[0-9]{4}$')));

CREATE TABLE torta (
                       id_pedido    NUMBER(10)   NOT NULL,
                       porciones    NUMBER(10)   NOT NULL,
                       sabor        VARCHAR2(20) NOT NULL,
                       dedicatoria  VARCHAR2(40),
                       CONSTRAINT pk_torta PRIMARY KEY (id_pedido),
                       CONSTRAINT fk_torta_pedido FOREIGN KEY (id_pedido) REFERENCES pedido (id_pedido),
                       CONSTRAINT ck_torta_porciones CHECK (porciones BETWEEN 8 AND 60));

CREATE TABLE cupcake (
                         id_pedido  NUMBER(10)   NOT NULL,
                         docenas    NUMBER(10)   NOT NULL,
                         glaseado   VARCHAR2(20) NOT NULL,
                         CONSTRAINT pk_cupcake PRIMARY KEY (id_pedido),
                         CONSTRAINT fk_cupcake_pedido FOREIGN KEY (id_pedido) REFERENCES pedido (id_pedido),
                         CONSTRAINT ck_cupcake_docenas CHECK (docenas BETWEEN 1 AND 20));

CREATE TABLE galleta (
                         id_pedido    NUMBER(10)   NOT NULL,
                         cantidad     NUMBER(10)   NOT NULL,
                         tematica     VARCHAR2(20) NOT NULL,
                         dedicatoria  VARCHAR2(40),
                         CONSTRAINT pk_galleta PRIMARY KEY (id_pedido),
                         CONSTRAINT fk_galleta_pedido FOREIGN KEY (id_pedido) REFERENCES pedido (id_pedido),
                         CONSTRAINT ck_galleta_cantidad CHECK (cantidad BETWEEN 12 AND 200));


INSERT INTO estado (id_estado, nombre, orden) VALUES (1, 'Recibido', 1);
INSERT INTO estado (id_estado, nombre, orden) VALUES (2, 'En preparación', 2);
INSERT INTO estado (id_estado, nombre, orden) VALUES (3, 'Listo', 3);
INSERT INTO estado (id_estado, nombre, orden) VALUES (4, 'Entregado', 4);

COMMIT;