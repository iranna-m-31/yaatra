import { apiFetch, pageLimit } from './client';

export async function listPlaces(region?: string) {
  const filter = region
    ? `&filter=${encodeURIComponent(JSON.stringify({ field: 'region', operator: '=', value: region }))}`
    : '';
  return apiFetch(`/api/places?${pageLimit(50)}${filter}`);
}
