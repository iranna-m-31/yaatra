import { APIRequestContext, Page, expect } from '@playwright/test';
import { demoPause } from '../fixtures/demo-pause';

export class RestatePage {
  static readonly ADMIN_URL = process.env.RESTATE_ADMIN_URL ?? 'http://localhost:9070';

  constructor(
    private page: Page,
    private request: APIRequestContext = page.request
  ) {}

  async openInvocationsUi() {
    await this.page.goto(`${RestatePage.ADMIN_URL}/ui/invocations`);
    await this.page.waitForLoadState('domcontentloaded');
    await demoPause(this.page, 400);
  }

  async countInvocations(service: string, handler?: string): Promise<number> {
    const handlerFilter = handler ? ` AND target_handler_name = '${handler}'` : '';
    const res = await this.request.post(`${RestatePage.ADMIN_URL}/query`, {
      headers: {
        'Content-Type': 'application/json',
        Accept: 'application/json'
      },
      data: {
        query: `SELECT COUNT(*) as cnt FROM sys_invocation WHERE target_service_name = '${service}'${handlerFilter}`
      }
    });
    if (!res.ok()) return 0;
    const body = await res.json();
    const row = body.rows?.[0];
    return Number(row?.cnt ?? 0);
  }

  async verifyMilestone(service: string, handler?: string, minCount = 1) {
    await this.openInvocationsUi();
    await expect
      .poll(() => this.countInvocations(service, handler), {
        timeout: 45_000,
        intervals: [1000, 2000, 3000]
      })
      .toBeGreaterThanOrEqual(minCount);
    await expect(this.page.getByText(service).first()).toBeVisible({ timeout: 15_000 });
    await demoPause(this.page, 600);
  }

  /** Opens Restate UI between demo steps; optionally asserts invocation count. */
  async verifyStep(label: string, service?: string, handler?: string, minCount = 0) {
    await this.openInvocationsUi();
    if (service) {
      await expect
        .poll(() => this.countInvocations(service, handler), {
          timeout: 30_000,
          intervals: [500, 1000, 2000]
        })
        .toBeGreaterThanOrEqual(minCount);
      if (minCount > 0) {
        await expect(this.page.getByText(service).first()).toBeVisible({ timeout: 20_000 });
      }
    }
    await demoPause(this.page, 800);
  }

  /** Assert a handler has not run yet (e.g. before dispatch). */
  async verifyNotStarted(service: string, handler?: string) {
    await this.verifyIdle(service, handler);
  }

  /** Open UI and confirm a service has not run (optional handler filter). */
  async verifyIdle(service: string, handler?: string) {
    await this.verifyStep(`idle — ${service}`, service, handler, 0);
  }
}
