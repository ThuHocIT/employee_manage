'use client';

/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * page.tsx - Màn hình ADM005 (xác nhận cho chế độ thêm/sửa)
 * @author nathu303
 * @since 1.0
 *
 * Phạm vi hiện tại:
 * - Hiển thị dữ liệu form nhập từ ADM004 theo ngữ cảnh mode/add-edit trong query.
 * - Xử lý Cancel để quay lại đúng màn ADM004 add hoặc ADM004 edit theo mode.
 * - Tách phần giao diện sang `EmployeeConfirmDisplay` để dễ tái sử dụng và dễ kiểm thử.
 * - Logic màn hình được xử lý qua hook `useAdm005`.
 *
 * TODO giai đoạn 2:
 * - Xử lý nút OK: gọi API thêm (mode thêm) hoặc cập nhật (mode sửa), hiển thị lỗi nghiệp vụ.
 * - Điều hướng sang ADM006 khi gửi thành công.
 * - Xóa dữ liệu form nhập sau khi gửi thành công để tránh dữ liệu cũ.
 */

import { EmployeeConfirmDisplay } from '@/components/employees/EmployeeConfirmDisplay';
import { useAuth } from '@/hooks/useAuth';
import { useAdm005 } from '@/hooks/useAdm005';

export default function EmployeeConfirmPage() {
  // Kiểm tra trạng thái xác thực: nếu token thiếu/không hợp lệ thì middleware sẽ chuyển sang /login.
  useAuth();
  const {
    inputFormData,
    departmentName,
    certificationName,
    handleOk,
    handleCancel,
  } = useAdm005();

  // Kiểm tra an toàn: nếu không có dữ liệu form nhập (người dùng vào trực tiếp hoặc session hết hạn),
  // hook `useAdm005` sẽ chuyển về đúng màn ADM004 theo ngữ cảnh mode.
  if (!inputFormData) {
    return null;
  }

  return (
    <EmployeeConfirmDisplay
      inputFormData={inputFormData}
      departmentName={departmentName}
      certificationName={certificationName}
      onOk={handleOk}
      onCancel={handleCancel}
    />
  );
}

