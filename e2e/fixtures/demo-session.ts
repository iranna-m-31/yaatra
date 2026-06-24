import { Browser, BrowserContext, Page } from '@playwright/test';
import { launchBrowser } from './browser';
import { demoPause } from './demo-pause';

/** Keeps every role window open so the full demo stays visible in parallel Chrome windows. */
export class DemoBrowserSession {
  private contexts = new Map<string, BrowserContext>();
  private pages = new Map<string, Page>();

  constructor(private browser: Browser) {}

  async openRole(key: string, options?: { storageState?: string }): Promise<Page> {
    const existing = this.pages.get(key);
    if (existing) {
      await existing.bringToFront();
      await demoPause(existing);
      return existing;
    }
    const context = await this.browser.newContext(
      options?.storageState ? { storageState: options.storageState } : {}
    );
    const page = await context.newPage();
    this.contexts.set(key, context);
    this.pages.set(key, page);
    await demoPause(page);
    return page;
  }

  async focusRole(key: string): Promise<Page> {
    const page = this.pages.get(key);
    if (!page) {
      throw new Error(`Demo window "${key}" is not open`);
    }
    await page.bringToFront();
    await demoPause(page);
    return page;
  }

  getPage(key: string): Page | undefined {
    return this.pages.get(key);
  }

  /** Pre-open every demo window so all roles stay visible in parallel Chrome tabs. */
  async openAllRoleWindows(options: {
    adminStorage: string;
    stayStorage: string;
    transportStorage: string;
    restateUrl?: string;
  }) {
    await this.openRole('guest');
    const restatePage = await this.openRole('restate');
    const restateUrl = `${options.restateUrl ?? 'http://localhost:9070'}/ui/invocations`;
    try {
      await restatePage.goto(restateUrl, { waitUntil: 'domcontentloaded', timeout: 15_000 });
    } catch {
      /* Restate UI opens on first verifyStep if unavailable now */
    }
    await demoPause(restatePage);

    const adminPage = await this.openRole('admin', { storageState: options.adminStorage });
    await adminPage.goto('/admin');
    await demoPause(adminPage);

    const stayPage = await this.openRole('stay', { storageState: options.stayStorage });
    await stayPage.goto('/provider');
    await demoPause(stayPage);

    const transportPage = await this.openRole('transport', { storageState: options.transportStorage });
    await transportPage.goto('/provider');
    await demoPause(transportPage);
  }

  async close() {
    for (const context of this.contexts.values()) {
      await context.close();
    }
    this.contexts.clear();
    this.pages.clear();
    await this.browser.close();
  }
}

export async function openDemoSession() {
  return new DemoBrowserSession(await launchBrowser());
}
