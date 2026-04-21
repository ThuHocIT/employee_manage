/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * EmployeeTable.tsx - Component bảng nhân viên
 * @author nathu303
 * @since 1.0
 */

import Link from 'next/link';
import { Fragment } from 'react';
import { EmployeeListItem, SortOrder } from '@/types/employee';
import { generatePaginationPages } from '@/lib/pagination';

/**
 * Trạng thái sắp xếp của bảng nhân viên.
 * Xác định hướng sắp xếp ASC/DESC cho các cột:
 * - ord_employee_name: Sắp xếp theo tên
 * - ord_certification_level: Sắp xếp theo trình độ chứng chỉ
 * - ord_end_date: Sắp xếp theo ngày hết hạn
 */
type SortState = {
  ord_employee_name?: SortOrder;
  ord_certification_level?: SortOrder;
  ord_end_date?: SortOrder;
};

/** Tên các key có thể sắp xếp trong SortState. */
type SortKey = keyof SortState;

/**
 * Props cho component Pagination.
 * Chứa thông tin và callback cần thiết để điều khiển phân trang.
 */
type PaginationProps = {
  /** Số trang hiện tại */
  currentPage: number;
  /** Tổng số trang */
  totalPages: number;
  /** Kiểm tra có thể quay lại trang trước hay không. */
  canGoPrevious: boolean;
  /** Kiểm tra có thể đi tới trang sau hay không. */
  canGoNext: boolean;
  /** Hàm callback khi bấm nút trang trước */
  onPreviousClick: () => void;
  /** Hàm callback khi bấm nút trang sau */
  onNextClick: () => void;
  /** Callback khi bấm vào số trang. */
  onPageClick: (pageNum: number) => void;
};

/**
 * Props cho component EmployeeTable.
 */
type EmployeeTableProps = {
  /** Danh sách nhân viên hiển thị trong bảng */
  employees: EmployeeListItem[];
  /** Trạng thái loading (hiển thị "Loading..." nếu true) */
  loading: boolean;
  /** Thông báo lỗi nếu có (hiển thị trong hàng empty nếu có giá trị) */
  errorMessage: string;
  /** Thông báo khi danh sách rỗng nhưng API trả về thành công */
  emptyMessage: string;
  /** Trạng thái hiện tại của các cột sắp xếp */
  sort: SortState;
  /** Callback khi click nút sắp xếp (key: tên cột cần thay đổi) */
  onToggleSort: (key: SortKey) => void;
  /** Hàm tạo đường dẫn chi tiết theo employeeId, dùng để giữ state list khi quay lại */
  getEmployeeDetailHref?: (employeeId: number) => string;
  /** Props phân trang (tùy chọn, nếu không có sẽ không hiển thị pagination) */
  pagination?: PaginationProps;
};

/**
 * Định dạng ngày từ định dạng YYYY-MM-DD sang YYYY/MM/DD.
 * 
 * @param {string} [value] - Giá trị ngày cần định dạng
 * @returns {string} Ngày đã định dạng (YYYY/MM/DD) hoặc chuỗi rỗng nếu value trống
 * 
 * @example
 * formatDate('2026-04-10') // Trả về: "2026/04/10"
 * formatDate() // Trả về: ""
 */
function formatDate(value?: string): string {
  if (!value) {
    return '';
  }
  return value.replaceAll('-', '/');
}

/**
 * Component hiển thị các biểu tượng sắp xếp (▲△ và ▼▽).
 * <p>
 * Hiển thị hai biểu tượng: một cho sắp xếp tăng (ASC), một cho giảm (DESC).
 * Biểu tượng đang chọn sẽ hiển thị hướng sắp xếp hiện tại.
 *
 * @param {Object} props - Props của component
 * @param {SortOrder} [props.value] - Hướng sắp xếp hiện tại (ASC hoặc DESC)
 * @returns {JSX.Element} Component hiển thị icon sắp xếp
 *
 * @example
 * <SortIcons value="ASC" /> // Hiển thị ▲ (đang chọn) và ▽ (không chọn)
 * <SortIcons value="DESC" /> // Hiển thị △ (không chọn) và ▼ (đang chọn)
 */
