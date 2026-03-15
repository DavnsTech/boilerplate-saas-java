import { useTranslation } from 'react-i18next';
import { LogOut, User, Building2, ShieldCheck } from 'lucide-react';
import { useAuthStore } from '@/stores/authStore';
import { useLogout } from '@/hooks/useAuth';
import { ThemeToggle } from '@/components/ThemeToggle';
import { LanguageSwitcher } from '@/components/LanguageSwitcher';

function DashboardHeader() {
  const { t } = useTranslation();
  const user = useAuthStore((state) => state.user);
  const logout = useLogout();

  return (
    <header className="border-b border-zinc-200 bg-white dark:border-zinc-800 dark:bg-zinc-900">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-6 py-4">
        <span className="text-lg font-bold tracking-tight text-primary-600">
          SaaS
        </span>
        <nav className="flex items-center gap-3">
          <LanguageSwitcher />
          <ThemeToggle />
          <span className="hidden text-sm text-zinc-500 dark:text-zinc-400 sm:block">
            {user?.email}
          </span>
          <button
            onClick={() => logout.mutate()}
            className="btn-outline gap-2 text-sm"
            disabled={logout.isPending}
          >
            <LogOut className="h-4 w-4" aria-hidden="true" />
            {t('auth.logout')}
          </button>
        </nav>
      </div>
    </header>
  );
}

interface InfoCardProps {
  icon: React.ReactNode;
  title: string;
  value: string;
  animationClass: string;
}

function InfoCard({ icon, title, value, animationClass }: InfoCardProps) {
  return (
    <div className={`card animate-in ${animationClass}`}>
      <div className="mb-4 flex h-10 w-10 items-center justify-center rounded-lg bg-primary-50 text-primary-600 dark:bg-primary-500/10 dark:text-primary-400">
        {icon}
      </div>
      <h2 className="mb-1 text-xs font-medium uppercase tracking-widest text-zinc-500 dark:text-zinc-400">
        {title}
      </h2>
      <p className="text-base font-semibold tracking-tight text-zinc-900 dark:text-zinc-100">
        {value}
      </p>
    </div>
  );
}

export default function DashboardPage() {
  const { t } = useTranslation();
  const user = useAuthStore((state) => state.user);

  const displayName = user?.firstName
    ? `${user.firstName}${user.lastName ? ` ${user.lastName}` : ''}`
    : (user?.email ?? '—');

  const tenantLabel = user?.tenantId
    ? `ID: ${user.tenantId}`
    : t('dashboard.noTenant');

  return (
    <div className="min-h-screen bg-zinc-50 dark:bg-zinc-950">
      <DashboardHeader />

      <main className="mx-auto max-w-7xl px-6 py-10">
        <h1 className="animate-in animate-in-1 mb-8 text-2xl font-bold tracking-tight text-zinc-900 dark:text-zinc-50">
          {t('nav.dashboard')}
        </h1>

        <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-3">
          <InfoCard
            icon={<User className="h-5 w-5" />}
            title={t('dashboard.welcome')}
            value={displayName}
            animationClass="animate-in-2"
          />
          <InfoCard
            icon={<ShieldCheck className="h-5 w-5" />}
            title={t('dashboard.role')}
            value={user?.role ?? '—'}
            animationClass="animate-in-3"
          />
          <InfoCard
            icon={<Building2 className="h-5 w-5" />}
            title={t('dashboard.tenant')}
            value={tenantLabel}
            animationClass="animate-in-4"
          />
        </div>
      </main>
    </div>
  );
}
