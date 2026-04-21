package com.luvina.la.payload;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * ErrorResponse.java, 4/10/2026 nathu303
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Response payload cho lỗi từ API.
 * Lớp này chứa mã lỗi HTTP và danh sách thông tin lỗi chi tiết.
 *
 * @author nathu303
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class ErrorResponse {

    /** Mã trạng thái HTTP của lỗi. */
    private int code;

    /** Thông tin lỗi chi tiết gồm mã lỗi và các tham số liên quan. */
    private ApiErrorMessage message;
}
