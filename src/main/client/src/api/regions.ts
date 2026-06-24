export type RegionConfig = {
  id: string;
  name: string;
  state: string;
  centroidLat: number;
  centroidLng: number;
  defaultRadiusKm: number;
  status?: string;
};

export async function fetchRegions(state?: string, status?: string) {
  const params = new URLSearchParams();
  if (state) params.set('state', state);
  if (status) params.set('status', status);
  const qs = params.toString();
  const url = qs ? `/api/config/regions?${qs}` : '/api/config/regions';
  const res = await fetch(url);
  if (!res.ok) throw new Error('Failed to load regions');
  return res.json() as Promise<{ states: string[]; regions: RegionConfig[] }>;
}

export async function fetchNearbyProviders(region: string) {
  const res = await fetch(`/api/providers/nearby?region=${encodeURIComponent(region)}`);
  if (!res.ok) return { providers: [] };
  return res.json() as Promise<{ region: string; providers: Array<{ id: string; businessName: string; category: string }> }>;
}
