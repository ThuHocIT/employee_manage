package com.luvina.la.config.jwt;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * JwtTokenFilter.java, 4/10/2026 nathu303
 */

import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * JWT Token Filter xử lý JWT authentication cho mỗi request.
 * Filter này:
 * - Lấy JWT token từ Authorization header
 * - Xác thực token
 * - Tải user details và cài đặt authentication context
 *
 * @author nathu303
 * @since 1.0
 */
public class JwtTokenFilter extends OncePerRequestFilter {

    /** Logger ghi nhật ký các sự kiện */
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    /** JWT Token Provider xử lý tạo và xác thực token */
    private final JwtTokenProvider tokenProvider;

    /** User Details Service tải thông tin người dùng */
    private final UserDetailsService userDetailsService;

    /**
     * Constructor khởi tạo JwtTokenFilter.
     *
     * @param tokenProvider JWT Token Provider
     * @param userDetailsService User Details Service
     */
    public JwtTokenFilter(JwtTokenProvider tokenProvider, UserDetailsService userDetailsService) {
        this.tokenProvider = tokenProvider;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Xử lý JWT authentication cho request.
     * Được gọi một lần cho mỗi request (do OncePerRequestFilter).
     *
     * @param request HTTP request
     * @param response HTTP response
     * @param chain Filter chain
     * @throws IOException nếu có lỗi I/O
     * @throws ServletException nếu có lỗi servlet
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws IOException, ServletException {

        try {
            String jwt = this.getJwtFromRequest(request);
            UsernamePasswordAuthenticationToken authentication = null;
            
            if (StringUtils.hasText(jwt) && this.tokenProvider.validateToken(jwt)) {

                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    String username = this.tokenProvider.getUsernameFromJWT(jwt);
                    UserDetails userDetail = this.userDetailsService.loadUserByUsername(username);

                    if (StringUtils.hasText(userDetail.getUsername())) {
                        authentication = new UsernamePasswordAuthenticationToken(
                                userDetail, 
                                null, 
                                userDetail.getAuthorities()
                        );
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            } else {
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            log.error("Failed to set user authentication", ex);
        }

        chain.doFilter(request, response);
    }

    /**
     * Lấy JWT token từ Authorization header.
     * Token được cung cấp theo format: "Bearer <token>"
     *
     * @param request HTTP request
     * @return JWT token string, hoặc null nếu không tìm thấy
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(HttpHeaders.AUTHORIZATION);

        // Check and extract token from request header
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
