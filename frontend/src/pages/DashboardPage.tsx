import { useTranslation } from 'react-i18next';
import { useAuthStore } from '@/stores/authStore';
import { useLogout } from '@/hooks/useAuth';
import { LanguageSwitcher } from '@/components/LanguageSwitcher';

export default function DashboardPage() {
  const { t } = useTranslation();
  const user = useAuthStore((state) => state.user);
  const logout = useLogout();

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white shadow-sm">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-4">
          <h1 className="text-xl font-bold">{t('nav.dashboard')}</h1>
          <div className="flex items-center gap-4">
            <LanguageSwitcher />
            <span className="text-sm text-gray-600">{user?.email}</span>
            <button
              onClick={() => logout.mutate()}
              className="btn-outline text-sm"
            >
              {t('auth.logout')}
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-4 py-8">
        <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
          <div className="card">
            <h2 className="mb-2 text-lg font-semibold">{t('dashboard.welcome')}</h2>
            <p className="text-gray-600">
              {user?.firstName || user?.email}
            </p>
          </div>

          <div className="card">
            <h2 className="mb-2 text-lg font-semibold">{t('dashboard.role')}</h2>
            <p className="text-gray-600">{user?.role}</p>
          </div>

          <div className="card">
            <h2 className="mb-2 text-lg font-semibold">{t('dashboard.tenant')}</h2>
            <p className="text-gray-600">
              {user?.tenantId ? `ID: ${user.tenantId}` : t('dashboard.noTenant')}
            </p>
          </div>
        </div>
      </main>
    </div>
  );
}

