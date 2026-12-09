-- Usuarios, tiendas, roles y menú del MVP (no hay pantalla de administración).
-- Contraseña de todos los usuarios de prueba: OpenStore123!
INSERT INTO rol (codigo, nombre) VALUES
    ('OPERADOR', 'Operador de tienda'),
    ('SUPERVISOR', 'Supervisor'),
    ('JEFE', 'Jefe de tienda'),
    ('GERENTE', 'Gerente');

INSERT INTO tienda (codigo, nombre, formato, direccion) VALUES
    ('T001', 'Tienda Centro', 'SUPERMERCADO', 'Av. Principal 100'),
    ('T002', 'Tienda Norte', 'EXPRESS', 'Av. Norte 250');

INSERT INTO usuario (username, password_hash, nombres, email) VALUES
    ('operador1',   '$2a$10$ix8YP318Omxu7ICKgcrp2Oi6PDG0taPDOjRQs2/hCnJ6u50zRC38a', 'Operador Uno',   'operador1@openstore.dev'),
    ('supervisor1', '$2a$10$ix8YP318Omxu7ICKgcrp2Oi6PDG0taPDOjRQs2/hCnJ6u50zRC38a', 'Supervisor Uno', 'supervisor1@openstore.dev'),
    ('jefe1',       '$2a$10$ix8YP318Omxu7ICKgcrp2Oi6PDG0taPDOjRQs2/hCnJ6u50zRC38a', 'Jefe Uno',       'jefe1@openstore.dev'),
    ('gerente1',    '$2a$10$ix8YP318Omxu7ICKgcrp2Oi6PDG0taPDOjRQs2/hCnJ6u50zRC38a', 'Gerente Uno',    'gerente1@openstore.dev');

INSERT INTO usuario_tienda (usuario_id, tienda_id, rol_id, predeterminada)
SELECT u.id, t.id, r.id, x.pred
FROM (VALUES
        ('operador1',   'T001', 'OPERADOR',   TRUE),
        ('supervisor1', 'T001', 'SUPERVISOR', TRUE),
        ('jefe1',       'T001', 'JEFE',       TRUE),
        ('jefe1',       'T002', 'SUPERVISOR', FALSE),
        ('gerente1',    'T001', 'GERENTE',    TRUE),
        ('gerente1',    'T002', 'GERENTE',    FALSE)
     ) AS x(username, tienda, rol, pred)
JOIN usuario u ON u.username = x.username
JOIN tienda  t ON t.codigo   = x.tienda
JOIN rol     r ON r.codigo   = x.rol;

INSERT INTO opcion_menu (codigo, nombre, ruta, icono, orden) VALUES
    ('MERMA_REGISTRAR',   'Registrar merma',     '/mermas/registro',     'add',       1),
    ('MERMA_BANDEJA',     'Bandeja de mermas',   '/mermas/bandeja',      'inbox',     2),
    ('AJUSTE_INVENTARIO', 'Ajuste de inventario','/inventario/ajustes',  'tune',      3),
    ('REPOSICION',        'Reposición',          '/reposicion',          'local_shipping', 4),
    ('DASHBOARD_MERMAS',  'Dashboard de mermas', '/indicadores/mermas',  'insights',  5);

INSERT INTO rol_opcion (rol_id, opcion_id)
SELECT r.id, o.id
FROM (VALUES
        ('OPERADOR',   'MERMA_REGISTRAR'), ('OPERADOR',   'AJUSTE_INVENTARIO'),
        ('SUPERVISOR', 'MERMA_REGISTRAR'), ('SUPERVISOR', 'MERMA_BANDEJA'), ('SUPERVISOR', 'AJUSTE_INVENTARIO'),
        ('JEFE',       'MERMA_REGISTRAR'), ('JEFE',       'MERMA_BANDEJA'), ('JEFE', 'REPOSICION'), ('JEFE', 'DASHBOARD_MERMAS'),
        ('GERENTE',    'DASHBOARD_MERMAS')
     ) AS x(rol, opcion)
JOIN rol r ON r.codigo = x.rol
JOIN opcion_menu o ON o.codigo = x.opcion;
