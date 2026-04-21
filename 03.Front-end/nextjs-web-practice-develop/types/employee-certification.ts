// types/employee-certification.ts
// Định nghĩa kiểu dữ liệu cho liên kết giữa nhân viên và chứng chỉ.

// Kiểu quan hệ nhân viên - chứng chỉ.
export interface EmployeeCertification {
  employee_certification_id: number;
  employee_id: number;
  certification_id: number;
  start_date: string; // Định dạng ngày
  end_date: string; // Định dạng ngày
  score: number; // Điểm số
}
