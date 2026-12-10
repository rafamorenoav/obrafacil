-- Datos de ejemplo para probar la aplicación y hacer las capturas de la memoria.
-- Ejecutar DESPUÉS de obrafacil.sql (o después de arrancar la aplicación una vez).
USE obrafacil;

INSERT INTO clients (name, email, phone, address) VALUES
    ('Ana López García',   'ana.lopez@correo.es',    '600 111 222', 'C/ Mayor 12, Sevilla'),
    ('Reformas Martín SL', 'info@reformasmartin.es', '954 333 444', 'Av. de la Constitución 5, Sevilla'),
    ('Pedro Sánchez Ruiz', 'pedro.sanchez@correo.es', '611 555 666', 'C/ Feria 30, Sevilla');

INSERT INTO works (title, description, address, status, start_date, client_id) VALUES
    ('Reforma integral de baño', 'Cambio de alicatado, plato de ducha y sanitarios', 'C/ Mayor 12, Sevilla', 'EN_CURSO',   '2026-11-20', 1),
    ('Pintura de fachada',       'Fachada principal y patio interior',               'Av. de la Constitución 5', 'PENDIENTE', '2027-01-10', 2),
    ('Sustitución de ventanas',  'Ventanas de aluminio con rotura de puente térmico', 'C/ Feria 30, Sevilla',  'FINALIZADA', '2026-10-02', 3),
    ('Cocina nueva',             'Muebles, encimera y electrodomésticos',            'C/ Mayor 12, Sevilla', 'PENDIENTE',  '2027-02-01', 1);
