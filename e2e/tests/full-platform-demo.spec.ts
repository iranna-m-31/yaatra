import { test, expect } from '@playwright/test';
import { contexts } from '../fixtures/contexts';
import { openDemoSession } from '../fixtures/demo-session';
import { demoPause } from '../fixtures/demo-pause';
import { demoStep } from '../fixtures/demo-step';
import { resetE2eData } from '../fixtures/reset';
import { AdminPage } from '../pages/admin.page';
import { LandingPage } from '../pages/landing.page';
import { LoginPage } from '../pages/login.page';
import { ProviderPage } from '../pages/provider.page';
import { RegisterPage } from '../pages/register.page';
import { RestatePage } from '../pages/restate.page';
import { TravellerPage } from '../pages/traveller.page';

test.describe.configure({ mode: 'serial' });

const DEMO_PASSWORD = 'E2eTestPass123!';

let demoSession: Awaited<ReturnType<typeof openDemoSession>> | undefined;

test.afterEach(async ({}, testInfo) => {
  if (testInfo.status !== testInfo.expectedStatus && demoSession) {
    await demoSession.close().catch(() => {});
    demoSession = undefined;
  }
});

async function restateStep(
  session: Awaited<ReturnType<typeof openDemoSession>>,
  label: string,
  service?: string,
  handler?: string,
  minCount = 0
) {
  const restatePage = await session.openRole('restate');
  const restate = new RestatePage(restatePage);
  await restate.verifyStep(label, service, handler, minCount);
  return restate;
}

