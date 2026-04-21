package com.luvina.la.mapper;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * EmployeeMapper.java, 4/10/2026 nathu303
 */

import com.luvina.la.dto.EmployeeDTO;
import com.luvina.la.entity.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * Mapper interface chuyển đổi giữa Employee entity và EmployeeDTO.
 * Sử dụng MapStruct library để tự động tạo implementation.
 * <p>
 * Sử dụng:
 * <pre>
 *   EmployeeMapper.MAPPER.toEntity(dto);
 *   EmployeeMapper.MAPPER.toDto(employee);
 *   EmployeeMapper.MAPPER.toList(employeeList);
 * </pre>
 *
 * @author nathu303
 * @since 1.0
 */
@Mapper
public interface EmployeeMapper {

    /** Singleton instance của mapper */
    EmployeeMapper MAPPER = Mappers.getMapper(EmployeeMapper.class);

    /**
     * Chuyển đổi EmployeeDTO sang Employee entity.
     *
     * @param entity EmployeeDTO
     * @return Employee entity
     */
    Employee toEntity(EmployeeDTO entity);

    /**
     * Chuyển đổi EmployeeDTO sang Employee.
     *
     * @param entity EmployeeDTO
     * @return Employee
     */
    Employee toDto(EmployeeDTO entity);

    /**
     * Chuyển đổi danh sách Employee sang danh sách EmployeeDTO.
     *
     * @param list Danh sách Employee
     * @return Danh sách EmployeeDTO
     */
    Iterable<EmployeeDTO> toList(Iterable<Employee> list);
}
