-- PulseAPI database setup (template).
-- Run once as a MySQL administrator. Replace CHANGE_ME with a password of your
-- own and put the same value in application-local.properties (DB_PASSWORD).
--
-- Why a dedicated user: the application only gets rights on its own schema,
-- so it never needs (or stores) the root password.

CREATE DATABASE IF NOT EXISTS pulseapi
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'pulseapi'@'localhost' IDENTIFIED BY 'CHANGE_ME';
ALTER USER 'pulseapi'@'localhost' IDENTIFIED BY 'CHANGE_ME';

GRANT ALL PRIVILEGES ON pulseapi.* TO 'pulseapi'@'localhost';
FLUSH PRIVILEGES;
