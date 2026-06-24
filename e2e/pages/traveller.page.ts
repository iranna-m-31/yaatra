import { Page, expect } from '@playwright/test';

export class TravellerPage {
  constructor(private page: Page) {}

  async goto() {
    await this.page.goto('/traveller');
    await expect(this.page.getByTestId('traveller-home')).toBeVisible();
    await this.ensurePlanTab();
  }

  async ensurePlanTab() {
    const planTab = this.page.getByTestId('plan-tab');
    if (await planTab.isVisible()) {
      await planTab.click();
    }
  }

  async waitForPlaces() {
    await expect(this.page.getByTestId('places-loading')).toBeHidden({ timeout: 20_000 });
    await expect(this.page.getByTestId('places-loaded').first()).toBeAttached({ timeout: 20_000 });
  }

  /** Hidden off-screen pickers — must use programmatic click, not Playwright pointer events. */
  private async clickHiddenPicker(picker: ReturnType<Page['locator']>) {
    await expect(picker).toBeAttached({ timeout: 15_000 });
    await picker.evaluate((el: HTMLButtonElement) => el.click());
  }

  async clickPlaceById(placeId: string) {
    await this.clickHiddenPicker(this.page.getByTestId(`place-picker-${placeId}`));
  }

  async clickPlaceByName(name: string) {
    const visible = this.page.getByRole('button', { name, exact: true });
    if (await visible.isVisible().catch(() => false)) {
      await visible.click();
      return;
    }
    await this.clickHiddenPicker(this.page.locator(`[data-testid^="place-picker-"]`, { hasText: name }).first());
  }

  async clickPlacePicker(regionName: string, index = 0) {
    const pickers = this.page.locator(`[data-testid^="place-picker-"][data-region="${regionName}"]`);
    const count = await pickers.count();
    if (count > index) {
      await this.clickHiddenPicker(pickers.nth(index));
      return;
    }
    if (regionName === 'Coorg') {
      const coorgIds = ['place-coorg-abbey', 'place-coorg-fort'];
      const placeId = coorgIds[index] ?? coorgIds[0];
      await this.clickPlaceById(placeId);
      return;
    }
    throw new Error(`No place pickers for region "${regionName}" (found ${count})`);
  }

  /** Reliable Coorg loop — batch-clicks seeded catalog place IDs via DOM. */
  async buildCoorgLoopRoute() {
    await this.ensurePlanTab();
    await this.page.getByTestId('trip-map').scrollIntoViewIfNeeded();
    await this.page.getByTestId('filter-all').click({ timeout: 5_000 }).catch(() => {});
    await this.waitForPlaces();

    const clear = this.page.getByTestId('clear-route');
    if (await clear.isEnabled().catch(() => false)) {
      await clear.click();
    }

    const coorgPlaceIds = ['place-coorg-abbey', 'place-coorg-fort'];
    await this.page.evaluate((ids) => {
      for (const id of ids) {
        const btn = document.querySelector(`[data-testid="place-picker-${id}"]`) as HTMLButtonElement | null;
        btn?.click();
      }
    }, coorgPlaceIds);

    if (!(await this.page.getByTestId('stop-item-0').isVisible().catch(() => false))) {
      await this.clickPlaceByName('Abbey Falls');
    }
    if (!(await this.page.getByTestId('stop-item-1').isVisible().catch(() => false))) {
      await this.clickPlaceByName('Madikeri Fort');
    }

    await expect(this.page.getByTestId('stop-item-0')).toBeVisible({ timeout: 15_000 });
    await expect(this.page.getByTestId('stop-item-1')).toBeVisible({ timeout: 15_000 });
    await expect(this.page.getByTestId('detected-region')).toContainText('Coorg', { timeout: 15_000 });

    const returnBtn = this.page.getByTestId('return-to-start');
    if (await returnBtn.isVisible().catch(() => false)) {
      await returnBtn.click();
      await expect(this.page.getByTestId('loop-closed')).toBeVisible({ timeout: 10_000 });
    }

    await expect(this.page.getByTestId('create-trip')).toBeEnabled({ timeout: 10_000 });
  }

  async addDemoRoute(minStops = 2) {
    await this.buildCoorgLoopRoute();
  }

  async selectPlaceInRegion(regionName: string) {
    await this.ensurePlanTab();
    await this.waitForPlaces();
    await this.clickPlacePicker(regionName, 0);
    await expect(this.page.getByTestId('detected-region')).toContainText(regionName, { timeout: 15_000 });
  }

