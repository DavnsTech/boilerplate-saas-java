import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { MessageSquare, Ticket, BookOpen, FileEdit, StickyNote, KeyRound, Puzzle } from 'lucide-react';
import type { LucideIcon } from 'lucide-react';
import { adminApi, ModuleData } from '@/api/admin';

const moduleIcons: Record<string, LucideIcon> = {
  chat:    MessageSquare,
  tickets: Ticket,
  wiki:    BookOpen,
  cms:     FileEdit,
  notes:   StickyNote,
  sso:     KeyRound,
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
      <h1 className="mb-2 text-2xl font-bold text-zinc-900 dark:text-white">{t('admin.modules.title')}</h1>
      <p className="mb-8 text-zinc-500 dark:text-zinc-400">{t('admin.modules.subtitle')}</p>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
        {modules.map((mod, index) => {
          const Icon = moduleIcons[mod.code] ?? Puzzle;
          const animationClass = `animate-in animate-in-${Math.min(index + 1, 6)}` as string;
          return (
            <div key={mod.code} className={`card p-6 ${animationClass}`}>
              <div className="flex items-start gap-4 mb-4">
                <div className="h-10 w-10 rounded-lg bg-primary-50 dark:bg-primary-900/20 flex items-center justify-center shrink-0">
                  <Icon size={20} className="text-primary-600 dark:text-primary-400" />
                </div>
                <div className="min-w-0">
                  <h3 className="font-semibold text-zinc-900 dark:text-white">{mod.name}</h3>
                  <p className="text-sm text-zinc-500 dark:text-zinc-400 mt-0.5">{mod.description}</p>
                </div>
              </div>

              <div className="flex items-center justify-between">
                <span className={`text-sm font-medium ${
                  mod.enabled
                    ? 'text-emerald-600 dark:text-emerald-400'
                    : 'text-zinc-400 dark:text-zinc-500'
                }`}>
                  {mod.enabled ? t('admin.modules.enabled') : t('admin.modules.disabled')}
                </span>
                <button
                  onClick={() => toggleMutation.mutate(mod.code)}
                  disabled={toggleMutation.isPending}
                  aria-label={mod.enabled ? t('admin.modules.disabled') : t('admin.modules.enabled')}
                  className={`relative h-6 w-11 rounded-full transition-colors focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2 ${
                    mod.enabled ? 'bg-primary-600' : 'bg-zinc-300 dark:bg-zinc-600'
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
          );
        })}
      </div>
    </div>
  );
}
