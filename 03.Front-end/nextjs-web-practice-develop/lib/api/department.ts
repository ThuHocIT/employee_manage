/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * department.ts - Module goi API phong ban
 * @author nathu303
 * @since 1.0
 */

import { apiClient } from '@/lib/api/client';
import { normalizeDepartments } from '@/lib/mappers/department';
import { Department, DepartmentsApiResponse } from '@/types/department';

/**
 * Lấy danh sách phòng ban từ API backend.
 * <p>
 * Hàm này xử lý các định dạng response từ backend:
 * - Mảng trực tiếp: [{...}, ...]
 * - Object chứa field data: {code, data: [{...}, ...]}
 * - Object chứa field departments: {code, departments: [{...}, ...]}
 *
 * Tất cả đều được chuẩn hóa về cùng một định dạng.
 *
 * @returns {Promise<Department[]>} Danh sách phòng ban đã chuẩn hóa
 * @throws {Error} Nếu định dạng response không hợp lệ
 *
 * @example
 * const departments = await getDepartments();
 * // Trả về: [{department_id: 1, department_name: 'DEV'}, ...]
 */
export async function getDepartments(): Promise<Department[]> {
  const response = await apiClient.get<DepartmentsApiResponse | unknown[]>('/departments');

  if (Array.isArray(response.data)) {
    return normalizeDepartments(response.data);
  }

  const payload = response.data;
  if (payload && typeof payload === 'object') {
    const wrapped = payload as DepartmentsApiResponse;

    if (Array.isArray(wrapped.data)) {
      return normalizeDepartments(wrapped.data);
    }

    if (Array.isArray(wrapped.departments)) {
      return normalizeDepartments(wrapped.departments);
    }
  }

  throw new Error('Invalid departments response format.');
}
