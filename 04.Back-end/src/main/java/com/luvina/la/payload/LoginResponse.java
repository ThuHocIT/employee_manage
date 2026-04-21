package com.luvina.la.payload;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * LoginResponse.java, 4/10/2026 nathu303
 */

import java.util.HashMap;
import java.util.Map;
import lombok.Data;

/**
 * Response payload cho API đăng nhập.
 * Lớp này chứa kết quả đăng nhập:
 * - Nếu thành công: trả về accessToken (JWT)
 * - Nếu thất bại: trả về map chứa mã lỗi
 *
 * @author nathu303
 * @since 1.0
 */
@Data
public class LoginResponse {

    /**
     * JWT access token trả về khi đăng nhập thành công.
     * Token này được sử dụng trong header Authorization cho các request tiếp theo.
     * Format: "Bearer <token>"
     */
    private String accessToken;

    /**
     * Loại token (thường là "Bearer").
     * Cho biết kiểu xác thực được sử dụng.
     */
    private String tokenType;

    /**
     * Map chứa các lỗi nếu đăng nhập thất bại.
     * Ví dụ: {"code": "100"} (lỗi username hoặc password sai)
     * {"code": "000"} (lỗi không xác định)
     */
    private Map<String, String> errors = new HashMap<>();

    /**
     * Constructor khởi tạo response thành công.
     * Đặt tokenType = "Bearer".
     *
     * @param accessToken JWT token
     */
    public LoginResponse(String accessToken) {
        this.accessToken = accessToken;
        this.tokenType = "Bearer";
    }

    /**
     * Constructor khởi tạo response lỗi.
     *
     * @param errors Map chứa mã lỗi
     */
    public LoginResponse(Map<String, String> errors) {
        this.errors = errors;
    }
}
