package com.luvina.la.service.impl;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * EmployeeServiceImpl.java, 4/10/2026 nathu303
 */

import com.luvina.la.dto.EmployeeDTO;
import com.luvina.la.dto.EmployeeDisplayDTO;
import com.luvina.la.config.EmployeeConstants;
import com.luvina.la.payload.EmployeeResponse;
import com.luvina.la.repository.EmployeeRepository;
import com.luvina.la.service.EmployeeService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * Service implementation class xử lý logic nghiệp vụ liên quan đến nhân viên.
 * Lớp này cung cấp các chức năng lấy danh sách nhân viên với các tùy chọn
 * lọc, sắp xếp và phân trang từ database.
 *
 * @author nathu303
 * @since 1.0
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    /** Mã thành công theo chuẩn HTTP */
    private static final int CODE_SUCCESS = HttpStatus.OK.value();

    /** Mã lỗi máy chủ theo chuẩn HTTP */
    private static final int CODE_ERROR = HttpStatus.INTERNAL_SERVER_ERROR.value();

    /** Repository xử lý truy vấn database cho nhân viên */
    private final EmployeeRepository employeeRepository;

    /**
     * Constructor khởi tạo EmployeeServiceImpl.
     *
     * @param employeeRepository Repository lấy dữ liệu nhân viên từ database
     */
    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * [ADM002 Service] Lấy danh sách nhân viên theo bộ lọc, sắp xếp và phân trang.
     * <p>
     * Phân chia trách nhiệm:
      * - offset/limit: đã được Controller kiểm tra.
      * - ord_*: đã được Controller kiểm tra.
     * <p>
     * Luồng xử lý:
      * 1. Nhận trực tiếp offset/limit dạng số nguyên từ controller.
      * 2. Đếm tổng số nhân viên theo điều kiện lọc.
      * 3. Truy vấn dữ liệu theo phân trang và sắp xếp.
      * 4. Chuyển dữ liệu từ projection sang DTO.
      * 5. Trả về response thành công.
     *
     * @param employeeName tên nhân viên để lọc, có thể null
     * @param departmentId mã phòng ban để lọc, có thể null
     * @param orderParams các tham số ord_* lấy từ request
      * @param offset vị trí bắt đầu, đã được kiểm tra ở Controller
      * @param limit số lượng bản ghi mỗi trang, đã được kiểm tra ở Controller
     * @return EmployeeResponse
     *         Thành công: danh sách nhân viên với mã HTTP 200
     *         Lỗi: thông tin lỗi nghiệp vụ hoặc lỗi hệ thống với mã HTTP 500
     *         Rỗng: response thành công nhưng không có dữ liệu
     */
    @Override
    public EmployeeResponse getEmployees(String employeeName, Long departmentId, Map<String, String> orderParams, int offset, int limit) {
        // Bước 1: offset/limit đã là số nguyên hợp lệ từ controller.

        // Bước 1.1: Escape wildcard cho LIKE search.
        // - Mục tiêu nghiệp vụ: tìm theo chuỗi người dùng nhập "nguyên văn".
        // - Nếu không escape, ký tự '%' và '_' sẽ bị SQL hiểu là wildcard.
        // - Ví dụ: "An%" sẽ thành pattern mở rộng và match nhiều kết quả không mong muốn.
        // - Sau khi escape, "An%" chỉ match tên có chứa literal "An%".
        String escapedEmployeeName = escapeLikePattern(employeeName);

        // Bước 2: Giá trị sắp xếp mặc định cho các cột.
        String ordName = EmployeeConstants.SORT_ASC;
        String ordCertificationLevel = EmployeeConstants.SORT_ASC;
        String ordEndDate = EmployeeConstants.SORT_ASC;

        // Bước 3: Duyệt từng tham số sắp xếp từ request đã được controller xác thực.
        for (Map.Entry<String, String> entry : orderParams.entrySet()) {
            String key = entry.getKey();

            if (EmployeeConstants.ORDER_KEY_EMPLOYEE_NAME.equalsIgnoreCase(key)) {
                ordName = entry.getValue();
            } else if (EmployeeConstants.ORDER_KEY_CERTIFICATION_LEVEL.equalsIgnoreCase(key)) {
                ordCertificationLevel = entry.getValue();
            } else if (EmployeeConstants.ORDER_KEY_END_DATE.equalsIgnoreCase(key)) {
                ordEndDate = entry.getValue();
            }
        }

        // Bước 4: Đếm tổng số nhân viên phù hợp với điều kiện lọc.
        long totalRecords = employeeRepository.countDisplayEmployees(escapedEmployeeName, departmentId);
        if (totalRecords <= 0) {
            return new EmployeeResponse(CODE_SUCCESS, 0L, new ArrayList<>());
        }

        // Bước 5: Lấy dữ liệu nhân viên từ database với phân trang và sắp xếp.
        List<EmployeeDisplayDTO> projections = employeeRepository.findDisplayEmployees(
            escapedEmployeeName,
            departmentId,
                ordName,
                ordCertificationLevel,
                ordEndDate,
                offset,
                limit
        );

            // Bước 6: Map dữ liệu từ projection sang DTO.
        List<EmployeeDTO> employees = new ArrayList<>();
        for (EmployeeDisplayDTO projection : projections) {
            employees.add(new EmployeeDTO(
                    projection.getEmployeeId(),
                    projection.getEmployeeName(),
                    projection.getEmployeeBirthDate(),
                    projection.getDepartmentName(),
                    projection.getEmployeeEmail(),
                    projection.getEmployeeTelephone(),
                    projection.getCertificationName(),
                    projection.getEndDate(),
                    projection.getScore()
            ));
        }

        return new EmployeeResponse(CODE_SUCCESS, totalRecords, employees);
    }

    /**
     * Escape các ký tự đặc biệt của SQL LIKE để tìm kiếm literal.
     * <p>
     * Vì query đang dùng dạng contains: LIKE CONCAT('%', :employeeName, '%'),
     * nên giá trị đầu vào cần được escape để:
     * - '%' không còn mang nghĩa "0..n ký tự bất kỳ"
     * - '_' không còn mang nghĩa "1 ký tự bất kỳ"
     * - '\\' giữ vai trò escape character một cách an toàn
     * <p>
     * Quy tắc thay thế:
     * - \\  -> \\\\
     * - %  -> \\%
     * - _  -> \\_
     *
     * @param value tên nhân viên do client gửi lên
     * @return chuỗi đã escape để truyền vào điều kiện LIKE + ESCAPE '\\'
     */
    private String escapeLikePattern(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        // Thứ tự thay thế quan trọng: escape '\\' trước để tránh double-escape ngoài ý muốn.
        return value
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_");
    }
}
