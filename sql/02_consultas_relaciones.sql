-- =====================================================================
-- Consultas para verificar las relaciones
-- =====================================================================
USE gestion_restaurante_db;

-- 1. Estructura: claves foraneas creadas por Hibernate
SELECT TABLE_NAME, COLUMN_NAME, REFERENCED_TABLE_NAME, REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'gestion_restaurante_db' AND REFERENCED_TABLE_NAME IS NOT NULL;

-- 2. N:1 Producto -> Proveedor
SELECT p.codigo, p.nombre, p.stock, pr.razon_social AS proveedor
FROM productos p
INNER JOIN proveedores pr ON pr.id = p.proveedor_id
ORDER BY pr.razon_social, p.nombre;

-- 3. 1:N Proveedor -> Productos (cantidad por proveedor)
SELECT pr.razon_social, COUNT(p.id) AS productos
FROM proveedores pr
LEFT JOIN productos p ON p.proveedor_id = pr.id
GROUP BY pr.id, pr.razon_social;

-- 4. Venta -> Cliente y Venta -> Detalle -> Producto
SELECT v.numero_factura, v.fecha, CONCAT(c.apellidos, ' ', c.nombres) AS cliente,
       pr.nombre AS producto, d.cantidad, d.precio_unitario, d.subtotal
FROM ventas v
INNER JOIN clientes c ON c.id = v.cliente_id
INNER JOIN detalle_ventas d ON d.venta_id = v.id
INNER JOIN productos pr ON pr.id = d.producto_id
ORDER BY v.fecha, v.numero_factura;

-- 5. Total comprado por cliente
SELECT c.cedula, CONCAT(c.apellidos, ' ', c.nombres) AS cliente,
       COUNT(v.id) AS compras, COALESCE(SUM(v.total), 0) AS total_comprado
FROM clientes c
LEFT JOIN ventas v ON v.cliente_id = c.id
GROUP BY c.id, c.cedula, c.apellidos, c.nombres
ORDER BY total_comprado DESC;


