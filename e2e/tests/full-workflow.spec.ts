import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';
import { resetE2eData } from '../fixtures/reset';
import { openSerialSession } from '../fixtures/serial-session';
import { AdminPage } from '../pages/admin.page';
import { TravellerPage } from '../pages/traveller.page';
import { ProviderPage } from '../pages/provider.page';

test.describe.configure({ mode: 'serial' });

test.describe('full traveller workflow', () => {
  test('map route → return loop → trip → book → providers accept → confirm → PDF', async () => {
    test.setTimeout(300_000);
    await resetE2eData();
    const session = await openSerialSession();

    await test.step('Admin approves pending KYC', async () => {
      const adminPage = await session.useRole(contexts.admin);
      const admin = new AdminPage(adminPage);
      await admin.goto();
      await admin.approveAllPendingKyc();
    });

    let bookingUrl = '';

    await test.step('Traveller plans on map (region from map picks) and books', async () => {
      const travellerPage = await session.useRole(contexts.traveller);
      const traveller = new TravellerPage(travellerPage);
      await traveller.goto();

      await expect(travellerPage.getByTestId('map-region-hint')).toBeVisible();
      await expect(travellerPage.getByTestId('state-select')).toHaveCount(0);
      await expect(travellerPage.getByTestId('region-select')).toHaveCount(0);
      await expect(travellerPage.getByText('Round trip', { exact: true })).toHaveCount(0);

      await traveller.planCoorgTrip(3, true);
      await expect(travellerPage.getByTestId('detected-region')).toContainText('Coorg');
      await expect(travellerPage.getByTestId('loop-closed')).toBeVisible();
      await traveller.selectBalancedPlan();
      await traveller.bookAndDispatch();
      await traveller.waitForBookingRequests(2);
      bookingUrl = travellerPage.url();
      await expect(travellerPage.getByTestId('booking-status')).toBeVisible();
    });

    await test.step('Stay provider accepts', async () => {
      const stayPage = await session.useRole(contexts.stayProvider);
      const stayProvider = new ProviderPage(stayPage);
      await stayProvider.goto();
      await stayProvider.acceptFirstStayRequest();
    });

    await test.step('Transport provider accepts', async () => {
      const transportPage = await session.useRole(contexts.transportProvider);
      const transportProvider = new ProviderPage(transportPage);
      await transportProvider.goto();
      await transportProvider.reloadInbox();
      await transportProvider.acceptFirstTransportRequest();
    });

    await test.step('Traveller fully confirms and gets PDF', async () => {
      const travellerPage = await session.useRole(contexts.traveller);
      await travellerPage.goto(bookingUrl);
      const traveller = new TravellerPage(travellerPage);
      await traveller.waitForFullConfirm();
      await traveller.fullConfirm();
      await expect(travellerPage.getByTestId('booking-status-chip')).toContainText('CONFIRMED', {
        timeout: 30_000
      });
      await traveller.waitForPdf();
    });

    await session.close();
  });
});
