export const JSON_API = 'application/vnd.api+json';
export const PORTAL = 'yaatraa';

/** JSON:API page size query param (brackets encoded for Tomcat). */
export function pageLimit(n: number) {
  return `page%5Blimit%5D=${n}`;
}

export async function apiFetch(path: string, options: RequestInit = {}) {
  const token = localStorage.getItem('yaatraa_token');
  const headers: Record<string, string> = {
    Accept: JSON_API,
    ...(options.body ? { 'Content-Type': JSON_API } : {}),
    ...(options.headers as Record<string, string>)
  };
  if (token) headers.Authorization = `Bearer ${token}`;
  const response = await fetch(`${path}${path.includes('?') ? '&' : '?'}portal_id=${PORTAL}`, {
    credentials: 'include',
    ...options,
    headers
  });
  if (!response.ok) {
    const err = await response.json().catch(() => ({}));
    throw new Error(err?.errors?.[0]?.detail || response.statusText);
  }
  if (response.status === 204) return null;
  return response.json();
}

export async function fetchConfigs() {
  const res = await fetch('/configs', { credentials: 'include' });
  return res.json();
}

export * from './auth';
export * from './places';
export * from './trips';
export * from './bookings';
export * from './admin';
