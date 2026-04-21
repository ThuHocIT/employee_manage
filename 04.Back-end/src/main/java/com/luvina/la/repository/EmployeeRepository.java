package com.luvina.la.repository;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * EmployeeRepository.java, 4/10/2026 nathu303
 */

import com.luvina.la.dto.EmployeeDisplayDTO;
import com.luvina.la.entity.Employee;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface xử lý truy vấn database cho nhân viên.
 * Interface này mở rộng CrudRepository cung cấp các phương thức CRUD cơ bản
 * và các custom query để lấy dữ liệu nhân viên với các điều kiện phức tạp.
 *
 * @author nathu303
 * @since 1.0
 */
@Repository
public interface EmployeeRepository extends CrudRepository<Employee, Long> {

    /**
     * Đếm tổng số nhân viên phù hợp với các điều kiện lọc.
     * <p>
     * Query chỉ đếm những nhân viên có employee_role = 1 (User, không phải Admin).
    * Hỗ trợ lọc theo:
      * - employeeName: Tên nhân viên (LIKE contains search, đã escape wildcard ở service)
    * - departmentId: ID phòng ban (exact match)
     *
    * @param employeeName Tên nhân viên để lọc (null hoặc rỗng = không lọc)
    * @param departmentId ID phòng ban để lọc (null = không lọc)
     * @return Tổng số bản ghi phù hợp với điều kiện lọc
     */
    @Query(value = """
            select count(*)
            from employees e
          cross join (
        select
            :employeeName as employeeName,
            :departmentId as departmentId
          ) p
            inner join departments d on d.department_id = e.department_id
            left join employees_certifications ec on ec.employee_id = e.employee_id
            left join certifications c on c.certification_id = ec.certification_id
            where e.employee_role = 1
              and (
            p.employeeName is null
            or p.employeeName = ''
            or e.employee_name like concat('%', p.employeeName, '%') escape '\\\\'
                  )
            and (p.departmentId is null or e.department_id = p.departmentId)
            """, nativeQuery = true)
    long countDisplayEmployees(@Param("employeeName") String employeeName, @Param("departmentId") Long departmentId);

    /**
     * Lấy danh sách nhân viên phù hợp với các điều kiện lọc, sắp xếp và phân trang.
     * <p>
     * Query lấy dữ liệu nhân viên kết hợp với thông tin phòng ban và chứng chỉ.
     * Chỉ lấy những nhân viên có employee_role = 1 (User, không phải Admin).
     * <p>
     * Hỗ trợ sắp xếp theo:
     * - tên nhân viên (ASC/DESC)
     * - trình độ tiếng Nhật (ASC/DESC, với logic đảo ngược)
     * - ngày hết hạn chứng chỉ (ASC/DESC)
     * <p>
    * Hỗ trợ lọc theo:
      * - employeeName: Tên nhân viên (LIKE contains search, đã escape wildcard ở service)
    * - departmentId: ID phòng ban (exact match)
     *
    * @param employeeName Tên nhân viên để lọc (null hoặc rỗng = không lọc)
    * @param departmentId ID phòng ban để lọc (null = không lọc)
     * @param ordName Hướng sắp xếp tên ("ASC" hoặc "DESC")
     * @param ordCertificationLevel Hướng sắp xếp trình độ ("ASC" hoặc "DESC")
     * @param ordEndDate Hướng sắp xếp ngày hết hạn ("ASC" hoặc "DESC")
     * @param offset Vị trí bắt đầu lấy dữ liệu (0-based)
     * @param limit Số lượng bản ghi trả về mỗi trang
    * @return Danh sách nhân viên dạng EmployeeDisplayDTO
     */
    @Query(value = """
            select
                e.employee_id as employeeId,
                e.employee_name as employeeName,
                e.employee_birth_date as employeeBirthDate,
                d.department_name as departmentName,
                e.employee_email as employeeEmail,
                e.employee_telephone as employeeTelephone,
                c.certification_name as certificationName,
                ec.end_date as endDate,
                ec.score as score
            from employees e
            cross join (
                select
                    :employeeName as employeeName,
                    :departmentId as departmentId,
                    :ordName as ordName,
                    :ordCertificationLevel as ordCertificationLevel,
                :ordEndDate as ordEndDate
            ) p
            inner join departments d on d.department_id = e.department_id
            left join employees_certifications ec on ec.employee_id = e.employee_id
            left join certifications c on c.certification_id = ec.certification_id
            where e.employee_role = 1
              and (
                    p.employeeName is null
                    or p.employeeName = ''
                    or e.employee_name like concat('%', p.employeeName, '%') escape '\\\\'
                  )
              and (p.departmentId is null or e.department_id = p.departmentId)
            order by
              case when upper(p.ordName) = 'ASC' then e.employee_name collate utf8_vietnamese_ci end asc,
              case when upper(p.ordName) = 'DESC' then e.employee_name collate utf8_vietnamese_ci end desc,
                case when upper(p.ordCertificationLevel) = 'ASC' then -c.certification_level end asc,
                case when upper(p.ordCertificationLevel) = 'DESC' then -c.certification_level end desc,
                case when c.certification_level is null then 1 else 0 end asc,
                case when upper(p.ordEndDate) = 'ASC' then ec.end_date end asc,
                case when upper(p.ordEndDate) = 'DESC' then ec.end_date end desc
              limit :limit offset :offset
            """, nativeQuery = true)
    List<EmployeeDisplayDTO> findDisplayEmployees(
          @Param("employeeName") String employeeName,
          @Param("departmentId") Long departmentId,
            @Param("ordName") String ordName,
            @Param("ordCertificationLevel") String ordCertificationLevel,
            @Param("ordEndDate") String ordEndDate,
            @Param("offset") int offset,
            @Param("limit") int limit
    );

    /**
     * Tìm nhân viên theo ID đăng nhập.
     *
     * @param employeeLoginId ID đăng nhập của nhân viên
     * @return Optional chứa Employee nếu tìm thấy, hoặc empty nếu không tồn tại
     */
    Optional<Employee> findByEmployeeLoginId(String employeeLoginId);

    /**
     * Tìm nhân viên theo ID nhân viên.
     *
     * @param employeeId ID nhân viên
     * @return Optional chứa Employee nếu tìm thấy, hoặc empty nếu không tồn tại
     */
    Optional<Employee> findByEmployeeId(Long employeeId);
}
