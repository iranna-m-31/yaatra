import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';

test.describe('provider onboarding persistence', () => {
  test.use({ storageState: contexts.fallbackProvider });

  test('onboarding step survives reload', async ({ page }) => {
    // Onboarding step is server-persisted and not cleared by resetE2eData, so reset
    // it to step 0 first to keep this test deterministic across repeated runs.
    await page.goto('/provider/onboarding');
    const token = await page.evaluate(() => localStorage.getItem('yaatraa_token'));
    await page.request.patch('/api/providers/me/onboarding', {
      headers: { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' },
      data: { step: 0 }
    });
    await page.reload();
    await expect(page.getByTestId('provider-onboarding')).toBeVisible();
    await expect(page.getByText('Step 1 of 5')).toBeVisible();
    await page.getByTestId('onboarding-next').click();
    await expect(page.getByText('Step 2 of 5')).toBeVisible();
    await page.getByTestId('onboarding-next').click();
    await expect(page.getByText('Step 3 of 5')).toBeVisible();
    await page.reload();
    await expect(page.getByText('Step 3 of 5')).toBeVisible({ timeout: 15_000 });
  });
});
