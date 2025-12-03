import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { adminApi } from '@/api/admin';

export default function TranslationsView() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [selectedLocale, setSelectedLocale] = useState('en');
  const [search, setSearch] = useState('');
  const [editKey, setEditKey] = useState<string | null>(null);
  const [editValue, setEditValue] = useState('');

  const { data: locales = [] } = useQuery({
    queryKey: ['admin-locales'],
    queryFn: () => adminApi.getAvailableLocales().then(r => r.data),
  });

  const { data: translations = {}, isLoading, error } = useQuery({
    queryKey: ['admin-translations', selectedLocale],
    queryFn: () => adminApi.getTranslations(selectedLocale).then(r => r.data),
    staleTime: 30000,
  });

  const updateMutation = useMutation({
    mutationFn: ({ key, value }: { key: string; value: string }) => 
      adminApi.setTranslation(selectedLocale, key, value),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-translations', selectedLocale] });
      setEditKey(null);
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

  const translationEntries = Object.entries(translations).filter(([key]) =>
    search ? key.toLowerCase().includes(search.toLowerCase()) : true
  );

  const handleEdit = (key: string, currentValue: string) => {
    setEditKey(key);
    setEditValue(currentValue);
  };

  const handleSave = () => {
    if (editKey) {
      updateMutation.mutate({ key: editKey, value: editValue });
    }
  };

  return (
    <div>
      <h1 className="mb-2 text-2xl font-bold text-slate-800 dark:text-white">{t('admin.translations.title')}</h1>
      <p className="mb-8 text-slate-500 dark:text-slate-400">{t('admin.translations.subtitle')}</p>

      {/* Filters */}
      <div className="mb-6 flex gap-4">
        <select
          value={selectedLocale}
          onChange={(e) => setSelectedLocale(e.target.value)}
          className="rounded-lg border border-slate-200 bg-white px-4 py-2 dark:border-slate-700 dark:bg-slate-800 dark:text-white"
        >
          {locales.length > 0 ? (
            locales.map((locale) => (
              <option key={locale} value={locale}>{locale.toUpperCase()}</option>
            ))
          ) : (
            <>
              <option value="en">EN</option>
              <option value="fr">FR</option>
            </>
          )}
        </select>
        <input
          type="text"
          placeholder={t('common.search')}
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="flex-1 max-w-md rounded-lg border border-slate-200 bg-white px-4 py-2 dark:border-slate-700 dark:bg-slate-800 dark:text-white"
        />
      </div>

      {/* Stats */}
      <div className="mb-6 rounded-lg bg-blue-50 p-4 border border-blue-200 dark:bg-blue-900/20 dark:border-blue-800">
        <p className="text-blue-700 dark:text-blue-300">
          <span className="font-bold">{Object.keys(translations).length}</span> translation keys for <span className="font-bold">{selectedLocale.toUpperCase()}</span>
        </p>
      </div>

      {/* Translations Table */}
      <div className="rounded-xl bg-slate-50 border border-slate-200 overflow-hidden dark:bg-slate-900 dark:border-slate-800">
        {translationEntries.length === 0 ? (
          <p className="p-8 text-center text-slate-500 dark:text-slate-400">No translations found</p>
        ) : (
          <div className="max-h-[600px] overflow-y-auto">
            <table className="w-full">
              <thead className="bg-slate-100 dark:bg-slate-800 sticky top-0">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400 w-1/3">Key</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">Value</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400 w-24">{t('common.actions')}</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200 dark:divide-slate-700">
                {translationEntries.map(([key, value]) => (
                  <tr key={key} className="hover:bg-slate-100 dark:hover:bg-slate-800">
                    <td className="px-6 py-3 font-mono text-xs text-slate-600 dark:text-slate-300">{key}</td>
                    <td className="px-6 py-3">
                      {editKey === key ? (
                        <input
                          type="text"
                          value={editValue}
                          onChange={(e) => setEditValue(e.target.value)}
                          className="w-full rounded border border-blue-500 bg-white px-2 py-1 dark:bg-slate-800 dark:text-white"
                          autoFocus
                        />
                      ) : (
                        <span className="text-slate-800 dark:text-white">{value}</span>
                      )}
                    </td>
                    <td className="px-6 py-3">
                      {editKey === key ? (
                        <div className="flex gap-2">
                          <button
                            onClick={handleSave}
                            disabled={updateMutation.isPending}
                            className="text-sm text-emerald-500 hover:text-emerald-700"
                          >
                            {t('common.save')}
                          </button>
                          <button
                            onClick={() => setEditKey(null)}
                            className="text-sm text-slate-500 hover:text-slate-700"
                          >
                            {t('common.cancel')}
                          </button>
                        </div>
                      ) : (
                        <button
                          onClick={() => handleEdit(key, value)}
                          className="text-sm text-blue-500 hover:text-blue-700 dark:text-blue-400"
                        >
                          {t('common.edit')}
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
