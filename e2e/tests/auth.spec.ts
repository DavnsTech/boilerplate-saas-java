import { test, expect } from '@playwright/test';

test.describe('Authentication', () => {
  test('should display login page', async ({ page }) => {
    await page.goto('/login');
    
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
    await expect(page.getByLabel(/email/i)).toBeVisible();
    await expect(page.getByLabel(/password/i)).toBeVisible();
  });

  test('should display register page', async ({ page }) => {
    await page.goto('/register');
    
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
    await expect(page.getByLabel(/email/i)).toBeVisible();
  });

  test('should navigate from login to register', async ({ page }) => {
    await page.goto('/login');
    
    await page.getByRole('link', { name: /register/i }).click();
    
    await expect(page).toHaveURL(/.*register/);
  });

  test('should show error on invalid login', async ({ page }) => {
    await page.goto('/login');
    
    await page.getByLabel(/email/i).fill('invalid@test.com');
    await page.getByLabel(/password/i).fill('wrongpassword');
    await page.getByRole('button', { name: /login/i }).click();
    
    // Should show error message
    await expect(page.locator('.text-red-600')).toBeVisible();
  });
});

test.describe('Homepage', () => {
  test('should display landing page', async ({ page }) => {
    await page.goto('/');
    
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
  });

  test('should have login and register buttons', async ({ page }) => {
    await page.goto('/');
    
    await expect(page.getByRole('link', { name: /login/i })).toBeVisible();
    await expect(page.getByRole('link', { name: /register/i })).toBeVisible();
  });

  test('should have language switcher', async ({ page }) => {
    await page.goto('/');
    
    await expect(page.getByRole('combobox')).toBeVisible();
  });
});

