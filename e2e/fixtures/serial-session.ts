import { Browser, BrowserContext, Page } from '@playwright/test';
import { launchBrowser } from './browser';

/** One browser window at a time — closes the previous context before opening the next role. */
export class SerialBrowserSession {
  private context: BrowserContext | null = null;
  page: Page | null = null;

  constructor(private browser: Browser) {}

  async useRole(storageState: string): Promise<Page> {
    if (this.context) {
      await this.context.close();
      this.context = null;
      this.page = null;
    }
    this.context = await this.browser.newContext({ storageState });
    this.page = await this.context.newPage();
    if (process.env.PW_HEADED) {
      const pause = process.env.PW_PAUSE_MS ? Number(process.env.PW_PAUSE_MS) : 600;
      await this.page.waitForTimeout(pause);
    }
    return this.page;
  }

  async close() {
    if (this.context) {
      await this.context.close();
    }
    await this.browser.close();
  }
}

export async function openSerialSession() {
  return new SerialBrowserSession(await launchBrowser());
}
