package com.luvina.la.config.jwt;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * JwtTokenProvider.java, 4/10/2026 nathu303
 */

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.luvina.la.config.Constants;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * JWT Token Provider xử lý tạo, xác thực và giải mã JWT token.
 * Sử dụng HMAC512 algorithm và JWT library từ Auth0.
 *
 * @author nathu303
 * @since 1.0
 */
@Component
public class JwtTokenProvider {

    /** Logger ghi nhật ký các sự kiện */
    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    /**
     * Tạo JWT token cho người dùng.
     * <p>
     * Token bao gồm:
     * - Issuer: "self"
     * - Issued at: thời gian hiện tại
     * - Expires at: thời gian hiện tại + JWT_EXPIRATION
     * - Subject: Employee Login ID
     * - Claims: Employee object (chỉ các attribute được liệt kê trong ATTRIBUTIES_TO_TOKEN)
     *
     * @param userDetails User details object
     * @return JWT token string
     */
    public String generateToken(AuthUserDetails userDetails) {

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + Constants.JWT_EXPIRATION * 1000);

        return JWT.create()
                .withIssuer("self")
                .withIssuedAt(now)
                .withExpiresAt(expiryDate)
                .withSubject(userDetails.getEmployee().getEmployeeLoginId())
                .withClaim("employee", toMap(userDetails.getEmployee()))
                .sign(Algorithm.HMAC512(Constants.JWT_SECRET));
    }

    /**
     * Chuyển đối tượng Object thành Map.
     * Chỉ lấy các field được liệt kê trong ATTRIBUTIES_TO_TOKEN constant.
     *
     * @param obj Object to convert
     * @return Map chứa các field và giá trị
     */
    private Map<String, Object> toMap(Object obj) {
        Map<String, Object> map = new HashMap<>();
        for (Field field : obj.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            if (Arrays.stream(Constants.ATTRIBUTIES_TO_TOKEN).anyMatch(field.getName()::equals)) {
                try {
                    map.put(field.getName(), field.get(obj));
                } catch (Exception e) {
                    // Skip field nếu có lỗi
                }
            }
        }
        return map;
    }

    /**
     * Lấy username từ JWT token (subject claim).
     *
     * @param token JWT token string
     * @return Username/Employee Login ID
     */
    public String getUsernameFromJWT(String token) {
        return JWT.decode(token).getSubject();
    }

    /**
     * Xác thực JWT token.
     * Kiểm tra chữ ký token và thời gian hết hạn.
     *
     * @param authToken JWT token string
     * @return true nếu token hợp lệ và chưa hết hạn, false nếu không
     */
    public boolean validateToken(String authToken) {
        try {
            DecodedJWT token = JWT.require(Algorithm.HMAC512(Constants.JWT_SECRET))
                    .build()
                    .verify(authToken);

            // Check token expiration
            Date expireAt = token.getExpiresAt();
            if (expireAt.compareTo(new Date()) > 0) {
                return true;
            }
        } catch (JWTVerificationException ex) {
            log.error("Invalid JWT token");
        }
        return false;
    }
}
