package com.luvina.la.dto;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * DepartmentDTO.java, 4/10/2026 nathu303
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object (DTO) cho thông tin phòng ban.
 * Lớp này được sử dụng để truyền dữ liệu phòng ban từ service đến controller
 * và trả về cho frontend. Nó chứa ID và tên phòng ban.
 *
 * @author nathu303
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class DepartmentDTO {

    /**
     * ID duy nhất của phòng ban.
     */
    private Long departmentId;

    /**
     * Tên của phòng ban (ví dụ: Phòng QAT, Phòng DEV1, etc.).
     */
    private String departmentName;
}
