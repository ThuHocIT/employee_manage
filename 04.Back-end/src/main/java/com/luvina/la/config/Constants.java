package com.luvina.la.config;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * Constants.java, 4/10/2026 nathu303
 */

/**
 * Lớp chứa các hằng số cấu hình toàn cầu của ứng dụng.
 * Bao gồm:
 * - Spring profiles (dev, prod)
 * - JWT configuration (secret, expiration time)
 * - Endpoints configuration (public, with role)
 * - User attributes configuration
 *
 * @author nathu303
 * @since 1.0
 */
public class Constants {

    /**
     * Private constructor để ngăn tạo instance của class này.
     */
    private Constants() {
    }

    /** Spring profile cho development environment */
    public static final String SPRING_PROFILE_DEVELOPMENT = "dev";

    /** Spring profile cho production environment */
    public static final String SPRING_PROFILE_PRODUCTION = "prod";

    /** Cờ cho phép cross-origin requests */
    public static final boolean IS_CROSS_ALLOW = true;

    /** JWT secret key dùng để sign token (sử dụng HMAC512) */
    public static final String JWT_SECRET = "Luvina-Academe";

    /** JWT token expiration time: 7 ngày (tính bằng giây) */
    public static final long JWT_EXPIRATION = 160 * 60 * 60;

    /** Các endpoint công khai (không cần authentication) */
    public static final String[] ENDPOINTS_PUBLIC = new String[] {
            "/",
            "/login/**",
            "/error/**"
    };

    /** Các endpoint yêu cầu role USER */
    public static final String[] ENDPOINTS_WITH_ROLE = new String[] {
            "/user/**"
    };

    /** Các user attributes được thêm vào JWT token */
    public static final String[] ATTRIBUTIES_TO_TOKEN = new String[] {
            "employeeId",
            "employeeName",
            "employeeLoginId",
            "employeeEmail"
    };
}
