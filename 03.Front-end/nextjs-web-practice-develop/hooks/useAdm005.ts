/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * useAdm005.ts - Hook quản lý màn hình ADM005 (Confirm)
 * @author nathu303
 * @since 1.0
 */

import { useCallback, useEffect, useState } from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import { getDepartments } from '@/lib/api/department';
import { getCertifications } from '@/lib/api/certification';
import { loadAdm004InputFormData } from '@/lib/storage/adm004-input-form-data';
import { Adm004InitialFormData } from '@/hooks/useAdm004';
import { ADM004_MODE } from '@/lib/constants/adm004';
import { Department } from '@/types/department';
import { Certification } from '@/types/certification';

/**
 * Hook React để quản lý logic màn hình xác nhận ADM005.
 * <p>
 * Phạm vi hiện tại:
 * - Đọc dữ liệu form nhập từ ADM004 trong sessionStorage theo mode/add-edit
 * - Tải dữ liệu master để hiển thị tên nhóm/chứng chỉ
 * - Xử lý Cancel để quay lại đúng màn ADM004 theo mode
 * <p>
 * TODO giai đoạn 2:
 * - Thêm xử lý gọi API cho nút OK (thêm/sửa)
 * - Thêm xử lý lỗi nghiệp vụ/hệ thống theo đặc tả
 * - Xóa dữ liệu form nhập sau khi gửi thành công
 *
 * @returns {Object} Trạng thái và handlers cho màn ADM005
 */
export function useAdm005() {
  const router = useRouter();
  const searchParams = useSearchParams();

  // `returnTo` chỉ giữ ngữ cảnh quay về danh sách (ADM002), không phải điều hướng về ADM004.
  const rawReturnTo = searchParams.get('returnTo');
  const returnTo = rawReturnTo && rawReturnTo.startsWith('/employees/adm002') ? rawReturnTo : '/employees/adm002';
  const rawMode = searchParams.get('mode');
  const mode = rawMode === ADM004_MODE.EDIT ? ADM004_MODE.EDIT : ADM004_MODE.ADD;
  const rawEmployeeId = searchParams.get('employeeId');
  const employeeId = rawEmployeeId && /^\d+$/.test(rawEmployeeId) ? rawEmployeeId : undefined;

  const getAdm004Path = useCallback(() => {
    if (mode === ADM004_MODE.EDIT && employeeId) {
      return `/employees/adm004?employeeId=${employeeId}&returnTo=${encodeURIComponent(returnTo)}`;
    }
    return `/employees/adm004?returnTo=${encodeURIComponent(returnTo)}`;
  }, [employeeId, mode, returnTo]);

  const [inputFormData] = useState<Adm004InitialFormData | null>(() => {
    return loadAdm004InputFormData({ mode, employeeId });
  });
  const [departments, setDepartments] = useState<Department[]>([]);
  const [certifications, setCertifications] = useState<Certification[]>([]);

  useEffect(() => {
    // Không có dữ liệu form nhập thì quay lại màn nhập để tránh hiển thị màn xác nhận rỗng.
    if (!inputFormData) {
      router.replace(getAdm004Path());
      return;
    }

    let isMounted = true;

    // Tải danh sách phòng ban và chứng chỉ song song bằng `Promise.all()` để hiệu năng tốt hơn.
    // Màn xác nhận cần hiển thị tên thay vì mã nên phải tải master data trước khi render.
    // Ghi chú: có thể tối ưu bằng cách nạp sẵn dữ liệu từ ADM004 và truyền qua query params.
    const loadMasters = async () => {
      try {
        const [departmentList, certificationList] = await Promise.all([
          getDepartments(),
          getCertifications(),
        ]);

        if (isMounted) {
          setDepartments(departmentList);
          setCertifications(certificationList);
        }
      } catch (error) {
        // Hiện tại: tạm thời chỉ ghi log lỗi và vẫn hiển thị dữ liệu cơ bản.
        // TODO: thống nhất cách xử lý lỗi với catalog lỗi hoặc điều hướng sang màn lỗi hệ thống theo đặc tả.
        console.error('Không thể tải dữ liệu master cho ADM005', error);
      }
    };

    void loadMasters();

    return () => {
      isMounted = false;
    };
  }, [getAdm004Path, inputFormData, router]);

  const departmentName = !inputFormData?.departmentId
    ? ''
    : departments.find((department) => String(department.department_id) === inputFormData.departmentId)?.department_name ?? '';

  const certificationName = !inputFormData?.certificationId
    ? ''
    : certifications.find((certification) => String(certification.certification_id) === inputFormData.certificationId)?.certification_name ?? '';

  /**
   * TODO giai đoạn 2 - gửi dữ liệu nhân viên (thêm/sửa):
    * 1. Gọi API thêm (mode=ADD) hoặc cập nhật (mode=EDIT) nhân viên theo `inputFormData`.
   * 2. Xử lý phản hồi:
    *    - Thành công: gọi `clearAdm004InputFormData()` để xóa sessionStorage rồi chuyển sang ADM006.
   *    - Lỗi nghiệp vụ (validation, trùng lặp): hiển thị thông báo lỗi và ở lại ADM005.
   *    - Lỗi hệ thống (500, mạng): ghi log và hiển thị lỗi hệ thống.
   * 3. Trạng thái loading: vô hiệu hóa nút OK và hiển thị spinner.
   *
   * KIẾN TRÚC: Có thể tách logic sang hook riêng (`useAdm005Submit`) nếu phần gửi dữ liệu phức tạp.
   * Ánh xạ API: cần xác nhận hợp đồng backend cho thông tin phòng ban và chứng chỉ.
   */
  const handleOk = useCallback(() => {
    router.push('/employees/adm006');
  }, [router]);

  /**
   * Nút Cancel luôn quay về ADM004 để người dùng chỉnh lại form trước khi gửi.
   * `returnTo` được giữ lại để ADM004 có thể quay về đúng trạng thái danh sách của ADM002.
   */
  const handleCancel = useCallback(() => {
    router.push(getAdm004Path());
  }, [getAdm004Path, router]);

  return {
    inputFormData,
    departmentName,
    certificationName,
    handleOk,
    handleCancel,
  };
}
