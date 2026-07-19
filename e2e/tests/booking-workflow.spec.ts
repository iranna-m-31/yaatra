import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';
import { resetE2eData } from '../fixtures/reset';
import { openSerialSession } from '../fixtures/serial-session';
import { TravellerPage } from '../pages/traveller.page';
import { ProviderPage } from '../pages/provider.page';

test.describe.configure({ mode: 'serial' });

test('booking workflow creates provider requests and confirms', async () => {
  test.setTimeout(240_000);
  await resetE2eData();
  const session = await openSerialSession();

  let bookingId = '';
  let bookingUrl = '';

  await test.step('Traveller creates trip and dispatches booking', async () => {
    const travellerPage = await session.useRole(contexts.traveller);
    const traveller = new TravellerPage(travellerPage);
    await traveller.goto();
    await traveller.planCoorgTrip(2);
    await traveller.selectBalancedPlan();
    await traveller.bookAndDispatch();
    bookingUrl = travellerPage.url();

    const statusChip = travellerPage.getByTestId('booking-status-chip');
    await expect(statusChip).toBeVisible({ timeout: 30_000 });

    // Dispatch to providers is async (via Restate). Wait for the requests to be
    // created before asserting on them, otherwise the query races ahead of dispatch.
    await traveller.waitForBookingRequests(2);

    const token = await travellerPage.evaluate(() => localStorage.getItem('yaatraa_token'));
    const bookingsRes = await travellerPage.request.get('/api/bookings?portal_id=yaatraa', {
      headers: { Authorization: `Bearer ${token}`, Accept: 'application/vnd.api+json' }
    });
    expect(bookingsRes.ok()).toBeTruthy();
    const body = await bookingsRes.json();
    bookingId = body.data?.[0]?.id;
    expect(bookingId).toBeTruthy();

    const filter = encodeURIComponent(
      JSON.stringify({ field: 'bookingId', operator: '=', value: bookingId })
    );
    const requestsRes = await travellerPage.request.get(
      `/api/booking-requests?portal_id=yaatraa&filter=${filter}`,
      { headers: { Authorization: `Bearer ${token}`, Accept: 'application/vnd.api+json' } }
    );
    expect(requestsRes.ok()).toBeTruthy();
    const requests = await requestsRes.json();
    expect((requests.data || []).length).toBeGreaterThanOrEqual(2);
  });

  await test.step('Providers accept requests', async () => {
    const stayPage = await session.useRole(contexts.stayProvider);
    const stay = new ProviderPage(stayPage);
    await stay.goto();
    await stay.acceptFirstStayRequest();

    const transportPage = await session.useRole(contexts.transportProvider);
    const transport = new ProviderPage(transportPage);
    await transport.goto();
    await transport.acceptFirstTransportRequest();
  });

  await test.step('Traveller confirms booking', async () => {
    const travellerPage = await session.useRole(contexts.traveller);
    await travellerPage.goto(bookingUrl);
    const traveller = new TravellerPage(travellerPage);
    await traveller.waitForFullConfirm();
    await traveller.fullConfirm();
    await expect(travellerPage.getByTestId('booking-status-chip')).toContainText('CONFIRMED', {
      timeout: 30_000
    });
  });

  await test.step('Traveller cancels confirmed booking', async () => {
    const travellerPage = await session.useRole(contexts.traveller);
    const cancelBtn = travellerPage.getByTestId('cancel-booking');
    if (await cancelBtn.isVisible()) {
      await cancelBtn.click();
      await expect(travellerPage.getByTestId('booking-status-chip')).toContainText('CANCELLED', {
        timeout: 30_000
      });
    }
  });

  await session.close();
});
