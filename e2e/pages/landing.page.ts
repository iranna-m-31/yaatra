import { Page, expect } from '@playwright/test';

export class LandingPage {
  constructor(private page: Page) {}

  async goto() {
    await this.page.goto('/');
  }

  async clickStartPlanning() {
    await this.page.getByTestId('landing-cta').click();
  }

  async openBecomeProviderDialog() {
    await this.page.getByTestId('landing-become-provider').click();
    await expect(this.page.getByTestId('become-provider-dialog')).toBeVisible();
  }

  async goToProviderRegisterFromDialog() {
    await this.openBecomeProviderDialog();
    await this.page.getByTestId('become-provider-register').click();
    await expect(this.page).toHaveURL(/\/register\/provider/);
  }

  async exploreLanding() {
    await expect(this.page.getByTestId('landing-hero')).toBeVisible();
    await expect(this.page.getByTestId('landing-free-platform')).toBeVisible();
    await expect(this.page.getByTestId('landing-region-cards')).toBeVisible();
    for (const region of ['coorg', 'ooty', 'hampi', 'mysuru']) {
      const card = this.page.getByTestId(`region-card-${region}`);
      if (await card.isVisible().catch(() => false)) {
        await card.scrollIntoViewIfNeeded();
        await card.click();
      }
    }
    await this.openBecomeProviderDialog();
    await this.page.keyboard.press('Escape');
  }

  async clickSignIn() {
    await this.page.getByTestId('landing-hero').getByRole('link', { name: 'Sign in' }).click();
    await expect(this.page.getByTestId('login-page')).toBeVisible();
  }

  async exploreNavLinks() {
    const register = this.page.getByTestId('nav-register');
    if (await register.isVisible().catch(() => false)) {
      await register.click();
      await expect(this.page).toHaveURL(/\/register\/traveller/);
      await this.page.goBack();
    }
    const login = this.page.getByTestId('nav-login');
    if (await login.isVisible().catch(() => false)) {
      await login.click();
      await expect(this.page.getByTestId('login-page')).toBeVisible();
      await this.page.goBack();
    }
  }
}
