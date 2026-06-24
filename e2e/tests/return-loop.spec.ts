import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';
import { resetE2eData } from '../fixtures/reset';
import { TravellerPage } from '../pages/traveller.page';

test.describe('map return loop', () => {
  test.use({ storageState: contexts.traveller });

  test('return to start closes loop back to origin', async ({ page }) => {
    test.setTimeout(90_000);
    await resetE2eData();
    const traveller = new TravellerPage(page);
    await traveller.goto();
    await traveller.waitForPlaces();

    await traveller.clickPlacePicker('Coorg', 0);
    await expect(page.getByTestId('detected-region')).toContainText('Coorg');
    await expect(page.getByTestId('stop-item-0')).toBeVisible();

    await traveller.clickPlacePicker('Coorg', 1);
    await expect(page.getByTestId('stop-item-1')).toBeVisible();
    await expect(page.getByTestId('return-to-start')).toBeVisible();

    await page.getByTestId('return-to-start').click();
    await expect(page.getByTestId('loop-closed')).toBeVisible();
    await expect(page.getByTestId('stop-item-2')).toBeVisible();
    await expect(page.getByTestId('stop-list')).toContainText('(return)');
    await expect(page.getByTestId('create-trip')).toBeEnabled({ timeout: 15_000 });

    await expect(page.getByTestId('state-select')).toHaveCount(0);
    await expect(page.getByTestId('region-select')).toHaveCount(0);
    await expect(page.getByText('Round trip', { exact: true })).toHaveCount(0);
  });
});
