/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * adm004-input-form-data.ts - Tiện ích quản lý dữ liệu form nhập cho ADM004 (form nhân viên)
 * @author nathu303
 * @since 1.0
 */

import { Adm004InitialFormData } from '@/hooks/useAdm004';
import { ADM004_MODE, type Adm004Mode } from '@/lib/constants/adm004';

type Adm004InputFormDataContext = {
  mode?: Adm004Mode;
  employeeId?: string;
};

/**
 * Khóa dùng để lưu dữ liệu form nhập trong sessionStorage.
 * Mỗi tab sẽ có sessionStorage riêng nên không lo bị trùng dữ liệu.
 */
const ADM004_INPUT_FORM_DATA_KEY_PREFIX = 'adm004_input_form_data';

/**
 * Tạo storage key theo ngữ cảnh Add/Edit.
 * <p>
 * - Add: `adm004_input_form_data_add`
 * - Edit: `adm004_input_form_data_edit_{employeeId}`
 */
function getAdm004InputFormDataKey(context?: Adm004InputFormDataContext): string {
  const mode = context?.mode ?? ADM004_MODE.ADD;
  const employeeId = context?.employeeId?.trim();

  if (mode === ADM004_MODE.EDIT && employeeId) {
    return `${ADM004_INPUT_FORM_DATA_KEY_PREFIX}_${ADM004_MODE.EDIT}_${employeeId}`;
  }

  return `${ADM004_INPUT_FORM_DATA_KEY_PREFIX}_${ADM004_MODE.ADD}`;
}

/**
 * Chuyển đổi Date sang chuỗi ISO để lưu vào JSON.
 * <p>
 * sessionStorage chỉ lưu chuỗi nên Date cần được chuyển đổi trước.
 *
 * @param {Date | null} value - Giá trị ngày cần lưu
 * @returns {string | null} Chuỗi ISO hoặc null nếu không có giá trị
 */
const toIsoString = (value: Date | null): string | null => {
  return value instanceof Date ? value.toISOString() : value;
};

/**
 * Khôi phục Date từ chuỗi ISO khi đọc dữ liệu form nhập.
 *
 * @param {unknown} value - Giá trị đọc từ JSON
 * @returns {Date | null} Đối tượng Date hoặc null nếu không có dữ liệu
 */
const toDateValue = (value: unknown): Date | null => {
  return value ? new Date(String(value)) : null;
};

/**
 * Lưu dữ liệu form nhập của ADM004 vào sessionStorage.
 * <p>
 * Dùng khi người dùng bấm Confirm để chuyển sang ADM005.
 * Nếu sau đó bấm Cancel từ ADM005, dữ liệu vẫn còn để khôi phục.
 * <p>
 * Dùng sessionStorage để:
 * - Hạn chế dữ liệu trên URL (không mã hóa vào query string)
 * - Tự động xóa khi đóng tab (không lo lưu vĩnh viễn)
 * - Duy trì qua điều hướng (không cần truyền qua props)
 *
 * @param {Adm004InitialFormData} data - Dữ liệu form nhập cần lưu
 * @param {Adm004InputFormDataContext} [context] - Ngữ cảnh lưu theo mode và employeeId
 * @returns {void}
 */
export function saveAdm004InputFormData(
  data: Adm004InitialFormData,
  context?: Adm004InputFormDataContext
): void {
  try {
    const jsonData = JSON.stringify({
      ...data,
      // Chuyển Date sang chuỗi ISO để JSON.stringify hoạt động.
      birthDate: toIsoString(data.birthDate),
      certificationStartDate: toIsoString(data.certificationStartDate),
      certificationEndDate: toIsoString(data.certificationEndDate),
    });
    sessionStorage.setItem(getAdm004InputFormDataKey(context), jsonData);
  } catch (error) {
    console.error('Lỗi lưu dữ liệu form nhập ADM004:', error);
  }
}

/**
 * Khôi phục dữ liệu form nhập của ADM004 từ sessionStorage.
 * <p>
 * Dùng khi người dùng quay lại ADM004 từ ADM005 qua nút Cancel.
 * Nếu không có dữ liệu form nhập sẵn, trả về null để form dùng giá trị rỗng mặc định.
 *
 * @param {Adm004InputFormDataContext} [context] - Ngữ cảnh đọc theo mode và employeeId
 * @returns {Adm004InitialFormData | null} Dữ liệu form nhập nếu có, null nếu không
 */
/**
 * Khôi phục dữ liệu form nhập của ADM004 từ sessionStorage.
 * <p>
 * Dùng khi người dùng quay lại ADM004 từ ADM005 qua nút Cancel.
 * Nếu không có dữ liệu form nhập sẵn, trả về null để form dùng giá trị rỗng mặc định.
 *
 * Bổ sung kiểm tra employeeId (ở chế độ edit) để tránh lấy nhầm dữ liệu nhân viên khác.
 *
 * @param {Adm004InputFormDataContext} [context] - Ngữ cảnh đọc theo mode và employeeId
 * @returns {Adm004InitialFormData | null} Dữ liệu form nhập nếu có, null nếu không
 */
export function loadAdm004InputFormData(
  context?: Adm004InputFormDataContext
): Adm004InitialFormData | null {
  try {
    const jsonData = sessionStorage.getItem(getAdm004InputFormDataKey(context));
    if (!jsonData) {
      return null;
    }

    const parsed = JSON.parse(jsonData) as Record<string, unknown>;

    // Nếu là edit, kiểm tra accountName (employeeId) khớp với context
    if (
      context?.mode === ADM004_MODE.EDIT &&
      context?.employeeId &&
      String(parsed.accountName ?? '') !== context.employeeId
    ) {
      // Không khớp, không trả về dữ liệu cũ
      return null;
    }

    // Chuyển chuỗi ISO trở lại thành Date.
    return {
      accountName: String(parsed.accountName ?? ''),
      departmentId: String(parsed.departmentId ?? ''),
      employeeName: String(parsed.employeeName ?? ''),
      employeeNameKana: String(parsed.employeeNameKana ?? ''),
      birthDate: toDateValue(parsed.birthDate),
      email: String(parsed.email ?? ''),
      telephone: String(parsed.telephone ?? ''),
      password: String(parsed.password ?? ''),
      confirmPassword: String(parsed.confirmPassword ?? ''),
      certificationId: String(parsed.certificationId ?? ''),
      certificationStartDate: toDateValue(parsed.certificationStartDate),
      certificationEndDate: toDateValue(parsed.certificationEndDate),
      score: String(parsed.score ?? ''),
    };
  } catch (error) {
    console.error('Lỗi đọc dữ liệu form nhập ADM004:', error);
    return null;
  }
}

/**
 * Xóa dữ liệu form nhập khỏi sessionStorage.
 * <p>
 * Dùng khi:
 * - Người dùng submit/confirm thành công → xóa dữ liệu form nhập cũ
 * - Người dùng logout → cleanup
 * - Nhập form mới từ đầu (optional, tuỳ UX design)
 *
 * @param {Adm004InputFormDataContext} [context] - Ngữ cảnh xóa theo mode và employeeId
 * @returns {void}
 */
export function clearAdm004InputFormData(context?: Adm004InputFormDataContext): void {
  try {
    sessionStorage.removeItem(getAdm004InputFormDataKey(context));
  } catch (error) {
    console.error('Lỗi xóa dữ liệu form nhập ADM004:', error);
  }
}
