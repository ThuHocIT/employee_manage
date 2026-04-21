/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * useAdm004.ts - Hook quản lý màn hình ADM004 (chế độ thêm/sửa)
 * @author nathu303
 * @since 1.0
 */

import { useCallback, useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { getDepartments } from '@/lib/api/department';
import { getCertifications } from '@/lib/api/certification';
import { Department } from '@/types/department';
import { Certification } from '@/types/certification';
import { Employee } from '@/types/employee';
import { getEmployeeById } from '@/lib/api/employee';
import { saveAdm004InputFormData, loadAdm004InputFormData, clearAdm004InputFormData } from '@/lib/storage/adm004-input-form-data';
import { ADM004_MODE, type Adm004Mode } from '@/lib/constants/adm004';

export { ADM004_MODE };
export type { Adm004Mode };

/**
 * Dữ liệu khởi tạo form cho ADM004.
 * Chứa giá trị mặc định cho toàn bộ field của form nhập.
 */
export type Adm004InitialFormData = {
  accountName: string;
  departmentId: string;
  employeeName: string;
  employeeNameKana: string;
  birthDate: Date | null;
  email: string;
  telephone: string;
  password: string;
  confirmPassword: string;
  certificationId: string;
  certificationStartDate: Date | null;
  certificationEndDate: Date | null;
  score: string;
};

const EMPTY_ADM004_FORM_DATA: Adm004InitialFormData = {
  accountName: '',
  departmentId: '',
  employeeName: '',
  employeeNameKana: '',
  birthDate: null,
  email: '',
  telephone: '',
  password: '',
  confirmPassword: '',
  certificationId: '',
  certificationStartDate: null,
  certificationEndDate: null,
  score: '',
};

type UseAdm004Options = {
  /** Chế độ hoạt động: ADD hoặc EDIT. */
  mode: Adm004Mode;
  /** URL quay về từ màn danh sách (ADM002) hoặc chi tiết (ADM003 ở chế độ edit). */
  returnTo: string;
  /** ID nhân viên trong chế độ sửa. */
  employeeId?: string;
};

/**
 * Hook React để quản lý logic frontend cho ADM004 ở chế độ thêm/sửa.
 * <p>
 * Hook này tập trung các xử lý chính của form nhập/chỉnh sửa nhân viên:
 * - Tải danh sách phòng ban và chứng chỉ để gắn vào dropdown
 * - Khởi tạo dữ liệu theo pipeline ưu tiên: dữ liệu quay lại từ ADM005 -> API chi tiết (edit) -> giá trị rỗng (add)
 * - Khôi phục dữ liệu form nhập nếu người dùng quay lại từ ADM005 (nút Cancel)
 * - Điều hướng nút xác nhận và nút quay lại theo đúng luồng ADM004
 *
 * @param {UseAdm004Options} options - Tùy chọn khởi tạo hook
 * @param {Adm004Mode} options.mode - Chế độ hoạt động của màn hình
 * @param {string} options.returnTo - URL quay về
 * @param {string} [options.employeeId] - ID nhân viên khi ở chế độ sửa
 * @returns {Object} Trạng thái và handlers cho màn hình ADM004
 */
export function useAdm004(options: UseAdm004Options) {
  const router = useRouter();
  const mode = options.mode;

  const [departments, setDepartments] = useState<Department[]>([]);
  const [certifications, setCertifications] = useState<Certification[]>([]);
  const [loadingDepartments, setLoadingDepartments] = useState(false);
  const [loadingCertifications, setLoadingCertifications] = useState(false);
  const [departmentErrorMessage, setDepartmentErrorMessage] = useState('');
  const [certificationErrorMessage, setCertificationErrorMessage] = useState('');
  const [loadingInitialFormData, setLoadingInitialFormData] = useState(true);

  /**
   * Đọc và clear session data ngay khi khởi tạo hook (chỉ chạy 1 lần).
   * Dùng useState initializer để tránh bị React Strict Mode chạy lại useEffect 2 lần
   * (lần 1 clear session → lần 2 không còn data).
   */
  const [restoredSessionData] = useState<Adm004InitialFormData | null>(() => {
    const storageContext = { mode, employeeId: options.employeeId };
    const data = loadAdm004InputFormData(storageContext);
    if (!data) {
      return null;
    }
    // Nếu là edit, kiểm tra employeeId khớp với context hiện tại
    if (
      mode === ADM004_MODE.EDIT &&
      options.employeeId &&
      data.accountName !== options.employeeId
    ) {
      return null;
    }
    // Load xong → clear session ngay
    clearAdm004InputFormData(storageContext);
    return data;
  });

  const [initialFormData, setInitialFormData] = useState<Adm004InitialFormData>(
    restoredSessionData ?? EMPTY_ADM004_FORM_DATA
  );

  const mapEmployeeToInitialFormData = useCallback((employee: Partial<Employee>): Adm004InitialFormData => {
    return {
      ...EMPTY_ADM004_FORM_DATA,
      accountName: employee.id ?? '',
      // TODO: Chốt hợp đồng API để map chính xác departmentId/certification ở giai đoạn tiếp theo.
      departmentId: '',
      employeeName: employee.name ?? '',
      employeeNameKana: employee.nameKana ?? '',
      birthDate: employee.dateOfBirth ? new Date(employee.dateOfBirth) : null,
      email: employee.email ?? '',
      telephone: employee.phone ?? '',
      password: '',
      confirmPassword: '',
      certificationId: '',
      certificationStartDate: null,
      certificationEndDate: null,
      score: employee.score != null ? String(employee.score) : '',
    };
  }, []);

  useEffect(() => {
    let isMounted = true;

    /**
     * Khởi tạo dữ liệu form ADM004:
     * - Nếu có data từ session (back từ ADM005) → dùng luôn, không cần gọi API
     * - Nếu mode Edit → gọi API lấy chi tiết nhân viên
     * - Nếu mode Add → form rỗng (đã set sẵn ở initialFormData)
     */
    const resolveInitialData = async () => {
      // --- Trường hợp 1: Đã có data từ session (back từ ADM005) ---
      if (restoredSessionData) {
        setLoadingInitialFormData(false);
        return;
      }

      // --- Trường hợp 2: Từ ADM003 sang (Edit) ---
      if (mode === ADM004_MODE.EDIT) {
        if (!options.employeeId) {
          router.replace('/system_error');
          return;
        }
        try {
          const employeeDetail = await getEmployeeById(options.employeeId);
          if (isMounted) {
            setInitialFormData(mapEmployeeToInitialFormData(employeeDetail));
            setLoadingInitialFormData(false);
          }
        } catch (error) {
          console.error('Không thể tải chi tiết nhân viên cho ADM004 (edit mode)', error);
          router.replace('/system_error');
        }
        return;
      }

      // --- Trường hợp 3: Từ ADM002 sang (Add) ---
      if (isMounted) {
        setLoadingInitialFormData(false);
      }
    };

    /** Tải danh sách phòng ban cho dropdown nhóm. */
    const fetchDepartmentList = async () => {
      setLoadingDepartments(true);
      setDepartmentErrorMessage('');

      try {
        const data = await getDepartments();

        if (isMounted) {
          setDepartments(data);
        }
      } catch (error) {
        console.error('Không thể tải danh sách phòng ban', error);

        if (isMounted) {
          setDepartments([]);
          setDepartmentErrorMessage('グループ一覧の取得に失敗しました。');
        }
      } finally {
        if (isMounted) {
          setLoadingDepartments(false);
        }
      }
    };

    /** Tải danh sách chứng chỉ cho dropdown năng lực tiếng Nhật. */
    const fetchCertificationList = async () => {
      setLoadingCertifications(true);
      setCertificationErrorMessage('');

      try {
        const data = await getCertifications();

        if (isMounted) {
          setCertifications(data);
        }
      } catch (error) {
        console.error('Không thể tải danh sách chứng chỉ', error);

        if (isMounted) {
          setCertifications([]);
          setCertificationErrorMessage('資格一覧の取得に失敗しました。');
        }
      } finally {
        if (isMounted) {
          setLoadingCertifications(false);
        }
      }
    };

    void resolveInitialData();
    void fetchDepartmentList();
    void fetchCertificationList();

    return () => {
      isMounted = false;
    };
  }, [restoredSessionData, mapEmployeeToInitialFormData, mode, options.employeeId, router]);

  /**
    * Lưu dữ liệu form nhập vào sessionStorage.
   * <p>
   * Dùng khi người dùng bấm Confirm để điều hướng tới ADM005.
   * Nếu người dùng bấm Cancel từ ADM005, dữ liệu sẽ được khôi phục.
   *
   * @param {Adm004InitialFormData} formData - Dữ liệu form từ RHF
   * @returns {void}
   */
  const saveInputFormData = useCallback((formData: Adm004InitialFormData): void => {
    saveAdm004InputFormData(formData, {
      mode,
      employeeId: options.employeeId,
    });
  }, [mode, options.employeeId]);

  /**
   * Xóa dữ liệu form nhập khỏi sessionStorage.
   * <p>
   * Dùng khi form gửi thành công lên backend.
   * Tránh lần mở lại ADM004 sau đó vẫn còn dữ liệu cũ.
   *
   * @returns {void}
   */
  const clearInputFormData = useCallback((): void => {
    clearAdm004InputFormData({
      mode,
      employeeId: options.employeeId,
    });
  }, [mode, options.employeeId]);

  /**
  * Chuyển sang ADM005 sau khi người dùng xác nhận dữ liệu ở ADM004.
   * <p>
  * Dữ liệu form đã được lưu ở component form trước khi gọi handler này.
   * <p>
   * Đồng thời truyền `returnTo` để ADM005 giữ được ngữ cảnh khi quay về ADM004
   * và khi ADM004 quay tiếp về ADM002 vẫn đúng bộ lọc/tìm kiếm/trang trước đó.
   *
   * @returns {void}
   */
  const handleConfirm = useCallback(() => {
    const params = new URLSearchParams({
      returnTo: options.returnTo,
      mode,
    });

    if (mode === ADM004_MODE.EDIT && options.employeeId) {
      params.set('employeeId', options.employeeId);
    }

    router.push(`/employees/adm005?${params.toString()}`);
  }, [mode, options.employeeId, options.returnTo, router]);

  /**
  * Quay lại màn hình trước đó theo `returnTo`.
   * <p>
   * `returnTo` được giữ từ query string của ADM002 để không làm mất ngữ cảnh danh sách.
   *
   * @returns {void}
   */
  const handleBack = useCallback(() => {
    router.push(options.returnTo);
  }, [options.returnTo, router]);

  return {
    /** Chế độ hoạt động hiện tại của màn hình. */
    mode,
    /** Trạng thái đang khởi tạo dữ liệu ban đầu của form. */
    loadingInitialFormData,
    /** Default values của form dùng cho React Hook Form. */
    initialFormData,
    /** Danh sách phòng ban lấy từ API. */
    departments,
    /** Danh sách chứng chỉ lấy từ API. */
    certifications,
    /** Trạng thái loading của danh sách phòng ban. */
    loadingDepartments,
    /** Trạng thái loading của danh sách chứng chỉ. */
    loadingCertifications,
    /** Thông báo lỗi khi tải phòng ban thất bại. */
    departmentErrorMessage,
    /** Thông báo lỗi khi tải chứng chỉ thất bại. */
    certificationErrorMessage,
    /** Lưu dữ liệu form nhập của form để khôi phục khi quay lại từ ADM005. */
    saveInputFormData,
    /** Xóa dữ liệu form nhập khi không còn cần dùng nữa. */
    clearInputFormData,
    /** Điều hướng sang màn confirm. */
    handleConfirm,
    /** Điều hướng quay lại màn trước. */
    handleBack,
  };
}
