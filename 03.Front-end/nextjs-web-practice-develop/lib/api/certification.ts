/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * certification.ts - Module goi API chung chi
 * @author nathu303
 * @since 1.0
 */

import { apiClient } from '@/lib/api/client';
import { normalizeCertifications } from '@/lib/mappers/certification';
import { Certification, CertificationsApiResponse } from '@/types/certification';

/**
 * Lấy danh sách chứng chỉ từ API backend.
 * <p>
 * Hàm hỗ trợ các định dạng response:
 * - Mảng trực tiếp: [{...}, ...]
 * - Object chứa field data: {code, data: [{...}, ...]}
 * - Object chứa field certifications: {code, certifications: [{...}, ...]}
 *
 * Tất cả đều được chuẩn hóa về cùng một định dạng cho UI.
 *
 * @returns {Promise<Certification[]>} Danh sách chứng chỉ đã chuẩn hóa
 * @throws {Error} Nếu định dạng response không hợp lệ
 */
export async function getCertifications(): Promise<Certification[]> {
  const response = await apiClient.get<CertificationsApiResponse | unknown[]>('/certifications');

  if (Array.isArray(response.data)) {
    return normalizeCertifications(response.data);
  }

  const payload = response.data;
  if (payload && typeof payload === 'object') {
    const wrapped = payload as CertificationsApiResponse;

    if (Array.isArray(wrapped.data)) {
      return normalizeCertifications(wrapped.data);
    }

    if (Array.isArray(wrapped.certifications)) {
      return normalizeCertifications(wrapped.certifications);
    }
  }

  throw new Error('Invalid certifications response format.');
}
