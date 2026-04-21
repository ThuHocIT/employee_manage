package com.luvina.la.config;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * WebConfiguration.java, 4/10/2026 nathu303
 */

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import javax.servlet.ServletContext;

/**
 * Cấu hình Web Application.
 * Lớp này cấu hình các thông số servlet và ghi lại thông tin profile khi ứng dụng khởi động.
 *
 * @author nathu303
 * @since 1.0
 */
@Configuration
public class WebConfiguration implements ServletContextInitializer {

    /** Logger ghi nhật ký các sự kiện */
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    /** Spring Environment chứa các thông tin cấu hình */
    private final Environment env;

    /**
     * Constructor khởi tạo WebConfiguration.
     *
     * @param env Spring Environment object
     */
    WebConfiguration(Environment env) {
        this.env = env;
    }

    /**
     * Xử lý khởi động ServletContext.
     * Ghi thông tin về các profile đang được sử dụng và trạng thái cấu hình.
     *
     * @param servletContext Servlet context của ứng dụng
     */
    @Override
    public void onStartup(ServletContext servletContext) {
        if (env.getActiveProfiles().length != 0) {
            log.info("Web application configuration, using profiles: {}", (Object[]) env.getActiveProfiles());
        }
        log.info("Web application fully configured");
    }
}
