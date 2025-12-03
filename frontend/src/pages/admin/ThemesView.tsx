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

  // Set initial selected theme when data loads
  if (themes.length > 0 && selectedTheme === null) {
    const defaultTheme = themes.find(t => t.isDefault);
    if (defaultTheme) setSelectedTheme(defaultTheme.code);
  }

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

  const handleSaveCustomTheme = () => {
    const selected = themes.find(t => t.code === selectedTheme);
    if (selected) {
      updateThemeMutation.mutate({
        id: selected.id,
        data: { primary: customPrimary, secondary: customSecondary },
      });
    }
  };

  return (
    <div>
      <h1 className="mb-2 text-2xl font-bold text-slate-800 dark:text-white">{t('admin.themes.title')}</h1>
      <p className="mb-8 text-slate-500 dark:text-slate-400">{t('admin.themes.subtitle')}</p>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        {themes.map((theme) => (
          <div
            key={theme.id}
            onClick={() => {
              setSelectedTheme(theme.code);
              setCustomPrimary(theme.primary);
              setCustomSecondary(theme.secondary);
            }}
            className={`cursor-pointer rounded-xl bg-slate-50 p-6 border-2 transition-all dark:bg-slate-900 ${
              selectedTheme === theme.code 
                ? 'border-blue-500 shadow-lg shadow-blue-500/20' 
                : 'border-slate-200 hover:border-slate-300 dark:border-slate-800 dark:hover:border-slate-700'
            }`}
          >
            <div className="mb-4 flex gap-2">
              <div className="h-8 w-8 rounded-full shadow-inner" style={{ backgroundColor: theme.primary }} />
              <div className="h-8 w-8 rounded-full shadow-inner" style={{ backgroundColor: theme.secondary }} />
            </div>
            <h3 className="font-semibold text-slate-800 dark:text-white">{theme.name}</h3>
            <p className="text-sm text-slate-500 dark:text-slate-400">{theme.code}</p>
            {theme.isDefault && (
              <span className="mt-2 inline-block rounded-full bg-blue-100 px-2 py-1 text-xs font-medium text-blue-700 dark:bg-blue-900/50 dark:text-blue-300">
                {t('admin.themes.default')}
              </span>
            )}
          </div>
        ))}
      </div>

      <div className="mt-8 rounded-xl bg-slate-50 p-6 border border-slate-200 dark:bg-slate-900 dark:border-slate-800">
        <h2 className="mb-4 text-lg font-semibold text-slate-800 dark:text-white">{t('admin.themes.customTheme')}</h2>
        <div className="grid gap-4 md:grid-cols-2">
          <div>
            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">{t('admin.themes.primaryColor')}</label>
            <input 
              type="color" 
              value={customPrimary}
              onChange={(e) => setCustomPrimary(e.target.value)}
              className="h-10 w-full rounded border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-800" 
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">{t('admin.themes.secondaryColor')}</label>
            <input 
              type="color" 
              value={customSecondary}
              onChange={(e) => setCustomSecondary(e.target.value)}
              className="h-10 w-full rounded border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-800" 
            />
          </div>
        </div>
        <button 
          onClick={handleSaveCustomTheme}
          disabled={updateThemeMutation.isPending}
          className="mt-4 rounded-lg bg-blue-500 px-4 py-2 text-sm font-medium text-white hover:bg-blue-600 shadow-lg shadow-blue-500/30 disabled:opacity-50"
        >
          {updateThemeMutation.isPending ? t('common.loading') : t('admin.themes.saveTheme')}
        </button>
      </div>
    </div>
  );
}
