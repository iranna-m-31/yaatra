import { apiFetch, pageLimit } from './client';

export async function listPlaces(region?: string) {
  const filter = region
    ? `&filter=${encodeURIComponent(JSON.stringify({ field: 'region', operator: '=', value: region }))}`
    : '';
  return apiFetch(`/api/places?${pageLimit(50)}${filter}`);
}

export async function listPlacesByRegions(regions: string[]) {
  if (!regions.length) return { data: [] };
  const filter = `&filter=${encodeURIComponent(JSON.stringify({ field: 'region', operator: 'in', value: regions }))}`;
  return apiFetch(`/api/places?${pageLimit(200)}${filter}`);
}
