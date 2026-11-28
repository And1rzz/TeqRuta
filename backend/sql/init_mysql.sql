-- Script opcional para inicializar las bases de datos MySQL en XAMPP (perfil: mysql)
-- Nota: Spring Boot también crea las bases automáticamente con createDatabaseIfNotExist=true

CREATE DATABASE IF NOT EXISTS teqruta_usuarios_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS teqruta_catalogo_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS teqruta_traslados_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
