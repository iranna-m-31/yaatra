import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';
import { AdminPage } from '../pages/admin.page';

test.use({ storageState: contexts.admin });

test.describe('admin catalog UX', () => {
  test('catalog tab loads seeded regions and places', async ({ page, request }) => {
    await page.goto('/');
    const token = await page.evaluate(() => localStorage.getItem('yaatraa_token'));
    const regionsRes = await request.get('/api/admin/catalog/regions', {
      headers: { Authorization: `Bearer ${token}` }
    });
    expect(regionsRes.ok()).toBeTruthy();
    const regionsBody = await regionsRes.json();
    expect((regionsBody.regions || []).some((r: { name: string }) => r.name === 'Coorg')).toBeTruthy();

    const admin = new AdminPage(page);
    await admin.goto();
    await admin.openCatalogTab();
    await expect(page.getByTestId('catalog-regions-table')).toContainText('Coorg', { timeout: 15_000 });
    await expect(page.getByTestId('catalog-places-table')).toContainText('Coorg', { timeout: 15_000 });
  });

  test('catalog tab refreshes when re-selected after API update', async ({ page, request }) => {
    await page.goto('/');
    const token = await page.evaluate(() => localStorage.getItem('yaatraa_token'));
    expect(token).toBeTruthy();

    const uniqueName = `Playwrightville-${Date.now()}`;
    const createRes = await request.post('/api/admin/catalog/regions', {
      headers: {
        Authorization: `Bearer ${token}`,
        'Content-Type': 'application/json'
      },
      data: {
        name: uniqueName,
        state: 'Karnataka',
        centroidLat: 12.9,
        centroidLng: 77.5,
        defaultRadiusKm: 20,
        status: 'PREVIEW'
      }
    });
    expect(createRes.ok()).toBeTruthy();

    const admin = new AdminPage(page);
    await admin.goto();
    await admin.openCatalogTab();
    await expect(page.getByTestId('catalog-regions-table')).toContainText(uniqueName, { timeout: 15_000 });

    await page.getByTestId('admin-tab-kyc').click();
    await admin.openCatalogTab();
    await expect(page.getByTestId('catalog-regions-table')).toContainText(uniqueName, { timeout: 15_000 });
  });
});
