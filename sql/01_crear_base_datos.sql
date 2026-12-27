-- =====================================================================
-- Paso 1: recrear la base de datos (ejecutar en MySQL Workbench)
-- El modelo cambio respecto a la unidad anterior (nuevas claves foraneas
-- y la tabla detalle_ventas), por eso se elimina y se crea de nuevo.
-- ATENCION: DROP DATABASE borra todos los datos anteriores.
-- =====================================================================
DROP DATABASE IF EXISTS gestion_restaurante_db;

CREATE DATABASE gestion_restaurante_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestion_restaurante_db;

-- Las tablas las crea Hibernate al iniciar la aplicacion.
-- Los datos de ejemplo los carga la clase CargaDatosIniciales.
