import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';

test.describe('AI feature flag UI', () => {
  test.use({ storageState: contexts.traveller });

  test('traveller home shows AI status chip', async ({ page }) => {
    await page.goto('/traveller');
    await expect(page.getByTestId('ai-status')).toBeVisible();
    const featuresRes = await page.request.get('/api/config/features');
    expect(featuresRes.ok()).toBeTruthy();
    const features = await featuresRes.json();
    const aiStatus = page.getByTestId('ai-status');
    if (features.aiChat || features.aiEnrichment) {
      await expect(aiStatus).toContainText('AI plans: on');
    } else {
      await expect(aiStatus).toContainText('AI assistant');
    }
  });

  test('clicking AI status opens assistant drawer', async ({ page }) => {
    await page.goto('/traveller');
    await page.getByTestId('ai-status').click();
    await expect(page.getByTestId('ai-assistant-panel')).toBeVisible();
  });
});
