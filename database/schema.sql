
-- Execute in a new, empty videogame_store_db database.
-- Do not run on the existing development database.

BEGIN;

CREATE TABLE categorias (
                            id_categoria INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            nombre VARCHAR(100) NOT NULL UNIQUE,
                            descripcion VARCHAR(255),
                            estado BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE productos (
                           id_producto INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           id_categoria INTEGER NOT NULL REFERENCES categorias(id_categoria),
                           nombre VARCHAR(150) NOT NULL,
                           descripcion VARCHAR(255),
                           tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('CONSOLE', 'GAME')),
                           plataforma VARCHAR(100),
                           precio NUMERIC(12,2) NOT NULL CHECK (precio >= 0),
                           stock INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
                           estado BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE clientes (
                          id_cliente INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          nombre VARCHAR(100) NOT NULL,
                          apellidos VARCHAR(100) NOT NULL,
                          correo VARCHAR(150) NOT NULL UNIQUE,
                          telefono VARCHAR(20),
                          estado BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE usuarios (
                          id_usuario INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          username VARCHAR(100) NOT NULL UNIQUE,
                          contrasena VARCHAR(255) NOT NULL,
                          nombre VARCHAR(150) NOT NULL,
                          rol VARCHAR(20) NOT NULL CHECK (rol IN ('ADMIN', 'SELLER')),
                          estado BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE ventas (
                        id_venta INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        id_cliente INTEGER NOT NULL REFERENCES clientes(id_cliente),
                        id_usuario INTEGER NOT NULL REFERENCES usuarios(id_usuario),
                        fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        total NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (total >= 0),
                        estado BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE ventas_productos (
                                  id_venta INTEGER NOT NULL REFERENCES ventas(id_venta),
                                  id_producto INTEGER NOT NULL REFERENCES productos(id_producto),
                                  cantidad INTEGER NOT NULL CHECK (cantidad > 0),
                                  precio_unitario NUMERIC(12,2) NOT NULL CHECK (precio_unitario >= 0),
                                  subtotal NUMERIC(12,2) NOT NULL CHECK (subtotal = cantidad * precio_unitario),
                                  PRIMARY KEY (id_venta, id_producto)
);

COMMIT;
