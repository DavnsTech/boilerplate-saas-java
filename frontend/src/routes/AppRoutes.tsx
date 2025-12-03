import { Routes, Route } from 'react-router-dom';
import { Suspense, lazy } from 'react';
import { ProtectedRoute } from '@/components/ProtectedRoute';

const HomePage = lazy(() => import('@/pages/HomePage'));
const LoginPage = lazy(() => import('@/pages/LoginPage'));
const RegisterPage = lazy(() => import('@/pages/RegisterPage'));
const DashboardPage = lazy(() => import('@/pages/DashboardPage'));
const NotFoundPage = lazy(() => import('@/pages/NotFoundPage'));

// Admin Panel
const AdminLayout = lazy(() => import('@/pages/admin/AdminLayout'));
const DashboardView = lazy(() => import('@/pages/admin/DashboardView'));
const TenantsView = lazy(() => import('@/pages/admin/TenantsView'));
const UsersView = lazy(() => import('@/pages/admin/UsersView'));
const BillingView = lazy(() => import('@/pages/admin/BillingView'));
const ModulesView = lazy(() => import('@/pages/admin/ModulesView'));
const ThemesView = lazy(() => import('@/pages/admin/ThemesView'));
const TranslationsView = lazy(() => import('@/pages/admin/TranslationsView'));
const LogsView = lazy(() => import('@/pages/admin/LogsView'));
const BackupsView = lazy(() => import('@/pages/admin/BackupsView'));
const SettingsView = lazy(() => import('@/pages/admin/SettingsView'));

function Loading() {
  return (
    <div className="flex h-screen items-center justify-center">
      <div className="h-8 w-8 animate-spin rounded-full border-4 border-primary-500 border-t-transparent" />
    </div>
  );
}

export function AppRoutes() {
  return (
    <Suspense fallback={<Loading />}>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        
        {/* Admin Panel Demo */}
        <Route path="/demo" element={<AdminLayout />}>
          <Route index element={<DashboardView />} />
          <Route path="tenants" element={<TenantsView />} />
          <Route path="users" element={<UsersView />} />
          <Route path="billing" element={<BillingView />} />
          <Route path="modules" element={<ModulesView />} />
          <Route path="themes" element={<ThemesView />} />
          <Route path="translations" element={<TranslationsView />} />
          <Route path="logs" element={<LogsView />} />
          <Route path="backups" element={<BackupsView />} />
          <Route path="settings" element={<SettingsView />} />
        </Route>

        <Route
          path="/dashboard"
          element={
            <ProtectedRoute>
              <DashboardPage />
            </ProtectedRoute>
          }
        />
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </Suspense>
  );
}
