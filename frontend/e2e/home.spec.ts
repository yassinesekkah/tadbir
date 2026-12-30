import { expect, test } from '@playwright/test';

test('protects the workspace and exposes the login controls', async ({ page }) => {
  await page.route('**/api/auth/csrf', (route) => route.fulfill({ json: { token: 'csrf-test' } }));
  await page.route('**/api/auth/session/refresh', (route) => route.fulfill({ status: 401 }));
  await page.goto('/');

  await expect(page).toHaveURL(/\/login$/);
  await expect(page.getByRole('heading', { name: 'Connexion' })).toBeVisible();
  await page.getByRole('button', { name: 'Se connecter' }).click();
  await expect(page.getByLabel('Identifiant')).toBeFocused();
  await expect(page.getByText('Saisissez votre identifiant.', { exact: true })).toBeVisible();

  const password = page.locator('#password');
  await password.fill('example-password');
  await password.press('Tab');
  const toggle = page.getByRole('button', { name: 'Afficher le mot de passe' });
  await expect(toggle).toBeFocused();
  await expect(toggle).toHaveAttribute('aria-pressed', 'false');
  await page.keyboard.press('Space');
  await expect(password).toHaveAttribute('type', 'text');
  await expect(password).toHaveValue('example-password');
  await expect(page.getByRole('button', { name: 'Masquer le mot de passe' })).toHaveAttribute('aria-pressed', 'true');
  await page.keyboard.press('Space');
  await expect(password).toHaveAttribute('type', 'password');
  await expect(password).toHaveValue('example-password');
  await expect(toggle).toHaveAttribute('aria-pressed', 'false');
});

test('signs in, restores the session on reload and signs out', async ({ page }) => {
  let active = false;
  let refreshes = 0;
  const authHeaders: string[] = [];

  await page.route('**/api/auth/csrf', (route) => route.fulfill({ json: { token: 'csrf-test' } }));
  await page.route('**/api/auth/login', (route) => {
    authHeaders.push(route.request().headers()['x-xsrf-token']);
    const { username, password } = route.request().postDataJSON();
    expect(username).toBe('buyer');
    if (password !== 'correct-password') {
      return route.fulfill({ status: 401 });
    }
    active = true;
    return route.fulfill({ json: { accessToken: 'initial-access', expiresAt: expiry() } });
  });
  await page.route('**/api/auth/session/refresh', (route) => {
    authHeaders.push(route.request().headers()['x-xsrf-token']);
    if (!active) {
      return route.fulfill({ status: 401 });
    }
    refreshes += 1;
    return route.fulfill({ json: { accessToken: 'renewed-access', expiresAt: expiry() } });
  });
  await page.route('**/api/current-actor', (route) => {
    expect(route.request().headers()['authorization']).toBe(
      refreshes ? 'Bearer renewed-access' : 'Bearer initial-access',
    );
    return route.fulfill({
      json: {
        id: 'account-1',
        username: 'buyer',
        fullName: 'Lina Achats',
        role: 'BUYER',
        departmentId: 'department-1',
      },
    });
  });
  await page.route('**/api/auth/session/logout', (route) => {
    authHeaders.push(route.request().headers()['x-xsrf-token']);
    active = false;
    return route.fulfill({ status: 204 });
  });

  await page.goto('/login');
  await page.getByLabel('Identifiant').fill('buyer');
  await page.locator('#password').fill('wrong');
  await page.getByRole('button', { name: 'Se connecter' }).click();
  await expect(page.getByRole('alert')).toHaveText('Identifiant ou mot de passe incorrect.');
  await expect(page.getByLabel('Identifiant')).toHaveValue('buyer');

  await page.locator('#password').fill('correct-password');
  await page.getByRole('button', { name: 'Se connecter' }).click();
  await expect(page.getByRole('heading', { name: 'Bienvenue, Lina Achats' })).toBeVisible();
  await expect(page.getByText('Achats', { exact: true })).toBeVisible();
  expect(await page.evaluate(() => [localStorage.length, sessionStorage.length])).toEqual([0, 0]);

  await page.reload();
  await expect(page.getByRole('heading', { name: 'Bienvenue, Lina Achats' })).toBeVisible();
  expect(refreshes).toBe(1);
  await page.getByRole('button', { name: 'Se déconnecter' }).click();
  await expect(page).toHaveURL(/\/login$/);
  await page.goto('/');
  await expect(page).toHaveURL(/\/login$/);
  expect(active).toBe(false);
  expect(authHeaders.every((value) => value === 'csrf-test')).toBe(true);
});

function expiry(): string {
  return new Date(Date.now() + 15 * 60 * 1000).toISOString();
}
