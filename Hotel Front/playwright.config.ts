import { defineConfig } from '@playwright/test';

export default defineConfig({
  testDir: './tests',
  timeout: 60000,
  workers: 1,
  reporter: 'list',
  expect: { timeout: 5000 },
  use: {
    baseURL: 'http://localhost:4200',
    actionTimeout: 7500,
    locale: 'fr-FR',
    viewport: { width: 1360, height: 900 },
    launchOptions: process.env['CHROME_BIN'] ? { executablePath: process.env['CHROME_BIN'] } : undefined,
  },
  webServer: {
    command: 'npm start',
    url: 'http://localhost:4200',
    timeout: 120000,
    reuseExistingServer: false,
  },
});
