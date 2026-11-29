
-- Optional demonstration data for a NEW database after schema.sql.
-- No users, passwords, hashes, or sales are included.
-- Run only once on an empty catalog.

BEGIN;

INSERT INTO categorias (nombre, descripcion) VALUES
                                                 ('PlayStation', 'PlayStation consoles and games'),
                                                 ('Xbox', 'Xbox consoles and games'),
                                                 ('Nintendo', 'Nintendo consoles and games'),
                                                 ('PC Gaming', 'PC video games'),
                                                 ('Multiplataforma', 'Cross-platform games');

INSERT INTO productos (
    id_categoria,
    nombre,
    descripcion,
    tipo,
    plataforma,
    precio,
    stock
)
SELECT
    c.id_categoria,
    v.nombre,
    v.descripcion,
    v.tipo,
    v.plataforma,
    v.precio,
    v.stock
FROM (VALUES
          ('PlayStation', 'PlayStation 5', 'Home console', 'CONSOLE', 'PlayStation 5', 10999.00, 12),
          ('Xbox', 'Xbox Series X', 'Home console', 'CONSOLE', 'Xbox Series X', 11999.00, 10),
          ('Nintendo', 'Nintendo Switch', 'Hybrid console', 'CONSOLE', 'Nintendo Switch', 6499.00, 15),
          ('PlayStation', 'Astro Bot', 'Platform game', 'GAME', 'PlayStation 5', 1299.00, 20),
          ('PlayStation', 'Gran Turismo 7', 'Racing game', 'GAME', 'PlayStation 5', 999.00, 18),
          ('Xbox', 'Forza Horizon 5', 'Racing game', 'GAME', 'Xbox Series X', 999.00, 16),
          ('Nintendo', 'Mario Kart 8 Deluxe', 'Racing game', 'GAME', 'Nintendo Switch', 1199.00, 25),
          ('Nintendo', 'Super Mario Odyssey', 'Platform game', 'GAME', 'Nintendo Switch', 1199.00, 20),
          ('PC Gaming', 'Stardew Valley', 'Farming game', 'GAME', 'PC', 249.00, 30),
          ('Multiplataforma', 'Minecraft', 'Sandbox game', 'GAME', 'PC', 499.00, 25)
     ) AS v(
            categoria,
            nombre,
            descripcion,
            tipo,
            plataforma,
            precio,
            stock
    )
         JOIN categorias c
              ON c.nombre = v.categoria;

INSERT INTO clientes (nombre, apellidos, correo) VALUES
                                                     ('Carlos', 'Garcia', 'carlos@example.com'),
                                                     ('Ana', 'Lopez', 'ana@example.com'),
                                                     ('Luis', 'Martinez', 'luis@example.com'),
                                                     ('Sofia', 'Hernandez', 'sofia@example.com'),
                                                     ('Diego', 'Perez', 'diego@example.com');

COMMIT;