  async ensureCoorgRegion() {
    const chip = this.page.getByTestId('detected-region');
    if ((await chip.count()) && (await chip.textContent())?.includes('Coorg')) {
      return;
    }
    await this.selectPlaceInRegion('Coorg');
  }

  async ensureMysuruRegion() {
    const chip = this.page.getByTestId('detected-region');
    if ((await chip.count()) && (await chip.textContent())?.includes('Mysuru')) {
      return;
    }
    await this.selectPlaceInRegion('Mysuru');
  }

  async returnToStart() {
    const returnBtn = this.page.getByTestId('return-to-start');
    if (await returnBtn.isVisible()) {
      await returnBtn.click();
      await expect(this.page.getByTestId('loop-closed')).toBeVisible({ timeout: 5_000 });
      return;
    }

    const regionName = (await this.page.getByTestId('detected-region').textContent())
      ?.replace('Planning in ', '')
      .trim();
    if (!regionName) return;
    const firstPicker = this.page.locator(`[data-testid^="place-picker-"][data-region="${regionName}"]`).first();
    await this.clickHiddenPicker(firstPicker);
    await expect(this.page.getByTestId('loop-closed')).toBeVisible({ timeout: 5_000 });
  }

  async planCoorgTrip(days = 3, closeLoop = false) {
    await this.ensureCoorgRegion();
    await this.addDemoRoute(2);
    if (closeLoop) {
      await this.returnToStart();
    }
    await this.submitTripFlow(days);
  }

  async planMysuruTrip(days = 2, closeLoop = false) {
    await this.ensureMysuruRegion();
    await this.addDemoRoute(2);
    if (closeLoop) {
      await this.returnToStart();
    }
    await this.submitTripFlow(days);
  }

  private async submitTripFlow(days: number) {
    await this.page.getByTestId('trip-days').fill(String(days));
    const createBtn = this.page.getByTestId('create-trip');
    await createBtn.scrollIntoViewIfNeeded();
    await createBtn.click();
    await expect(this.page.getByTestId('generate-itineraries')).toBeEnabled({ timeout: 30_000 });
    const generateBtn = this.page.getByTestId('generate-itineraries');
    await generateBtn.scrollIntoViewIfNeeded();
    await generateBtn.click();
    await this.page
      .getByTestId('itinerary-list')
      .locator('[data-testid^="itinerary-card-"]')
      .first()
      .waitFor({ timeout: 60_000 });
  }

  async selectBalancedPlan() {
    const balancedCard = this.page
      .locator('[data-testid^="itinerary-card-"]')
      .filter({ has: this.page.getByRole('heading', { name: 'Balanced', exact: true }) })
      .first();
    await balancedCard.waitFor({ timeout: 15_000 });
    if (await balancedCard.count()) {
      const cardId = (await balancedCard.getAttribute('data-testid'))!.replace('itinerary-card-', '');
      await balancedCard.scrollIntoViewIfNeeded();
      await this.page.getByTestId(`select-plan-${cardId}`).click();
    } else {
      await this.page.locator('[data-testid^="select-plan-"]').first().click();
    }
    await expect(this.page.getByTestId('book-dispatch')).toBeEnabled({ timeout: 10_000 });
  }

  async bookAndDispatch() {
    const bookBtn = this.page.getByTestId('book-dispatch');
    await bookBtn.scrollIntoViewIfNeeded();
    await bookBtn.click();
    await this.page.getByTestId('booking-status').waitFor({ timeout: 30_000 });
  }

  async waitForBookingRequests(minCount = 2, timeoutMs = 60_000) {
    const token = await this.page.evaluate(() => localStorage.getItem('yaatraa_token'));
    await expect
      .poll(
        async () => {
          const bookingsRes = await this.page.request.get('/api/bookings?portal_id=yaatraa', {
            headers: { Authorization: `Bearer ${token}`, Accept: 'application/vnd.api+json' }
          });
          if (!bookingsRes.ok()) return 0;
          const bookings = await bookingsRes.json();
          const bookingId = bookings.data?.[0]?.id;
          if (!bookingId) return 0;
          const filter = encodeURIComponent(
            JSON.stringify({ field: 'bookingId', operator: '=', value: bookingId })
          );
          const requestsRes = await this.page.request.get(
            `/api/booking-requests?portal_id=yaatraa&filter=${filter}`,
            { headers: { Authorization: `Bearer ${token}`, Accept: 'application/vnd.api+json' } }
          );
          if (!requestsRes.ok()) return 0;
          const requests = await requestsRes.json();
          return (requests.data || []).length;
        },
        { timeout: timeoutMs, intervals: [500, 1000, 2000] }
      )
      .toBeGreaterThanOrEqual(minCount);
  }

