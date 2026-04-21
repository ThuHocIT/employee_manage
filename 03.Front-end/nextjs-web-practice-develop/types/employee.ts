// types/employee.ts
// Định nghĩa kiểu dữ liệu cho ADM002 và các API nhân viên.
import { HttpStatusCode } from 'axios';

// Cấu trúc dữ liệu theo backend/database.
export interface EmployeeDB {
  employee_id: number;
  department_id: number;
  employee_name: string; // Bắt buộc
  employee_name_kana?: string;
  employee_birth_date?: string; // Định dạng ngày
  employee_email: string; // Bắt buộc
  employee_telephone?: string;
  employee_login_id: string; // Bắt buộc, liên kết tài khoản đăng nhập
  employee_login_password?: string; // Frontend không quản lý trực tiếp
}

// Cấu trúc dữ liệu hiển thị trên giao diện.
export interface Employee {
  id: string; // Ánh xạ từ employee_id
  name: string; // Ánh xạ từ employee_name
  nameKana?: string; // Ánh xạ từ employee_name_kana
  dateOfBirth?: string; // Ánh xạ từ employee_birth_date
  group?: string; // Suy ra từ department_id
  email: string; // Ánh xạ từ employee_email
  phone?: string; // Ánh xạ từ employee_telephone
  japaneseProficiency?: string; // Suy ra từ thông tin chứng chỉ
  expirationDate?: string; // Suy ra từ employees_certifications.end_date
  score?: number; // Suy ra từ employees_certifications.score
}

// Kiểu request/response cho API.
export interface EmployeeCreateRequest {
  employee_name: string; // Bắt buộc
  department_id: number; // Bắt buộc
  employee_email: string; // Bắt buộc
  employee_name_kana?: string;
  employee_birth_date?: string; // Định dạng ngày
  employee_telephone?: string;
  employee_login_id: string; // Bắt buộc
  // employee_login_password không truyền trong request này.
}

export interface EmployeeUpdateRequest {
  employee_id: number; // Bắt buộc cho PUT /employee (ID đặt trong body)
  employee_name: string; // Bắt buộc
  department_id: number; // Bắt buộc
  employee_email: string; // Bắt buộc
  employee_name_kana?: string;
  employee_birth_date?: string;
  employee_telephone?: string;
  employee_login_id: string; // Bắt buộc
}

export interface EmployeeListResponse {
  employees: Employee[]; // Dữ liệu hiển thị trên frontend
  total: number;
  page: number;
  limit: number;
  totalPages: number;
}

export interface EmployeeSearchParams {
  name?: string; // Tìm theo employee_name
  group?: string; // Lọc theo department_id
  page?: number;
  limit?: number;
}

export type SortOrder = 'ASC' | 'DESC';

export interface EmployeeListItem {
  employeeId: number;
  employeeName: string;
  employeeBirthDate?: string;
  departmentName: string;
  employeeEmail: string;
  employeeTelephone?: string;
  certificationName?: string;
  endDate?: string;
  score?: number;
}

export interface EmployeeListQueryParams {
  employee_name?: string;
  department_id?: number;
  offset: number;
  limit: number;
  ord_employee_name?: SortOrder;
  ord_certification_level?: SortOrder;
  ord_end_date?: SortOrder;
}

export interface BackendMessage {
  code: string;
  params?: string[];
}

export interface EmployeeListSuccessResponse {
  code: HttpStatusCode.Ok;
  totalRecords: number;
  employees: EmployeeListItem[];
}

export interface EmployeeListErrorResponse {
  code: number;
  message: BackendMessage;
}

