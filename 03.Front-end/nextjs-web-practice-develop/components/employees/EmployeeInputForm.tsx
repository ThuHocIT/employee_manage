'use client';

/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * EmployeeInputForm.tsx - Component form nhập liệu của ADM004
 * @author nathu303
 * @since 1.0
 */

import { useEffect, useRef } from 'react';
import DatePicker from 'react-datepicker';
import 'react-datepicker/dist/react-datepicker.css';
import { Controller, useForm } from 'react-hook-form';
import { Department } from '@/types/department';
import { Certification } from '@/types/certification';
import { Adm004InitialFormData } from '@/hooks/useAdm004';

/**
 * Alias cho kiểu dữ liệu của form để khớp với `useForm()` của React Hook Form.
 * Kiểu thực tế được lấy từ hook `useAdm004` ở tầng trên.
 */
type EmployeeInputFormValues = Adm004InitialFormData;

type EmployeeInputFormProps = {
  /** Giá trị mặc định để khởi tạo React Hook Form. */
  initialData: Adm004InitialFormData;
  /** Danh sách phòng ban cho dropdown nhóm. */
  departments: Department[];
  /** Danh sách chứng chỉ cho dropdown năng lực tiếng Nhật. */
  certifications: Certification[];
  /** Trạng thái đang tải danh sách phòng ban. */
  loadingDepartments: boolean;
  /** Trạng thái đang tải danh sách chứng chỉ. */
  loadingCertifications: boolean;
  /** Thông báo lỗi khi tải phòng ban. */
  departmentErrorMessage: string;
  /** Thông báo lỗi khi tải chứng chỉ. */
  certificationErrorMessage: string;
  /** Xử lý lưu dữ liệu form nhập vào sessionStorage trước khi chuyển sang ADM005. */
  onSaveInputFormData: (data: Adm004InitialFormData) => void;
  /** Xử lý điều hướng sang màn hình xác nhận. */
  onConfirm: () => void;
  /** Xử lý quay lại màn hình trước đó. */
  onBack: () => void;
};

/**
 * Component hiển thị giao diện form nhập/chỉnh sửa nhân viên cho ADM004.
 * <p>
 * Component này chỉ tập trung vào giao diện và nhận toàn bộ state/handler từ hook.
 * Giá trị mặc định được khởi tạo từ prop `initialData`.
 * <p>
 * Luồng: Người dùng nhập dữ liệu → Bấm 確認 → gọi `onSaveInputFormData` → chuyển sang ADM005.
 */
