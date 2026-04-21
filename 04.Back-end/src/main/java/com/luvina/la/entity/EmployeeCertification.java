package com.luvina.la.entity;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * EmployeeCertification.java, 4/10/2026 nathu303
 */

import java.io.Serializable;
import java.math.BigDecimal;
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
 * Entity class đại diện cho bảng nhân viên - chứng chỉ (employees_certifications) trong database.
 * Lớp này là bảng junction/mapping giữa nhân viên và chứng chỉ.
 * Mỗi bản ghi chứa thông tin về chứng chỉ mà một nhân viên đã đạt được
 * bao gồm ngày bắt đầu, ngày hết hạn và điểm số.
 *
 * @author nathu303
 * @since 1.0
 */
@Entity
@Table(name = "employees_certifications")
@Getter
@Setter
public class EmployeeCertification implements Serializable {

    private static final long serialVersionUID = 8179303364863740718L;

    /**
     * ID duy nhất của bản ghi nhân viên-chứng chỉ (Primary Key).
     * Được tự động tăng bởi database (Auto Increment).
     * Giá trị không âm, duy nhất và bắt buộc.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_certification_id", unique = true, nullable = false)
    private Long employeeCertificationId;

    /**
     * Nhân viên sở hữu chứng chỉ này.
     * Quan hệ Many-to-One với bảng employees.
     * Sử dụng LAZY loading để tối ưu hiệu năng.
     * Trường bắt buộc (NOT NULL).
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    /**
     * Chứng chỉ được nhân viên đạt được.
     * Quan hệ Many-to-One với bảng certifications.
     * Sử dụng LAZY loading để tối ưu hiệu năng.
     * Trường bắt buộc (NOT NULL).
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "certification_id", nullable = false)
    private Certification certification;

    /**
     * Ngày bắt đầu học/thi chứng chỉ (định dạng: yyyy-MM-dd).
     * Trường bắt buộc (NOT NULL).
     */
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /**
     * Ngày hết hạn của chứng chỉ (định dạng: yyyy-MM-dd).
     * Trường bắt buộc (NOT NULL).
     */
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    /**
     * Điểm số đạt được (từ 0 đến 100, với 2 chữ số thập phân).
     * Ví dụ: 85.50, 92.75, etc.
     * Trường bắt buộc (NOT NULL).
     */
    @Column(name = "score", nullable = false)
    private BigDecimal score;
}