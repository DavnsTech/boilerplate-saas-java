import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { adminApi, ModuleData } from '@/api/admin';

const moduleIcons: Record<string, string> = {
  chat: '💬',
  tickets: '🎫',
  wiki: '📚',
  cms: '📝',
  notes: '📒',
  sso: '🔐',
};

export default function ModulesView() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  
  const { data: modules = [], isLoading, error } = useQuery<ModuleData[]>({
    queryKey: ['admin-modules'],
    queryFn: () => adminApi.getModules().then(r => r.data),
  });

  const toggleMutation = useMutation({
    mutationFn: (code: string) => adminApi.toggleModule(code),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-modules'] });
    },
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
      <h1 className="mb-2 text-2xl font-bold text-slate-800 dark:text-white">{t('admin.modules.title')}</h1>
      <p className="mb-8 text-slate-500 dark:text-slate-400">{t('admin.modules.subtitle')}</p>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
        {modules.map((mod) => (
          <div key={mod.code} className="rounded-xl bg-slate-50 p-6 border border-slate-200 dark:bg-slate-900 dark:border-slate-800">
            <div className="flex items-start justify-between">
              <div className="flex items-center gap-3">
                <span className="text-3xl">{moduleIcons[mod.code] || '🧩'}</span>
                <div>
                  <h3 className="font-semibold text-slate-800 dark:text-white">{mod.name}</h3>
                  <p className="text-sm text-slate-500 dark:text-slate-400">{mod.description}</p>
                </div>
              </div>
            </div>
            <div className="mt-4 flex items-center justify-between">
              <span className={`text-sm font-medium ${mod.enabled ? 'text-emerald-600 dark:text-emerald-400' : 'text-slate-400 dark:text-slate-500'}`}>
                {mod.enabled ? t('admin.modules.enabled') : t('admin.modules.disabled')}
              </span>
              <button
                onClick={() => toggleMutation.mutate(mod.code)}
                disabled={toggleMutation.isPending}
                className={`relative h-6 w-11 rounded-full transition-colors ${
                  mod.enabled ? 'bg-blue-500' : 'bg-slate-300 dark:bg-slate-600'
                }`}
              >
                <span
                  className={`absolute top-0.5 left-0.5 h-5 w-5 rounded-full bg-white shadow transition-transform ${
                    mod.enabled ? 'translate-x-5' : 'translate-x-0'
                  }`}
                />
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
