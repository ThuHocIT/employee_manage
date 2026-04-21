/**
 * Copyright(C) 2026 Luvina Software Company
 *
 * adm004.ts - Các constants dùng chung cho màn hình ADM004
 * @author nathu303
 * @since 1.0
 */

/**
 * Danh sách mode hợp lệ cho ADM004.
 * <p>
 * Dùng object constant để tránh hard-code chuỗi 'add'/'edit' ở nhiều nơi.
 */
export const ADM004_MODE = {
  ADD: 'add',
  EDIT: 'edit',
} as const;

/**
 * Kiểu mode của ADM004, được suy ra trực tiếp từ ADM004_MODE.
 */
export type Adm004Mode = (typeof ADM004_MODE)[keyof typeof ADM004_MODE];
