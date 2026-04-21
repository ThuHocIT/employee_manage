package com.luvina.la.dto;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * CertificationDTO.java, 4/20/2026
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object (DTO) cho thông tin chứng chỉ.
 * Lớp này dùng để truyền dữ liệu từ service ra response API.
 */
@Getter
@Setter
@AllArgsConstructor
public class CertificationDTO {

    /** ID duy nhất của chứng chỉ. */
    private Long certificationId;

    /** Tên chứng chỉ. */
    private String certificationName;
}
