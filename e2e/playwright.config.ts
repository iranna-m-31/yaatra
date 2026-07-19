import { defineConfig } from '@playwright/test';
import fs from 'fs';
import path from 'path';

// Load .env file manually
const envPath = path.resolve(__dirname, '..', '.env');
if (fs.existsSync(envPath)) {
  const envContent = fs.readFileSync(envPath, 'utf8');
  envContent.split('\n').forEach(line => {
    const trimmed = line.trim();
    if (trimmed && !trimmed.startsWith('#')) {
      const [key, ...valueParts] = trimmed.split('=');
      if (key && valueParts.length > 0) {
        process.env[key.trim()] = valueParts.join('=').trim();
      }
    }
  });
}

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
  globalSetup: './global-setup',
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
        command: './gradlew bootRun --args="--spring.profiles.active=local"',
        cwd: '..',
        url: `${baseURL}/health`,
        reuseExistingServer: true,
        timeout: 180_000,
        env: {
          ...process.env,
          MODE: 'local',
          SERVER_PORT: baseURL.replace('http://localhost:', '') || '8088',
          YAATRAA_ADMIN_EMAIL: process.env.YAATRAA_ADMIN_EMAIL ?? 'e2e-admin@test.com',
          YAATRAA_ADMIN_PASSWORD: process.env.YAATRAA_ADMIN_PASSWORD ?? 'E2eTestPass123!',
          OPENROUTER_API_KEY: process.env.OPENROUTER_API_KEY ?? '',
          'yaatraa.ai.enabled': 'true'
        }
      }
});
