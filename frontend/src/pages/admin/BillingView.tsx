import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Check } from 'lucide-react';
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

  return (
    <div>
      <h1 className="mb-2 text-2xl font-bold text-zinc-900 dark:text-white">{t('admin.billing.title')}</h1>
      <p className="mb-8 text-zinc-500 dark:text-zinc-400">{t('admin.billing.subtitle')}</p>

      <div className="mb-4 flex items-center justify-between">
        <h2 className="text-lg font-semibold text-zinc-900 dark:text-white">{t('admin.billing.plans')}</h2>
        <button className="btn btn-ghost text-sm">{t('admin.billing.addPlan')}</button>
      </div>

      <div className="grid gap-6 md:grid-cols-3">
        {plans.map((plan, index) => {
          const animationClass = `animate-in animate-in-${Math.min(index + 1, 6)}` as string;
          return (
            <div key={plan.id} className={`card p-6 flex flex-col ${animationClass}`}>
              <h3 className="text-lg font-semibold text-zinc-900 dark:text-white">{plan.name}</h3>
              <div className="mt-2 flex items-baseline gap-1">
                <span className="text-4xl font-bold text-zinc-900 dark:text-white">${plan.price}</span>
                <span className="text-zinc-500 dark:text-zinc-400 text-sm">/{plan.interval}</span>
              </div>

              <ul className="mt-6 space-y-3 flex-1">
                {plan.features.map((feature, featureIndex) => (
                  <li key={featureIndex} className="flex items-center gap-2.5 text-sm text-zinc-600 dark:text-zinc-300">
                    <Check size={15} className="text-emerald-500 shrink-0" />
                    {feature}
                  </li>
                ))}
              </ul>

              <div className="mt-6 pt-4 border-t border-zinc-100 dark:border-zinc-800">
                <p className="text-sm text-zinc-500 dark:text-zinc-400">
                  <span className="font-semibold text-zinc-700 dark:text-zinc-200">{plan.active}</span>
                  {' '}{t('admin.billing.activeSubscriptions')}
                </p>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
