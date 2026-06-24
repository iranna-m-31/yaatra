export async function listPendingProviders() {
  return fetch('/api/admin/providers?kycStatus=PENDING&portal_id=yaatraa', {
    headers: { Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}` }
  }).then(async (res) => {
    if (!res.ok) throw new Error('Admin access required');
    const body = await res.json();
    return {
      data: (body.providers || []).map((p: Record<string, string>) => ({
        id: p.id,
        attributes: {
          businessName: p.businessName,
          category: p.category,
          region: p.region,
          kycStatus: p.kycStatus
        }
      }))
    };
  });
}

export async function approveProviderKyc(providerId: string, kycStatus = 'APPROVED') {
  return fetch(`/api/admin/providers/${providerId}/kyc?portal_id=yaatraa`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}`
    },
    body: JSON.stringify({ kycStatus })
  }).then(async (res) => {
    if (!res.ok) throw new Error('KYC update failed');
    return res.json();
  });
}

function authHeaders() {
  return {
    'Content-Type': 'application/json',
    Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}`
  };
}

export async function listCatalogRegions() {
  const res = await fetch('/api/admin/catalog/regions', { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load catalog regions');
  return res.json();
}

export async function listCatalogPlaces() {
  const res = await fetch('/api/admin/catalog/places', { headers: authHeaders() });
  if (!res.ok) throw new Error('Failed to load catalog places');
  return res.json();
}
