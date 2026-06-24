import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';
import { TravellerPage } from '../pages/traveller.page';

test.describe('region data sync — public', () => {
  test('landing shows live regions from API including Mysuru when live', async ({ page }) => {
    const regionsRes = await page.request.get('/api/config/regions');
    const liveNames = ((await regionsRes.json()).regions || [])
      .filter((r: { status?: string }) => !r.status || r.status === 'LIVE')
      .map((r: { name: string }) => r.name);

    await page.goto('/');
    await expect(page.getByTestId('landing-region-cards')).toBeVisible({ timeout: 15_000 });
    await expect(page.getByTestId('region-card-coorg')).toBeVisible();
    if (liveNames.includes('Mysuru')) {
      await expect(page.getByTestId('region-card-mysuru')).toBeVisible();
    }
  });

  test('configs and regions API expose live pilot destinations', async ({ page }) => {
    const configs = await page.request.get('/configs');
    expect(configs.ok()).toBeTruthy();
    const body = await configs.json();
    const pilotRegions: string[] = body.pilotRegions || [];

    const regionsRes = await page.request.get('/api/config/regions');
    expect(regionsRes.ok()).toBeTruthy();
    const regionsBody = await regionsRes.json();
    const liveNames = (regionsBody.regions || [])
      .filter((r: { status?: string }) => !r.status || r.status === 'LIVE')
      .map((r: { name: string }) => r.name);

    expect(liveNames.length).toBeGreaterThan(0);
    expect(liveNames).toContain('Coorg');

    await page.goto('/');
    for (const region of ['Coorg', 'Mysuru']) {
      if (liveNames.includes(region)) {
        await expect(page.getByTestId(`region-card-${region.toLowerCase()}`)).toBeVisible();
      }
    }
    if (pilotRegions.length) {
      expect(pilotRegions).toContain('Coorg');
    }
  });
});

test.describe('region data sync — traveller', () => {
  test.use({ storageState: contexts.traveller });

  test('traveller detects Mysuru from map selection', async ({ page }) => {
    const traveller = new TravellerPage(page);
    await traveller.goto();
    await traveller.selectPlaceInRegion('Mysuru');
    await expect(page.getByTestId('detected-region')).toContainText('Mysuru');
    await expect(page.getByTestId('nearby-providers')).toBeVisible();
    await expect(page.getByTestId('nearby-providers')).toContainText('Mysuru');
  });
});
