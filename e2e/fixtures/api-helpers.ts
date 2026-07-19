import { test as base, Page, APIRequestContext } from '@playwright/test';
import { BASE_URL } from './test-config';

interface ApiHelpers {
  getAdminToken: () => Promise<string>;
  apiGet: (endpoint: string) => Promise<any>;
  apiPost: (endpoint: string, body: any) => Promise<any>;
  apiPut: (endpoint: string, body: any) => Promise<any>;
  apiDelete: (endpoint: string) => Promise<any>;

  // Feature Flags
  listFeatureFlags: () => Promise<any>;
  createFeatureFlag: (flag: any) => Promise<any>;
  getFeatureFlag: (id: string) => Promise<any>;
  updateFeatureFlag: (id: string, flag: any) => Promise<any>;
  deleteFeatureFlag: (id: string) => Promise<any>;
  checkFeatureFlag: (flagKey: string, userId?: string, userRole?: string, userRegion?: string) => Promise<any>;

  // Disputes
  listDisputes: (status?: string, mediatorId?: string) => Promise<any>;
  getDispute: (id: string) => Promise<any>;
  getDisputeByBooking: (bookingId: string) => Promise<any>;
  createDispute: (dispute: any) => Promise<any>;
  assignMediator: (id: string, mediatorId: string) => Promise<any>;
  updateDisputeStatus: (id: string, status: string) => Promise<any>;
  resolveDispute: (id: string, mediatorId: string, resolution: string, ruling: string, refundAmount?: number) => Promise<any>;
  listDisputeEvidence: (disputeId: string) => Promise<any>;
  addDisputeEvidence: (disputeId: string, evidence: any) => Promise<any>;
  listDisputeMessages: (disputeId: string) => Promise<any>;
  addDisputeMessage: (disputeId: string, message: any) => Promise<any>;

  // Referral & Loyalty
  createReferral: (referrerId: string) => Promise<any>;
  getReferralById: (id: string) => Promise<any>;
  getReferralByCode: (code: string) => Promise<any>;
  getReferralsByReferrer: (referrerId: string) => Promise<any>;
  completeReferral: (referralCode: string, referredId: string, bookingId: string) => Promise<any>;
  getWallet: (userId: string) => Promise<any>;
  addCredits: (userId: string, amount: number, type: string, description: string, referenceId?: string) => Promise<any>;
  getTransactions: (userId: string) => Promise<any>;

  // SEO
  getSeoPage: (slug: string) => Promise<any>;
  listSeoPages: (pageType: string, region: string) => Promise<any>;
  createSeoPage: (page: any) => Promise<any>;
  updateSeoPage: (id: string, page: any) => Promise<any>;
  listSitemapUrls: () => Promise<any>;
  addSitemapUrl: (url: any) => Promise<any>;

  // Admin Analytics
  getFunnelMetrics: (startDate: string, endDate: string, region?: string) => Promise<any>;
  getCohortRetention: (cohortMonth?: string, region?: string) => Promise<any>;
  getLtvMetrics: () => Promise<any>;
}

