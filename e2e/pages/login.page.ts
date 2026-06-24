import { Page, expect } from '@playwright/test';

export class LoginPage {
  constructor(private page: Page) {}

  async goto() {
    await this.page.goto('/login');
    await expect(this.page.getByTestId('login-page')).toBeVisible();
  }

  async gotoProviderPortal() {
    await this.page.goto('/login?portal=provider');
    await expect(this.page.getByTestId('login-page')).toBeVisible();
    await expect(this.page.getByText('Provider sign in')).toBeVisible();
  }

  async login(email: string, password: string) {
    await this.page.getByTestId('login-email').fill(email);
    await this.page.getByTestId('login-password').fill(password);
    await this.page.getByTestId('login-submit').click();
  }

  async goToRegister() {
    await this.page.getByTestId('go-register').click();
  }

  async goToProviderLogin() {
    await this.page.getByTestId('go-provider-login').click();
    await expect(this.page).toHaveURL(/portal=provider/);
  }

  async logout() {
    const logoutBtn = this.page.getByTestId('logout-button');
    if (await logoutBtn.isVisible().catch(() => false)) {
      await logoutBtn.click();
      await expect(this.page.getByTestId('nav-login')).toBeVisible({ timeout: 10_000 });
    }
  }
}
