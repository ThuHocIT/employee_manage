package com.luvina.la.dto;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * EmployeeDisplayDTO.java, 4/10/2026 nathu303
 */

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data Transfer Object (DTO) cho dữ liệu hiển thị danh sách nhân viên ở màn ADM002.
 * <p>
 * File này vẫn được JPA dùng như projection interface, nhưng được đặt tên DTO để
 * đồng bộ với convention của package dto trong project.
 *
 * @author nathu303
 * @since 1.0
 */
public interface EmployeeDisplayDTO {

    /**
     * Lấy ID của nhân viên.
     *
     * @return ID nhân viên
     */
    Long getEmployeeId();

    /**
     * Lấy tên của nhân viên.
     *
     * @return Tên nhân viên
     */
    String getEmployeeName();

    /**
     * Lấy ngày sinh của nhân viên.
     *
     * @return Ngày sinh (định dạng: yyyy-MM-dd)
     */
    LocalDate getEmployeeBirthDate();

    /**
     * Lấy tên phòng ban của nhân viên.
     *
     * @return Tên phòng ban
     */
    String getDepartmentName();

    /**
     * Lấy email của nhân viên.
     *
     * @return Email
     */
    String getEmployeeEmail();

    /**
     * Lấy số điện thoại của nhân viên.
     *
     * @return Số điện thoại
     */
    String getEmployeeTelephone();

    /**
     * Lấy tên chứng chỉ của nhân viên.
     *
     * @return Tên chứng chỉ (ví dụ: Trình độ tiếng Nhật Cấp 2)
     */
    String getCertificationName();

    /**
     * Lấy ngày hết hạn của chứng chỉ.
     *
     * @return Ngày hết hạn (định dạng: yyyy-MM-dd)
     */
    LocalDate getEndDate();

    /**
     * Lấy điểm số của chứng chỉ.
     *
     * @return Điểm số (0-100)
     */
    BigDecimal getScore();
}
