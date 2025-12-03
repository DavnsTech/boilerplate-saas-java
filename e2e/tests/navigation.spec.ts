import { test, expect } from '@playwright/test';

test.describe('Navigation', () => {
  test('should redirect unauthenticated users from dashboard', async ({ page }) => {
    await page.goto('/dashboard');
    
    // Should redirect to login
    await expect(page).toHaveURL(/.*login/);
  });

  test('should display 404 for unknown routes', async ({ page }) => {
    await page.goto('/unknown-page-that-does-not-exist');
    
    // Should show not found page
    await expect(page.getByText(/not found/i)).toBeVisible();
  });

  test('should navigate between pages', async ({ page }) => {
    await page.goto('/');
    
    // Go to login
    await page.getByRole('link', { name: /login/i }).first().click();
    await expect(page).toHaveURL(/.*login/);
    
    // Go to register
    await page.getByRole('link', { name: /register/i }).click();
    await expect(page).toHaveURL(/.*register/);
  });
});

test.describe('Internationalization', () => {
  test('should switch language', async ({ page }) => {
    await page.goto('/');
    
    const select = page.getByRole('combobox');
    await select.selectOption('fr');
    
    // Page should update with French text
    await expect(page.getByText(/Connexion/i)).toBeVisible();
  });
});

