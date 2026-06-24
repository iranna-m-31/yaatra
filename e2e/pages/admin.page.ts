import { Page, expect } from '@playwright/test';

export class AdminPage {
  constructor(private page: Page) {}

  async goto() {
    await this.page.goto('/admin');
    await expect(this.page.getByTestId('admin-panel')).toBeVisible();
  }

  async openCatalogTab() {
    await this.page.getByTestId('admin-tab-catalog').click();
    await expect(this.page.getByTestId('admin-catalog')).toBeVisible();
    await expect(this.page.getByTestId('catalog-loading')).toBeHidden({ timeout: 15_000 });
  }

  async approveAllPendingKyc() {
    for (;;) {
      const row = this.page.locator('[data-testid^="kyc-row-"]').first();
      if (!(await row.isVisible().catch(() => false))) break;
      const testId = await row.getAttribute('data-testid');
      if (!testId) break;
      const id = testId.replace('kyc-row-', '');
      await this.page.getByTestId(`approve-kyc-${id}`).click();
      await this.page.waitForTimeout(300);
    }
  }

  async openKycTab() {
    await this.page.getByTestId('admin-tab-kyc').click();
    await expect(this.page.getByTestId('kyc-queue')).toBeVisible();
  }

  async browseCatalog() {
    await this.openCatalogTab();
    await expect(this.page.getByTestId('catalog-regions-table')).toBeVisible();
    await expect(this.page.getByTestId('catalog-places-table')).toBeVisible();
  }

  async exploreAllTabs() {
    await this.openKycTab();
    await expect(this.page.getByTestId('free-platform-notice')).toBeVisible();
    await this.openCatalogTab();
    await this.openKycTab();
  }

  async logout() {
    await this.page.getByTestId('logout-button').click();
    await expect(this.page.getByTestId('nav-login')).toBeVisible({ timeout: 10_000 });
  }
}
