'use client';

import { useEffect, useMemo } from 'react';
import { useAuth } from '@/hooks/useAuth';
import EmployeeTable from '@/components/employees/EmployeeTable';
import { useAdm002 } from '@/hooks/useAdm002';
import { SortOrder } from '@/types/employee';
import { usePathname, useRouter, useSearchParams } from 'next/navigation';

export default function EmployeeListPage() {
  useAuth();
  const router = useRouter();
  const pathname = usePathname();
  const searchParams = useSearchParams();

  // Khôi phục state list từ URL để giữ search/sort/page sau khi quay lại ADM002.
  // Nếu chỉ dùng local state trong hook thì reload hoặc mở lại bằng URL sẽ mất state.
  const initialState = useMemo(() => {
    const toSortOrder = (value: string | null): SortOrder | undefined => {
      if (value === 'ASC' || value === 'DESC') {
        return value;
      }
      return undefined;
    };

    const offsetValue = Number(searchParams.get('offset') ?? '0');

    return {
      initialFilters: {
        name: searchParams.get('employee_name') ?? '',
        deptId: searchParams.get('department_id') ?? '',
      },
      initialSort: {
        ord_employee_name: toSortOrder(searchParams.get('ord_employee_name')),
        ord_certification_level: toSortOrder(searchParams.get('ord_certification_level')),
        ord_end_date: toSortOrder(searchParams.get('ord_end_date')),
      },
      initialOffset: Number.isFinite(offsetValue) ? Math.max(0, Math.floor(offsetValue)) : 0,
    };
  }, [searchParams]);

  const {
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
    currentPage,
    totalPages,
    canGoPrevious,
    canGoNext,
    handlePreviousPage,
    handleNextPage,
    handlePageChange,
    paging,
  } = useAdm002({
    defaultLimit: 20,
    initialFilters: initialState.initialFilters,
    initialSort: initialState.initialSort,
    initialOffset: initialState.initialOffset,
  });

  // Serialize state list hiện tại để vừa sync URL, vừa dùng làm returnTo.
  const listStateQuery = useMemo(() => {
    const params = new URLSearchParams();

    if (appliedFilters.name.trim()) {
      params.set('employee_name', appliedFilters.name.trim());
    }
    if (appliedFilters.deptId.trim()) {
      params.set('department_id', appliedFilters.deptId.trim());
    }
    if (sort.ord_employee_name) {
      params.set('ord_employee_name', sort.ord_employee_name);
    }
    if (sort.ord_certification_level) {
      params.set('ord_certification_level', sort.ord_certification_level);
    }
    if (sort.ord_end_date) {
      params.set('ord_end_date', sort.ord_end_date);
    }
    if (paging.offset > 0) {
      params.set('offset', String(paging.offset));
    }

    return params.toString();
  }, [appliedFilters.deptId, appliedFilters.name, paging.offset, sort.ord_certification_level, sort.ord_employee_name, sort.ord_end_date]);

  // Khi state list đổi (search/sort/page), cập nhật URL để reload vẫn giữ đúng trạng thái.
  // Dùng replace để không tạo thêm lịch sử browser mỗi lần đổi page/sort/filter.
  useEffect(() => {
    const currentQuery = searchParams.toString();
    if (currentQuery === listStateQuery) {
      return;
    }

    const nextUrl = listStateQuery ? `${pathname}?${listStateQuery}` : pathname;
    router.replace(nextUrl, { scroll: false });
  }, [listStateQuery, pathname, router, searchParams]);

  // URL quay lại dùng đúng query state hiện tại.
  const listReturnTo = useMemo(() => {
    return listStateQuery ? `${pathname}?${listStateQuery}` : pathname;
  }, [listStateQuery, pathname]);

  const getEmployeeDetailHref = (employeeId: number) => {
    // Detail luôn mang returnTo để nút "戻る" quay đúng state danh sách hiện tại.
    return `/employees/adm003?id=${employeeId}&returnTo=${encodeURIComponent(listReturnTo)}`;
  };

  const headlineText = emptyMessage || '会員名称で会員を検索します。検索条件無しの場合は全て表示されます。';

  return (
    <>
      <div className="search-memb">
        <h1 className="title">{headlineText}</h1>
        <form className="c-form">
          <ul className="d-flex">
            <li className="form-group row">
              <label className="col-form-label">氏名:</label>
              <div className="col-sm">
                <input
                  type="text"
                  className={`form-control ${nameValidationMessage ? 'is-invalid' : ''}`}
                  value={filters.name}
                  aria-invalid={Boolean(nameValidationMessage)}
                  onChange={(event) => handleNameFilterChange(event.target.value)}
                />
                {nameValidationMessage ? <div className="invalid-feedback d-block">{nameValidationMessage}</div> : null}
              </div>
            </li>
            <li className="form-group row">
              <label className="col-form-label">グループ:</label>
              <div className="col-sm">
                <select
                  className="group-select"
                  value={filters.deptId}
                  onChange={(event) => setFilters((prev) => ({ ...prev, deptId: event.target.value }))}
                >
                  <option value="">全て</option>
                  {departments.map((department) => (
                    <option key={department.department_id} value={String(department.department_id)}>
                      {department.department_name}
                    </option>
                  ))}
                </select>
              </div>
            </li>
            <li className="form-group row">
              <div className="btn-group">
                <button type="button" onClick={handleSearch} className="btn btn-primary btn-sm">検索</button>
                <button type="button" onClick={() => router.push(`/employees/adm004?returnTo=${encodeURIComponent(listReturnTo)}`)} className="btn btn-secondary btn-sm">新規追加</button>
              </div>
            </li>
          </ul>
        </form>
      </div>
      <div className="row row-table">
        {/* Fixed mock row kept for comparison:
          <div className="bor-l-none text-center"><Link href="/employees/adm003">1</Link></div>
          <div>Nguyễn Thị Mai Hương</div>
          <div>1983/07/08</div>
          <div>Phòng QAT</div>
          <div>ntmhuong@smartems.com</div>
          <div>0914326386</div>
          <div>Trình độ tiếng nhật cấp 4</div>
          <div>2011/07/08</div>
          <div>290</div>
        */}
        <EmployeeTable
          employees={employees}
          loading={loading}
          errorMessage={errorMessage}
          emptyMessage={emptyMessage}
          sort={sort}
          onToggleSort={handleSort}
          getEmployeeDetailHref={getEmployeeDetailHref}
          pagination={{
            currentPage,
            totalPages,
            canGoPrevious,
            canGoNext,
            onPreviousClick: handlePreviousPage,
            onNextClick: handleNextPage,
            onPageClick: handlePageChange,
          }}
        />
      </div>
    </>
  );
}

