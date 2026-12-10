-- =====================================================================
--  ObraFácil - Incremento 1
--  Script de creación de la base de datos y sus tablas (MySQL 8).
--  Nota: la aplicación también crea/actualiza las tablas al arrancar
--  (spring.jpa.hibernate.ddl-auto=update); este script sirve para
--  documentar el modelo y para crear la base de datos a mano.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS obrafacil
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE obrafacil;

CREATE TABLE IF NOT EXISTS clients (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(255) NOT NULL,
    phone    VARCHAR(20)  NULL,
    address  VARCHAR(255) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_clients_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS works (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    title       VARCHAR(255) NOT NULL,
    description VARCHAR(255) NULL,
    address     VARCHAR(255) NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE',
    start_date  DATE         NULL,
    client_id   BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_works_client FOREIGN KEY (client_id) REFERENCES clients (id),
    CONSTRAINT chk_works_status CHECK (status IN ('PENDIENTE', 'EN_CURSO', 'FINALIZADA'))
);
