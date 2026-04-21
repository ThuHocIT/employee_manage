package com.luvina.la.payload;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * CertificationResponse.java, 4/20/2026
 */

import com.luvina.la.dto.CertificationDTO;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Response payload cho API lấy danh sách chứng chỉ.
 * Lớp này được dùng để trả về kết quả thành công từ server tới client.
 */
@Getter
@Setter
@AllArgsConstructor
public class CertificationResponse {

    /** Mã trạng thái của response. */
    private int code;

    /** Danh sách chứng chỉ trả về cho client. */
    private List<CertificationDTO> certifications;
}
