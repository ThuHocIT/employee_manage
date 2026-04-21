package com.luvina.la.service;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * CertificationService.java, 4/20/2026
 */

/**
 * Interface định nghĩa các chức năng xử lý logic chứng chỉ.
 * Lớp này cung cấp phương thức lấy danh sách chứng chỉ cho màn hình ADM004.
 */
public interface CertificationService {

    /**
     * Lấy danh sách tất cả chứng chỉ.
     *
     * @return Object chứa CertificationResponse (thành công) hoặc ErrorResponse (lỗi)
     */
    Object getAllCertifications();
}
