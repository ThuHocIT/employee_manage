package com.luvina.la.payload;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * DepartmentResponse.java, 4/10/2026 nathu303
 */

import com.luvina.la.dto.DepartmentDTO;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Response payload cho API lấy danh sách phòng ban.
 * Lớp này được sử dụng để trả về kết quả thành công từ server tới client
 * với thông tin về mã lỗi và danh sách phòng ban.
 *
 * @author nathu303
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class DepartmentResponse {

    /**
     * Mã trạng thái của response.
     * Thường dùng mã HTTP 200 cho thành công.
     */
    private int code;

    /** Danh sách phòng ban trả về cho client. */
    private List<DepartmentDTO> departments;
}
