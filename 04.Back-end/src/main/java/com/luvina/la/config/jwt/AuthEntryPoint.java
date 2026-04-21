package com.luvina.la.config.jwt;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * AuthEntryPoint.java, 4/10/2026 nathu303
 */

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Entry point xử lý unauthorized requests.
 * Lớp này được gọi khi một request không có authentication hoặc authentication không hợp lệ.
 *
 * @author nathu303
 * @since 1.0
 */
public class AuthEntryPoint implements AuthenticationEntryPoint {

    /** Logger ghi nhật ký các sự kiện */
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    /**
     * Xử lý lỗi authentication.
     * Ghi log lỗi và trả về SC_UNAUTHORIZED (401) response.
     *
     * @param request HTTP request
     * @param response HTTP response
     * @param authException Authentication exception
     * @throws IOException nếu có lỗi I/O
     * @throws ServletException nếu có lỗi servlet
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        log.error("Unauthorized error: {}", authException.getMessage());
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Error: Unauthorized");
    }
}
