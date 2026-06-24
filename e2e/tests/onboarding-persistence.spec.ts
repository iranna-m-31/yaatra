import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';

test.describe('provider onboarding persistence', () => {
  test.use({ storageState: contexts.fallbackProvider });

  test('onboarding step survives reload', async ({ page }) => {
    await page.goto('/provider/onboarding');
    await expect(page.getByTestId('provider-onboarding')).toBeVisible();
    await page.getByTestId('onboarding-next').click();
    await page.getByTestId('onboarding-next').click();
    await expect(page.getByText('Step 3 of 5')).toBeVisible();
    await page.reload();
    await expect(page.getByText('Step 3 of 5')).toBeVisible({ timeout: 15_000 });
  });
});
