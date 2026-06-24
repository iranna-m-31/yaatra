import { apiFetch } from './client';

export async function createTrip(attrs: Record<string, unknown>) {
  return apiFetch('/api/trips', {
    method: 'POST',
    body: JSON.stringify({ data: { type: 'trips', attributes: attrs } })
  });
}

export async function generateItineraries(tripId: string) {
  return apiFetch(`/api/trips/${tripId}/generate-itineraries`, { method: 'POST', body: '{}' });
}

export async function listItineraries(tripId: string) {
  const filter = encodeURIComponent(JSON.stringify({ field: 'tripId', operator: '=', value: tripId }));
  return apiFetch(`/api/itineraries?filter=${filter}`);
}

export async function selectItinerary(itineraryId: string) {
  return apiFetch(`/api/itineraries/${itineraryId}/select`, { method: 'POST', body: '{}' });
}
