import { Certification } from '@/types/certification';

/**
 * Chuẩn hóa dữ liệu chứng chỉ từ các định dạng API khác nhau.
 * <p>
 * Hàm hỗ trợ nhiều tên field từ backend (camelCase/snake_case)
 * và cho phép thiếu certification_level để tương thích với response tối giản.
 *
 * @param {unknown} payload - Dữ liệu từ API cần chuẩn hóa
 * @returns {Certification[]} Mảng chứng chỉ theo định dạng
 *          {certification_id, certification_name, certification_level?}
 */
export function normalizeCertifications(payload: unknown): Certification[] {
  if (!Array.isArray(payload)) {
    return [];
  }

  return payload
    .map((item): Certification | null => {
      if (!item || typeof item !== 'object') {
        return null;
      }

      const entry = item as Record<string, unknown>;
      const id = Number(entry.id ?? entry.certification_id ?? entry.certificationId);
      const nameValue = entry.name ?? entry.certification_name ?? entry.certificationName;
      const rawLevel = entry.level ?? entry.certification_level ?? entry.certificationLevel;
      const level = rawLevel === undefined || rawLevel === null ? undefined : Number(rawLevel);
      const name = typeof nameValue === 'string' ? nameValue : '';

      if (Number.isNaN(id) || !name || (level !== undefined && Number.isNaN(level))) {
        return null;
      }

      return {
        certification_id: id,
        certification_name: name,
        ...(level !== undefined ? { certification_level: level } : {}),
      };
    })
    .filter((certification): certification is Certification => certification !== null);
}
