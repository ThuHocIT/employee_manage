package com.luvina.la.entity;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * Employee.java, 4/10/2026 nathu303
 */

import java.io.Serializable;
import java.time.LocalDate;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Entity class đại diện cho bảng nhân viên (employees) trong database.
 * Lớp này chứa thông tin chi tiết về nhân viên bao gồm thông tin cá nhân,
 * thông tin liên lạc, thông tin đăng nhập và vai trò trong hệ thống.
 *
 * @author nathu303
 * @since 1.0
 */
@Entity
@Table(name = "employees")
@Getter
@Setter
public class Employee implements Serializable {

    private static final long serialVersionUID = 5771173953267484096L;

    /**
     * ID duy nhất của nhân viên (Primary Key).
     * Được tự động tăng bởi database (Auto Increment).
     * Giá trị không âm, duy nhất và bắt buộc.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id", unique = true, nullable = false)
    private Long employeeId;

    /**
     * Phòng ban mà nhân viên thuộc về.
     * Quan hệ Many-to-One với bảng departments.
     * Sử dụng LAZY loading để tối ưu hiệu năng.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    /**
     * Tên đầy đủ của nhân viên (tiếng Việt hoặc tiếng Anh).
     * Độ dài tối đa 255 ký tự.
     * Trường bắt buộc (NOT NULL).
     */
    @Column(name = "employee_name", nullable = false, length = 255)
    private String employeeName;

    /**
     * Tên nhân viên viết bằng ký tự Kana (tiếng Nhật).
     * Độ dài tối đa 255 ký tự.
     * Trường tùy chọn (có thể NULL).
     */
    @Column(name = "employee_name_kana", length = 255)
    private String employeeNameKana;

    /**
     * Ngày sinh của nhân viên.
     * Định dạng: yyyy-MM-dd.
     * Trường tùy chọn (có thể NULL).
     */
    @Column(name = "employee_birth_date")
    private LocalDate employeeBirthDate;

    /**
     * Địa chỉ email của nhân viên.
     * Độ dài tối đa 255 ký tự.
     * Trường bắt buộc (NOT NULL).
     */
    @Column(name = "employee_email", nullable = false, length = 255)
    private String employeeEmail;

    /**
     * Số điện thoại liên hệ của nhân viên.
     * Độ dài tối đa 50 ký tự.
     * Trường tùy chọn (có thể NULL).
     */
    @Column(name = "employee_telephone", length = 50)
    private String employeeTelephone;

    /**
     * ID đăng nhập (username) của nhân viên.
     * Độ dài tối đa 50 ký tự.
     * Trường bắt buộc (NOT NULL) và duy nhất (UNIQUE).
     */
    @Column(name = "employee_login_id", nullable = false, unique = true, length = 50)
    private String employeeLoginId;

    /**
     * Mật khẩu đăng nhập của nhân viên (mã hóa BCrypt).
     * Độ dài tối đa 255 ký tự.
     * Trường tùy chọn (có thể NULL).
     */
    @Column(name = "employee_login_password", length = 255)
    private String employeeLoginPassword;

    /**
     * Vai trò của nhân viên trong hệ thống.
     * Giá trị: 0 = Admin, 1 = User (Nhân viên bình thường).
     * Giá trị mặc định: 1 (User).
     * Trường bắt buộc (NOT NULL).
     */
    @Column(name = "employee_role", nullable = false)
    private Integer employeeRole = 1;
}
