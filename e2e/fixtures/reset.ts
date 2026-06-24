import fs from 'fs';
import path from 'path';

const baseURL = process.env.BASE_URL ?? 'http://localhost:8088';

export async function resetE2eData() {
  const adminStorage = path.join(__dirname, 'storage', 'admin.json');
  const state = JSON.parse(fs.readFileSync(adminStorage, 'utf8'));
  const token = state.origins[0].localStorage.find((x: { name: string }) => x.name === 'yaatraa_token')
    ?.value;
  if (!token) {
    throw new Error('Admin token missing from storage fixture');
  }
  const res = await fetch(`${baseURL}/api/admin/e2e/reset?portal_id=yaatraa`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${token}` }
  });
  if (!res.ok) {
    throw new Error(`E2E reset failed: ${res.status}`);
  }
}
