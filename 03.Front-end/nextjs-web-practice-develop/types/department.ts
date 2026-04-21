// types/department.ts
// Định nghĩa kiểu dữ liệu cho domain phòng ban.

// Kiểu phòng ban dùng trong UI và dữ liệu đã chuẩn hóa.
export interface Department {
  department_id: number;
  department_name: string;
}

// Kiểu phản hồi API phòng ban, hỗ trợ nhiều cấu trúc backend.
export interface DepartmentsApiResponse {
  code?: number;
  data?: unknown;
  departments?: unknown;
}
