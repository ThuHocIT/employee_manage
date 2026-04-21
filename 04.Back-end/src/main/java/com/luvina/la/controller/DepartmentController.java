package com.luvina.la.controller;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * DepartmentController.java, 4/10/2026 nathu303
 */

import com.luvina.la.payload.ErrorResponse;
import com.luvina.la.service.DepartmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller xử lý các request liên quan đến phòng ban.
 * Lớp này cung cấp các endpoint để lấy danh sách phòng ban.
 *
 * @author nathu303
 * @since 1.0
 */
@RestController
public class DepartmentController {

    /** Service xử lý logic phòng ban */
    private final DepartmentService departmentService;

    /**
     * Constructor khởi tạo DepartmentController.
     *
     * @param departmentService Service xử lý logic phòng ban
     */
    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    /**
     * Lấy danh sách tất cả phòng ban.
     * <p>
     * Endpoint này trả về toàn bộ phòng ban trong hệ thống.
     * Yêu cầu JWT token hợp lệ trong header Authorization.
     *
     * @return ResponseEntity chứa DepartmentResponse hoặc ErrorResponse
     *         Thành công: mã HTTP 200
     *         Lỗi: mã HTTP 500
     *
     * @example
     * GET /departments
     * Header: Authorization: Bearer <token>
     */
    @GetMapping("/departments")
    public ResponseEntity<Object> getAllDepartments() {
        Object response = departmentService.getAllDepartments();
        
        if (response instanceof ErrorResponse) {
            ErrorResponse errorResponse = (ErrorResponse) response;
            return ResponseEntity.status(errorResponse.getCode()).body(response);
        }
        
        return ResponseEntity.ok(response);
    }
}
