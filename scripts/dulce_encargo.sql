DROP DATABASE IF EXISTS dulce_encargo;
CREATE DATABASE dulce_encargo CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE dulce_encargo;


CREATE TABLE cliente (
                         rut              VARCHAR(12)  NOT NULL,
                         nombre_completo  VARCHAR(100) NOT NULL,
                         telefono         INT          NOT NULL,
                         CONSTRAINT pk_cliente PRIMARY KEY (rut)
);


CREATE TABLE estado (
                        id_estado  INT          NOT NULL,
                        nombre     VARCHAR(20)  NOT NULL,
                        orden      INT          NOT NULL,
                        CONSTRAINT pk_estado PRIMARY KEY (id_estado),
                        CONSTRAINT uq_estado_nombre UNIQUE (nombre),
                        CONSTRAINT uq_estado_orden UNIQUE (orden)
);


CREATE TABLE pedido (
                        id_pedido      INT          NOT NULL AUTO_INCREMENT,
                        codigo         VARCHAR(8)   NOT NULL,
                        fecha_entrega  DATE         NOT NULL,
                        id_estado      INT          NOT NULL,
                        rut_cliente    VARCHAR(12)  NOT NULL,
                        CONSTRAINT pk_pedido PRIMARY KEY (id_pedido),
                        CONSTRAINT uq_pedido_codigo UNIQUE (codigo),
                        CONSTRAINT fk_pedido_estado FOREIGN KEY (id_estado) REFERENCES estado (id_estado),
                        CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
                        CONSTRAINT ck_pedido_codigo CHECK (codigo REGEXP '^PED-[0-9]{4}$')
    );


CREATE TABLE torta (
                       id_pedido    INT          NOT NULL,
                       porciones    INT          NOT NULL,
                       sabor        VARCHAR(20)  NOT NULL,
                       dedicatoria  VARCHAR(40)  NULL,
                       CONSTRAINT pk_torta PRIMARY KEY (id_pedido),
                       CONSTRAINT fk_torta_pedido FOREIGN KEY (id_pedido) REFERENCES pedido (id_pedido),
                       CONSTRAINT ck_torta_porciones CHECK (porciones BETWEEN 8 AND 60)
);

CREATE TABLE cupcake (
                          id_pedido  INT          NOT NULL,
                          docenas    INT          NOT NULL,
                          glaseado   VARCHAR(20)  NOT NULL,
                          CONSTRAINT pk_cupcakes PRIMARY KEY (id_pedido),
                          CONSTRAINT fk_cupcake_pedido FOREIGN KEY (id_pedido) REFERENCES pedido (id_pedido),
                          CONSTRAINT ck_cupcake_docenas CHECK (docenas BETWEEN 1 AND 20)
);

CREATE TABLE galleta (
                          id_pedido    INT          NOT NULL,
                          cantidad     INT          NOT NULL,
                          tematica     VARCHAR(20)  NOT NULL,
                          dedicatoria  VARCHAR(40)  NULL,
                          CONSTRAINT pk_galleta PRIMARY KEY (id_pedido),
                          CONSTRAINT fk_galleta_pedido FOREIGN KEY (id_pedido) REFERENCES pedido (id_pedido),
                          CONSTRAINT ck_galleta_cantidad CHECK (cantidad BETWEEN 12 AND 200)
);

INSERT INTO estado (id_estado, nombre, orden) VALUES (1, 'Recibido', 1);
INSERT INTO estado (id_estado, nombre, orden) VALUES (2, 'En preparación', 2);
INSERT INTO estado (id_estado, nombre, orden) VALUES (3, 'Listo', 3);
INSERT INTO estado (id_estado, nombre, orden) VALUES (4, 'Entregado', 4);