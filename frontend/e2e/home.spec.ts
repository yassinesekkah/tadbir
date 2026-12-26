import { expect, test } from '@playwright/test';

test('displays the themed technical home page', async ({ page }) => {
  await page.goto('/');

  await expect(page.getByRole('heading', { name: 'ProcureFlow' })).toBeVisible();

  const status = page.getByRole('alert');
  await expect(status).toContainText('Le frontend est opérationnel.');
  await expect(status).not.toHaveCSS('background-color', 'rgba(0, 0, 0, 0)');
});