const test = base.extend<ApiHelpers>({
  apiRequest: async ({}, use) => {
    const apiRequest = base.request;
    await use(apiRequest);
  },

  getAdminToken: async ({}, use) => {
    let tokenCache: string | null = null;
    const getToken = async (): Promise<string> => {
      if (tokenCache) return tokenCache;
      // In real tests, token comes from admin session
      // For now, return empty - tests use admin page context
      return '';
    };
    await use(getToken);
  },

  apiGet: async ({ getAdminToken }, use) => {
    await use(async (endpoint: string) => {
      const token = await getAdminToken();
      const res = await fetch(`${BASE_URL}${endpoint}`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      if (!res.ok) throw new Error(`API error: ${res.status}`);
      return res.json();
    });
  },

  apiPost: async ({ getAdminToken }, use) => {
    await use(async (endpoint: string, body: any) => {
      const token = await getAdminToken();
      const res = await fetch(`${BASE_URL}${endpoint}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
        body: JSON.stringify(body)
      });
      if (!res.ok) throw new Error(`API error: ${res.status}`);
      return res.json();
    });
  },

  apiPut: async ({ getAdminToken }, use) => {
    await use(async (endpoint: string, body: any) => {
      const token = await getAdminToken();
      const res = await fetch(`${BASE_URL}${endpoint}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
        body: JSON.stringify(body)
      });
      if (!res.ok) throw new Error(`API error: ${res.status}`);
      return res.json();
    });
  },

  apiDelete: async ({ getAdminToken }, use) => {
    await use(async (endpoint: string) => {
      const token = await getAdminToken();
      const res = await fetch(`${BASE_URL}${endpoint}`, {
        method: 'DELETE',
        headers: { Authorization: `Bearer ${token}` }
      });
      if (!res.ok) throw new Error(`API error: ${res.status}`);
      return res.json();
    });
  },

  // Feature Flags
  listFeatureFlags: async ({ apiGet }, use) => {
    await use(() => apiGet('/api/admin/feature-flags'));
  },
  createFeatureFlag: async ({ apiPost }, use) => {
    await use((flag: any) => apiPost('/api/admin/feature-flags', flag));
  },
  getFeatureFlag: async ({ apiGet }, use) => {
    await use((id: string) => apiGet(`/api/admin/feature-flags/${id}`));
  },
  updateFeatureFlag: async ({ apiPut }, use) => {
    await use((id: string, flag: any) => apiPut(`/api/admin/feature-flags/${id}`, flag));
  },
  deleteFeatureFlag: async ({ apiDelete }, use) => {
    await use((id: string) => apiDelete(`/api/admin/feature-flags/${id}`));
  },
  checkFeatureFlag: async ({ apiGet }, use) => {
    await use((flagKey: string, userId?: string, userRole?: string, userRegion?: string) => {
      const params = new URLSearchParams();
      if (userId) params.append('userId', userId);
      if (userRole) params.append('userRole', userRole);
      if (userRegion) params.append('userRegion', userRegion);
      return apiGet(`/api/admin/feature-flags/check/${flagKey}?${params.toString()}`);
    });
  },

  // Disputes
  listDisputes: async ({ apiGet }, use) => {
    await use((status?: string, mediatorId?: string) => {
      const params = new URLSearchParams();
      if (status) params.append('status', status);
      if (mediatorId) params.append('mediatorId', mediatorId);
      return apiGet(`/api/disputes?${params.toString()}`);
    });
  },
  getDispute: async ({ apiGet }, use) => {
    await use((id: string) => apiGet(`/api/disputes/${id}`));
  },
  getDisputeByBooking: async ({ apiGet }, use) => {
    await use((bookingId: string) => apiGet(`/api/disputes/booking/${bookingId}`));
  },
  createDispute: async ({ apiPost }, use) => {
    await use((dispute: any) => apiPost('/api/disputes', dispute));
  },
  assignMediator: async ({ apiPut }, use) => {
    await use((id: string, mediatorId: string) => apiPut(`/api/disputes/${id}/assign-mediator?mediatorId=${mediatorId}`));
  },
  updateDisputeStatus: async ({ apiPut }, use) => {
    await use((id: string, status: string) => apiPut(`/api/disputes/${id}/status?status=${status}`));
  },
  resolveDispute: async ({ apiPut }, use) => {
    await use((id: string, mediatorId: string, resolution: string, ruling: string, refundAmount?: number) => {
      const body = { mediatorId, resolution, ruling, refundAmount };
      return apiPut(`/api/disputes/${id}/resolve`, body);
    });
  },
  listDisputeEvidence: async ({ apiGet }, use) => {
    await use((disputeId: string) => apiGet(`/api/disputes/${disputeId}/evidence`));
  },
  addDisputeEvidence: async ({ apiPost }, use) => {
    await use((disputeId: string, evidence: any) => apiPost(`/api/disputes/${disputeId}/evidence`, evidence));
  },
  listDisputeMessages: async ({ apiGet }, use) => {
    await use((disputeId: string) => apiGet(`/api/disputes/${disputeId}/messages`));
  },
  addDisputeMessage: async ({ apiPost }, use) => {
    await use((disputeId: string, message: any) => apiPost(`/api/disputes/${disputeId}/messages`, message));
  },

  // Referral & Loyalty
  createReferral: async ({ apiPost }, use) => {
    await use((referrerId: string) => apiPost(`/api/referral-loyalty/referrals?referrerId=${referrerId}`));
  },
  getReferralById: async ({ apiGet }, use) => {
    await use((id: string) => apiGet(`/api/referral-loyalty/referrals/${id}`));
  },
  getReferralByCode: async ({ apiGet }, use) => {
    await use((code: string) => apiGet(`/api/referral-loyalty/referrals/code/${code}`));
  },
  getReferralsByReferrer: async ({ apiGet }, use) => {
    await use((referrerId: string) => apiGet(`/api/referral-loyalty/referrals/user/${referrerId}`));
  },
  completeReferral: async ({ apiPost }, use) => {
    await use((referralCode: string, referredId: string, bookingId: string) => {
      const params = new URLSearchParams({ referralCode, referredId, bookingId });
      return apiPost(`/api/referral-loyalty/referrals/complete?${params.toString()}`);
    });
  },
  getWallet: async ({ apiGet }, use) => {
    await use((userId: string) => apiGet(`/api/referral-loyalty/wallet/${userId}`));
  },
  addCredits: async ({ apiPost }, use) => {
    await use((userId: string, amount: number, type: string, description: string, referenceId?: string) => {
      const params = new URLSearchParams({ amount: String(amount), type, description });
      if (referenceId) params.append('referenceId', referenceId);
      return apiPost(`/api/referral-loyalty/wallet/${userId}/credits/add?${params.toString()}`);
    });
  },
  getTransactions: async ({ apiGet }, use) => {
    await use((userId: string) => apiGet(`/api/referral-loyalty/wallet/${userId}/transactions`));
  },

  // SEO
  getSeoPage: async ({ apiGet }, use) => {
    await use((slug: string) => apiGet(`/api/seo/pages/${slug}`));
  },
  listSeoPages: async ({ apiGet }, use) => {
    await use((pageType: string, region: string) => apiGet(`/api/seo/pages?pageType=${pageType}&region=${region}`));
  },
  createSeoPage: async ({ apiPost }, use) => {
    await use((page: any) => apiPost('/api/seo/pages', page));
  },
  updateSeoPage: async ({ apiPut }, use) => {
    await use((id: string, page: any) => apiPut(`/api/seo/pages/${id}`, page));
  },
  listSitemapUrls: async ({ apiGet }, use) => {
    await use(() => apiGet('/api/seo/sitemap'));
  },
  addSitemapUrl: async ({ apiPost }, use) => {
    await use((url: any) => apiPost('/api/seo/sitemap', url));
  },

  // Admin Analytics
  getFunnelMetrics: async ({ apiGet }, use) => {
    await use((startDate: string, endDate: string, region?: string) => {
      const params = new URLSearchParams({ startDate, endDate });
      if (region) params.append('region', region);
      return apiGet(`/api/admin/analytics/funnel?${params.toString()}`);
    });
  },
  getCohortRetention: async ({ apiGet }, use) => {
    await use((cohortMonth?: string, region?: string) => {
      const params = new URLSearchParams();
      if (cohortMonth) params.append('cohortMonth', cohortMonth);
      if (region) params.append('region', region);
      return apiGet(`/api/admin/analytics/cohort?${params.toString()}`);
    });
  },
  getLtvMetrics: async ({ apiGet }, use) => {
    await use(() => apiGet('/api/admin/analytics/ltv'));
  },
});

export { test };
export { expect } from '@playwright/test';