test('full platform demo — landing, auth, UI tour, booking, Restate, logout', async () => {
  test.setTimeout(600_000);
  await resetE2eData();
  demoSession = await openDemoSession();
  const session = demoSession;

  const demoEmail = `demo-traveller-${Date.now()}@e2e.test.com`;
  const demoProviderEmail = `demo-provider-${Date.now()}@e2e.test.com`;
  let bookingUrl = '';

  await demoStep('Open all Chrome windows — guest, Restate, admin, stay, transport', async () => {
    await session.openAllRoleWindows({
      adminStorage: contexts.admin,
      stayStorage: contexts.stayProvider,
      transportStorage: contexts.transportProvider
    });
    const guestPage = await session.focusRole('guest');
    await new LandingPage(guestPage).goto();
    await demoPause(guestPage);
  });

  await demoStep('Restate UI — idle before any workflow', async () => {
    await restateStep(session, 'before auth', 'ProviderDispatchOrchestrator', 'dispatch', 0);
  });

  await demoStep('Landing page — explore hero, regions, nav links, provider dialog', async () => {
    const guestPage = await session.focusRole('guest');
    const landing = new LandingPage(guestPage);
    await landing.exploreLanding();
    await landing.exploreNavLinks();
    await landing.clickStartPlanning();
    await expect(guestPage).toHaveURL(/\/register\/traveller/);
    await guestPage.goBack();
    await landing.clickSignIn();
    await guestPage.goBack();
    await landing.goToProviderRegisterFromDialog();
    await guestPage.goBack();
    await demoPause(guestPage);
  });

  await demoStep('Restate UI — still idle after landing exploration', async () => {
    await restateStep(session, 'after landing', 'ProviderDispatchOrchestrator', 'dispatch', 0);
  });

  await demoStep('Register new traveller account', async () => {
    const guestPage = await session.focusRole('guest');
    const register = new RegisterPage(guestPage);
    await register.gotoTraveller();
    await register.goToProviderRegister();
    await register.goToTravellerRegister();
    await register.goToLogin();
    await register.gotoTraveller();
    await register.registerTraveller(demoEmail, DEMO_PASSWORD, 'Demo Traveller');
    await demoPause(guestPage);
  });

  await demoStep('Restate UI — no dispatch yet after traveller register', async () => {
    await restateStep(session, 'after traveller register', 'ProviderDispatchOrchestrator', 'dispatch', 0);
  });

  await demoStep('Logout traveller and register new provider with onboarding', async () => {
    const guestPage = await session.focusRole('guest');
    await guestPage.getByTestId('logout-button').click();
    await expect(guestPage.getByTestId('nav-login')).toBeVisible();

    const register = new RegisterPage(guestPage);
    await register.gotoProvider();
    await register.registerProvider(
      demoProviderEmail,
      DEMO_PASSWORD,
      'Demo Hills Stay',
      'Coorg',
      'STAY'
    );

    for (let i = 0; i < 4; i++) {
      const back = guestPage.getByTestId('onboarding-back');
      if (i === 1 && (await back.isVisible().catch(() => false))) {
        await back.click();
        await guestPage.getByTestId('onboarding-next').click();
      }
      const next = guestPage.getByTestId('onboarding-next');
      if (await next.isVisible().catch(() => false)) {
        await next.click();
      }
    }
    await expect(guestPage.getByTestId('provider-kyc-pending')).toBeVisible();
    await demoPause(guestPage);
  });

  await demoStep('Restate UI — idle after provider onboarding', async () => {
    await restateStep(session, 'after provider onboarding', 'ProviderDispatchOrchestrator', 'dispatch', 0);
  });

  await demoStep('Login as new traveller — explore login navigation', async () => {
    const guestPage = await session.focusRole('guest');
    const login = new LoginPage(guestPage);
    await login.goto();
    await login.goToProviderLogin();
    await login.goToRegister();
    await login.goto();
    await login.login(demoEmail, DEMO_PASSWORD);
    await expect(guestPage.getByTestId('traveller-home')).toBeVisible();
    await demoPause(guestPage);
  });

  await demoStep('Restate UI — idle after login', async () => {
    await restateStep(session, 'after login', 'ProviderDispatchOrchestrator', 'dispatch', 0);
  });

  await demoStep('Admin window — KYC queue, catalog, approve pending', async () => {
    const adminPage = await session.focusRole('admin');
    const admin = new AdminPage(adminPage);
    await admin.goto();
    await admin.exploreAllTabs();
    await admin.approveAllPendingKyc();
    await admin.browseCatalog();
    await demoPause(adminPage);
  });

  await demoStep('Restate UI — still idle before dispatch', async () => {
    await restateStep(session, 'after admin KYC', 'ProviderDispatchOrchestrator', 'dispatch', 0);
  });

  await demoStep('Provider portal login as newly approved provider', async () => {
    const providerPage = await session.openRole('newProvider');
    const login = new LoginPage(providerPage);
    await login.gotoProviderPortal();
    await login.login(demoProviderEmail, DEMO_PASSWORD);
    await expect(providerPage.getByTestId('provider-dashboard')).toBeVisible({ timeout: 15_000 });
    await new ProviderPage(providerPage).cycleInboxFilters();
    await demoPause(providerPage);
  });

  await demoStep('Traveller — build route, plan trip, AI, UI tour', async () => {
    const travellerPage = await session.focusRole('guest');
    const traveller = new TravellerPage(travellerPage);
    await traveller.goto();
    await traveller.exploreNavLinks();
    await traveller.buildCoorgLoopRoute();
    await traveller.exploreMapFilters();
    await traveller.exploreTripPreferences();
    await traveller.exploreRouteControls();
    await traveller.exploreAiAssistant();
    await traveller.planCoorgTripGenerateOnly(3);
    await traveller.exploreAllItineraryCards();
    await traveller.viewFirstPlanSummary();
    await traveller.selectBalancedPlan();
    await demoPause(travellerPage);

    await restateStep(session, 'after plans generated — pre-dispatch', 'ProviderDispatchOrchestrator', 'dispatch', 0);
  });

  await demoStep('Book & dispatch — verify Restate dispatch orchestration', async () => {
    const travellerPage = await session.focusRole('guest');
    const traveller = new TravellerPage(travellerPage);
    await traveller.bookAndDispatch();
    await traveller.waitForBookingRequests(2, 60_000);
    bookingUrl = travellerPage.url();
    await traveller.exploreBookingTracker();
    await demoPause(travellerPage);

    const restate = await restateStep(session, 'after dispatch');
    await restate.verifyMilestone('ProviderDispatchOrchestrator', 'dispatch');
    await restate.verifyMilestone('ProviderRequestHandler', 'processRequest', 2);
  });

  await demoStep('Stay provider (Demo Hills Stay) — explore actions and accept', async () => {
    const stayPage = await session.focusRole('newProvider');
    const stayProvider = new ProviderPage(stayPage);
    await stayProvider.goto();
    await stayProvider.reloadInbox();
    await stayProvider.cycleInboxFilters();
    await stayPage.getByTestId('inbox-filter-pending').click();
    await stayProvider.exploreRequestCardActions();
    await stayProvider.acceptFirstStayRequest();
    await demoPause(stayPage);

    const restate = await restateStep(session, 'after stay accept');
    await restate.verifyMilestone('ProviderRequestHandler', 'processRequest', 2);
  });

  await demoStep('Seeded stay provider window — inbox filters (no request for this account)', async () => {
    const stayPage = await session.focusRole('stay');
    const stayProvider = new ProviderPage(stayPage);
    await stayProvider.goto();
    await stayProvider.cycleInboxFilters();
    await demoPause(stayPage);
  });

  await demoStep('Transport provider — explore actions and accept', async () => {
    const transportPage = await session.focusRole('transport');
    const transportProvider = new ProviderPage(transportPage);
    await transportProvider.goto();
    await transportProvider.cycleInboxFilters();
    await transportProvider.reloadInbox();
    await transportProvider.exploreRequestCardActions();
    await transportProvider.acceptFirstTransportRequest();
    await demoPause(transportPage);

    const restate = await restateStep(session, 'after transport accept');
    await restate.verifyMilestone('ProviderRequestHandler', 'processRequest', 2);
  });

  await demoStep('Traveller confirms booking, downloads PDF, rates provider', async () => {
    const travellerPage = await session.focusRole('guest');
    await travellerPage.goto(bookingUrl);
    const traveller = new TravellerPage(travellerPage);
    await traveller.exploreBookingTracker();
    await traveller.waitForFullConfirm();
    await traveller.fullConfirm();
    await expect(travellerPage.getByTestId('booking-status-chip')).toContainText('CONFIRMED', {
      timeout: 30_000
    });

    const restate = await restateStep(session, 'after full confirm');
    await restate.verifyMilestone('BookingConfirmationSaga', 'confirm');

    await traveller.waitForPdf();
    await traveller.clickPdfDownload();
    await traveller.submitRating();
    await traveller.openBookingsTab();
    await traveller.openBookingFromList();
    await demoPause(travellerPage);
  });

  await demoStep('Logout from all open windows', async () => {
    const travellerPage = await session.focusRole('guest');
    await new TravellerPage(travellerPage).logout();

    const adminPage = session.getPage('admin');
    if (adminPage) await new AdminPage(adminPage).logout();

    const stayPage = session.getPage('stay');
    if (stayPage) await new ProviderPage(stayPage).logout();

    const transportPage = session.getPage('transport');
    if (transportPage) await new ProviderPage(transportPage).logout();

    const newProviderPage = session.getPage('newProvider');
    if (newProviderPage) await new ProviderPage(newProviderPage).logout();

    await restateStep(session, 'after logout — workflow complete');

    await demoPause(travellerPage, 800);
  });

  await session.close();
  demoSession = undefined;
});
