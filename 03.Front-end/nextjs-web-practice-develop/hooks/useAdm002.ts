/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * useAdm002.ts - Hook quản lý màn hình ADM002
 * @author nathu303
 * @since 1.0
 */

import { useCallback, useEffect, useMemo, useState } from 'react';
import {
  EmployeeListItem,
  EmployeeListQueryParams,
  SortOrder,
} from '@/types/employee';
import { Department } from '@/types/department';
import { getEmployees } from '@/lib/api/employee';
import { getDepartments } from '@/lib/api/department';
import { getEmployeeListErrorMessage } from '@/lib/errors/employee-list';
import { resolveErrorMessage } from '@/lib/errors/error-catalog';
import { EMPLOYEE_LIST_EMPTY_MESSAGE } from '@/lib/messages/employee-list';

const MAX_EMPLOYEE_NAME_LENGTH = 125;

/**
 * Trạng thái sắp xếp cho danh sách nhân viên.
 * Xác định hướng sắp xếp (ASC/DESC) cho từng cột:
 * - ord_employee_name: Sắp xếp theo tên nhân viên
 * - ord_certification_level: Sắp xếp theo trình độ chứng chỉ
 * - ord_end_date: Sắp xếp theo ngày hết hạn chứng chỉ
 */
export type Adm002SortState = {
  ord_employee_name?: SortOrder;
  ord_certification_level?: SortOrder;
  ord_end_date?: SortOrder;
};

/**
 * Trạng thái bộ lọc cho danh sách nhân viên.
 * Chứa các tiêu chí lọc của người dùng:
 * - name: Tên nhân viên (LIKE search)
 * - deptId: ID phòng ban (exact match)
 */
export type Adm002FiltersState = {
  name: string;
  deptId: string;
};

/**
 * Trạng thái phân trang cho danh sách nhân viên.
 * Quản lý offset, limit và tổng số bản ghi.
 */
type PagingState = {
  offset: number;
  limit: number;
  totalRecords: number;
};

/**
 * Tùy chọn khởi tạo cho hook useAdm002.
 */
type UseAdm002Options = {
  defaultLimit?: number;
  /** Giá trị khởi tạo từ URL/query để restore state của màn list. */
  initialFilters?: Adm002FiltersState;
  initialSort?: Adm002SortState;
  initialOffset?: number;
};

/**
 * Hook React để quản lý danh sách nhân viên.
 * <p>
 * Hook này tập trung toàn bộ logic liên quan đến:
 * - Lọc nhân viên theo tên và phòng ban
 * - Sắp xếp theo tên, trình độ tiếng Nhật, ngày hết hạn
 * - Phân trang với offset/limit
 * - Quản lý trạng thái loading và error message
 * - Tải danh sách phòng ban từ API
 * 
 * @param {UseAdm002Options} options - Các tùy chọn khởi tạo hook
 * @param {number} [options.defaultLimit=20] - Số bản ghi mặc định mỗi trang
 * @returns {Object} Đối tượng chứa:
 *   - filters: Trạng thái bộ lọc hiện tại (chưa áp dụng)
 *   - setFilters: Hàm cập nhật bộ lọc
 *   - departments: Danh sách phòng ban từ API
 *   - employees: Danh sách nhân viên hiện tại
 *   - loading: Trạng thái loading
 *   - errorMessage: Thông báo lỗi nếu có
 *   - sort: Trạng thái sắp xếp hiện tại
 *   - handleSearch: Hàm áp dụng bộ lọc (reset trang về 1)
 *   - handleSort: Hàm thay đổi hướng sắp xếp (ASC <-> DESC)
 *   - paging: Thông tin phân trang (offset, limit, totalRecords)
 *   - totalPages: Tổng số trang tính toán từ totalRecords/limit
 *   - currentPage: Số trang hiện tại tính toán từ offset
 *   - canGoPrevious: Kiểm tra có thể quay lại trang trước hay không
 *   - canGoNext: Kiểm tra có thể đi tới trang sau hay không
 *   - handlePreviousPage: Hàm quay lại trang trước
 *   - handleNextPage: Hàm đi tới trang sau
 *   - handlePageChange: Hàm nhảy đến trang cụ thể
 *
 * @example
 * const employeeList = useAdm002({ defaultLimit: 10 });
 * employeeList.handleSearch(); // Áp dụng bộ lọc
 * employeeList.handleSort('ord_employee_name'); // Thay đổi sắp xếp theo tên
 * employeeList.handleNextPage(); // Chuyển tới trang tiếp theo
 */
