package com.luvina.la.entity;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * Department.java, 4/10/2026 nathu303
 */

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Entity class đại diện cho bảng phòng ban (departments) trong database.
 * Lớp này chứa thông tin chi tiết về phòng ban/bộ phận trong công ty.
 *
 * @author nathu303
 * @since 1.0
 */
@Entity
@Table(name = "departments")
@Getter
@Setter
public class Department implements Serializable {

    private static final long serialVersionUID = 374901496785272389L;

    /**
     * ID duy nhất của phòng ban (Primary Key).
     * Được tự động tăng bởi database (Auto Increment).
     * Giá trị không âm, duy nhất và bắt buộc.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "department_id", unique = true, nullable = false)
    private Long departmentId;

    /**
     * Tên của phòng ban (ví dụ: Phòng QAT, Phòng DEV1, etc.).
     * Độ dài tối đa 50 ký tự.
     * Trường bắt buộc (NOT NULL).
     */
    @Column(name = "department_name", nullable = false, length = 50)
    private String departmentName;
}