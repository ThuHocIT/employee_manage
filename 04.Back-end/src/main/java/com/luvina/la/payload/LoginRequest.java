package com.luvina.la.payload;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * LoginRequest.java, 4/10/2026 nathu303
 */

import lombok.Data;

/**
 * Request payload cho API đăng nhập.
 * Lớp này chứa thông tin đăng nhập của người dùng:
 * username (ID đăng nhập) và password (mật khẩu).
 *
 * @author nathu303
 * @since 1.0
 */
@Data
public class LoginRequest {

    /**
     * ID đăng nhập của người dùng (username).
     * Ví dụ: "admin", "nathu303", etc.
     */
    private String username;

    /**
     * Mật khẩu của người dùng.
     * Sẽ được kiểm tra với mật khẩu BCrypt trong database.
     */
    private String password;
}
