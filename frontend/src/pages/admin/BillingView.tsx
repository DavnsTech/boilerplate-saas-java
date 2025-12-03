import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { adminApi, PlanData } from '@/api/admin';

export default function BillingView() {
  const { t } = useTranslation();
  
  const { data: plans = [], isLoading, error } = useQuery<PlanData[]>({
    queryKey: ['admin-plans'],
    queryFn: () => adminApi.getPlans().then(r => r.data),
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

  return (
    <div>
      <h1 className="mb-2 text-2xl font-bold text-slate-800 dark:text-white">{t('admin.billing.title')}</h1>
      <p className="mb-8 text-slate-500 dark:text-slate-400">{t('admin.billing.subtitle')}</p>

      <div className="mb-4 flex items-center justify-between">
        <h2 className="text-lg font-semibold text-slate-800 dark:text-white">{t('admin.billing.plans')}</h2>
        <button className="text-sm text-blue-500 hover:text-blue-700 dark:text-blue-400">+ {t('admin.billing.addPlan')}</button>
      </div>

      <div className="grid gap-4 md:grid-cols-3">
        {plans.map((plan) => (
          <div key={plan.id} className="rounded-xl bg-slate-50 p-6 border border-slate-200 dark:bg-slate-900 dark:border-slate-800">
            <h3 className="text-lg font-semibold text-slate-800 dark:text-white">{plan.name}</h3>
            <div className="mt-2 flex items-baseline gap-1">
              <span className="text-3xl font-bold text-slate-900 dark:text-white">${plan.price}</span>
              <span className="text-slate-500 dark:text-slate-400">/{plan.interval}</span>
            </div>
            <ul className="mt-4 space-y-2">
              {plan.features.map((f, i) => (
                <li key={i} className="flex items-center gap-2 text-sm text-slate-600 dark:text-slate-300">
                  <span className="text-emerald-500">✓</span> {f}
                </li>
              ))}
            </ul>
            <div className="mt-4 pt-4 border-t border-slate-200 dark:border-slate-700">
              <p className="text-sm text-slate-500 dark:text-slate-400">{plan.active} {t('admin.billing.activeSubscriptions')}</p>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
