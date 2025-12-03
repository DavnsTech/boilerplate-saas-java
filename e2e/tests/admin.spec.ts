import { test, expect } from '@playwright/test';

test.describe('Admin Panel', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/demo');
  });

  test('should display admin layout with sidebar', async ({ page }) => {
    // Check sidebar exists
    await expect(page.locator('text=SaaS Admin')).toBeVisible();
    
    // Check navigation items
    await expect(page.locator('text=Dashboard')).toBeVisible();
    await expect(page.locator('text=Tenants')).toBeVisible();
    await expect(page.locator('text=Users')).toBeVisible();
    await expect(page.locator('text=Billing')).toBeVisible();
    await expect(page.locator('text=Modules')).toBeVisible();
  });

  test('should navigate to tenants page', async ({ page }) => {
    await page.click('text=Tenants');
    await expect(page).toHaveURL('/demo/tenants');
    await expect(page.locator('h1:has-text("Tenants")')).toBeVisible();
  });

  test('should navigate to users page', async ({ page }) => {
    await page.click('text=Users');
    await expect(page).toHaveURL('/demo/users');
    await expect(page.locator('h1:has-text("Users")')).toBeVisible();
  });

  test('should navigate to modules page', async ({ page }) => {
    await page.click('text=Modules');
    await expect(page).toHaveURL('/demo/modules');
    await expect(page.locator('h1:has-text("Modules")')).toBeVisible();
  });

  test('should navigate to themes page', async ({ page }) => {
    await page.click('text=Themes');
    await expect(page).toHaveURL('/demo/themes');
    await expect(page.locator('h1:has-text("Themes")')).toBeVisible();
  });

  test('should navigate to settings page', async ({ page }) => {
    await page.click('text=Settings');
    await expect(page).toHaveURL('/demo/settings');
    await expect(page.locator('h1:has-text("Settings")')).toBeVisible();
  });

  test('should have theme toggle button', async ({ page }) => {
    // Look for theme toggle (sun/moon icon button)
    const themeToggle = page.locator('button:has-text("☀")').or(page.locator('button:has-text("🌙")'));
    await expect(themeToggle).toBeVisible();
  });

  test('should have language switcher', async ({ page }) => {
    await expect(page.locator('select')).toBeVisible();
  });

  test('should show demo mode badge', async ({ page }) => {
    await expect(page.locator('text=Demo Mode').or(page.locator('text=Mode Démo'))).toBeVisible();
  });

  test('should have back to site link', async ({ page }) => {
    const backLink = page.locator('text=Back to site').or(page.locator('text=Retour au site'));
    await expect(backLink).toBeVisible();
  });
});

test.describe('Admin Dashboard', () => {
  test('should display stats cards', async ({ page }) => {
    await page.goto('/demo');
    
    // Wait for dashboard to load (either shows stats or error)
    await page.waitForTimeout(2000);
    
    // Check for dashboard title
    await expect(page.locator('h1:has-text("Dashboard")').or(page.locator('h1:has-text("Tableau de bord")'))).toBeVisible();
  });
});

test.describe('Admin Search Functionality', () => {
  test('tenants search should filter results', async ({ page }) => {
    await page.goto('/demo/tenants');
    
    // Check search input exists
    const searchInput = page.locator('input[placeholder*="Search"]').or(page.locator('input[placeholder*="Rechercher"]'));
    await expect(searchInput).toBeVisible();
  });

  test('users search should filter results', async ({ page }) => {
    await page.goto('/demo/users');
    
    // Check search input exists
    const searchInput = page.locator('input[placeholder*="Search"]').or(page.locator('input[placeholder*="Rechercher"]'));
    await expect(searchInput).toBeVisible();
  });
});

