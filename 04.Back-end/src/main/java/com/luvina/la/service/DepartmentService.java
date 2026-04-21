package com.luvina.la.service;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * DepartmentService.java, 4/10/2026 nathu303
 */

/**
 * Interface định nghĩa các chức năng xử lý logic phòng ban.
 * Lớp này cung cấp các phương thức để lấy thông tin phòng ban từ database.
 *
 * @author nathu303
 * @since 1.0
 */
public interface DepartmentService {

    /**
     * Lấy danh sách tất cả phòng ban.
     * <p>
     * Phương thức truy vấn database để lấy toàn bộ phòng ban
     * và trả về dưới dạng DepartmentResponse hoặc ErrorResponse.
     *
     * @return Object chứa DepartmentResponse (thành công) hoặc ErrorResponse (lỗi)
     */
    Object getAllDepartments();
}
