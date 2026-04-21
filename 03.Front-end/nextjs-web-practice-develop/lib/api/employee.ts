/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * employee.ts - Module gọi API nhân viên
 * @author nathu303
 * @since 1.0
 */

import { HttpStatusCode } from 'axios';
import { apiClient } from '@/lib/api/client';
import {
  Employee,
  EmployeeListErrorResponse,
  EmployeeListQueryParams,
  EmployeeListSuccessResponse,
} from '@/types/employee';
export { getDepartments } from '@/lib/api/department';
export { getCertifications } from '@/lib/api/certification';

/**
 * [ADM002] Lấy danh sách nhân viên theo bộ lọc, sắp xếp và phân trang.
 * <p>
 * Gọi endpoint GET /employees từ backend với query parameters.
 * Xử lý response:
 * - Mã HTTP 200: trả về dữ liệu thành công
 * - Mã khác 200: ném lỗi để màn hình xử lý
 *
 * @param {EmployeeListQueryParams} params - Các tham số truy vấn
 * @param {number} params.offset - Vị trí bắt đầu (0-based). Backend kiểm tra >= 0, lỗi ER018 nếu sai
 * @param {number} params.limit - Số bản ghi mỗi trang. Backend kiểm tra > 0, lỗi ER018 nếu sai
 * @param {string} [params.name] - Lọc theo tên nhân viên, có thể bỏ trống
 * @param {number} [params.deptId] - Lọc theo phòng ban, có thể bỏ trống
 * @param {SortOrder} [params.ord_employee_name] - Sắp xếp theo tên, nhận ASC hoặc DESC
 * @param {SortOrder} [params.ord_certification_level] - Sắp xếp theo trình độ, nhận ASC hoặc DESC
 * @param {SortOrder} [params.ord_end_date] - Sắp xếp theo ngày hết hạn, nhận ASC hoặc DESC
 * @returns {Promise<EmployeeListSuccessResponse>} Kết quả thành công theo chuẩn API
 * @throws {Error} Ném lỗi nếu response không thành công
 *
 * @example
 * try {
 *   const response = await getEmployees({
 *     offset: 0,
 *     limit: 10,
 *     name: 'Nguyen',
 *     deptId: 1,
 *     ord_employee_name: 'ASC'
 *   });
 *   console.log(response.totalRecords);
 * } catch (error) {
 *   // error.message chứa mã lỗi backend (ví dụ: ER018, ER021)
 * }
 */
export async function getEmployees(
  params: EmployeeListQueryParams
): Promise<EmployeeListSuccessResponse> {
  const response = await apiClient.get<EmployeeListSuccessResponse | EmployeeListErrorResponse>(
    '/employees',
    { params }
  );

  if (response.data.code === HttpStatusCode.Ok) {
    return response.data as EmployeeListSuccessResponse;
  }

  throw new Error('Failed to fetch employees.');
}

/**
 * [ADM004-EDIT] Lấy thông tin chi tiết nhân viên theo ID.
 * <p>
 * Skeleton giai đoạn đầu: giả định API trả trực tiếp payload Employee.
 * Khi backend chốt hợp đồng response, cần cập nhật lại kiểu dữ liệu và mapping tại đây.
 *
 * @param {string} employeeId - ID nhân viên
 * @returns {Promise<Employee>} Dữ liệu nhân viên
 */
export async function getEmployeeById(employeeId: string): Promise<Employee> {
  const response = await apiClient.get<Employee>(`/employees/${employeeId}`);
  return response.data;
}
