-- Catalogo base para una tienda de ropa.

INSERT INTO category (id, name) VALUES
    (1, 'Ropa de mujer'),
    (2, 'Ropa de hombre'),
    (3, 'Calzado'),
    (4, 'Accesorios');

INSERT INTO sub_category (id, name, category_id) VALUES
    (1, 'Polos y camisetas', 1),
    (2, 'Blusas', 1),
    (3, 'Pantalones', 1),
    (4, 'Vestidos', 1),
    (5, 'Polos y camisetas', 2),
    (6, 'Camisas', 2),
    (7, 'Pantalones', 2),
    (8, 'Casacas', 2),
    (9, 'Zapatillas', 3),
    (10, 'Sandalias', 3),
    (11, 'Bolsos', 4),
    (12, 'Gorras', 4);

INSERT INTO colors (id, name, codigo_hex) VALUES
    (1, 'Negro', '#000000'),
    (2, 'Blanco', '#FFFFFF'),
    (3, 'Rojo', '#C62828'),
    (4, 'Azul marino', '#13294B'),
    (5, 'Verde oliva', '#556B2F'),
    (6, 'Beige', '#D9C2A3'),
    (7, 'Rosa', '#E8A0BF'),
    (8, 'Gris', '#808080');

INSERT INTO talla (id, name, type) VALUES
    (1, 'XS', 'ALFABETICA'),
    (2, 'S', 'ALFABETICA'),
    (3, 'M', 'ALFABETICA'),
    (4, 'L', 'ALFABETICA'),
    (5, 'XL', 'ALFABETICA'),
    (6, '36', 'NUMERICA'),
    (7, '38', 'NUMERICA'),
    (8, '40', 'NUMERICA'),
    (9, '42', 'NUMERICA'),
    (10, '39', 'NUMERICA'),
    (11, '40', 'NUMERICA'),
    (12, '41', 'NUMERICA');

INSERT INTO products (id, name, description, size_chart_url, price, category_id, sub_category_id) VALUES
    (1, 'Camiseta basica de algodon', 'Camiseta de algodon peinado con corte regular.', 'https://example.com/size-charts/tshirts', 39.90, 1, 1),
    (2, 'Blusa satinada', 'Blusa de manga larga con acabado satinado.', 'https://example.com/size-charts/blouses', 79.90, 1, 2),
    (3, 'Pantalon cargo urbano', 'Pantalon cargo de corte recto con bolsillos laterales.', 'https://example.com/size-charts/pants', 119.90, 1, 3),
    (4, 'Vestido midi floral', 'Vestido midi ligero con estampado floral.', 'https://example.com/size-charts/dresses', 129.90, 1, 4),
    (5, 'Polo pique clasico', 'Polo pique de manga corta con cuello y botones.', 'https://example.com/size-charts/polos', 69.90, 2, 5),
    (6, 'Camisa de lino', 'Camisa de lino de manga larga y corte regular.', 'https://example.com/size-charts/shirts', 99.90, 2, 6),
    (7, 'Jean recto clasico', 'Jean de denim con corte recto y cinco bolsillos.', 'https://example.com/size-charts/jeans', 139.90, 2, 7),
    (8, 'Casaca cortaviento', 'Casaca ligera impermeable para uso diario.', 'https://example.com/size-charts/jackets', 149.90, 2, 8),
    (9, 'Zapatillas urbanas', 'Zapatillas casuales con suela de goma.', 'https://example.com/size-charts/shoes', 179.90, 3, 9),
    (10, 'Sandalias de tiras', 'Sandalias comodas con tiras ajustables.', 'https://example.com/size-charts/sandals', 89.90, 3, 10),
    (11, 'Bolso tote de lona', 'Bolso tote amplio de lona resistente.', NULL, 74.90, 4, 11),
    (12, 'Gorra de algodon', 'Gorra ajustable de algodon con visera curva.', NULL, 44.90, 4, 12);

INSERT INTO product_variant
    (id, product_id, color_id, talla_id, stock, reserved_stock, version, min_stock)
VALUES
    (1, 1, 1, 2, 25, 0, 0, 5),
    (2, 1, 1, 3, 35, 0, 0, 5),
    (3, 1, 2, 3, 30, 0, 0, 5),
    (4, 1, 2, 4, 20, 0, 0, 5),
    (5, 2, 7, 2, 12, 0, 0, 3),
    (6, 2, 2, 3, 18, 0, 0, 3),
    (7, 3, 5, 3, 15, 0, 0, 4),
    (8, 3, 4, 4, 20, 0, 0, 4),
    (9, 3, 1, 5, 10, 0, 0, 3),
    (10, 4, 7, 2, 8, 0, 0, 2),
    (11, 4, 3, 3, 10, 0, 0, 2),
    (12, 5, 4, 2, 20, 0, 0, 4),
    (13, 5, 2, 3, 25, 0, 0, 4),
    (14, 5, 1, 4, 18, 0, 0, 4),
    (15, 6, 6, 3, 14, 0, 0, 3),
    (16, 6, 2, 4, 16, 0, 0, 3),
    (17, 7, 1, 7, 12, 0, 0, 3),
    (18, 7, 4, 8, 15, 0, 0, 3),
    (19, 7, 1, 9, 10, 0, 0, 3),
    (20, 8, 4, 3, 9, 0, 0, 2),
    (21, 8, 1, 4, 11, 0, 0, 2),
    (22, 9, 2, 10, 14, 0, 0, 3),
    (23, 9, 1, 11, 18, 0, 0, 3),
    (24, 9, 8, 12, 12, 0, 0, 3),
    (25, 10, 6, 6, 10, 0, 0, 2),
    (26, 10, 1, 7, 12, 0, 0, 2),
    (27, 11, 6, 1, 12, 0, 0, 2),
    (28, 11, 1, 1, 15, 0, 0, 2),
    (29, 12, 1, 1, 20, 0, 0, 4),
    (30, 12, 4, 1, 16, 0, 0, 4);

-- Mantiene las secuencias identity despues de insertar IDs explicitos.
SELECT setval(pg_get_serial_sequence('category', 'id'), (SELECT MAX(id) FROM category));
SELECT setval(pg_get_serial_sequence('sub_category', 'id'), (SELECT MAX(id) FROM sub_category));
SELECT setval(pg_get_serial_sequence('colors', 'id'), (SELECT MAX(id) FROM colors));
SELECT setval(pg_get_serial_sequence('talla', 'id'), (SELECT MAX(id) FROM talla));
SELECT setval(pg_get_serial_sequence('products', 'id'), (SELECT MAX(id) FROM products));
SELECT setval(pg_get_serial_sequence('product_variant', 'id'), (SELECT MAX(id) FROM product_variant));
