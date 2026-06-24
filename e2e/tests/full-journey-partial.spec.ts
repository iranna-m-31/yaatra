import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';
import { resetE2eData } from '../fixtures/reset';
import { openSerialSession } from '../fixtures/serial-session';
import { AdminPage } from '../pages/admin.page';
import { TravellerPage } from '../pages/traveller.page';
import { ProviderPage } from '../pages/provider.page';

test.describe.configure({ mode: 'serial' });

test('full PM journey with partial booking', async () => {
  test.setTimeout(240_000);
  await resetE2eData();
  const session = await openSerialSession();

  await test.step('Admin approves KYC', async () => {
    const adminPage = await session.useRole(contexts.admin);
    const admin = new AdminPage(adminPage);
    await admin.goto();
    await admin.approveAllPendingKyc();
  });

  let bookingUrl = '';

  await test.step('Traveller plans Coorg trip and selects plan', async () => {
    const travellerPage = await session.useRole(contexts.traveller);
    const traveller = new TravellerPage(travellerPage);
    await traveller.goto();
    await expect(travellerPage.getByTestId('trip-map')).toBeVisible();
    await expect(travellerPage.getByTestId('places-loaded').first()).toBeAttached({ timeout: 30_000 });
    await traveller.planCoorgTrip(3);
    await traveller.selectBalancedPlan();
  });

  await test.step('Traveller books and dispatches', async () => {
    const travellerPage = session.page!;
    const traveller = new TravellerPage(travellerPage);
    await traveller.bookAndDispatch();
    bookingUrl = travellerPage.url();
    await expect(travellerPage.getByTestId('booking-status-chip')).toContainText('DISPATCHING', {
      timeout: 15_000
    });
  });

  await test.step('Stay provider accepts', async () => {
    const stayPage = await session.useRole(contexts.stayProvider);
    const stayProvider = new ProviderPage(stayPage);
    await stayProvider.goto();
    await stayProvider.acceptFirstStayRequest();
  });

  await test.step('Transport provider declines', async () => {
    const transportPage = await session.useRole(contexts.transportProvider);
    const transportProvider = new ProviderPage(transportPage);
    await transportProvider.goto();
    await transportProvider.declineFirstTransportRequest();
  });

  await test.step('Traveller partial confirms and gets PDF', async () => {
    const travellerPage = await session.useRole(contexts.traveller);
    await travellerPage.goto(bookingUrl);
    const traveller = new TravellerPage(travellerPage);
    await traveller.waitForPartialConfirm();
    await traveller.partialConfirm();
    await expect(travellerPage.getByTestId('booking-status-chip')).toContainText(
      'PARTIALLY_CONFIRMED',
      { timeout: 30_000 }
    );
    await traveller.waitForPdf();
  });

  await test.step('Traveller cancels booking', async () => {
    const travellerPage = session.page!;
    await travellerPage.getByTestId('cancel-booking').click();
    await expect(travellerPage.getByTestId('booking-status-chip')).toContainText('CANCELLED', {
      timeout: 30_000
    });
  });

  await session.close();
});
