import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';
import { resetE2eData } from '../fixtures/reset';
import { openSerialSession } from '../fixtures/serial-session';
import { TravellerPage } from '../pages/traveller.page';
import { ProviderPage } from '../pages/provider.page';

test('provider counter-offer flow', async () => {
  test.setTimeout(120_000);
  await resetE2eData();
  const session = await openSerialSession();

  await test.step('Traveller dispatches booking', async () => {
    const travellerPage = await session.useRole(contexts.traveller);
    const traveller = new TravellerPage(travellerPage);
    await traveller.goto();
    await traveller.planCoorgTrip(2);
    await traveller.selectBalancedPlan();
    await traveller.bookAndDispatch();
  });

  await test.step('Stay provider sends counter offer', async () => {
    const stayPage = await session.useRole(contexts.stayProvider);
    const stay = new ProviderPage(stayPage);
    await stay.goto();
    await stay.counterFirstStayRequest('2999');
    await expect(stayPage.getByTestId('provider-message')).toContainText('Counter offer sent', {
      timeout: 15_000
    });
  });

  await session.close();
});