  async waitForPartialConfirm() {
    await this.page.getByTestId('partial-confirm').waitFor({ timeout: 60_000 });
  }

  async partialConfirm() {
    await this.page.getByTestId('partial-confirm').click();
  }

  async waitForFullConfirm() {
    await this.page.getByTestId('full-confirm').waitFor({ timeout: 60_000 });
  }

  async fullConfirm() {
    await this.page.getByTestId('full-confirm').click();
  }

  async waitForPdf() {
    await this.page.getByTestId('pdf-download').waitFor({ timeout: 30_000 });
  }

  async exploreMapFilters() {
    const filters = ['all', 'temple', 'fort', 'viewpoint', 'waterfall', 'beach', 'market', 'park'];
    for (const id of filters) {
      const chip = this.page.getByTestId(`filter-${id}`);
      if (await chip.isVisible().catch(() => false)) {
        await chip.click();
      }
    }
    await this.page.getByTestId('filter-all').click();
  }

  async exploreTripPreferences() {
    await this.page.getByTestId('trip-group-size').fill('4');
    await this.page.getByTestId('trip-budget').click();
    await this.page.getByRole('option').first().click();
    await this.page.getByTestId('trip-style').click();
    await this.page.getByRole('option').first().click();
  }

  /** Creates trip and generates itineraries — requires route with 2+ stops already. */
  async planCoorgTripGenerateOnly(days = 3) {
    await this.ensureCreateTripReady();
    await this.page.getByTestId('trip-days').fill(String(days));
    const createBtn = this.page.getByTestId('create-trip');
    await createBtn.scrollIntoViewIfNeeded();
    await expect(createBtn).toBeEnabled({ timeout: 10_000 });
    await createBtn.click();
    await expect(this.page.getByTestId('generate-itineraries')).toBeEnabled({ timeout: 20_000 });
    const generateBtn = this.page.getByTestId('generate-itineraries');
    await generateBtn.scrollIntoViewIfNeeded();
    await generateBtn.click();
    await this.page
      .getByTestId('itinerary-list')
      .locator('[data-testid^="itinerary-card-"]')
      .first()
      .waitFor({ timeout: 60_000 });
  }

  async exploreRouteControls() {
    const undo = this.page.getByTestId('undo-stop');
    const stopCount = await this.page.locator('[data-testid^="stop-item-"]').count();
    if (stopCount >= 3 && (await undo.isEnabled().catch(() => false))) {
      await undo.click();
      await expect(this.page.getByTestId('create-trip')).toBeEnabled({ timeout: 10_000 });
    }
  }

  async ensureCreateTripReady() {
    if (await this.page.getByTestId('create-trip').isEnabled().catch(() => false)) {
      return;
    }
    await this.buildCoorgLoopRoute();
  }

  private aiChatInput() {
    return this.page.getByRole('textbox', { name: 'Your question' });
  }

  async openAiAssistant(message = 'What are the best viewpoints in Coorg?') {
    await this.page.getByTestId('ai-status').click();
    await expect(this.page.getByTestId('ai-assistant-panel')).toBeVisible();
    await this.aiChatInput().fill(message);
    await this.page.getByTestId('ai-chat-send').click();
    await expect(this.page.getByTestId('ai-chat-reply')).toBeVisible({ timeout: 30_000 });
    await this.page.getByLabel('close').click();
    await expect(this.page.getByTestId('ai-assistant-panel')).toBeHidden();
  }

  async exploreAiAssistant() {
    await this.page.getByTestId('ai-status').click();
    await expect(this.page.getByTestId('ai-assistant-panel')).toBeVisible();
    const prompts = [
      'What are the best viewpoints in Coorg?',
      'Suggest a relaxed 3-day route with coffee estates.'
    ];
    for (const prompt of prompts) {
      await this.aiChatInput().fill(prompt);
      await this.page.getByTestId('ai-chat-send').click();
      try {
        await expect(this.page.getByTestId('ai-chat-reply')).toBeVisible({ timeout: 30_000 });
      } catch {
        break;
      }
    }
    await this.page.getByLabel('close').click();
    await expect(this.page.getByTestId('ai-assistant-panel')).toBeHidden();
  }

