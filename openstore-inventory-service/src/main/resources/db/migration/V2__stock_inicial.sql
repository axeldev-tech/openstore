-- Stock inicial de demostración: los 5 productos del catálogo (ids 1 a 5) en las tiendas T001 (1) y T002 (2).
INSERT INTO stock (tienda_id, producto_id, cantidad)
SELECT t.tienda_id, p.producto_id, 100.000
FROM (VALUES (1), (2)) AS t(tienda_id)
CROSS JOIN (VALUES (1), (2), (3), (4), (5)) AS p(producto_id);
