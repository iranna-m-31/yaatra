import { apiFetch, pageLimit } from './client';

export async function createBooking(tripId: string, travelStartDate: string) {
  return apiFetch('/api/bookings', {
    method: 'POST',
    body: JSON.stringify({
      data: {
        type: 'bookings',
        attributes: { tripId, travelStartDate, status: 'DRAFT' }
      }
    })
  });
}

export async function dispatchBooking(bookingId: string) {
  return apiFetch(`/api/bookings/${bookingId}/dispatch`, { method: 'POST', body: '{}' });
}

export async function listBookings() {
  return apiFetch(`/api/bookings?${pageLimit(20)}`);
}

export async function getBooking(id: string) {
  return apiFetch(`/api/bookings/${id}`);
}

export async function listBookingRequests(bookingId?: string) {
  const filter = bookingId
    ? `&filter=${encodeURIComponent(JSON.stringify({ field: 'bookingId', operator: '=', value: bookingId }))}`
    : '';
  return apiFetch(`/api/booking-requests?${pageLimit(50)}${filter}`);
}

export async function acceptRequest(id: string) {
  return apiFetch(`/api/booking-requests/${id}/accept`, { method: 'POST', body: '{}' });
}

export async function declineRequest(id: string) {
  return apiFetch(`/api/booking-requests/${id}/decline`, { method: 'POST', body: '{}' });
}

export async function counterRequest(id: string, offeredPrice: number) {
  return apiFetch(`/api/booking-requests/${id}/counter`, {
    method: 'POST',
    body: JSON.stringify({
      data: { type: 'booking-requests', attributes: { offeredPrice } }
    })
  });
}

export async function partialConfirmBooking(bookingId: string) {
  return apiFetch(`/api/bookings/${bookingId}/partial-confirm`, { method: 'POST', body: '{}' });
}

export async function confirmBookingFull(bookingId: string) {
  return apiFetch('/api/bookings/confirm', {
    method: 'POST',
    body: JSON.stringify({
      'atomic:operations': [{ op: 'confirm', data: { type: 'bookings', id: bookingId } }]
    })
  });
}

export async function travellerRejectRequest(id: string) {
  return fetch(`/api/booking-requests/${id}/traveller-reject`, {
    method: 'POST',
    headers: {
      Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}`
    }
  }).then(async (res) => {
    if (!res.ok) throw new Error('Reject failed');
    return res.json();
  });
}

export async function rateProvider(providerId: string, score: number, bookingId: string, comment?: string) {
  return fetch(`/api/providers/${providerId}/ratings`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}`
    },
    body: JSON.stringify({ score, bookingId, comment })
  }).then(async (res) => {
    if (!res.ok) throw new Error('Rating failed');
    return res.json();
  });
}

export async function cancelBooking(bookingId: string, reason = 'Changed plans') {
  return apiFetch(`/api/bookings/${bookingId}/cancel`, {
    method: 'POST',
    body: JSON.stringify({ reason })
  });
}
