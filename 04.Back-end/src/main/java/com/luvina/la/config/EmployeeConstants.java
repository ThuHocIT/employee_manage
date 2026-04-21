package com.luvina.la.config;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * EmployeeConstants.java, 4/16/2026 nathu303
 */

/**
 * Hằng số nghiệp vụ cho các chức năng liên quan đến nhân viên.
 * Tách riêng khỏi Constants chung để dễ quản lý theo domain.
 */
public final class EmployeeConstants {

    private EmployeeConstants() {
    }

    /** Số bản ghi mặc định mỗi trang khi lấy danh sách nhân viên. */
    public static final String DEFAULT_EMPLOYEE_LIST_LIMIT = "20";

    /** Giá trị tối đa hợp lệ cho tên nhân viên. */
    public static final int MAX_EMPLOYEE_NAME_LENGTH = 125;

    /** Mã lỗi kiểm tra phân trang không hợp lệ. */
    public static final String ERROR_CODE_INVALID_PAGING = "ER018";

    /** Mã lỗi kiểm tra sắp xếp không hợp lệ. */
    public static final String ERROR_CODE_INVALID_SORT = "ER021";

    /** Mã lỗi kiểm tra độ dài tên nhân viên không hợp lệ. */
    public static final String ERROR_CODE_INVALID_EMPLOYEE_NAME = "ER006";

    /** Giá trị sắp xếp tăng dần. */
    public static final String SORT_ASC = "ASC";

    /** Giá trị sắp xếp giảm dần. */
    public static final String SORT_DESC = "DESC";

    /** Key sắp xếp theo tên nhân viên. */
    public static final String ORDER_KEY_EMPLOYEE_NAME = "ord_employee_name";

    /** Key sắp xếp theo trình độ chứng chỉ. */
    public static final String ORDER_KEY_CERTIFICATION_LEVEL = "ord_certification_level";

    /** Key sắp xếp theo ngày hết hạn chứng chỉ. */
    public static final String ORDER_KEY_END_DATE = "ord_end_date";

    /** Nhãn tham số offset dùng trong lỗi ER018. */
    public static final String OFFSET_PARAM_LABEL = "オフセット";

    /** Nhãn tham số limit dùng trong lỗi ER018. */
    public static final String LIMIT_PARAM_LABEL = "リミット";

    /** Nhãn trường tên nhân viên dùng trong lỗi ER006. */
    public static final String EMPLOYEE_NAME_PARAM_LABEL = "氏名";
}
