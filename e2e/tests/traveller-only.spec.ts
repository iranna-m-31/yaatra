import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';
import { LandingPage } from '../pages/landing.page';
import { RegisterPage } from '../pages/register.page';
import { TravellerPage } from '../pages/traveller.page';

test.describe('authenticated traveller', () => {
  test.use({ storageState: contexts.traveller });

  test('traveller smoke: map, trip, itineraries', async ({ page }) => {
    const traveller = new TravellerPage(page);
    await traveller.goto();
    await expect(page.getByTestId('trip-map')).toBeVisible();
    await expect(page.getByTestId('trip-steps')).toBeVisible();
    await expect(page.getByTestId('plan-tab')).toBeVisible();
    await traveller.planCoorgTrip(2);
    const cards = page.locator('[data-testid^="itinerary-card-"]');
    expect(await cards.count()).toBeGreaterThanOrEqual(1);
  });

  test('map undo and clear route', async ({ page }) => {
    const traveller = new TravellerPage(page);
    await traveller.goto();
    await traveller.ensureCoorgRegion();
    await traveller.addDemoRoute();
    await expect(page.getByTestId('create-trip')).toBeEnabled();
    await page.getByTestId('undo-stop').click();
    await page.getByTestId('clear-route').click();
    await expect(page.getByTestId('create-trip')).toBeDisabled();
  });

  test('bookings tab shows booking list container', async ({ page }) => {
    const traveller = new TravellerPage(page);
    await traveller.goto();
    await page.getByTestId('bookings-tab').click();
    await expect(page.getByTestId('booking-list')).toBeVisible();
  });
});

test('auth guard redirects unauthenticated users', async ({ page }) => {
  await page.goto('/traveller');
  await expect(page).toHaveURL(/\/login/, { timeout: 10_000 });
  await expect(page.getByTestId('login-page')).toBeVisible();
});

test('landing page shows hero and B2C CTAs', async ({ page }) => {
  await page.goto('/');
  await expect(page.getByTestId('landing-hero')).toBeVisible();
  await expect(page.getByTestId('landing-cta')).toBeVisible();
  await expect(page.getByTestId('landing-become-provider')).toBeVisible();
  await expect(page.getByTestId('landing-free-platform')).toBeVisible();
  await expect(page.getByTestId('app-title')).toBeVisible();
});

test('start planning goes to traveller-only register', async ({ page }) => {
  const landing = new LandingPage(page);
  await landing.goto();
  await landing.clickStartPlanning();
  await expect(page).toHaveURL(/\/register\/traveller/);
  const register = new RegisterPage(page);
  await register.expectTravellerRegister();
});

test('become provider dialog links to provider register', async ({ page }) => {
  const landing = new LandingPage(page);
  await landing.goto();
  await landing.goToProviderRegisterFromDialog();
  const register = new RegisterPage(page);
  await register.expectProviderRegister();
});

test('nav shows start planning and for providers when logged out', async ({ page }) => {
  await page.goto('/');
  await expect(page.getByTestId('nav-register')).toBeVisible();
  await expect(page.getByTestId('nav-for-providers')).toBeVisible();
  await page.getByTestId('nav-for-providers').click();
  await expect(page).toHaveURL(/\/register\/provider/);
});
