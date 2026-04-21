// types/certification.ts
// Định nghĩa kiểu dữ liệu cho domain chứng chỉ.

// Kiểu chứng chỉ dùng trong UI và dữ liệu đã chuẩn hóa.
export interface Certification {
  certification_id: number;
  certification_name: string;
  // Có thể không xuất hiện trong response theo thiết kế API GET /certifications.
  certification_level?: number;
}

// Kiểu phản hồi API chứng chỉ, hỗ trợ nhiều cấu trúc backend.
export interface CertificationsApiResponse {
  code?: number;
  data?: unknown;
  certifications?: unknown;
}
