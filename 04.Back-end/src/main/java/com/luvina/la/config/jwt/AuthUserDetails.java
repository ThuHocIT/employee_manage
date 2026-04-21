package com.luvina.la.config.jwt;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * AuthUserDetails.java, 4/10/2026 nathu303
 */

import com.luvina.la.entity.Employee;
import java.util.Collection;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * User Details object chứa thông tin người dùng cho Spring Security.
 * Lớp này wraps một Employee entity và cung cấp các method UserDetails interface
 * để Spring Security xác thực và phân quyền.
 *
 * @author nathu303
 * @since 1.0
 */
@Data
@AllArgsConstructor
public class AuthUserDetails implements UserDetails {

    /** Employee entity chứa thông tin người dùng */
    Employee employee;

    /** Collection of GrantedAuthority cho phép phân quyền */
    private Collection<GrantedAuthority> authorities;

    /**
     * Lấy các quyền (authorities) của người dùng.
     *
     * @return Collection of GrantedAuthority
     */
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    /**
     * Lấy mật khẩu của người dùng từ employee.
     *
     * @return Password
     */
    @Override
    public String getPassword() {
        return employee.getEmployeeLoginPassword();
    }

    /**
     * Lấy tên đăng nhập của người dùng từ employee.
     *
     * @return Username/Login ID
     */
    @Override
    public String getUsername() {
        return employee.getEmployeeLoginId();
    }

    /**
     * Kiểm tra tài khoản có hết hạn hay không.
     *
     * @return true nếu tài khoản còn hiệu lực
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Kiểm tra tài khoản có bị khóa hay không.
     *
     * @return true nếu tài khoản không bị khóa
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * Kiểm tra credentials (mật khẩu) có hết hạn hay không.
     *
     * @return true nếu credentials còn hiệu lực
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Kiểm tra tài khoản có được kích hoạt hay không.
     *
     * @return true nếu tài khoản đang được kích hoạt
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
}
