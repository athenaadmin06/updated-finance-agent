-- Run as MySQL root: mysql -u root -p < db/setup.sql
CREATE DATABASE IF NOT EXISTS parceldb;

CREATE USER IF NOT EXISTS 'parcel_admin'@'%' IDENTIFIED BY 'Tr4ck!ng-Hub#2026-xZ81qP';
GRANT ALL PRIVILEGES ON parceldb.* TO 'parcel_admin'@'%';
FLUSH PRIVILEGES;

USE parceldb;

CREATE TABLE IF NOT EXISTS parcels (
    id           VARCHAR(255)  NOT NULL PRIMARY KEY,
    origin       VARCHAR(255),
    destination  VARCHAR(255),
    weight_kg    DOUBLE        NOT NULL,
    status       VARCHAR(20),
    current_hub  VARCHAR(255),
    created_at   DATETIME(6)
);

INSERT IGNORE INTO parcels (id, origin, destination, weight_kg, status, current_hub, created_at) VALUES
('PKG-1001', 'DEL', 'BLR', 2.5,  'REGISTERED', 'DEL', NOW(6)),
('PKG-1002', 'BOM', 'CCU', 11.0, 'REGISTERED', 'BOM', NOW(6)),
('PKG-1003', 'HYD', 'MAA', 0.8,  'IN_TRANSIT', 'HYD', NOW(6));
