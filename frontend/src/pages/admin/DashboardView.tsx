import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Building2, Users, DollarSign, CreditCard, ArrowUpRight } from 'lucide-react';
import { adminApi, DashboardStats } from '@/api/admin';

const statIcons = [Building2, Users, DollarSign, CreditCard];

export default function DashboardView() {
  const { t } = useTranslation();

  const { data: stats, isLoading, error } = useQuery<DashboardStats>({
    queryKey: ['admin-stats'],
    queryFn: () => adminApi.getStats().then(r => r.data),
  });

  if (isLoading) {
    return (
      <div className="flex items-center justify-center py-12">
        <div className="h-8 w-8 animate-spin rounded-full border-4 border-primary-500 border-t-transparent" />
      </div>
    );
  }

  if (error) {
    return (
      <div className="rounded-lg bg-red-50 p-4 text-red-700 dark:bg-red-900/20 dark:text-red-400">
        {t('admin.apiError')}
      </div>
    );
  }

  const statsDisplay = [
    { label: t('admin.dashboard.totalTenants'),        value: stats?.totalTenants || 0,                      change: '+12%' },
    { label: t('admin.dashboard.activeUsers'),         value: stats?.activeUsers || 0,                       change: '+8%' },
    { label: t('admin.dashboard.mrr'),                 value: `$${stats?.mrr?.toLocaleString() || 0}`,       change: '+23%' },
    { label: t('admin.dashboard.activeSubscriptions'), value: stats?.activeSubscriptions || 0,               change: '+5%' },
  ];

  return (
    <div>
      <h1 className="mb-2 text-2xl font-bold text-zinc-900 dark:text-white">
        {t('admin.dashboard.title')}
      </h1>
      <p className="mb-8 text-zinc-500 dark:text-zinc-400">{t('admin.dashboard.welcome')}</p>

      <div className="mb-8 grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        {statsDisplay.map((stat, index) => {
          const Icon = statIcons[index];
          const animationClass = `animate-in animate-in-${index + 1}` as string;
          return (
            <div
              key={index}
              className={`card p-6 ${animationClass}`}
            >
              <div className="flex items-center justify-between mb-4">
                <p className="text-sm font-medium text-zinc-500 dark:text-zinc-400">{stat.label}</p>
                <div className="h-9 w-9 rounded-lg bg-primary-50 dark:bg-primary-900/20 flex items-center justify-center">
                  <Icon size={18} className="text-primary-600 dark:text-primary-400" />
                </div>
              </div>
              <div className="flex items-baseline gap-2">
                <p className="text-3xl font-bold text-zinc-900 dark:text-white">{stat.value}</p>
                <span className="flex items-center gap-0.5 text-sm font-medium text-emerald-600 dark:text-emerald-400">
                  <ArrowUpRight size={14} />
                  {stat.change}
                </span>
              </div>
            </div>
          );
        })}
      </div>

      <div className="card p-6 animate-in animate-in-5">
        <h3 className="mb-4 text-lg font-semibold text-zinc-900 dark:text-white">
          {t('admin.dashboard.systemStatus')}
        </h3>
        <div className="space-y-3">
          <div className="flex items-center justify-between">
            <span className="text-zinc-600 dark:text-zinc-300">{t('admin.dashboard.backendApi')}</span>
            <span className="flex items-center gap-2 text-sm font-medium text-emerald-700 dark:text-emerald-400">
              <span className="h-2 w-2 rounded-full bg-emerald-500 animate-pulse" />
              {t('admin.dashboard.connected')}
            </span>
          </div>
          <div className="flex items-center justify-between">
            <span className="text-zinc-600 dark:text-zinc-300">{t('admin.dashboard.database')}</span>
            <span className="flex items-center gap-2 text-sm font-medium text-emerald-700 dark:text-emerald-400">
              <span className="h-2 w-2 rounded-full bg-emerald-500 animate-pulse" />
              H2 In-Memory
            </span>
          </div>
        </div>
      </div>
    </div>
  );
}
