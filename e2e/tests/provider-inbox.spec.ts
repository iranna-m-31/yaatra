import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';
import { resetE2eData } from '../fixtures/reset';
import { openSerialSession } from '../fixtures/serial-session';
import { TravellerPage } from '../pages/traveller.page';
import { ProviderPage } from '../pages/provider.page';

test('each provider sees only their inbox after dispatch', async () => {
  test.setTimeout(120_000);
  await resetE2eData();
  const session = await openSerialSession();

  await test.step('Traveller books and dispatches', async () => {
    const travellerPage = await session.useRole(contexts.traveller);
    const traveller = new TravellerPage(travellerPage);
    await traveller.goto();
    await traveller.planCoorgTrip(2);
    await traveller.selectBalancedPlan();
    await traveller.bookAndDispatch();
  });

  await test.step('Stay provider inbox', async () => {
    const stayPage = await session.useRole(contexts.stayProvider);
    const stay = new ProviderPage(stayPage);
    await stay.goto();
    await expect(stayPage.locator('[data-testid^="provider-request-"]', { hasText: 'STAY' })).toHaveCount(
      1
    );
    await expect(stayPage.locator('[data-testid^="provider-request-"]', { hasText: 'TRANSPORT' })).toHaveCount(
      0
    );
  });

  await test.step('Transport provider inbox', async () => {
    const transportPage = await session.useRole(contexts.transportProvider);
    const transport = new ProviderPage(transportPage);
    await transport.goto();
    await expect(
      transportPage.locator('[data-testid^="provider-request-"]', { hasText: 'TRANSPORT' })
    ).toHaveCount(1);
    await expect(
      transportPage.locator('[data-testid^="provider-request-"]', { hasText: 'STAY' })
    ).toHaveCount(0);
  });

  await session.close();
});
