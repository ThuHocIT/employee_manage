export function storeToken(token: string, tokenType: string) {
  localStorage.setItem('access_token', token);
  localStorage.setItem('token_type', tokenType);
}

export function getToken(): { accessToken: string; tokenType: string } | null {
  const accessToken = localStorage.getItem('access_token');
  const tokenType = localStorage.getItem('token_type');

  if (accessToken && tokenType) {
    return { accessToken, tokenType };
  }
  return null;
}

export function removeToken() {
  localStorage.removeItem('access_token');
  localStorage.removeItem('token_type');
}

export function isTokenExpired(token: string): boolean {
  try {
    const payload = JSON.parse(atob(token.split('.')[1]));
    return Date.now() >= payload.exp * 1000;
  } catch {
    return true;
  }
}

