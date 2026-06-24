import { test } from '@playwright/test';

/** Max wall-clock time per demo step — fail fast instead of hanging. */
export const DEMO_STEP_TIMEOUT_MS = 120_000;

export async function demoStep(title: string, body: () => Promise<void>) {
  await test.step(title, body, { timeout: DEMO_STEP_TIMEOUT_MS });
}
