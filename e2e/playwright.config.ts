import { defineConfig } from '@playwright/test';

const baseURL = process.env.BASE_URL ?? 'http://localhost:8088';

export default defineConfig({
  testDir: './tests',
  timeout: 60_000,
  maxFailures: process.env.CI ? undefined : 1,
  fullyParallel: !process.env.PW_HEADED,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 1 : 0,
  workers: 1,
  reporter: [['list'], ['html', { open: 'never' }]],
  globalSetup: require.resolve('./global-setup'),
  use: {
    baseURL,
    trace: 'on-first-retry',
    screenshot: 'only-on-failure',
    actionTimeout: 15_000,
    navigationTimeout: 30_000,
    headless: process.env.PW_HEADED ? false : undefined,
    launchOptions: process.env.PW_SLOW_MO
      ? { slowMo: Number(process.env.PW_SLOW_MO) }
      : undefined
  },
  projects: [
    { name: 'chromium', use: { browserName: 'chromium' } }
  ],
  webServer: process.env.PW_SKIP_WEBSERVER
    ? undefined
    : {
        command: './gradlew bootRun',
        cwd: '..',
        url: `${baseURL}/health`,
        reuseExistingServer: !process.env.CI,
        timeout: 180_000,
        env: {
          ...process.env,
          MODE: 'local',
          SERVER_PORT: baseURL.replace('http://localhost:', '') || '8088',
          YAATRAA_ADMIN_EMAIL: process.env.YAATRAA_ADMIN_EMAIL ?? 'e2e-admin@test.com',
          YAATRAA_ADMIN_PASSWORD: process.env.YAATRAA_ADMIN_PASSWORD ?? 'E2eTestPass123!'
        }
      }
});
