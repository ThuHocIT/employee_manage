'use client';

/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * EmployeeConfirmDisplay.tsx - Component hiển thị màn hình xác nhận cho ADM005
 * @author nathu303
 * @since 1.0
 */

import { Adm004InitialFormData } from '@/hooks/useAdm004';

type EmployeeConfirmDisplayProps = {
  /** Dữ liệu form nhập từ sessionStorage chứa thông tin nhân viên đã nhập. */
  inputFormData: Adm004InitialFormData | null;
  /** Tên phòng ban được ánh xạ từ departmentId. */
  departmentName: string;
  /** Tên chứng chỉ được ánh xạ từ certificationId. */
  certificationName: string;
  /** Handler khi người dùng bấm nút OK để gửi dữ liệu. */
  onOk: () => void;
  /** Handler khi người dùng bấm nút Cancel để quay lại form. */
  onCancel: () => void;
};

/**
 * Định dạng ngày từ Date về chuỗi YYYY/MM/DD để hiển thị trên màn confirm.
 *
 * @param {Date | null} value - Giá trị ngày cần hiển thị
 * @returns {string} Chuỗi ngày đã format hoặc chuỗi rỗng nếu không có giá trị
 */
function formatDate(value: Date | null): string {
  if (!value) {
    return '';
  }

  const year = value.getFullYear();
  const month = String(value.getMonth() + 1).padStart(2, '0');
  const day = String(value.getDate()).padStart(2, '0');
  return `${year}/${month}/${day}`;
}

/**
 * Component hiển thị giao diện xác nhận (chỉ đọc) cho ADM005.
 * <p>
 * Component này chỉ hiển thị dữ liệu đã nhập từ ADM004 và cho phép người dùng
 * xác nhận (OK) hoặc quay lại (Cancel) để chỉnh sửa.
 * <p>
 * Luồng: Hiển thị toàn bộ thông tin → Người dùng xem và xác nhận → OK/Cancel.
 */
export function EmployeeConfirmDisplay({
  inputFormData,
  departmentName,
  certificationName,
  onOk,
  onCancel,
}: EmployeeConfirmDisplayProps) {
  // Kiểm tra an toàn: không render nếu không có dữ liệu.
  if (!inputFormData) {
    return null;
  }

  return (
    <div className="row">
      <form className="c-form box-shadow">
        <ul className="show-data">
          <li className="title">
            <p>情報確認</p>
            <p>入力された情報をＯＫボタンクリックでＤＢへ保存してください</p>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2">アカウント名</label>
            <div className="col-sm col-sm-10">{inputFormData.accountName}</div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2">グループ</label>
            <div className="col-sm col-sm-10">
              {/* Hiển thị tên phòng ban được suy ra từ departmentId. Nếu không khớp thì hiển thị 'N/A'. */}
              {departmentName || 'N/A'}
            </div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2">氏名</label>
            <div className="col-sm col-sm-10">{inputFormData.employeeName}</div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2">カタカナ氏名</label>
            <div className="col-sm col-sm-10">{inputFormData.employeeNameKana}</div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2">生年月日</label>
            <div className="col-sm col-sm-10">{formatDate(inputFormData.birthDate)}</div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2">メールアドレス</label>
            <div className="col-sm col-sm-10">{inputFormData.email}</div>
          </li>
          <li className="form-group row d-flex  bor-none">
            <label className="col-form-label col-sm-2">電話番号</label>
            <div className="col-sm col-sm-10">{inputFormData.telephone}</div>
          </li>
          <li className="title mt-12"><a href="#!">日本語能力</a></li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2">資格</label>
            <div className="col-sm col-sm-10">
              {/* Hiển thị tên chứng chỉ được suy ra từ certificationId. Nếu không khớp thì hiển thị 'N/A'. */}
              {certificationName || 'N/A'}
            </div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2">資格交付日</label>
            <div className="col-sm col-sm-10">
              {/* Định dạng ngày từ dữ liệu form nhập theo YYYY/MM/DD, nếu rỗng thì hiển thị '-'. */}
              {formatDate(inputFormData.certificationStartDate) || '-'}
            </div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2">失効日</label>
            <div className="col-sm col-sm-10">
              {/* Định dạng ngày từ dữ liệu form nhập theo YYYY/MM/DD, nếu rỗng thì hiển thị '-'. */}
              {formatDate(inputFormData.certificationEndDate) || '-'}
            </div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2">点数</label>
            <div className="col-sm col-sm-10">{inputFormData.score}</div>
          </li>
          <li className="form-group row d-flex">
            <div className="btn-group col-sm col-sm-10 ml">
              <button type="button" onClick={onOk} className="btn btn-primary btn-sm">OK</button>
              <button type="button" onClick={onCancel} className="btn btn-secondary btn-sm">戻る</button>
            </div>
          </li>
        </ul>
      </form>
    </div>
  );
}
