export type UserRole = 'TRAVELLER' | 'PROVIDER' | 'ADMIN';

export type RegisterPayload = {
  email: string;
  password: string;
  displayName?: string;
  role?: 'TRAVELLER' | 'PROVIDER';
  businessName?: string;
  region?: string;
  category?: 'STAY' | 'TRANSPORT';
};

async function parseAuthError(res: Response): Promise<string> {
  try {
    const data = await res.json();
    return data.message || data.detail || data.title || data.error || 'Request failed';
  } catch {
    return res.statusText || 'Request failed';
  }
}

export async function register(payload: RegisterPayload) {
  const res = await fetch('/api/auth/register', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      email: payload.email,
      password: payload.password,
      displayName: payload.displayName,
      role: payload.role ?? 'TRAVELLER',
      businessName: payload.businessName,
      region: payload.region,
      category: payload.category
    })
  });
  if (!res.ok) throw new Error(await parseAuthError(res));
  const data = await res.json();
  localStorage.setItem('yaatraa_token', data.token);
  localStorage.setItem('yaatraa_role', data.user?.role || payload.role || 'TRAVELLER');
  return data;
}

export async function login(email: string, password: string) {
  const res = await fetch('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password })
  });
  if (!res.ok) throw new Error(await parseAuthError(res));
  const data = await res.json();
  localStorage.setItem('yaatraa_token', data.token);
  localStorage.setItem('yaatraa_role', data.user?.role || 'TRAVELLER');
  return data;
}

export function logout() {
  localStorage.removeItem('yaatraa_token');
  localStorage.removeItem('yaatraa_role');
}

export function currentRole(): UserRole | null {
  return (localStorage.getItem('yaatraa_role') as UserRole) || null;
}