export function useAdm002(options: UseAdm002Options = {}) {
  const defaultLimit = options.defaultLimit ?? 20;
  // Các giá trị initial được dùng khi quay lại ADM002 từ màn khác.
  // Lưu ý: useState chỉ sống trong vòng đời component; reload sẽ mount lại từ initial*.
  const initialFilters = options.initialFilters ?? {
    name: '',
    deptId: '',
  };
  const initialSort = options.initialSort ?? {
    ord_employee_name: 'ASC' as SortOrder,
  };
  const initialOffset = Number.isFinite(options.initialOffset)
    ? Math.max(0, Math.floor(options.initialOffset as number))
    : 0;

  const [filters, setFilters] = useState<Adm002FiltersState>(initialFilters);
  // appliedFilters là bộ lọc đã bấm 検索 (dùng để gọi API), tách khỏi filters đang nhập.
  const [appliedFilters, setAppliedFilters] = useState<Adm002FiltersState>(initialFilters);
  const [sort, setSort] = useState<Adm002SortState>(initialSort);
  const [paging, setPaging] = useState<PagingState>({
    offset: initialOffset,
    limit: defaultLimit,
    totalRecords: 0,
  });
  const [employees, setEmployees] = useState<EmployeeListItem[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [loading, setLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const [nameValidationMessage, setNameValidationMessage] = useState('');
  const [hasFetchedEmployeeList, setHasFetchedEmployeeList] = useState(false);
  const emptyMessage = hasFetchedEmployeeList && paging.totalRecords === 0 && !loading && !errorMessage
    ? EMPLOYEE_LIST_EMPTY_MESSAGE
    : '';

  /**
   * Tính tổng số trang dựa trên tổng bản ghi và kích thước trang.
   * <p>
   * Quy ước: nếu chưa có dữ liệu (totalRecords = 0) vẫn hiển thị 1 trang.
   *
   * @returns {number} Tổng số trang
   */
  const totalPages = useMemo(() => {
    if (paging.totalRecords === 0) {
      return 1;
    }

    return Math.ceil(paging.totalRecords / paging.limit);
  }, [paging.limit, paging.totalRecords]);

  /**
   * Tính số trang hiện tại từ offset/limit.
   *
   * @returns {number} Số trang hiện tại (bắt đầu từ 1)
   */
  const currentPage = useMemo(() => Math.floor(paging.offset / paging.limit) + 1, [paging.limit, paging.offset]);

  const canGoPrevious = paging.offset > 0;
  const canGoNext = paging.offset + paging.limit < paging.totalRecords;

  /**
   * Cập nhật bộ lọc tên nhân viên khi người dùng nhập.
   * <p>
   * Rule nghiệp vụ:
   * - Tối đa 125 ký tự
   * - Nếu vượt quá giới hạn, tự cắt chuỗi và hiển thị thông báo ER006
   *
   * @param {string} name - Giá trị tên người dùng vừa nhập
   * @returns {void}
   */
  const handleNameFilterChange = useCallback((name: string) => {
    if (name.length > MAX_EMPLOYEE_NAME_LENGTH) {
      setFilters((prev) => ({ ...prev, name: name.slice(0, MAX_EMPLOYEE_NAME_LENGTH) }));
      setNameValidationMessage(resolveErrorMessage('ER006', 'ja', ['氏名', String(MAX_EMPLOYEE_NAME_LENGTH)]));
      return;
    }

    setFilters((prev) => ({ ...prev, name }));
    setNameValidationMessage('');
  }, []);

  /**
   * Chuyển trạng thái hiện tại của màn hình thành query params cho API /employees.
   * <p>
   * Hàm sẽ:
   * - Luôn gửi offset/limit
   * - Chỉ gửi employee_name khi tên có giá trị sau khi trim
   * - Chỉ gửi department_id khi deptId chuyển thành số hợp lệ
   * - Đính kèm các tham số ord_* nếu đang có sắp xếp
   *
   * @returns {EmployeeListQueryParams} Query params đúng chuẩn backend
   */
  const toQueryParams = useCallback((): EmployeeListQueryParams => {
    const params: EmployeeListQueryParams = {
      offset: paging.offset,
      limit: paging.limit,
    };

    if (appliedFilters.name.trim()) {
      params.employee_name = appliedFilters.name.trim();
    }

    if (appliedFilters.deptId.trim()) {
      const deptId = Number(appliedFilters.deptId);
      if (!Number.isNaN(deptId)) {
        params.department_id = deptId;
      }
    }

    if (sort.ord_employee_name) {
      params.ord_employee_name = sort.ord_employee_name;
    }

    if (sort.ord_certification_level) {
      params.ord_certification_level = sort.ord_certification_level;
    }

    if (sort.ord_end_date) {
      params.ord_end_date = sort.ord_end_date;
    }

    return params;
  }, [
    appliedFilters.deptId,
    appliedFilters.name,
    paging.limit,
    paging.offset,
    sort.ord_certification_level,
    sort.ord_employee_name,
    sort.ord_end_date,
  ]);

  /**
   * Tải danh sách nhân viên theo trạng thái lọc/sắp xếp/phân trang hiện tại.
   * <p>
   * Luồng xử lý:
   * - Bật loading và xóa lỗi cũ
   * - Gọi API lấy dữ liệu
   * - Thành công: cập nhật danh sách và totalRecords
   * - Thất bại: xóa danh sách và hiển thị thông báo lỗi phù hợp
   * - Cuối cùng: tắt loading
   *
   * @returns {Promise<void>}
   */
  const fetchEmployeeList = useCallback(async () => {
    setLoading(true);
    setErrorMessage('');
    setHasFetchedEmployeeList(false);

    try {
      const response = await getEmployees(toQueryParams());
      setEmployees(response.employees);
      setPaging((prev) => ({
        ...prev,
        totalRecords: response.totalRecords,
      }));
    } catch (error) {
      setEmployees([]);
      setErrorMessage(getEmployeeListErrorMessage(error));
    } finally {
      setHasFetchedEmployeeList(true);
      setLoading(false);
    }
  }, [toQueryParams]);

  /**
   * Effect tự động tải lại danh sách khi các phụ thuộc của query thay đổi.
   *
   * @returns {void}
   */
  useEffect(() => {
    void fetchEmployeeList();
  }, [fetchEmployeeList]);

  /**
   * Effect tải danh sách phòng ban 1 lần khi hook mount.
   * <p>
   * Dùng cờ isMounted để tránh setState sau khi component đã unmount.
   *
   * @returns {() => void} Hàm cleanup đánh dấu unmount
   */
  useEffect(() => {
    let isMounted = true;

    const fetchDepartmentList = async () => {
      try {
        const data = await getDepartments();
        if (isMounted) {
          setDepartments(data);
        }
      } catch (error) {
        console.error('Không thể tải danh sách phòng ban', error);
        if (isMounted) {
          setDepartments([]);
        }
      }
    };

    void fetchDepartmentList();

    return () => {
      isMounted = false;
    };
  }, []);

  /**
   * Áp dụng bộ lọc đang nhập và reset danh sách về trang đầu tiên.
   * <p>
   * filters là trạng thái đang nhập, appliedFilters là trạng thái đã submit để gọi API.
   *
   * @returns {void}
   */
  const handleSearch = () => {
    setPaging((prev) => ({
      ...prev,
      offset: 0,
    }));
    setAppliedFilters(filters);
  };

  /**
   * Đảo chiều sắp xếp của cột được chọn và reset về trang đầu.
   *
   * @param {keyof Adm002SortState} key - Tên cột cần đổi hướng sắp xếp
   * @returns {void}
   */
  const handleSort = (key: keyof Adm002SortState) => {
    setPaging((prev) => ({
      ...prev,
      offset: 0,
    }));

    setSort((prev) => {
      const current = prev[key];
      const next = current === 'DESC' ? 'ASC' : 'DESC';
      return {
        ...prev,
        [key]: next,
      };
    });
  };

  /**
   * Chuyển về trang trước đó.
   * <p>
   * Đảm bảo offset không nhỏ hơn 0.
   *
   * @returns {void}
   */
  const handlePreviousPage = () => {
    setPaging((prev) => ({
      ...prev,
      offset: Math.max(prev.offset - prev.limit, 0),
    }));
  };

  /**
   * Chuyển sang trang kế tiếp.
   *
   * @returns {void}
   */
  const handleNextPage = () => {
    setPaging((prev) => ({
      ...prev,
      offset: prev.offset + prev.limit,
    }));
  };

  /**
   * Nhảy tới một trang cụ thể theo số trang.
   *
   * @param {number} pageNum - Số trang mục tiêu (bắt đầu từ 1)
   * @returns {void}
   */
  const handlePageChange = (pageNum: number) => {
    setPaging((prev) => ({
      ...prev,
      offset: (pageNum - 1) * prev.limit,
    }));
  };

  return {
    filters,
    appliedFilters,
    setFilters,
    handleNameFilterChange,
    nameValidationMessage,
    departments,
    employees,
    loading,
    errorMessage,
    emptyMessage,
    sort,
    handleSearch,
    handleSort,
    paging,
    totalPages,
    currentPage,
    canGoPrevious,
    canGoNext,
    handlePreviousPage,
    handleNextPage,
    handlePageChange,
  };
}

