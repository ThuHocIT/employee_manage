package com.luvina.la.controller;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * HomeController.java, 4/10/2026 nathu303
 */

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller xử lý các request cho trang chủ/home.
 * Lớp này cung cấp endpoint chào mừng cho API.
 *
 * @author nathu303
 * @since 1.0
 */
@RestController
public class HomeController {

    /**
     * Endpoint chào mừng (root path).
     * Trả về thông báo chào mừng đến service.
     *
     * @return String chứa thông báo chào mừng
     *
     * @example
     * GET /
     * Response: Welcome to Employee service a
     */
    @RequestMapping("/")
    public String index() {
        return "Welcome to Employee service a";
    }
}
