// API Helper functions for e2e tests
// This file contains simple utility functions that can be imported in test files

const BASE_URL = process.env.BASE_URL ?? 'http://localhost:8088';

let adminTokenCache: string | null = null;

async function getAdminToken(): Promise<string> {
  if (adminTokenCache) return adminTokenCache;
  // In real tests, token comes from admin session
  // For now, return empty - tests use admin page context
  return '';
}

async function fetchApi(endpoint: string, options: RequestInit = {}): Promise<any> {
  const token = await getAdminToken();
  const res = await fetch(`${BASE_URL}${endpoint}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
      ...options.headers,
    },
  });
  if (!res.ok) throw new Error(`API error: ${res.status}`);
  return res.json();
}

// Feature Flags
export async function listFeatureFlags() {
  return fetchApi('/api/admin/feature-flags');
}

export async function createFeatureFlag(flag: any) {
  return fetchApi('/api/admin/feature-flags', { method: 'POST', body: JSON.stringify(flag) });
}

export async function getFeatureFlag(id: string) {
  return fetchApi(`/api/admin/feature-flags/${id}`);
}

export async function updateFeatureFlag(id: string, flag: any) {
  return fetchApi(`/api/admin/feature-flags/${id}`, { method: 'PUT', body: JSON.stringify(flag) });
}

export async function deleteFeatureFlag(id: string) {
  return fetchApi(`/api/admin/feature-flags/${id}`, { method: 'DELETE' });
}

export async function checkFeatureFlag(flagKey: string, userId?: string, userRole?: string, userRegion?: string) {
  const params = new URLSearchParams();
  if (userId) params.append('userId', userId);
  if (userRole) params.append('userRole', userRole);
  if (userRegion) params.append('userRegion', userRegion);
  return fetchApi(`/api/admin/feature-flags/check/${flagKey}?${params.toString()}`);
}

// Disputes
export async function listDisputes(status?: string, mediatorId?: string) {
  const params = new URLSearchParams();
  if (status) params.append('status', status);
  if (mediatorId) params.append('mediatorId', mediatorId);
  return fetchApi(`/api/disputes?${params.toString()}`);
}

export async function getDispute(id: string) {
  return fetchApi(`/api/disputes/${id}`);
}

export async function getDisputeByBooking(bookingId: string) {
  return fetchApi(`/api/disputes/booking/${bookingId}`);
}

export async function createDispute(dispute: any) {
  return fetchApi('/api/disputes', { method: 'POST', body: JSON.stringify(dispute) });
}

export async function assignMediator(id: string, mediatorId: string) {
  return fetchApi(`/api/disputes/${id}/assign-mediator?mediatorId=${mediatorId}`, { method: 'PUT' });
}

export async function updateDisputeStatus(id: string, status: string) {
  return fetchApi(`/api/disputes/${id}/status?status=${status}`, { method: 'PUT' });
}

export async function resolveDispute(id: string, mediatorId: string, resolution: string, ruling: string, refundAmount?: number) {
  return fetchApi(`/api/disputes/${id}/resolve`, {
    method: 'PUT',
    body: JSON.stringify({ mediatorId, resolution, ruling, refundAmount })
  });
}

export async function listDisputeEvidence(disputeId: string) {
  return fetchApi(`/api/disputes/${disputeId}/evidence`);
}

export async function addDisputeEvidence(disputeId: string, evidence: any) {
  return fetchApi(`/api/disputes/${disputeId}/evidence`, { method: 'POST', body: JSON.stringify(evidence) });
}

export async function listDisputeMessages(disputeId: string) {
  return fetchApi(`/api/disputes/${disputeId}/messages`);
}

export async function addDisputeMessage(disputeId: string, message: any) {
  return fetchApi(`/api/disputes/${disputeId}/messages`, { method: 'POST', body: JSON.stringify(message) });
}

// Referral & Loyalty
export async function createReferral(referrerId: string) {
  return fetchApi(`/api/referral-loyalty/referrals?referrerId=${referrerId}`, { method: 'POST' });
}

export async function getReferralById(id: string) {
  return fetchApi(`/api/referral-loyalty/referrals/${id}`);
}

export async function getReferralByCode(code: string) {
  return fetchApi(`/api/referral-loyalty/referrals/code/${code}`);
}

export async function getReferralsByReferrer(referrerId: string) {
  return fetchApi(`/api/referral-loyalty/referrals/user/${referrerId}`);
}

export async function completeReferral(referralCode: string, referredId: string, bookingId: string) {
  const params = new URLSearchParams({ referralCode, referredId, bookingId });
  return fetchApi(`/api/referral-loyalty/referrals/complete?${params.toString()}`, { method: 'POST' });
}

export async function getWallet(userId: string) {
  return fetchApi(`/api/referral-loyalty/wallet/${userId}`);
}

export async function addCredits(userId: string, amount: number, type: string, description: string, referenceId?: string) {
  const params = new URLSearchParams({ amount: String(amount), type, description });
  if (referenceId) params.append('referenceId', referenceId);
  return fetchApi(`/api/referral-loyalty/wallet/${userId}/credits/add?${params.toString()}`, { method: 'POST' });
}

export async function getTransactions(userId: string) {
  return fetchApi(`/api/referral-loyalty/wallet/${userId}/transactions`);
}

// SEO
export async function getSeoPage(slug: string) {
  return fetchApi(`/api/seo/pages/${slug}`);
}

export async function listSeoPages(pageType: string, region: string) {
  return fetchApi(`/api/seo/pages?pageType=${pageType}&region=${region}`);
}

export async function createSeoPage(page: any) {
  return fetchApi('/api/seo/pages', { method: 'POST', body: JSON.stringify(page) });
}

export async function updateSeoPage(id: string, page: any) {
  return fetchApi(`/api/seo/pages/${id}`, { method: 'PUT', body: JSON.stringify(page) });
}

export async function listSitemapUrls() {
  return fetchApi('/api/seo/sitemap');
}

export async function addSitemapUrl(url: any) {
  return fetchApi('/api/seo/sitemap', { method: 'POST', body: JSON.stringify(url) });
}

// Admin Analytics
export async function getFunnelMetrics(startDate: string, endDate: string, region?: string) {
  const params = new URLSearchParams({ startDate, endDate });
  if (region) params.append('region', region);
  return fetchApi(`/api/admin/analytics/funnel?${params.toString()}`);
}

export async function getCohortRetention(cohortMonth?: string, region?: string) {
  const params = new URLSearchParams();
  if (cohortMonth) params.append('cohortMonth', cohortMonth);
  if (region) params.append('region', region);
  return fetchApi(`/api/admin/analytics/cohort?${params.toString()}`);
}

export async function getLtvMetrics() {
  return fetchApi('/api/admin/analytics/ltv');
}