export function EmployeeInputForm({
  initialData,
  departments,
  certifications,
  loadingDepartments,
  loadingCertifications,
  departmentErrorMessage,
  certificationErrorMessage,
  onSaveInputFormData,
  onConfirm,
  onBack,
}: EmployeeInputFormProps) {
  const { register, control, handleSubmit, watch, reset } = useForm<EmployeeInputFormValues>({
    defaultValues: initialData,
  });

  /**
   * Sync lại RHF state khi initialData thay đổi.
   * <p>
   * defaultValues chỉ được RHF dùng ở lần mount đầu tiên, nên khi user quay về
    * từ ADM005 với dữ liệu form nhập mới, cần reset để các field select (グループ/資格) và
   * datepicker phản ánh đúng dữ liệu đã lưu.
   */
  useEffect(() => {
    reset(initialData);
  }, [initialData, reset]);

  /** Theo dõi giá trị của field năng lực tiếng Nhật để vô hiệu hóa các field liên quan. */
  const certificationId = watch('certificationId');
  const isCertificationEmpty = !certificationId;

  /** Cờ để bỏ qua lần reset đầu tiên khi `initialData` vừa được nạp. */
  const isInitialMount = useRef(true);

  /**
   * Reset 3 field liên quan khi người dùng thay đổi năng lực tiếng Nhật.
   * <p>
   * MODE ADD: Khi người dùng chọn chứng chỉ khác, xóa luôn các field này để
   * nhập lại dữ liệu phù hợp với chứng chỉ mới.
   * <p>
   * MODE EDIT: So sánh chứng chỉ đang chọn với dữ liệu gốc từ API:
   *   - Nếu chứng chỉ đang chọn === originalCertificationId trong database →
   *     hiển thị lại ngày cấp, ngày hết hạn và điểm gốc.
   *   - Nếu chứng chỉ đang chọn khác originalCertificationId → xóa 3 field về rỗng
   *     để tránh trộn dữ liệu không hợp lệ.
   * Cách này cho phép người dùng quay lại chứng chỉ cũ hoặc nhập dữ liệu mới.
   */
  useEffect(() => {
    // Bỏ qua lần reset đầu tiên khi component vừa mount.
    if (isInitialMount.current) {
      isInitialMount.current = false;
      return;
    }

    // Giai đoạn 1 (mode thêm): khi chứng chỉ thay đổi thì xóa 3 field liên quan.
    // Giai đoạn 2 (mode sửa): sẽ so sánh với originalCertificationId để quyết định
    // giữ dữ liệu gốc hay xóa về rỗng.
    reset((prevValues) => ({
      ...prevValues,
      certificationStartDate: null,
      certificationEndDate: null,
      score: '',
    }));
  }, [certificationId, reset]);

  const birthDateRef = useRef<DatePicker>(null);
  const certificationStartDateRef = useRef<DatePicker>(null);
  const certificationEndDateRef = useRef<DatePicker>(null);

  /**
   * Xử lý submit form khi người dùng bấm nút 確認.
   * <p>
   * Luồng:
   * 1. RHF trả về dữ liệu form
    * 2. Lưu dữ liệu vào sessionStorage thông qua `onSaveInputFormData`
   * 3. Điều hướng sang ADM005 thông qua `onConfirm`
   * <p>
   * Nếu người dùng bấm Cancel từ ADM005, dữ liệu vẫn được khôi phục.
   * Cách này giữ state của ADM004 tách biệt với màn xác nhận nhưng vẫn
   * khôi phục được khi quay lại qua điều hướng.
   *
   * @param {EmployeeInputFormValues} formData - Dữ liệu lấy từ form
   * @returns {void}
   */
  const handleConfirmSubmit = (formData: EmployeeInputFormValues) => {
    // Lưu dữ liệu form nhập.
    onSaveInputFormData(formData);
    // Chuyển sang ADM005.
    onConfirm();
  };

  return (
    <div className="row">
      <form className="c-form box-shadow was-validated" onSubmit={handleSubmit(handleConfirmSubmit)}>
        <ul>
          <li className="title">会員情報編集</li>
          {(departmentErrorMessage || certificationErrorMessage) && (
            <li className="box-err">
              <div className="box-err-content">
                {departmentErrorMessage || certificationErrorMessage}
              </div>
            </li>
          )}
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">アカウント名:<span className="note-red">*</span></i></label>
            <div className="col-sm col-sm-10"><input type="text" className="form-control" {...register('accountName')} /></div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">グループ:<span className="note-red">*</span></i></label>
            <div className="col-sm col-sm-10">
              {/*
                Dùng `Controller` và gắn giá trị trực tiếp để dropdown khôi phục đúng
                khi người dùng quay lại từ ADM005. Nếu chỉ dùng `register()`, giá trị
                mới từ `initialData` có thể không đồng bộ đúng với form state.
              */}
              <Controller
                name="departmentId"
                control={control}
                render={({ field }) => (
                  <select className="form-control" {...field} value={field.value ?? ''}>
                    <option value="">選択してください</option>
                    {loadingDepartments ? (
                      <option value="" disabled>Loading...</option>
                    ) : (
                      departments.map((department) => (
                        <option key={department.department_id} value={department.department_id}>
                          {department.department_name}
                        </option>
                      ))
                    )}
                  </select>
                )}
              />
            </div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">氏名:<span className="note-red">*</span></i></label>
            <div className="col-sm col-sm-10"><input type="text" className="form-control" {...register('employeeName')} /></div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">カタカナ氏名:<span className="note-red">*</span></i></label>
            <div className="col-sm col-sm-10">
              <input type="text" className="form-control" required {...register('employeeNameKana')} />
              <div className="invalid-feedback">Example invalid form file feedback</div>
            </div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">生年月日:<span className="note-red">*</span></i></label>
            <div className="col-sm col-sm-10 d-flex">
              <div className="datepicker-wrapper">
                <Controller
                  name="birthDate"
                  control={control}
                  render={({ field }) => (
                    <DatePicker
                      ref={birthDateRef}
                      placeholderText="yyyy/MM/dd"
                      selected={field.value}
                      onChange={(date: Date | null) => field.onChange(date ?? null)}
                      dateFormat="yyyy/MM/dd"
                    />
                  )}
                />
                <span className="glyphicon glyphicon-calendar" onClick={() => birthDateRef.current?.setFocus()}></span>
              </div>
            </div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">メールアドレス:<span className="note-red">*</span></i></label>
            <div className="col-sm col-sm-10"><input type="text" className="form-control" {...register('email')} /></div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">電話番号:<span className="note-red">*</span></i></label>
            <div className="col-sm col-sm-10"><input type="text" className="form-control" {...register('telephone')} /></div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">パスワード:<span className="note-red">*</span></i></label>
            <div className="col-sm col-sm-10"><input type="text" className="form-control" {...register('password')} /></div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">パスワード（確認）:</i></label>
            <div className="col-sm col-sm-10"><input type="text" className="form-control" {...register('confirmPassword')} /></div>
          </li>
          <li className="title mt-12"><a href="#!">日本語能力</a></li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">資格:</i></label>
            <div className="col-sm col-sm-10">
              {/*
                Cách làm giống field phòng ban: đồng bộ state của RHF với giá trị form.
                `watch()` phụ thuộc vào field này để bật/tắt các field chi tiết bên dưới.
              */}
              <Controller
                name="certificationId"
                control={control}
                render={({ field }) => (
                  <select className="form-control" {...field} value={field.value ?? ''}>
                    <option value="">選択してください</option>
                    {loadingCertifications ? (
                      <option value="" disabled>Loading...</option>
                    ) : (
                      certifications.map((certification) => (
                        <option key={certification.certification_id} value={certification.certification_id}>
                          {certification.certification_name}
                        </option>
                      ))
                    )}
                  </select>
                )}
              />
            </div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">資格交付日:<span className="note-red">*</span></i></label>
            <div className="col-sm col-sm-10 d-flex">
              <div className="datepicker-wrapper">
                {/* Vô hiệu hóa khi chưa chọn chứng chỉ để tránh nhập dữ liệu không hợp lệ. */}
                <Controller
                  name="certificationStartDate"
                  control={control}
                  render={({ field }) => (
                    <DatePicker
                      ref={certificationStartDateRef}
                      placeholderText="yyyy/MM/dd"
                      selected={field.value}
                      onChange={(date: Date | null) => field.onChange(date ?? null)}
                      dateFormat="yyyy/MM/dd"
                      disabled={isCertificationEmpty}
                    />
                  )}
                />
                <span className="glyphicon glyphicon-calendar" onClick={() => certificationStartDateRef.current?.setFocus()}></span>
              </div>
            </div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">失効日:<span className="note-red">*</span></i></label>
            <div className="col-sm col-sm-10 d-flex">
              <div className="datepicker-wrapper">
                {/* Vô hiệu hóa khi chưa chọn chứng chỉ. */}
                <Controller
                  name="certificationEndDate"
                  control={control}
                  render={({ field }) => (
                    <DatePicker
                      ref={certificationEndDateRef}
                      placeholderText="yyyy/MM/dd"
                      selected={field.value}
                      onChange={(date: Date | null) => field.onChange(date ?? null)}
                      dateFormat="yyyy/MM/dd"
                      disabled={isCertificationEmpty}
                    />
                  )}
                />
                <span className="glyphicon glyphicon-calendar" onClick={() => certificationEndDateRef.current?.setFocus()}></span>
              </div>
            </div>
          </li>
          <li className="form-group row d-flex">
            <label className="col-form-label col-sm-2"><i className="relative">点数:</i></label>
            <div className="col-sm col-sm-10">
              {/* Vô hiệu hóa khi chưa chọn chứng chỉ. */}
              <input type="text" className="form-control" {...register('score')} disabled={isCertificationEmpty} />
            </div>
          </li>
          <li className="form-group row d-flex">
            <div className="btn-group col-sm col-sm-10 ml">
              <button type="submit" className="btn btn-primary btn-sm">確認</button>
              <button type="button" onClick={onBack} className="btn btn-secondary btn-sm">戻る</button>
            </div>
          </li>
        </ul>
      </form>
    </div>
  );
}
