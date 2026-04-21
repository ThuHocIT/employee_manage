package com.luvina.la.config;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * SecurityConfiguration.java, 4/10/2026 nathu303
 */

import com.luvina.la.config.jwt.AuthEntryPoint;
import com.luvina.la.config.jwt.JwtTokenFilter;
import com.luvina.la.config.jwt.JwtTokenProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * Cấu hình bảo mật ứng dụng (Spring Security).
 * Lớp này cấu hình:
 * - JWT token authentication
 * - CORS policy
 * - HTTP security (endpoint authorization, session policy)
 * - Password encoding
 *
 * @author nathu303
 * @since 1.0
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfiguration {

    /** JWT Token Provider xử lý tạo và xác thực token */
    private final JwtTokenProvider tokenProvider;

    /** User Details Service tải thông tin người dùng từ database */
    private final UserDetailsService userDetailsService;

    /**
     * Constructor khởi tạo SecurityConfiguration.
     *
     * @param tokenProvider JWT Token Provider
     * @param userDetailsService User Details Service
     */
    SecurityConfiguration(JwtTokenProvider tokenProvider, UserDetailsService userDetailsService) {
        this.tokenProvider = tokenProvider;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Tạo JWT Token Filter.
     *
     * @return JwtTokenFilter
     */
    @Bean
    public JwtTokenFilter jwtTokenFilter() {
        return new JwtTokenFilter(this.tokenProvider, this.userDetailsService);
    }

    /**
     * Tạo Authentication Manager.
     *
     * @param authenticationConfiguration Spring AuthenticationConfiguration
     * @return AuthenticationManager
     * @throws Exception nếu có lỗi
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * Tạo Password Encoder (BCrypt).
     *
     * @return PasswordEncoder
     */
    @Bean
    public PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Cấu hình Security Filter Chain.
     * Cấu hình các endpoint công khai, bảo vệ endpoint riêng tư,
     * cấu hình CORS, CSRF, session policy, và exception handling.
     *
     * @param http HttpSecurity
     * @return SecurityFilterChain
     * @throws Exception nếu có lỗi
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        // Enable CORS and disable CSRF
        http.cors().and().csrf().disable();

        // Apply headers and disable frameOptions
        http.headers().frameOptions().disable();

        // Set session management to stateless
        http.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);

        // Set permissions on endpoints
        http.authorizeRequests(authz -> authz
                // public endpoints
                .antMatchers(Constants.ENDPOINTS_PUBLIC).permitAll()
                // private endpoints with roles
                .antMatchers(Constants.ENDPOINTS_WITH_ROLE).hasRole("USER")
                .anyRequest().authenticated()
        );

        // Set unauthorized requests exception handler
        http.exceptionHandling().authenticationEntryPoint(new AuthEntryPoint());

        // Token filter
        http.addFilterBefore(jwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Cấu hình CORS Filter.
     * Cho phép các request từ các domain khác (nếu IS_CROSS_ALLOW = true).
     *
     * @return CorsFilter
     */
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        if (Constants.IS_CROSS_ALLOW) {
            config.addAllowedOriginPattern("*");
        } else {
            config.addAllowedOrigin("*");
        }
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
