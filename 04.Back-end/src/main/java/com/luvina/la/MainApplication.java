package com.luvina.la;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * MainApplication.java, 4/10/2026 nathu303
 */

import com.luvina.la.config.Constants;
import com.luvina.la.config.DefaultProfileUtil;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Collection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

/**
 * Spring Boot entry point cho ứng dụng Employee Management System.
 * Lớp này khởi động ứng dụng và chuẩn bị các cấu hình cần thiết.
 * <p>
 * Lớp thực hiện:
 * - Kiểm tra active profiles (dev/prod) có xung đột không
 * - In ra thông tin khởi động ứng dụng (URL, port, profile, etc.)
 *
 * @author nathu303
 * @since 1.0
 */
@SpringBootApplication
public class MainApplication implements InitializingBean {

    /** Logger ghi nhật ký các sự kiện */
    private static final Logger log = LoggerFactory.getLogger(MainApplication.class);

    /** Environment chứa các thông tin cấu hình của ứng dụng */
    private final Environment env;

    /**
     * Constructor khởi tạo MainApplication.
     *
     * @param env Spring Environment object
     */
    public MainApplication(Environment env) {
        this.env = env;
    }

    /**
     * Kiểm tra cấu hình ứng dụng khi khởi động.
     * Kiểm tra xem có xung đột giữa dev và prod profile không.
     *
     * @throws Exception Nếu có lỗi trong quá trình khởi tạo
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        Collection<String> activeProfiles = Arrays.asList(env.getActiveProfiles());
        if (activeProfiles.contains(Constants.SPRING_PROFILE_DEVELOPMENT)
                && activeProfiles.contains(Constants.SPRING_PROFILE_PRODUCTION)) {
            log.error("You have misconfigured your application! It should not run "
                    + "with both the 'dev' and 'prod' profiles at the same time.");
        }
    }

    /**
     * Main method khởi động Spring Boot application.
     * <p>
     * Phương thức này:
     * 1. Tạo Spring Application instance
     * 2. Thêm default profile nếu cần
     * 3. Chạy ứng dụng
     * 4. In ra thông tin khởi động
     *
     * @param args Tham số dòng lệnh được truyền vào
     */
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(MainApplication.class);
        DefaultProfileUtil.addDefaultProfile(app);
        Environment env = app.run(args).getEnvironment();
        logApplicationStartup(env);
    }

    /**
     * In ra thông tin chi tiết về ứng dụng khi khởi động.
     * <p>
     * Thông tin bao gồm:
     * - Tên ứng dụng
     * - URL truy cập (local và external)
     * - Port
     * - Active profiles
     *
     * @param env Spring Environment object
     */
    private static void logApplicationStartup(Environment env) {
        String protocol = "http";
        String serverPort = env.getProperty("server.port");
        String contextPath = env.getProperty("server.servlet.context-path");
        if (!StringUtils.hasText(contextPath)) {
            contextPath = "/";
        }
        String hostAddress = "localhost";
        try {
            hostAddress = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            log.warn("The host name could not be determined, using `localhost` as fallback");
        }
        String[] profile = env.getActiveProfiles();
        if (profile.length == 0) {
            profile = env.getDefaultProfiles();
        }

        String textBlock = """
                
                ----------------------------------------------------------
                Application '{}' is running! Access URLs:
                Local: \t\t{}://localhost:{}{}
                External: \t{}://{}:{}{}
                Profile(s): {}
                ----------------------------------------------------------
                
                """;

        log.info(textBlock, env.getProperty("spring.application.name"),
                protocol, serverPort, contextPath,
                protocol, hostAddress, serverPort, contextPath, profile);
    }
}
