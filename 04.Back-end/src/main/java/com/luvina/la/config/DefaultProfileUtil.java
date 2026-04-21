package com.luvina.la.config;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * DefaultProfileUtil.java, 4/10/2026 nathu303
 */

import org.springframework.boot.SpringApplication;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class xử lý default Spring profile.
 * Cung cấp phương thức để cài đặt default profile khi không có profile nào được chỉ định.
 *
 * @author nathu303
 * @since 1.0
 */
public class DefaultProfileUtil {

    /** Spring property key cho default profile */
    private static final String SPRING_PROFILE_DEFAULT = "spring.profiles.default";

    /**
     * Private constructor để ngăn tạo instance của class này.
     */
    private DefaultProfileUtil() {
    }

    /**
     * Đặt default profile cho Spring Application.
     * <p>
     * Default profile sẽ được sử dụng khi không có profile nào được chỉ định.
     * Không thể cài đặt default profile trong application.yml file,
     * do đó phải cài đặt tại đây.
     * <p>
     * Tham khảo: https://github.com/spring-projects/spring-boot/issues/1219
     *
     * @param app Spring Application object
     */
    public static void addDefaultProfile(SpringApplication app) {
        Map<String, Object> defProperties = new HashMap<>();
        defProperties.put(SPRING_PROFILE_DEFAULT, Constants.SPRING_PROFILE_DEVELOPMENT);
        app.setDefaultProperties(defProperties);
    }
}