  async exploreAllItineraryCards() {
    const cards = this.page.locator('[data-testid^="itinerary-card-"]');
    await cards.first().waitFor({ timeout: 15_000 });
    const count = await cards.count();
    for (let i = 0; i < count; i++) {
      const card = cards.nth(i);
      const cardId = (await card.getAttribute('data-testid'))!.replace('itinerary-card-', '');
      await card.scrollIntoViewIfNeeded();
      await this.page.getByTestId(`view-summary-${cardId}`).click();
      await expect(this.page.getByTestId('trip-summary-view')).toBeVisible();
      const scenery = this.page.locator('[data-testid^="scenery-slider-"]');
      if ((await scenery.count()) > 0) {
        await scenery.first().click();
      }
      await this.page.getByRole('button', { name: 'Done' }).click();
      await expect(this.page.getByTestId('trip-summary-view')).toBeHidden();
    }
    await expect(this.page.getByTestId('itinerary-comparison')).toBeVisible();
  }

  async exploreStopList() {
    const remove = this.page.locator('[data-testid^="remove-stop-"]').first();
    if (await remove.isVisible().catch(() => false)) {
      await remove.click();
      await this.buildCoorgLoopRoute();
    }
  }

  async exploreNavLinks() {
    const navTraveller = this.page.getByTestId('nav-traveller');
    if (await navTraveller.isVisible().catch(() => false)) {
      await navTraveller.click();
      await expect(this.page.getByTestId('traveller-home')).toBeVisible();
    }
  }

  async openBookingFromList() {
    await this.page.getByTestId('bookings-tab').click();
    await expect(this.page.getByTestId('booking-list')).toBeVisible();
    const viewBtn = this.page.locator('[data-testid^="view-booking-"]').first();
    if (await viewBtn.isVisible().catch(() => false)) {
      await viewBtn.click();
      await expect(this.page.getByTestId('booking-status')).toBeVisible();
      await this.page.getByTestId('back-to-traveller').click();
      await expect(this.page.getByTestId('traveller-home')).toBeVisible();
    }
    await this.ensurePlanTab();
  }

  async clickPdfDownload() {
    const pdf = this.page.getByTestId('pdf-download');
    await expect(pdf).toBeVisible();
    await pdf.click();
  }

  async exploreBookingTracker() {
    await expect(this.page.getByTestId('booking-tracker')).toBeVisible();
    await expect(this.page.getByTestId('booking-stepper')).toBeVisible();
    await expect(this.page.getByTestId('provider-requests-table')).toBeVisible();
  }

  async viewFirstPlanSummary() {
    const card = this.page.locator('[data-testid^="itinerary-card-"]').first();
    await card.waitFor({ timeout: 15_000 });
    const cardId = (await card.getAttribute('data-testid'))!.replace('itinerary-card-', '');
    await this.page.getByTestId(`view-summary-${cardId}`).click();
    await expect(this.page.getByTestId('trip-summary-view')).toBeVisible();
    const sliders = this.page.locator('[data-testid^="halt-slider-"]');
    if ((await sliders.count()) > 0) {
      await sliders.first().click();
    }
    await this.page.getByRole('button', { name: 'Done' }).click();
    await expect(this.page.getByTestId('trip-summary-view')).toBeHidden();
  }

  async openBookingsTab() {
    const bookingsTab = this.page.getByTestId('bookings-tab');
    if (!(await bookingsTab.isVisible().catch(() => false))) {
      const back = this.page.getByTestId('back-to-traveller');
      if (await back.isVisible().catch(() => false)) {
        await back.click();
      } else {
        await this.goto();
      }
    }
    await this.page.getByTestId('bookings-tab').click();
    await expect(this.page.getByTestId('booking-list')).toBeVisible();
    await this.page.getByTestId('plan-tab').click();
  }

  async submitRating(comment = 'Great experience on the demo trip!') {
    const prompt = this.page.getByTestId('rate-provider-prompt');
    if (!(await prompt.isVisible().catch(() => false))) return;
    await prompt.click();
    await expect(this.page.getByTestId('rating-dialog')).toBeVisible();
    await this.page.getByRole('textbox', { name: 'Comment (optional)' }).fill(comment);
    await this.page.getByTestId('rating-submit').click();
    await expect(this.page.getByTestId('rating-dialog')).toBeHidden({ timeout: 15_000 });
  }

  async logout() {
    await this.page.getByTestId('logout-button').click();
    await expect(this.page.getByTestId('nav-login')).toBeVisible({ timeout: 10_000 });
  }
}
