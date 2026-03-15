import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Search } from 'lucide-react';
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
      <h1 className="mb-2 text-2xl font-bold text-zinc-900 dark:text-white">{t('admin.translations.title')}</h1>
      <p className="mb-8 text-zinc-500 dark:text-zinc-400">{t('admin.translations.subtitle')}</p>

      <div className="mb-4 flex gap-3">
        <select
          value={selectedLocale}
          onChange={(e) => setSelectedLocale(e.target.value)}
          className="input w-auto"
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

        <div className="relative flex-1 max-w-md">
          <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-zinc-400" />
          <input
            type="text"
            placeholder={t('common.search')}
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="input w-full pl-9"
          />
        </div>
      </div>

      <div className="mb-4 rounded-lg border border-primary-200 bg-primary-50 px-4 py-3 dark:border-primary-800 dark:bg-primary-900/20">
        <p className="text-sm text-primary-700 dark:text-primary-300">
          <span className="font-bold">{Object.keys(translations).length}</span>
          {' '}translation keys for{' '}
          <span className="font-bold">{selectedLocale.toUpperCase()}</span>
        </p>
      </div>

      <div className="card overflow-hidden animate-in animate-in-1">
        {translationEntries.length === 0 ? (
          <p className="p-8 text-center text-zinc-500 dark:text-zinc-400">No translations found</p>
        ) : (
          <div className="max-h-[600px] overflow-y-auto">
            <table className="w-full">
              <thead className="bg-zinc-50 dark:bg-zinc-800/50 border-b border-zinc-200 dark:border-zinc-700 sticky top-0 z-10">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400 w-1/3">
                    Key
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                    Value
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400 w-28">
                    {t('common.actions')}
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-zinc-100 dark:divide-zinc-800">
                {translationEntries.map(([key, value]) => (
                  <tr key={key} className="hover:bg-zinc-50 dark:hover:bg-zinc-800/50 transition-colors">
                    <td className="px-6 py-3 font-mono text-xs text-zinc-600 dark:text-zinc-300">{key}</td>
                    <td className="px-6 py-3">
                      {editKey === key ? (
                        <input
                          type="text"
                          value={editValue}
                          onChange={(e) => setEditValue(e.target.value)}
                          className="input w-full"
                          autoFocus
                        />
                      ) : (
                        <span className="text-zinc-800 dark:text-white">{value}</span>
                      )}
                    </td>
                    <td className="px-6 py-3">
                      {editKey === key ? (
                        <div className="flex gap-2">
                          <button
                            onClick={handleSave}
                            disabled={updateMutation.isPending}
                            className="btn btn-primary text-xs py-1"
                          >
                            {t('common.save')}
                          </button>
                          <button
                            onClick={() => setEditKey(null)}
                            className="btn btn-ghost text-xs py-1"
                          >
                            {t('common.cancel')}
                          </button>
                        </div>
                      ) : (
                        <button
                          onClick={() => handleEdit(key, value)}
                          className="btn btn-ghost text-xs py-1"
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
