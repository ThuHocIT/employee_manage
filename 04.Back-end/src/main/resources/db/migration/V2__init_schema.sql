-- 1. Tạo bảng phòng ban trước
CREATE TABLE IF NOT EXISTS `departments` (
  `department_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `department_name` varchar(50) NOT NULL,
  PRIMARY KEY (`department_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Tạo bảng chứng chỉ
CREATE TABLE IF NOT EXISTS `certifications` (
  `certification_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `certification_name` varchar(50) NOT NULL,
  `certification_level` int NOT NULL,
  PRIMARY KEY (`certification_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. Xóa dữ liệu cũ trong bảng certifications để đảm bảo ID bắt đầu lại từ 1
-- TRUNCATE TABLE `certifications`;

-- 2. Chèn dữ liệu chuẩn theo tài liệu thiết kế
INSERT INTO `certifications` (`certification_name`, `certification_level`) VALUES 
('Trình độ tiếng nhật cấp 1', 1),
('Trình độ tiếng nhật cấp 2', 2),
('Trình độ tiếng nhật cấp 3', 3),
('Trình độ tiếng nhật cấp 4', 4),
('Trình độ tiếng nhật cấp 5', 5);
-- Trước hết, hãy xóa dữ liệu cũ nếu có để tránh trùng lặp khi chạy lại script
-- TRUNCATE TABLE `departments`;

-- Chèn danh sách các phòng ban
INSERT INTO `departments` (`department_name`) VALUES 
('Phòng QAT'),
('Phòng DEV1'),
('Phòng DEV2'),
('Phòng DEV3'),
('Phòng DEV4'),
('Phòng DEV5'),
('Phòng DEV6'),
('Phòng DEV7'),
('Phòng DEV8'),
('Phòng DEV9'),
('Phòng DEV10'),
('Phòng DEV11');

ALTER TABLE `employees` 
  MODIFY COLUMN `employee_name` varchar(255) NOT NULL,
  MODIFY COLUMN `employee_email` varchar(255) NOT NULL,
  ADD COLUMN `employee_name_kana` varchar(255) AFTER `employee_name`,
  ADD COLUMN `employee_birth_date` date AFTER `employee_name_kana`,
  ADD COLUMN `employee_telephone` varchar(50) AFTER `employee_email`,
  ADD COLUMN `employee_role` int NOT NULL DEFAULT 1 COMMENT '0: Admin, 1: User',
  ADD UNIQUE INDEX `unique_login_id` (`employee_login_id`);

-- Thêm khóa ngoại cho department_id (Đảm bảo đã có dữ liệu trong bảng departments trước khi thực hiện)
-- Nếu bảng departments chưa có id = 1, hãy chạy lệnh INSERT ở Bước 3 trước khi chạy lệnh dưới đây
ALTER TABLE `employees` 
  ADD CONSTRAINT `fk_employee_department` 
  FOREIGN KEY (`department_id`) REFERENCES `departments` (`department_id`);
	
	
	CREATE TABLE IF NOT EXISTS `employees_certifications` (
  `employee_certification_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `employee_id` bigint(20) NOT NULL,
  `certification_id` bigint(20) NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `score` decimal(10,2) NOT NULL,
  PRIMARY KEY (`employee_certification_id`),
  CONSTRAINT `fk_ec_employee` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`),
  CONSTRAINT `fk_ec_certification` FOREIGN KEY (`certification_id`) REFERENCES `certifications` (`certification_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



-- UPDATE employees
-- SET employee_role = 0
-- WHERE employee_id = 1;
-- SELECT * from employees


-- 1. Index cho cột Tên nhân viên (Phục vụ Search 'Anh%' và Sort Tên)
CREATE INDEX idx_employee_name ON employees(employee_name);

-- 2. Index cho cột Phòng ban (Phục vụ Search từ Dropdown và Join bảng)
-- Thường Foreign Key đã tự tạo Index, nhưng viết lại cho chắc chắn
CREATE INDEX idx_department_id ON employees(department_id);

-- 3. Index cho Năng lực tiếng Nhật (Phục vụ Sort theo trình độ 1, 2, 3, 4, 5)
CREATE INDEX idx_certification_level ON certifications(certification_level);

-- 4. Index cho Ngày hết hạn (Phục vụ Sort ngày hết hạn)
CREATE INDEX idx_end_date ON employees_certifications(end_date);
