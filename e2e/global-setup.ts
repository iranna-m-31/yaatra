import { chromium, FullConfig } from '@playwright/test';
import fs from 'fs';
import path from 'path';

const baseURL = process.env.BASE_URL ?? 'http://localhost:8088';
const password = 'E2eTestPass123!';
const adminEmail = process.env.YAATRAA_ADMIN_EMAIL ?? 'e2e-admin@test.com';
const fixturesDir = path.join(__dirname, 'fixtures', 'storage');

type TestUser = {
  email: string;
  role: 'ADMIN' | 'TRAVELLER' | 'PROVIDER';
  providerId?: string;
  businessName?: string;
  region?: string;
  category?: 'STAY' | 'TRANSPORT';
  storageFile: string;
};

const USERS: TestUser[] = [
  { email: adminEmail, role: 'ADMIN', storageFile: 'admin.json' },
  { email: 'e2e-traveller@test.com', role: 'TRAVELLER', storageFile: 'traveller.json' },
  {
    email: 'e2e-stay@test.com',
    role: 'PROVIDER',
    businessName: 'E2E Stay Coorg',
    region: 'Coorg',
    category: 'STAY',
    providerId: 'prov-coorg-stay-01',
    storageFile: 'stay-provider.json'
  },
  {
    email: 'e2e-transport@test.com',
    role: 'PROVIDER',
    businessName: 'E2E Transport Coorg',
    region: 'Coorg',
    category: 'TRANSPORT',
    providerId: 'prov-coorg-trans-01',
    storageFile: 'transport-provider.json'
  },
  {
    email: 'e2e-transport2@test.com',
    role: 'PROVIDER',
    businessName: 'E2E Fallback Transport',
    region: 'Coorg',
    category: 'TRANSPORT',
    providerId: 'prov-coorg-trans-02',
    storageFile: 'fallback-provider.json'
  }
];

async function waitForHealth(timeoutMs = 120_000) {
  const start = Date.now();
  while (Date.now() - start < timeoutMs) {
    try {
      const res = await fetch(`${baseURL}/health`);
      if (res.ok) return;
    } catch {
      /* retry */
    }
    await new Promise((r) => setTimeout(r, 2000));
  }
  throw new Error(`Health check failed at ${baseURL}/health`);
}

async function registerRestate() {
  const handlerUrl = process.env.RESTATE_HANDLER_URL ?? 'http://localhost:9080';
  const deployUri = process.env.RESTATE_DEPLOY_URI ?? 'http://host.docker.internal:9080';
  try {
    await fetch('http://localhost:9070/deployments', {
      method: 'POST',
      headers: { 'content-type': 'application/json' },
      body: JSON.stringify({ uri: deployUri })
    });
  } catch {
    console.warn(`Restate registration skipped (handler ${handlerUrl} may not be reachable from Restate)`);
  }
}

async function registerOrLogin(user: TestUser): Promise<string> {
  if (user.role === 'ADMIN') {
    const loginRes = await fetch(`${baseURL}/api/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email: user.email, password })
    });
    if (!loginRes.ok) {
      throw new Error(`Failed to login admin ${user.email}: ${loginRes.status}`);
    }
    const body = await loginRes.json();
    return body.token as string;
  }

  const registerRes = await fetch(`${baseURL}/api/auth/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      email: user.email,
      password,
      displayName: user.email.split('@')[0],
      role: user.role,
      businessName: user.businessName,
      region: user.region,
      category: user.category
    })
  });

  let token: string;
  if (registerRes.ok) {
    const body = await registerRes.json();
    token = body.token as string;
  } else {
    const loginRes = await fetch(`${baseURL}/api/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email: user.email, password })
    });
    if (!loginRes.ok) {
      throw new Error(`Failed to auth ${user.email}: ${loginRes.status}`);
    }
    const body = await loginRes.json();
    token = body.token as string;
  }

  if (user.providerId) {
    const linkRes = await fetch(`${baseURL}/api/auth/link-provider`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`
      },
      body: JSON.stringify({ providerId: user.providerId })
    });
    if (linkRes.ok) {
      const linked = await linkRes.json();
      token = linked.token as string;
    }
  }

  return token;
}

async function saveStorageState(user: TestUser, token: string) {
  fs.mkdirSync(fixturesDir, { recursive: true });
  const browser = await chromium.launch();
  const context = await browser.newContext({ baseURL });
  const page = await context.newPage();
  await page.goto('/');
  await page.evaluate(
    ({ tokenValue, role }) => {
      localStorage.setItem('yaatraa_token', tokenValue);
      localStorage.setItem('yaatraa_role', role);
    },
    { tokenValue: token, role: user.role }
  );
  await context.storageState({ path: path.join(fixturesDir, user.storageFile) });
  await browser.close();
}

async function resetE2eData(adminToken: string) {
  await fetch(`${baseURL}/api/admin/e2e/reset?portal_id=yaatraa`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${adminToken}` }
  });
}

export default async function globalSetup(_config: FullConfig) {
  await waitForHealth();
  await registerRestate();

  let adminToken = '';
  for (const user of USERS) {
    const token = await registerOrLogin(user);
    if (user.role === 'ADMIN') adminToken = token;
    await saveStorageState(user, token);
  }

  if (adminToken) {
    await resetE2eData(adminToken);
  }
}
