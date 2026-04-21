package com.luvina.la.repository;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * DepartmentRepository.java, 4/10/2026 nathu303
 */

import com.luvina.la.entity.Department;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface xử lý truy vấn database cho phòng ban.
 * Interface này mở rộng CrudRepository cung cấp các phương thức CRUD cơ bản
 * và các custom query để lấy dữ liệu phòng ban.
 *
 * @author nathu303
 * @since 1.0
 */
@Repository
public interface DepartmentRepository extends CrudRepository<Department, Long> {

    /**
     * Tìm phòng ban theo tên.
     *
     * @param departmentName Tên phòng ban
     * @return Optional chứa Department nếu tìm thấy, hoặc empty nếu không tồn tại
     */
    Optional<Department> findByDepartmentName(String departmentName);
}