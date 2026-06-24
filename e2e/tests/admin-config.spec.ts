import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';
import { AdminPage } from '../pages/admin.page';

test.use({ storageState: contexts.admin });

test('admin KYC approval', async ({ page }) => {
  const admin = new AdminPage(page);
  await admin.goto();
  await expect(page.getByTestId('free-platform-notice')).toBeVisible();
  const pending = page.locator('[data-testid^="kyc-row-"]');
  if ((await pending.count()) > 0) {
    await admin.approveAllPendingKyc();
    await expect(page.getByTestId('kyc-empty')).toBeVisible();
  }
});
