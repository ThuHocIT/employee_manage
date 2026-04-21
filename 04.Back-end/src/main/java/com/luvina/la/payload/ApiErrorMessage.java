package com.luvina.la.payload;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * ApiErrorMessage.java, 4/10/2026 nathu303
 */

import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payload chứa thông tin chi tiết về lỗi API.
 * Lớp này được sử dụng để trả về thông tin lỗi có mã lỗi
 * và các tham số liên quan đến lỗi đó.
 *
 * @author nathu303
 * @since 1.0
 */
@Data
@NoArgsConstructor
public class ApiErrorMessage {

    /**
     * Mã lỗi ứng với từng tình huống xử lý.
     * Ví dụ: ER018, ER021, ER023, 100, 000.
     */
    private String code;

    /**
     * Danh sách tham số liên quan đến lỗi.
     * Ví dụ: với ER018, params có thể chứa ["オフセット"].
     */
    private List<String> params = new ArrayList<>();

    /**
     * Constructor khởi tạo với mã lỗi và danh sách tham số.
     *
     * @param code mã lỗi
     * @param params danh sách tham số lỗi
     */
    public ApiErrorMessage(String code, List<String> params) {
        this.code = code;
        this.params = params;
    }
}