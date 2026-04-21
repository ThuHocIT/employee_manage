import { useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { getToken, isTokenExpired } from '@/lib/auth/token';

/**
 * Hook bảo vệ các trang yêu cầu đăng nhập.
 * <p>
 * Khi component mount, hook sẽ đọc token từ localStorage:
 * - Không có token: chuyển hướng về trang đăng nhập
 * - Token hết hạn: chuyển hướng về trang đăng nhập
 * - Token hợp lệ: cho phép ở lại trang hiện tại
 *
 * @returns {void}
 *
 * @example
 * useAuth(); // Dùng ở đầu trang protected như /employees/adm002
 */
const useAuth = () => {
  const router = useRouter();

  useEffect(() => {
    const token = getToken();
    if (!token || isTokenExpired(token?.accessToken)) {
      router.push('/login');
    }
  }, [router]);
};

/**
 * Hook bảo vệ các trang dành cho khách (guest-only).
 * <p>
 * Dùng cho các trang như login:
 * - Nếu đã đăng nhập và token còn hạn: chuyển về trang danh sách nhân viên
 * - Nếu chưa đăng nhập hoặc token hết hạn: cho phép ở lại trang guest
 *
 * @returns {void}
 *
 * @example
 * useGuest(); // Dùng ở trang /login để chặn user đã đăng nhập quay lại form login
 */
const useGuest = () => {
  const router = useRouter();

  useEffect(() => {
    const token = getToken();
    if (token && !isTokenExpired(token?.accessToken)) {
      router.push('/employees/adm002');
    }
  }, [router]);
};


export { useAuth, useGuest };
