import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { adminApi, ThemeData } from '@/api/admin';

export default function ThemesView() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [selectedTheme, setSelectedTheme] = useState<string | null>(null);
  const [customPrimary, setCustomPrimary] = useState('#3b82f6');
  const [customSecondary, setCustomSecondary] = useState('#8b5cf6');

  const { data: themes = [], isLoading, error } = useQuery<ThemeData[]>({
    queryKey: ['admin-themes'],
    queryFn: () => adminApi.getThemes().then(r => r.data),
    staleTime: 30000,
  });

  const updateThemeMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: Partial<ThemeData> }) =>
      adminApi.updateTheme(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-themes'] });
    },
  });

  // Initialise selection to the default theme once data arrives
  if (themes.length > 0 && selectedTheme === null) {
    const defaultTheme = themes.find(theme => theme.isDefault);
    if (defaultTheme) setSelectedTheme(defaultTheme.code);
  }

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

  const handleSelectTheme = (theme: ThemeData) => {
    setSelectedTheme(theme.code);
    setCustomPrimary(theme.primary);
    setCustomSecondary(theme.secondary);
  };

  const handleSaveCustomTheme = () => {
    const selected = themes.find(theme => theme.code === selectedTheme);
    if (selected) {
      updateThemeMutation.mutate({
        id: selected.id,
        data: { primary: customPrimary, secondary: customSecondary },
      });
    }
  };

  return (
    <div>
      <h1 className="mb-2 text-2xl font-bold text-zinc-900 dark:text-white">{t('admin.themes.title')}</h1>
      <p className="mb-8 text-zinc-500 dark:text-zinc-400">{t('admin.themes.subtitle')}</p>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        {themes.map((theme, index) => {
          const animationClass = `animate-in animate-in-${Math.min(index + 1, 6)}` as string;
          return (
            <div
              key={theme.id}
              onClick={() => handleSelectTheme(theme)}
              className={`card p-6 cursor-pointer transition-all ${animationClass} ${
                selectedTheme === theme.code
                  ? 'ring-2 ring-primary-500 shadow-lg shadow-primary-500/10'
                  : 'hover:shadow-md'
              }`}
            >
              <div className="mb-4 flex gap-2">
                <div
                  className="h-8 w-8 rounded-full shadow-inner border border-black/10"
                  style={{ backgroundColor: theme.primary }}
                />
                <div
                  className="h-8 w-8 rounded-full shadow-inner border border-black/10"
                  style={{ backgroundColor: theme.secondary }}
                />
              </div>
              <h3 className="font-semibold text-zinc-900 dark:text-white">{theme.name}</h3>
              <p className="text-sm text-zinc-500 dark:text-zinc-400 font-mono">{theme.code}</p>
              {theme.isDefault && (
                <span className="mt-2 inline-block badge badge-info">
                  {t('admin.themes.default')}
                </span>
              )}
            </div>
          );
        })}
      </div>

      <div className="mt-8 card p-6 animate-in animate-in-5">
        <h2 className="mb-4 text-lg font-semibold text-zinc-900 dark:text-white">{t('admin.themes.customTheme')}</h2>
        <div className="grid gap-4 md:grid-cols-2">
          <div>
            <label className="block text-sm font-medium text-zinc-700 dark:text-zinc-300 mb-2">
              {t('admin.themes.primaryColor')}
            </label>
            <input
              type="color"
              value={customPrimary}
              onChange={(e) => setCustomPrimary(e.target.value)}
              className="h-10 w-full rounded-lg border border-zinc-200 dark:border-zinc-700 bg-white dark:bg-zinc-800 cursor-pointer"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-zinc-700 dark:text-zinc-300 mb-2">
              {t('admin.themes.secondaryColor')}
            </label>
            <input
              type="color"
              value={customSecondary}
              onChange={(e) => setCustomSecondary(e.target.value)}
              className="h-10 w-full rounded-lg border border-zinc-200 dark:border-zinc-700 bg-white dark:bg-zinc-800 cursor-pointer"
            />
          </div>
        </div>
        <button
          onClick={handleSaveCustomTheme}
          disabled={updateThemeMutation.isPending}
          className="btn btn-primary mt-4 disabled:opacity-50"
        >
          {updateThemeMutation.isPending ? t('common.loading') : t('admin.themes.saveTheme')}
        </button>
      </div>
    </div>
  );
}
