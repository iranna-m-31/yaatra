import { Page } from '@playwright/test';

/** Visible demo pacing between interactions (headed runs only). */
export async function demoPause(page?: Page, extraMs = 0) {
  if (!process.env.PW_HEADED) return;
  const base = process.env.PW_PAUSE_MS ? Number(process.env.PW_PAUSE_MS) : 0;
  const wait = base + extraMs;
  if (wait > 0 && page) {
    await page.waitForTimeout(wait);
  }
}
