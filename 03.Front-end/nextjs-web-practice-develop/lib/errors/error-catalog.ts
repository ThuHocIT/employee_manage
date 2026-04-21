export type ErrorLanguage = 'vi' | 'ja';

export type ErrorCatalogItem = {
  check: string;
  vi: string;
  ja: string;
};

// Source: project error-code matrix (ER001-ER023).
// Message templates use {0}, {1}, ... for runtime parameter replacement.
export const ERROR_CATALOG: Record<string, ErrorCatalogItem> = {
  ER001: {
    check: 'Khong nhap',
    vi: 'Hay nhap {0}.',
    ja: '「{0}」を入力してください。',
  },
  ER002: {
    check: 'Khong chon',
    vi: 'Hay chon {0}.',
    ja: '「{0}」を選択してください。',
  },
  ER003: {
    check: 'Check da ton tai',
    vi: '{0} da ton tai.',
    ja: '「{0}」は既に存在しています。',
  },
  ER004: {
    check: 'Check khong ton tai',
    vi: '{0} khong ton tai.',
    ja: '「{0}」は存在していません。',
  },
  ER005: {
    check: 'Sai format',
    vi: 'Hay nhap {0} theo dung dinh dang {1}.',
    ja: '「{0}」を{1}形式で入力してください。',
  },
  ER006: {
    check: 'Check maxlength',
    vi: '{0} khong duoc vuot qua {1} ky tu.',
    ja: '{0}は{1}桁以内で入力してください。',
  },
  ER007: {
    check: 'Check do dai trong khoang',
    vi: '{0} phai trong khoang tu {1} den {2} ky tu.',
    ja: '「{0}」を{1}〜{2}桁で入力してください。',
  },
  ER008: {
    check: 'Check ky tu 1 byte',
    vi: '{0} chi chap nhan ky tu 1 byte.',
    ja: '「{0}」に半角英数を入力してください。',
  },
  ER009: {
    check: 'Check kana',
    vi: '{0} phai la ky tu kana.',
    ja: '「{0}」をカタカナで入力してください。',
  },
  ER010: {
    check: 'Check hiragana',
    vi: '{0} phai la ky tu hiragana.',
    ja: '「{0}」をひらがなで入力してください。',
  },
  ER011: {
    check: 'Ngay khong hop le',
    vi: '{0} khong hop le.',
    ja: '「{0}」は無効になっています。',
  },
  ER012: {
    check: 'Ngay het han < ngay cap chung chi',
    vi: '{0} phai lon hon {1}.',
    ja: '「{0}」は「{1}」より未来の日で入力してください。',
  },
  ER013: {
    check: 'Bien tap user khong ton tai',
    vi: 'User khong ton tai.',
    ja: '該当するユーザは存在していません。',
  },
  ER014: {
    check: 'Xoa user khong ton tai',
    vi: 'User khong ton tai.',
    ja: '該当するユーザは存在していません。',
  },
  ER015: {
    check: 'Loi khi thao tac voi database',
    vi: 'He thong dang co loi.',
    ja: 'システムエラーが発生しました。',
  },
  ER016: {
    check: 'Nhap sai ten dang nhap hoac mat khau',
    vi: 'Ten dang nhap hoac mat khau bi sai.',
    ja: '「アカウント名」または「パスワード」は不正です。',
  },
  ER017: {
    check: 'Mat khau xac nhan khong dung',
    vi: 'Mat khau xac nhan khong dung.',
    ja: '「パスワード（確認）」が不正です。',
  },
  ER018: {
    check: 'Check phai la so halfsize',
    vi: '{0} phai la so halfsize.',
    ja: '「{0}」は半角で入力してください。',
  },
  ER019: {
    check: 'Ten dang nhap khong dung dinh dang',
    vi: 'Ten dang nhap chi chap nhan ky tu (a-z, A-Z, 0-9, _) va ky tu dau tien khong duoc la so.',
    ja: '「アカウント名」は(a-z, A-Z, 0-9 と _)の桁のみです。最初の桁は数字ではない。',
  },
  ER020: {
    check: 'Kiem tra user admin',
    vi: 'Khong the xoa user admin.',
    ja: '管理者ユーザを削除することはできません。',
  },
  ER021: {
    check: 'Kiem tra thu tu sap xep',
    vi: 'Thu tu sap xep phai la ASC, DESC.',
    ja: 'ソートは（ASC, DESC）でなければなりません。',
  },
  ER022: {
    check: 'User di chuyen den trang khong ton tai',
    vi: 'Page not found.',
    ja: 'ページが見つかりません。',
  },
  ER023: {
    check: 'Loi he thong',
    vi: 'He thong dang co loi.',
    ja: 'システムエラーが発生しました。',
  },
};

export function formatErrorTemplate(template: string, params: string[] = []): string {
  return template.replace(/\{(\d+)\}/g, (_match, indexText) => {
    const index = Number(indexText);
    return Number.isNaN(index) ? '' : (params[index] ?? '');
  });
}

export function resolveErrorMessage(
  code: string,
  language: ErrorLanguage = 'vi',
  params: string[] = []
): string {
  const item = ERROR_CATALOG[code];

  if (!item) {
    return code;
  }

  const template = language === 'ja' ? item.ja : item.vi;
  return formatErrorTemplate(template, params);
}
