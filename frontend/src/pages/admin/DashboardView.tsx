import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { adminApi, DashboardStats } from '@/api/admin';

export default function DashboardView() {
  const { t } = useTranslation();
  
  const { data: stats, isLoading, error } = useQuery<DashboardStats>({
    queryKey: ['admin-stats'],
    queryFn: () => adminApi.getStats().then(r => r.data),
  });

  if (isLoading) {
    return (
      <div className="flex items-center justify-center py-12">
        <div className="h-8 w-8 animate-spin rounded-full border-4 border-blue-500 border-t-transparent" />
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
    { label: t('admin.dashboard.totalTenants'), value: stats?.totalTenants || 0, change: '+12%' },
    { label: t('admin.dashboard.activeUsers'), value: stats?.activeUsers || 0, change: '+8%' },
    { label: t('admin.dashboard.mrr'), value: `$${stats?.mrr?.toLocaleString() || 0}`, change: '+23%' },
    { label: t('admin.dashboard.activeSubscriptions'), value: stats?.activeSubscriptions || 0, change: '+5%' },
  ];

  return (
    <div>
      <h1 className="mb-2 text-2xl font-bold text-slate-800 dark:text-white">{t('admin.dashboard.title')}</h1>
      <p className="mb-8 text-slate-500 dark:text-slate-400">{t('admin.dashboard.welcome')}</p>

      <div className="mb-8 grid gap-6 md:grid-cols-2 lg:grid-cols-4">
        {statsDisplay.map((stat, i) => (
          <div key={i} className="rounded-xl bg-slate-50 p-6 border border-slate-200 dark:bg-slate-900 dark:border-slate-800">
            <p className="text-sm font-medium text-slate-500 dark:text-slate-400">{stat.label}</p>
            <div className="mt-2 flex items-baseline gap-2">
              <p className="text-3xl font-bold text-slate-900 dark:text-white">{stat.value}</p>
              <span className="text-sm font-medium text-emerald-600 dark:text-emerald-400">{stat.change}</span>
            </div>
          </div>
        ))}
      </div>

      <div className="rounded-xl bg-slate-50 p-6 border border-slate-200 dark:bg-slate-900 dark:border-slate-800">
        <h3 className="mb-4 text-lg font-semibold text-slate-800 dark:text-white">{t('admin.dashboard.systemStatus')}</h3>
        <div className="space-y-3">
          <div className="flex items-center justify-between">
            <span className="text-slate-600 dark:text-slate-300">{t('admin.dashboard.backendApi')}</span>
            <span className="rounded-full bg-emerald-100 px-2 py-1 text-xs font-medium text-emerald-700 dark:bg-emerald-900/50 dark:text-emerald-300">
              {t('admin.dashboard.connected')}
            </span>
          </div>
          <div className="flex items-center justify-between">
            <span className="text-slate-600 dark:text-slate-300">{t('admin.dashboard.database')}</span>
            <span className="rounded-full bg-emerald-100 px-2 py-1 text-xs font-medium text-emerald-700 dark:bg-emerald-900/50 dark:text-emerald-300">
              H2 In-Memory
            </span>
          </div>
        </div>
      </div>
    </div>
  );
}
