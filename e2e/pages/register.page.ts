import { Page, expect } from '@playwright/test';

export class RegisterPage {
  constructor(private page: Page) {}

  async gotoTraveller() {
    await this.page.goto('/register/traveller');
    await this.expectTravellerRegister();
  }

  async gotoProvider() {
    await this.page.goto('/register/provider');
    await this.expectProviderRegister();
  }

  async expectTravellerRegister() {
    await expect(this.page.getByTestId('register-page')).toBeVisible();
    await expect(this.page.getByTestId('register-display-name')).toBeVisible();
    await expect(this.page.getByTestId('register-business-name')).toHaveCount(0);
  }

  async expectProviderRegister() {
    await expect(this.page.getByTestId('register-page')).toBeVisible();
    await expect(this.page.getByTestId('register-business-name')).toBeVisible();
    await expect(this.page.getByTestId('register-category')).toBeVisible();
  }

  async registerTraveller(email: string, password: string, displayName?: string) {
    await this.page.getByTestId('register-email').fill(email);
    await this.page.getByTestId('register-password').fill(password);
    if (displayName) {
      await this.page.getByTestId('register-display-name').fill(displayName);
    }
    await this.page.getByTestId('register-submit').click();
    await expect(this.page.getByTestId('traveller-home')).toBeVisible({ timeout: 20_000 });
  }

  async registerProvider(
    email: string,
    password: string,
    businessName: string,
    region = 'Coorg',
    category: 'STAY' | 'TRANSPORT' = 'STAY'
  ) {
    await this.page.getByTestId('register-email').fill(email);
    await this.page.getByTestId('register-password').fill(password);
    await this.page.getByTestId('register-business-name').fill(businessName);
    await this.page.getByTestId('register-region').click();
    await this.page.getByRole('option', { name: region }).click();
    await this.page.getByTestId('register-category').click();
    await this.page
      .getByRole('option', { name: category === 'STAY' ? /Stay provider/ : /Vehicle/ })
      .click();
    await this.page.getByTestId('register-submit').click();
    await expect(this.page.getByTestId('provider-onboarding')).toBeVisible({ timeout: 20_000 });
  }

  async goToLogin() {
    await this.page.getByTestId('go-login').click();
  }

  async goToProviderRegister() {
    await this.page.getByTestId('go-provider-register').click();
    await this.expectProviderRegister();
  }

  async goToTravellerRegister() {
    await this.page.getByTestId('go-traveller-register').click();
    await this.expectTravellerRegister();
  }
}
