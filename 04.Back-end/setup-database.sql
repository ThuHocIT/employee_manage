-- ===================================================
-- Script setup database cho project user-manage
-- Chạy script này để tạo database và tables
-- ===================================================

-- Bước 1: Tạo database
CREATE DATABASE IF NOT EXISTS `user-manage` CHARACTER SET utf8 COLLATE utf8_general_ci;

-- Bước 2: Sử dụng database
USE `user-manage`;

-- Bước 3: Tạo bảng employees
CREATE TABLE IF NOT EXISTS `employees` (
    employee_id bigint(20) NOT NULL AUTO_INCREMENT,
    department_id bigint(20) NOT NULL,
    employee_name VARCHAR(100) NOT NULL,
    employee_email VARCHAR(50) NOT NULL,
    employee_login_id VARCHAR(50) NOT NULL,
    employee_login_password VARCHAR(100) DEFAULT NULL,
    PRIMARY KEY (`employee_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- Bước 4: Thêm user admin mặc định
INSERT INTO employees (department_id, employee_name, employee_email, employee_login_id, employee_login_password)
VALUES (1, 'Administrator', 'la@luvina.net', 'admin', '$2a$10$r.XIN4K9vTioiuYQwaTop.UVQ5r5FvrKk2V5Orm9Hc6n4i9Tvjthy');

-- Bước 5: Tạo bảng flyway_schema_history (để Spring Boot Flyway không báo lỗi)
CREATE TABLE IF NOT EXISTS `flyway_schema_history` (
    `installed_rank` INT NOT NULL,
    `version` VARCHAR(50),
    `description` VARCHAR(200) NOT NULL,
    `type` VARCHAR(20) NOT NULL,
    `script` VARCHAR(1000) NOT NULL,
    `checksum` INT,
    `installed_by` VARCHAR(100) NOT NULL,
    `installed_on` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `execution_time` INT NOT NULL,
    `success` BOOL NOT NULL,
    PRIMARY KEY (`installed_rank`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- Bước 6: Insert record vào flyway_schema_history
INSERT INTO `flyway_schema_history` 
VALUES (1, '1', 'init schema', 'SQL', 'V1__init_schema.sql', NULL, 'root', NOW(), 0, 1);

-- ===================================================
-- XONG! Database đã được tạo với:
-- - Database: user-manage
-- - Table: employees (với 1 user admin)
-- - Table: flyway_schema_history
-- ===================================================
