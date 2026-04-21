package com.luvina.la.payload;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * EmployeeResponse.java, 4/10/2026 nathu303
 */

import com.luvina.la.dto.EmployeeDTO;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response payload cho API lấy danh sách nhân viên.
 * Lớp này được sử dụng để trả về kết quả từ server tới client
 * với thông tin về mã lỗi, tổng số bản ghi và danh sách nhân viên.
 *
 * @author nathu303
 * @since 1.0
 */
@Data
@NoArgsConstructor
public class EmployeeResponse {

    /**
     * Mã trạng thái của response.
     * Thường dùng mã HTTP 200 cho thành công và HTTP 500 cho lỗi hệ thống.
     */
    private int code;

    /** Tổng số bản ghi nhân viên phù hợp với điều kiện lọc. */
    private long totalRecords;

    /** Danh sách nhân viên trả về theo phân trang. */
    private List<EmployeeDTO> employees = new ArrayList<>();

    /** Thông tin lỗi chi tiết, chỉ có giá trị khi response là lỗi. */
    private ApiErrorMessage message;

    /**
     * Constructor khởi tạo response thành công.
     *
     * @param code Mã lỗi/thành công
     * @param totalRecords Tổng số bản ghi
     * @param employees Danh sách nhân viên
     */
    public EmployeeResponse(int code, long totalRecords, List<EmployeeDTO> employees) {
        this.code = code;
        this.totalRecords = totalRecords;
        this.employees = employees;
    }

    /**
     * Constructor khởi tạo response lỗi.
     *
     * @param code Mã lỗi
     * @param message Thông tin chi tiết lỗi
     */
    public EmployeeResponse(int code, ApiErrorMessage message) {
        this.code = code;
        this.message = message;
    }
}
