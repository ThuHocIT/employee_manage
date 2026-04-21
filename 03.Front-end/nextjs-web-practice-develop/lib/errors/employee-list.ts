import { AxiosError } from 'axios';
import { BackendMessage, EmployeeListErrorResponse } from '@/types/employee';

/**
 * Định dạng thông báo lỗi từ backend.
 * <p>
 * Chuyển đổi object thông báo lỗi thành chuỗi dễ đọc:
 * - Lấy code lỗi (vd: ER001)
 * - Nếu có params, thêm vào theo định dạng: "ER001 (param1, param2)"
 * - Nếu message rỗng, trả về thông báo mặc định
 *
 * @param {BackendMessage} [message] - Thông báo lỗi từ backend chứa code và params
 * @returns {string} Chuỗi thông báo lỗi đã định dạng
 *
 * @example
 * formatBackendMessage({ code: 'ER001', params: ['field1', 'field2'] })
 * // Trả về: "ER001 (field1, field2)"
 */
export function formatBackendMessage(message?: BackendMessage): string {
  if (!message) {
    return 'System error while loading employees.';
  }

  const params = message.params && message.params.length > 0 ? ` (${message.params.join(', ')})` : '';
  return `${message.code}${params}`;
}

/**
 * Trích xuất và định dạng thông báo lỗi từ response của Axios.
 * <p>
 * Hàm này xử lý các loại lỗi khác nhau:
 * - Lỗi từ API response: lấy message từ response data
 * - Lỗi từ application: lấy message từ Error object
 * - Lỗi không xác định: trả về thông báo mặc định
 *
 * @param {unknown} error - Lỗi cần xử lý, có thể là AxiosError hoặc Error
 * @returns {string} Thông báo lỗi đã định dạng cho người dùng
 *
 * @example
 * try {
 *   await getEmployees(params);
 * } catch (error) {
 *   const message = getEmployeeListErrorMessage(error);
 *   console.log(message); // "ER001 (field1, field2)" hoặc "Unable to load employee list."
 * }
 */
export function getEmployeeListErrorMessage(error: unknown): string {
  const axiosError = error as AxiosError<EmployeeListErrorResponse>;
  const data = axiosError.response?.data;

  if (data?.message) {
    return formatBackendMessage(data.message);
  }

  if (error instanceof Error && error.message) {
    return error.message;
  }

  return 'Unable to load employee list.';
}
