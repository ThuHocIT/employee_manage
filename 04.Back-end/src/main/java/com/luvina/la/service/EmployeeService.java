package com.luvina.la.service;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * EmployeeService.java, 4/10/2026 nathu303
 */

import com.luvina.la.payload.EmployeeResponse;
import java.util.Map;

/**
 * Interface định nghĩa các chức năng xử lý logic nhân viên.
 * Lớp này cung cấp các phương thức để lấy, lọc và sắp xếp thông tin nhân viên từ database.
 *
 * @author nathu303
 * @since 1.0
 */
public interface EmployeeService {

    /**
     * Lấy danh sách nhân viên với các tùy chọn lọc, sắp xếp và phân trang.
     * <p>
     * Phương thức truy vấn database để lấy nhân viên theo:
    * - Tên (LIKE contains search, nhưng ký tự wildcard được hiểu literal)
     * - Phòng ban (exact match)
     * - Sắp xếp theo: tên, trình độ tiếng Nhật, ngày hết hạn
     * - Phân trang (offset/limit)
     *
    * @param employeeName Tên nhân viên để lọc (null hoặc rỗng = không lọc).
    *                     Ký tự '%' và '_' từ input người dùng sẽ được escape
    *                     để tìm literal thay vì wildcard.
    * @param departmentId ID phòng ban để lọc (null = không lọc)
     * @param orderParams Map chứa tham số sắp xếp:
     *                    - ord_employee_name
     *                    - ord_certification_level
     *                    - ord_end_date
     * @param offset Vị trí bắt đầu (0-based)
     * @param limit Số lượng bản ghi mỗi trang
     * @return EmployeeResponse chứa mã lỗi, tổng số và danh sách nhân viên
     */
    EmployeeResponse getEmployees(String employeeName, Long departmentId, Map<String, String> orderParams, int offset, int limit);
}