function SortIcons({ value }: { value?: SortOrder }) {
  const isDesc = value === 'DESC';

  return (
    <span className="sort-icons" aria-hidden="true">
      <span className={`sort-icon ${!isDesc ? 'active' : 'inactive'}`}>{isDesc ? '△' : '▲'}</span>
      <span className={`sort-icon ${isDesc ? 'active' : 'inactive'}`}>{isDesc ? '▼' : '▽'}</span>
    </span>
  );
}

/**
 * Component hiển thị hàng trống trong bảng (sử dụng khi loading hoặc lỗi).
 * <p>
 * Tạo một hàng full-width chứa thông báo, phần còn lại là các ô "-".
 * Được sử dụng để hiển thị:
 * - "Loading..." khi đang tải dữ liệu
 * - Thông báo lỗi khi có lỗi
 *
 * @param {Object} props - Props của component
 * @param {string} props.text - Văn bản hiển thị ở ô đầu tiên
 * @returns {JSX.Element} Component hàng trống định dạng theo grid table
 *
 * @example
 * <EmptyRow text="Loading..." />
 * <EmptyRow text="Lỗi: Không tải được dữ liệu" />
 */
function EmptyRow({ text }: { text: string }) {
  return (
    <>
      <div className="bor-l-none">{text}</div>
      <div></div>
      <div></div>
      <div></div>
      <div></div>
      <div></div>
      <div></div>
      <div></div>
      <div></div>
    </>
  );
}

/**
 * Component hiển thị bảng danh sách nhân viên với các chức năng:
 * - Lưới dữ liệu 9 cột (ID, Tên, Ngày sinh, Phòng ban, Email, ĐT, Trình độ, Ngày hết hạn, Điểm)
 * - Header có nút sắp xếp cho 3 cột (Tên, Trình độ, Ngày hết hạn)
 * - Hiển thị các trạng thái: Loading, Error, No data
 * - Phân trang với nút Trước/Sau/Số trang
 * - Liên kết ID nhân viên → Trang chi tiết (ADM003)
 *
 * @param {EmployeeTableProps} props - Props của component
 * @returns {JSX.Element} React component hiển thị bảng nhân viên
 *
 * @example
 * <EmployeeTable
 *   employees={employeeList}
 *   loading={isLoading}
 *   errorMessage={error}
 *   sort={{ ord_employee_name: 'ASC' }}
 *   onToggleSort={handleToggleSort}
 *   pagination={{
 *     currentPage: 1,
 *     totalPages: 5,
 *     canGoPrevious: false,
 *     canGoNext: true,
 *     onPreviousClick: handlePrevious,
 *     onNextClick: handleNext,
 *     onPageClick: handlePageClick
 *   }}
 * />
 */
