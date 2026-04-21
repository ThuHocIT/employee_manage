package com.luvina.la.dto;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * EmployeeDTO.java, 4/10/2026 nathu303
 */

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) cho thông tin nhân viên hiển thị.
 * Lớp này được sử dụng để truyền dữ liệu nhân viên từ service đến controller
 * và trả về cho frontend. Nó chứa thông tin cơ bản của nhân viên và chứng chỉ.
 *
 * @author nathu303
 * @since 1.0
 */
@Data
@NoArgsConstructor
public class EmployeeDTO implements Serializable {

    private static final long serialVersionUID = 6868189362900231672L;

    /**
     * ID duy nhất của nhân viên.
     */
    private Long employeeId;

    /**
     * Tên đầy đủ của nhân viên.
     */
    private String employeeName;

    /**
     * Ngày sinh của nhân viên (định dạng: yyyy-MM-dd).
     */
    private LocalDate employeeBirthDate;

    /**
     * Tên phòng ban mà nhân viên thuộc về.
     */
    private String departmentName;

    /**
     * Địa chỉ email của nhân viên.
     */
    private String employeeEmail;

    /**
     * Số điện thoại liên hệ của nhân viên.
     */
    private String employeeTelephone;

    /**
     * Tên chứng chỉ/bằng cấp của nhân viên (ví dụ: Trình độ tiếng Nhật Cấp 2).
     */
    private String certificationName;

    /**
     * Ngày hết hạn của chứng chỉ (định dạng: yyyy-MM-dd).
     */
    private LocalDate endDate;

    /**
     * Điểm số của chứng chỉ (từ 0 đến 100).
     */
    private BigDecimal score;

    /**
     * Constructor khởi tạo với tất cả các tham số.
     *
     * @param id ID nhân viên
     * @param name Tên nhân viên
     * @param birthDate Ngày sinh
     * @param deptName Tên phòng ban
     * @param email Email
     * @param tel Số điện thoại
     * @param certName Tên chứng chỉ
     * @param endDate Ngày hết hạn chứng chỉ
     * @param score Điểm chứng chỉ
     */
    public EmployeeDTO(Long employeeId,
                       String employeeName,
                       LocalDate employeeBirthDate,
                       String departmentName,
                       String employeeEmail,
                       String employeeTelephone,
                       String certificationName,
                       LocalDate endDate,
                       BigDecimal score) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.employeeBirthDate = employeeBirthDate;
        this.departmentName = departmentName;
        this.employeeEmail = employeeEmail;
        this.employeeTelephone = employeeTelephone;
        this.certificationName = certificationName;
        this.endDate = endDate;
        this.score = score;
    }
}
