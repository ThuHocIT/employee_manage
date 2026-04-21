package com.luvina.la.controller;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * EmployeeController.java, 4/10/2026 nathu303
 */

import com.luvina.la.payload.ApiErrorMessage;
import com.luvina.la.config.EmployeeConstants;
import com.luvina.la.payload.EmployeeResponse;
import com.luvina.la.service.EmployeeService;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * REST Controller xử lý các request liên quan đến nhân viên.
 * Lớp này cung cấp các endpoint để lấy danh sách nhân viên
 * với các tùy chọn lọc, sắp xếp và phân trang.
 *
 * @author nathu303
 * @since 1.0
 */
@RestController
public class EmployeeController {

    /** Service xử lý logic nhân viên */
    private final EmployeeService employeeService;

    /**
     * Constructor khởi tạo EmployeeController.
     *
     * @param employeeService Service xử lý logic nhân viên
     */
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * [ADM002] GET /employees - lấy danh sách nhân viên theo bộ lọc, sắp xếp và phân trang.
     * <p>
     * Luồng xử lý:
        * 1. Lọc theo employee_name và department_id.
        * 2. Thiết lập giá trị mặc định phân trang: offset = 0, limit = DEFAULT_EMPLOYEE_LIST_LIMIT.
        * 3. Kiểm tra phân trang: offset >= 0, limit > 0 (lỗi ER018 nếu sai).
        * 4. Kiểm tra các tham số ord_* ngay tại controller (lỗi ER021 nếu sai).
        * 5. Chuyển order params hợp lệ xuống service để truy vấn.
        * 6. Trả về kết quả theo mã HTTP tương ứng.
     *
     * @param employeeName tên nhân viên để lọc, có thể null
     * @param departmentId mã phòng ban để lọc, có thể null
        * @param offset vị trí bắt đầu lấy dữ liệu, mặc định 0
        * @param limit số lượng bản ghi mỗi trang, mặc định DEFAULT_EMPLOYEE_LIST_LIMIT
     * @param requestParams toàn bộ tham số request để tách ord_*
     * @return ResponseEntity<EmployeeResponse>
     *         Thành công: danh sách nhân viên với mã HTTP 200
     *         Thất bại: mã lỗi nghiệp vụ hoặc lỗi hệ thống với mã HTTP 500
     *
     * @example
     * GET /employees?offset=0&limit=10&employee_name=Nguyễn&department_id=1&ord_employee_name=ASC
     */
    @GetMapping("/employees")
    public ResponseEntity<EmployeeResponse> getEmployees(
             @RequestParam(name = "employee_name", required = false) String employeeName,
             @RequestParam(name = "department_id", required = false) Long departmentId,
            @RequestParam(defaultValue = "0") Integer offset,
            @RequestParam(defaultValue = EmployeeConstants.DEFAULT_EMPLOYEE_LIST_LIMIT) Integer limit,
            @RequestParam Map<String, String> requestParams
    ) {
        // Bước 1: Kiểm tra tham số phân trang theo đặc tả ER018.
        if (offset < 0) {
            return errorResponse(EmployeeConstants.ERROR_CODE_INVALID_PAGING, List.of(EmployeeConstants.OFFSET_PARAM_LABEL));
        }
        if (limit <= 0) {
            return errorResponse(EmployeeConstants.ERROR_CODE_INVALID_PAGING, List.of(EmployeeConstants.LIMIT_PARAM_LABEL));
        }

        // Bước 2: Kiểm tra độ dài tên nhân viên theo đặc tả ER006.
        if (employeeName != null && employeeName.length() >= EmployeeConstants.MAX_EMPLOYEE_NAME_LENGTH) {
            return errorResponse(
                    EmployeeConstants.ERROR_CODE_INVALID_EMPLOYEE_NAME,
                    List.of(
                            EmployeeConstants.EMPLOYEE_NAME_PARAM_LABEL,
                            String.valueOf(EmployeeConstants.MAX_EMPLOYEE_NAME_LENGTH)
                    )
            );
        }

        // Bước 3: Tách các tham số ord_* để chuyển xuống service.
        Map<String, String> orderParams = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : requestParams.entrySet()) {
            if (entry.getKey().startsWith("ord_")) {
                String key = entry.getKey();
                String value = normalizeOrder(entry.getValue());

                if (value == null) {
                    return errorResponse(EmployeeConstants.ERROR_CODE_INVALID_SORT, List.of(key));
                }

                if (!isSupportedOrderKey(key)) {
                    return errorResponse(EmployeeConstants.ERROR_CODE_INVALID_SORT, List.of(key));
                }

                orderParams.put(key, value);
            }
        }

        // Bước 4: Gọi service để xử lý nghiệp vụ và truy vấn dữ liệu.
        EmployeeResponse response = employeeService.getEmployees(employeeName, departmentId, orderParams, offset, limit);

        // Bước 5: Trả kết quả về cho client.
        if (response.getCode() == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }

        // Mặc định trả về HTTP 200 OK.
        return ResponseEntity.ok(response);
    }

    /**
     * Bắt lỗi sai kiểu dữ liệu của tham số request và chuẩn hóa về ER018.
     * Ví dụ: offset=abc hoặc limit=abc.
        *
        * @param exception lỗi mismatch của tham số request
        * @return response lỗi chuẩn hóa
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<EmployeeResponse> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        String paramLabel = EmployeeConstants.OFFSET_PARAM_LABEL;
        if ("limit".equalsIgnoreCase(exception.getName())) {
            paramLabel = EmployeeConstants.LIMIT_PARAM_LABEL;
        }
        return errorResponse(EmployeeConstants.ERROR_CODE_INVALID_PAGING, List.of(paramLabel));
    }

    /**
     * Chuẩn hóa và kiểm tra giá trị sắp xếp.
     *
     * @param value giá trị sắp xếp cần kiểm tra
     * @return giá trị chuẩn hóa ASC/DESC nếu hợp lệ, null nếu không hợp lệ
     */
    private String normalizeOrder(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.trim().toUpperCase();
        if (!EmployeeConstants.SORT_ASC.equals(normalized) && !EmployeeConstants.SORT_DESC.equals(normalized)) {
            return null;
        }
        return normalized;
    }

    /**
     * Kiểm tra key sắp xếp có nằm trong whitelist nghiệp vụ hay không.
     *
     * @param key tên tham số sắp xếp
     * @return true nếu key hợp lệ, ngược lại false
     */
    private boolean isSupportedOrderKey(String key) {
        return EmployeeConstants.ORDER_KEY_EMPLOYEE_NAME.equalsIgnoreCase(key)
            || EmployeeConstants.ORDER_KEY_CERTIFICATION_LEVEL.equalsIgnoreCase(key)
            || EmployeeConstants.ORDER_KEY_END_DATE.equalsIgnoreCase(key);
    }

    /**
     * Tạo response lỗi theo định dạng chung của API employee.
     *
     * @param errorCode mã lỗi nghiệp vụ
     * @param params danh sách tham số đi kèm lỗi
     * @return response lỗi chuẩn hóa
     */
    private ResponseEntity<EmployeeResponse> errorResponse(String errorCode, List<String> params) {
        EmployeeResponse response = new EmployeeResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                new ApiErrorMessage(errorCode, params)
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}