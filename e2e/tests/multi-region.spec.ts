import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';
import { TravellerPage } from '../pages/traveller.page';

test.describe('multi-region traveller', () => {
  test.use({ storageState: contexts.traveller });

  test('mysuru region smoke: map, trip, itineraries', async ({ page }) => {
    const traveller = new TravellerPage(page);
    await traveller.goto();
    await traveller.planMysuruTrip(2);
    const cards = page.locator('[data-testid^="itinerary-card-"]');
    expect(await cards.count()).toBeGreaterThanOrEqual(1);
    await expect(page.getByTestId('nearby-providers')).toBeVisible();
  });
});

test('landing loads live region cards from API', async ({ page }) => {
  await page.goto('/');
  await expect(page.getByTestId('landing-region-cards')).toBeVisible({ timeout: 15_000 });
  await expect(page.getByTestId('region-card-coorg')).toBeVisible();
});
