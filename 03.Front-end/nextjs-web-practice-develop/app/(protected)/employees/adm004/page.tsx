'use client';

/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * page.tsx - Màn hình ADM004 (Thêm mới & Sửa nhân viên)
 * @author nathu303
 * @since 1.0
 */

import { EmployeeInputForm } from '@/components/employees/EmployeeInputForm';
import { useAdm004 } from '@/hooks/useAdm004';
import { ADM004_MODE } from '@/lib/constants/adm004';
import { useAuth } from '@/hooks/useAuth';
import { useSearchParams, useRouter } from 'next/navigation';
import { useEffect } from 'react';

export default function EmployeeFormPage() {
  useAuth();
  const router = useRouter();
  const searchParams = useSearchParams();
  
  // Xác định employeeId từ URL parameters
  const rawEmployeeId = searchParams.get('employeeId');
  const isValidEmployeeId = rawEmployeeId ? /^\d+$/.test(rawEmployeeId) : false;
  const normalizedEmployeeId = isValidEmployeeId ? rawEmployeeId! : undefined;

  // Xác định Mode (Nếu có employeeId hợp lệ thì là EDIT, ngược lại là ADD)
  // Nếu có rawEmployeeId nhưng không hợp lệ -> lỗi hệ thống
  const mode = normalizedEmployeeId ? ADM004_MODE.EDIT : ADM004_MODE.ADD;

  useEffect(() => {
    // Nếu truyền employeeId nhưng sai định dạng (vd: chữ cái) -> redirect lỗi
    if (rawEmployeeId && !isValidEmployeeId) {
      router.replace('/system_error');
    }
  }, [rawEmployeeId, isValidEmployeeId, router]);

  const rawReturnTo = searchParams.get('returnTo');
  // Bảo mật: kiểm tra `returnTo` để tránh tấn công open redirect.
  const returnTo = rawReturnTo && rawReturnTo.startsWith('/employees/adm002') ? rawReturnTo : '/employees/adm002';

  // Khởi tạo state và các handler của form
  const {
    initialFormData,
    departments,
    certifications,
    loadingDepartments,
    loadingCertifications,
    loadingInitialFormData,
    departmentErrorMessage,
    certificationErrorMessage,
    saveInputFormData,
    handleConfirm,
    handleBack,
  } = useAdm004({
    mode,
    returnTo,
    employeeId: normalizedEmployeeId,
  });

  // Nếu truyền ID nhưng sai định dạng, chặn render
  if (rawEmployeeId && !isValidEmployeeId) {
    return null;
  }

  // Tạm dừng render form (trả về null) cho đến khi dữ liệu khởi tạo đã tải xong.
  // Điều này ngăn việc React Hook Form khởi tạo nhầm với dữ liệu rỗng ban đầu.
  if (loadingInitialFormData) {
    return null;
  }

  return (
    // `initialData` được truyền vào để RHF có thể khôi phục dữ liệu form nhập.
    <EmployeeInputForm
      initialData={initialFormData}
      departments={departments}
      certifications={certifications}
      loadingDepartments={loadingDepartments}
      loadingCertifications={loadingCertifications}
      departmentErrorMessage={departmentErrorMessage}
      certificationErrorMessage={certificationErrorMessage}
      onSaveInputFormData={saveInputFormData}
      onConfirm={handleConfirm}
      onBack={handleBack}
    />
  );
}
