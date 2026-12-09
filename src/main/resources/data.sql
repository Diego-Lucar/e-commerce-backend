-- Categorias principales
INSERT INTO category (name)
SELECT catalog.name
FROM (VALUES
    ('Casaca'),
    ('Jersey'),
    ('Accesorios'),
    ('Polos'),
    ('Jeans'),
    ('Pantalones')
) AS catalog(name)
WHERE NOT EXISTS (
    SELECT 1
    FROM category existing
    WHERE existing.name = catalog.name
);

-- Subcategorias asociadas a su categoria correspondiente
INSERT INTO sub_category (name, category_id)
SELECT catalog.subcategory_name, category.id
FROM (VALUES
    ('Accesorios', 'Bag'),
    ('Polos', 'Slim fit'),
    ('Polos', 'OffShoulder'),
    ('Jeans', 'Low Rise Flared'),
    ('Jeans', 'Baggy')
) AS catalog(category_name, subcategory_name)
JOIN category ON category.name = catalog.category_name
WHERE NOT EXISTS (
    SELECT 1
    FROM sub_category existing
    WHERE existing.name = catalog.subcategory_name
      AND existing.category_id = category.id
);

-- Colores y codigos hexadecimales
INSERT INTO colors (name, codigo_hex)
SELECT catalog.name, catalog.codigo_hex
FROM (VALUES
    ('Verde', '#008000'),
    ('Plomo oscuro', '#4A4A4A'),
    ('Negro', '#000000'),
    ('Borgoña', '#800020'),
    ('Verde oliva', '#808000'),
    ('Blanco', '#FFFFFF'),
    ('Hielo', '#EAF4F4'),
    ('Azul Denim', '#3F638C'),
    ('Stone wash', '#7892A8'),
    ('Coral uva', '#C77A7A'),
    ('Perla', '#EAE0D5')
) AS catalog(name, codigo_hex)
WHERE NOT EXISTS (
    SELECT 1
    FROM colors existing
    WHERE existing.name = catalog.name
);

-- Tallas alfabeticas
INSERT INTO talla (name, type)
SELECT catalog.name, 'ALFABETICA'
FROM (VALUES ('S'), ('M'), ('L')) AS catalog(name)
WHERE NOT EXISTS (
    SELECT 1
    FROM talla existing
    WHERE existing.name = catalog.name
      AND existing.type = 'ALFABETICA'
);

-- Tallas numericas
INSERT INTO talla (name, type)
SELECT catalog.name, 'NUMERICA'
FROM (VALUES ('28'), ('30'), ('32')) AS catalog(name)
WHERE NOT EXISTS (
    SELECT 1
    FROM talla existing
    WHERE existing.name = catalog.name
      AND existing.type = 'NUMERICA'
);
