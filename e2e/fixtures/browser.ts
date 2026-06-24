import { chromium, Browser } from '@playwright/test';

export async function launchBrowser(): Promise<Browser> {
  const headed = !!process.env.PW_HEADED;
  return chromium.launch({
    headless: !headed,
    channel: headed ? 'chrome' : undefined,
    slowMo: process.env.PW_SLOW_MO ? Number(process.env.PW_SLOW_MO) : 0
  });
}
