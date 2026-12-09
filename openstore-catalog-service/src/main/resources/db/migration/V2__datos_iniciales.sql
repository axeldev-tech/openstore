INSERT INTO division (codigo, nombre) VALUES
    ('FRU', 'Frutas y verduras'), ('PAN', 'Panadería'), ('LAC', 'Lácteos'), ('ABA', 'Abarrotes');

INSERT INTO categoria (division_id, nombre)
SELECT d.id, x.nombre FROM (VALUES
    ('FRU', 'Frutas'), ('FRU', 'Verduras'), ('PAN', 'Pan del día'), ('LAC', 'Yogures'), ('ABA', 'Conservas')
) AS x(division, nombre) JOIN division d ON d.codigo = x.division;

INSERT INTO unidad_medida (codigo, descripcion, admite_decimales) VALUES
    ('UND', 'Unidad', FALSE), ('KG', 'Kilogramo', TRUE);

INSERT INTO producto (sku, descripcion, categoria_id, unidad_medida_id, costo_unitario, perecible)
SELECT x.sku, x.descripcion, c.id, u.id, x.costo, x.perecible FROM (VALUES
    ('100001', 'Plátano de seda x kg',      'Frutas',      'KG',  2.5000, TRUE),
    ('100002', 'Tomate italiano x kg',      'Verduras',    'KG',  3.2000, TRUE),
    ('200001', 'Pan francés x unidad',      'Pan del día', 'UND', 0.2500, TRUE),
    ('300001', 'Yogur fresa 1 L',           'Yogures',     'UND', 6.9000, TRUE),
    ('400001', 'Atún en aceite 170 g',      'Conservas',   'UND', 4.8000, FALSE)
) AS x(sku, descripcion, categoria, um, costo, perecible)
JOIN categoria c ON c.nombre = x.categoria
JOIN unidad_medida u ON u.codigo = x.um;

INSERT INTO producto_ean (ean, producto_id, principal)
SELECT x.ean, p.id, TRUE FROM (VALUES
    ('7750000000011', '100001'), ('7750000000028', '100002'), ('7750000000035', '200001'),
    ('7750000000042', '300001'), ('7750000000059', '400001')
) AS x(ean, sku) JOIN producto p ON p.sku = x.sku;

INSERT INTO motivo_merma (codigo, descripcion, requiere_lote) VALUES
    ('VENCIDO', 'Producto vencido', TRUE),
    ('DETERIORO', 'Deterioro o maduración excesiva', FALSE),
    ('EMPAQUE', 'Empaque roto o dañado', FALSE);

INSERT INTO division_motivo (division_id, motivo_id)
SELECT d.id, m.id FROM (VALUES
    ('FRU', 'DETERIORO'), ('PAN', 'VENCIDO'), ('PAN', 'DETERIORO'),
    ('LAC', 'VENCIDO'), ('LAC', 'EMPAQUE'), ('ABA', 'VENCIDO'), ('ABA', 'EMPAQUE')
) AS x(division, motivo)
JOIN division d ON d.codigo = x.division
JOIN motivo_merma m ON m.codigo = x.motivo;
