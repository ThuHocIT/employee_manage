package com.smart.ems.service.impl;

/**
 * DepartmentServiceImpl.java, 4/10/2026 nathu303
 */

import com.smart.ems.dto.DepartmentDTO;
import com.smart.ems.entity.Department;
import com.smart.ems.payload.ApiErrorMessage;
import com.smart.ems.payload.DepartmentResponse;
import com.smart.ems.payload.ErrorResponse;
import com.smart.ems.repository.DepartmentRepository;
import com.smart.ems.service.DepartmentService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

    /**
     * Service xử lý nghiệp vụ liên quan đến phòng ban.
     * Lớp này lấy dữ liệu từ database, chuyển đổi sang DTO và trả về cho client.
     * Khi có lỗi, service sẽ trả về ErrorResponse với mã lỗi hệ thống.
     *
     * @author nathu303
     * @since 1.0
     */
@Service
public class DepartmentServiceImpl implements DepartmentService {

    /** Mã thành công theo chuẩn HTTP. */
    private static final int CODE_SUCCESS = HttpStatus.OK.value();

    /** Mã lỗi máy chủ theo chuẩn HTTP. */
    private static final int CODE_ERROR = HttpStatus.INTERNAL_SERVER_ERROR.value();

    /** Repository xử lý truy vấn database cho phòng ban. */
    private final DepartmentRepository departmentRepository;

    /**
     * Constructor khởi tạo DepartmentServiceImpl.
     *
     * @param departmentRepository Repository lấy dữ liệu phòng ban từ database
     */
    public DepartmentServiceImpl(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    /**
     * Lấy danh sách tất cả phòng ban từ database.
     * <p>
     * Luồng xử lý:
     * 1. Lấy dữ liệu phòng ban từ repository.
     * 2. Chuyển Entity sang DTO.
     * 3. Trả về DepartmentResponse nếu thành công.
     * 4. Trả về ErrorResponse nếu phát sinh exception.
     *
     * @return Object
     *         - DepartmentResponse: response thành công chứa danh sách phòng ban
     *         - ErrorResponse: response lỗi với mã ER023
     */
    @Override
    public Object getAllDepartments() {
        try {
            // Lấy tất cả phòng ban từ database.
            List<Department> departments = (List<Department>) departmentRepository.findAll();
            
            // Chuyển Entity sang DTO.
            List<DepartmentDTO> departmentDTOs = new ArrayList<>();
            for (Department dept : departments) {
                departmentDTOs.add(new DepartmentDTO(dept.getDepartmentId(), dept.getDepartmentName()));
            }

            // Trả về response thành công.
            return new DepartmentResponse(CODE_SUCCESS, departmentDTOs);
        } catch (Exception e) {
            // Xử lý exception.
            ApiErrorMessage errorMessage = new ApiErrorMessage("ER023", new ArrayList<>());
            return new ErrorResponse(CODE_ERROR, errorMessage);
        }
    }
}
