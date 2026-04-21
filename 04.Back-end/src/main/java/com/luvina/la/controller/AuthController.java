package com.luvina.la.controller;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * AuthController.java, 4/10/2026 nathu303
 */

import com.luvina.la.config.jwt.AuthUserDetails;
import com.luvina.la.config.jwt.JwtTokenProvider;
import com.luvina.la.config.jwt.UserDetailsServiceImpl;
import com.luvina.la.payload.LoginRequest;
import com.luvina.la.payload.LoginResponse;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller xử lý các request liên quan đến xác thực/đăng nhập.
 * Lớp này cung cấp các endpoint để đăng nhập và kiểm tra tính hợp lệ của token.
 *
 * @author nathu303
 * @since 1.0
 */
@RestController
public class AuthController {

    /** Logger ghi nhật ký các sự kiện */
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    /** Provider tạo và kiểm tra JWT token */
    final JwtTokenProvider tokenProvider;

    /** Manager xác thực Spring Security */
    final AuthenticationManager authenticationManager;

    /** Service tải thông tin người dùng từ database */
    final UserDetailsServiceImpl userDetailsService;

    /**
     * Constructor khởi tạo AuthController.
     *
     * @param authenticationManager Manager xác thực
     * @param jwtTokenProvider Provider JWT token
     * @param userDetailsService Service tải thông tin người dùng
     */
    AuthController(AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider, UserDetailsServiceImpl userDetailsService) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
    }

    /**
     * API đăng nhập người dùng.
     * <p>
     * Phương thức này:
     * 1. Nhận username và password từ request
     * 2. Xác thực credentials với database
     * 3. Nếu thành công: Tạo JWT token và trả về
     * 4. Nếu thất bại: Trả về mã lỗi (100 hoặc 000)
     *
     * @param loginRequest Request chứa username và password
     * @param request HTTP request object
     * @return LoginResponse chứa token (thành công) hoặc mã lỗi (thất bại)
     *
     * @example
     * POST /login
     * Content-Type: application/json
     * {
     *   "username": "admin",
     *   "password": "admin"
     * }
     * Response: {"accessToken": "eyJ0eXAi...", "tokenType": "Bearer"}
     */
    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        Map<String, String> errors = new HashMap<>();
        try {
            // Xác thực credentials
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );
            
            // Lưu authentication vào security context
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // Tạo JWT token
            String accessToken = tokenProvider.generateToken((AuthUserDetails) authentication.getPrincipal());
            return new LoginResponse(accessToken);
        } catch (UsernameNotFoundException | BadCredentialsException ex) {
            // Lỗi: Username hoặc password sai
            log.warn(ex.getMessage());
            errors.put("code", "100");
        } catch (Exception ex) {
            // Lỗi không xác định
            log.warn(ex.getMessage());
            errors.put("code", "000");
        }
        return new LoginResponse(errors);
    }

    /**
     * API kiểm tra tính hợp lệ của token.
     * <p>
     * Endpoint này được bảo vệ bởi JWT filter.
     * Nếu request có token hợp lệ, method này sẽ được gọi.
     * Nếu token không hợp lệ, JwtTokenFilter sẽ trả về 401 Unauthorized
     * trước khi đạt tới endpoint này.
     *
     * @return Map chứa thông báo "Token is valid"
     *
     * @example
     * GET /test-auth
     * Header: Authorization: Bearer <valid-token>
     * Response: {"msg": "Token is valid"}
     */
    @RequestMapping("/test-auth")
    public Map<String, String> testAuth() {
        Map<String, String> testData = new HashMap<>();
        testData.put("msg", "Token is valid");
        return testData;
    }
}
