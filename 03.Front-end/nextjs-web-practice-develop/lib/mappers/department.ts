import { Department } from '@/types/department';

/**
 * Chuẩn hóa dữ liệu phòng ban từ các định dạng API khác nhau.
 * <p>
 * Hàm này xử lý các định dạng:
 * - Mảng trực tiếp: [{id, name}, ...]
 * - Các tên field khác nhau: id/department_id/departmentId, name/department_name/departmentName
 * - Lọc các bản ghi không hợp lệ
 * - Kiểm tra kiểu dữ liệu: id phải là số, name phải là chuỗi
 *
 * @param {unknown} payload - Dữ liệu từ API cần chuẩn hóa
 * @returns {Department[]} Mảng phòng ban đã chuẩn hóa theo định dạng {department_id, department_name}
 *
 * @example
 * const result = normalizeDepartments([
 *   { departmentId: 1, departmentName: 'DEV' },
 *   { id: 2, name: 'QAT' }
 * ]);
 * // Trả về: [{department_id: 1, department_name: 'DEV'}, {department_id: 2, department_name: 'QAT'}]
 */
export function normalizeDepartments(payload: unknown): Department[] {
  if (!Array.isArray(payload)) {
    return [];
  }

  return payload
    .map((item): Department | null => {
      if (!item || typeof item !== 'object') {
        return null;
      }

      const entry = item as Record<string, unknown>;
      const id = Number(entry.id ?? entry.department_id ?? entry.departmentId);
      const nameValue = entry.name ?? entry.department_name ?? entry.departmentName;
      const name = typeof nameValue === 'string' ? nameValue : '';

      if (Number.isNaN(id) || !name) {
        return null;
      }

      return {
        department_id: id,
        department_name: name,
      };
    })
    .filter((department): department is Department => department !== null);
}