export default function EmployeeTable({
  employees,
  loading,
  errorMessage,
  emptyMessage,
  sort,
  onToggleSort,
  getEmployeeDetailHref,
  pagination,
}: EmployeeTableProps) {
  const headlineText = emptyMessage || '会員名称で会員を検索します。検索条件無しの場合は全て表示されます。';

  return (
    <div>
      <div className="css-grid-table box-shadow">
      <div className="css-grid-table-header">
        <div>ID</div>
        <div>
          <button type="button" className="sort-button" onClick={() => onToggleSort('ord_employee_name')}>
            氏名 <SortIcons value={sort.ord_employee_name} />
          </button>
        </div>
        <div>生年月日</div>
        <div>グループ</div>
        <div>メールアドレス</div>
        <div>電話番号</div>
        <div>
          <button type="button" className="sort-button" onClick={() => onToggleSort('ord_certification_level')}>
            日本語能力 <SortIcons value={sort.ord_certification_level} />
          </button>
        </div>
        <div>
          <button type="button" className="sort-button" onClick={() => onToggleSort('ord_end_date')}>
            失効日 <SortIcons value={sort.ord_end_date} />
          </button>
        </div>
        <div>点数</div>
      </div>

      <div className="css-grid-table-body">
        {loading && <EmptyRow text="Loading..." />}

        {!loading && errorMessage && <EmptyRow text={errorMessage} />}

        {!loading &&
          !errorMessage &&
          employees.map((employee) => (
            <Fragment key={employee.employeeId}>
              <div className="bor-l-none">
                {/* Link chi tiết có thể mang returnTo để quay lại đúng trạng thái danh sách. */}
                <Link href={getEmployeeDetailHref ? getEmployeeDetailHref(employee.employeeId) : `/employees/adm003?id=${employee.employeeId}`}>
                  {employee.employeeId}
                </Link>
              </div>
              <div>{employee.employeeName}</div>
              <div>{formatDate(employee.employeeBirthDate)}</div>
              <div>{employee.departmentName}</div>
              <div>{employee.employeeEmail}</div>
              <div>{employee.employeeTelephone || ''}</div>
              <div>{employee.certificationName || ''}</div>
              <div>{formatDate(employee.endDate)}</div>
              <div>{employee.score ?? ''}</div>
            </Fragment>
          ))}
      </div>

      {/* Khu vực phân trang (ẩn khi chỉ có 1 trang) */}
      {pagination && pagination.totalPages > 1 && (
        <div className="pagin">
          {/* Nút trang trước */}
          <button
            type="button"
            className="btn btn-sm btn-pre btn-falcon-default"
            disabled={!pagination.canGoPrevious}
            onClick={pagination.onPreviousClick}
          >
            <svg className="svg-inline--fa fa-chevron-left fa-w-10" aria-hidden="true" focusable="false" viewBox="0 0 320 512">
              <path fill="currentColor" d="M34.52 239.03L228.87 44.69c9.37-9.37 24.57-9.37 33.94 0l22.67 22.67c9.36 9.36 9.37 24.52.04 33.9L131.49 256l154.02 154.75c9.34 9.38 9.32 24.54-.04 33.9l-22.67 22.67c-9.37 9.37-24.57 9.37-33.94 0L34.52 272.97c-9.37-9.37-9.37-24.57 0-33.94z" />
            </svg>
          </button>

          {/* Danh sách số trang và dấu ba chấm */}
          {generatePaginationPages(pagination.currentPage, pagination.totalPages).map((item, index) => {
            if (item === 'ellipsis') {
              return (
                <span key={`ellipsis-${index}`} className="btn btn-sm text-primary btn-falcon-default pagination-ellipsis" aria-hidden="true">
                  <svg className="svg-inline--fa fa-ellipsis-h fa-w-16" focusable="false" viewBox="0 0 512 512">
                    <path fill="currentColor" d="M328 256c0 39.8-32.2 72-72 72s-72-32.2-72-72 32.2-72 72-72 72 32.2 72 72zm104-72c-39.8 0-72 32.2-72 72s32.2 72 72 72 72-32.2 72-72-32.2-72-72-72zm-352 0c-39.8 0-72 32.2-72 72s32.2 72 72 72 72-32.2 72-72-32.2-72-72-72z" />
                  </svg>
                </span>
              );
            }

            const pageNum = item as number;
            const isCurrentPage = pageNum === pagination.currentPage;

            return (
              <button
                key={pageNum}
                type="button"
                className="btn btn-sm text-primary btn-falcon-default pagination-number"
                aria-current={isCurrentPage ? 'page' : undefined}
                style={isCurrentPage ? { color: '#57b846' } : undefined}
                onClick={() => {
                  if (!isCurrentPage) {
                    pagination.onPageClick(pageNum);
                  }
                }}
              >
                {pageNum}
              </button>
            );
          })}

          {/* Nút trang sau */}
          <button
            type="button"
            className="btn btn-sm btn-next btn-falcon-default"
            disabled={!pagination.canGoNext}
            onClick={pagination.onNextClick}
          >
            <svg className="svg-inline--fa fa-chevron-right fa-w-10" aria-hidden="true" focusable="false" viewBox="0 0 320 512">
              <path fill="currentColor" d="M285.476 272.971L91.132 467.314c-9.373 9.373-24.569 9.373-33.941 0l-22.667-22.667c-9.357-9.357-9.375-24.522-.04-33.901L188.505 256 34.484 101.255c-9.335-9.379-9.317-24.544.04-33.901l22.667-22.667c9.373-9.373 24.569-9.373 33.941 0L285.475 239.03c9.373 9.372 9.373 24.568.001 33.941z" />
            </svg>
          </button>
        </div>
      )}
      </div>
    </div>
  );
}
