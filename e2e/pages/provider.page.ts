import { Page, expect } from '@playwright/test';

export class ProviderPage {
  constructor(private page: Page) {}

  async goto() {
    await this.page.goto('/provider');
    await expect(this.page.getByTestId('provider-dashboard')).toBeVisible({ timeout: 15_000 });
  }

  async reloadInbox() {
    await this.page.reload();
    await expect(this.page.getByTestId('provider-dashboard')).toBeVisible({ timeout: 15_000 });
  }

  async waitForRequest(category: 'STAY' | 'TRANSPORT', timeoutMs = 60_000) {
    const card = this.page
      .locator('[data-testid^="provider-request-"]', { hasText: category })
      .first();
    await expect
      .poll(
        async () => {
          if ((await card.count()) === 0) {
            await this.page.reload();
            await expect(this.page.getByTestId('provider-dashboard')).toBeVisible({ timeout: 10_000 });
            await this.page.getByTestId('inbox-filter-all').click().catch(() => {});
          }
          return card.count();
        },
        { timeout: timeoutMs, intervals: [2000, 3000, 5000] }
      )
      .toBeGreaterThan(0);
    return card;
  }

  async acceptFirstStayRequest() {
    const card = await this.waitForRequest('STAY');
    const id = (await card.getAttribute('data-testid'))!.replace('provider-request-', '');
    await card.getByTestId(`accept-${id}`).click();
  }

  async declineFirstTransportRequest() {
    const card = this.page
      .locator('[data-testid^="provider-request-"]', { hasText: 'TRANSPORT' })
      .first();
    await card.waitFor({ timeout: 60_000 });
    const id = (await card.getAttribute('data-testid'))!.replace('provider-request-', '');
    await card.getByTestId(`decline-${id}`).click();
  }

  async acceptFirstTransportRequest() {
    const card = await this.waitForRequest('TRANSPORT');
    const id = (await card.getAttribute('data-testid'))!.replace('provider-request-', '');
    await card.getByTestId(`accept-${id}`).click();
  }

  async counterFirstStayRequest(price: string) {
    const card = await this.waitForRequest('STAY');
    const id = (await card.getAttribute('data-testid'))!.replace('provider-request-', '');
    await card.getByTestId(`counter-${id}`).click();
    await this.page.getByTestId('counter-dialog').waitFor();
    await this.page.getByTestId('counter-price').fill(price);
    await this.page.getByTestId('counter-submit').click();
  }

  async cycleInboxFilters() {
    for (const filter of ['pending', 'accepted', 'all'] as const) {
      await this.page.getByTestId(`inbox-filter-${filter}`).click();
    }
  }

  /** Opens counter-offer dialog and cancels — exercises UI without changing request state. */
  async previewCounterOffer() {
    const card = this.page.locator('[data-testid^="provider-request-"]').first();
    if (!(await card.isVisible().catch(() => false))) return;
    const id = (await card.getAttribute('data-testid'))!.replace('provider-request-', '');
    await card.getByTestId(`counter-${id}`).click();
    await this.page.getByTestId('counter-dialog').waitFor();
    await this.page.getByRole('button', { name: 'Cancel' }).click();
    await expect(this.page.getByTestId('counter-dialog')).toBeHidden();
  }

  async exploreRequestCardActions() {
    const card = this.page.locator('[data-testid^="provider-request-"]').first();
    if (!(await card.isVisible().catch(() => false))) return;
    const id = (await card.getAttribute('data-testid'))!.replace('provider-request-', '');
    await card.getByTestId(`counter-${id}`).click();
    await this.page.getByTestId('counter-dialog').waitFor();
    await this.page.getByRole('button', { name: 'Cancel' }).click();
    await expect(this.page.getByTestId('counter-dialog')).toBeHidden();
  }

  async logout() {
    await this.page.getByTestId('logout-button').click();
    await expect(this.page.getByTestId('nav-login')).toBeVisible({ timeout: 10_000 });
  }
}
