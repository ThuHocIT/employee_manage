package com.luvina.la.controller;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * CertificationController.java, 4/20/2026
 */

import com.luvina.la.payload.ErrorResponse;
import com.luvina.la.service.CertificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller xử lý các request liên quan đến chứng chỉ.
 * Lớp này cung cấp endpoint để lấy danh sách chứng chỉ phục vụ ADM004.
 */
@RestController
public class CertificationController {

    /** Service xử lý logic chứng chỉ. */
    private final CertificationService certificationService;

    /**
     * Constructor khởi tạo CertificationController.
     *
     * @param certificationService Service xử lý logic chứng chỉ
     */
    public CertificationController(CertificationService certificationService) {
        this.certificationService = certificationService;
    }

    /**
     * Lấy danh sách tất cả chứng chỉ.
     * <p>
     * Endpoint này trả về danh sách chứng chỉ đã được sắp xếp theo level
     * từ thấp đến cao (5 -> 1) để hiển thị đúng thứ tự mong muốn trên UI.
     *
     * @return ResponseEntity chứa CertificationResponse hoặc ErrorResponse
     */
    @GetMapping("/certifications")
    public ResponseEntity<Object> getAllCertifications() {
        Object response = certificationService.getAllCertifications();

        if (response instanceof ErrorResponse) {
            ErrorResponse errorResponse = (ErrorResponse) response;
            return ResponseEntity.status(errorResponse.getCode()).body(response);
        }

        return ResponseEntity.ok(response);
    }
}
