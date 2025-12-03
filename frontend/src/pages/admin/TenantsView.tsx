import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { adminApi, TenantData } from '@/api/admin';

export default function TenantsView() {
  const { t } = useTranslation();
  const [search, setSearch] = useState('');
  
  const { data: tenants = [], isLoading, error } = useQuery<TenantData[]>({
    queryKey: ['admin-tenants'],
    queryFn: () => adminApi.getTenants().then(r => r.data),
  });

  const filtered = tenants.filter(tenant => 
    tenant.name.toLowerCase().includes(search.toLowerCase()) ||
    tenant.slug.toLowerCase().includes(search.toLowerCase())
  );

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
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-800 dark:text-white">{t('admin.tenants.title')}</h1>
          <p className="text-slate-500 dark:text-slate-400">{t('admin.tenants.subtitle')} ({tenants.length})</p>
        </div>
        <button className="rounded-lg bg-blue-500 px-4 py-2 text-sm font-medium text-white hover:bg-blue-600 shadow-lg shadow-blue-500/30">
          + {t('admin.tenants.newTenant')}
        </button>
      </div>

      <div className="mb-4">
        <input
          type="text"
          placeholder={t('admin.tenants.searchPlaceholder')}
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="w-full max-w-md rounded-lg border border-slate-200 bg-white px-4 py-2 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20 dark:border-slate-700 dark:bg-slate-800 dark:text-white dark:placeholder-slate-400"
        />
      </div>

      <div className="rounded-xl bg-slate-50 border border-slate-200 overflow-hidden dark:bg-slate-900 dark:border-slate-800">
        <table className="w-full">
          <thead className="bg-slate-100 dark:bg-slate-800">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">{t('admin.tenants.columns.tenant')}</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">{t('admin.tenants.columns.plan')}</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">{t('admin.tenants.columns.users')}</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">{t('admin.tenants.columns.mrr')}</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">{t('admin.tenants.columns.status')}</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">{t('admin.tenants.columns.actions')}</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200 dark:divide-slate-700">
            {filtered.map((tenant) => (
              <tr key={tenant.id} className="hover:bg-slate-100 dark:hover:bg-slate-800">
                <td className="px-6 py-4">
                  <div>
                    <p className="font-medium text-slate-800 dark:text-white">{tenant.name}</p>
                    <p className="text-sm text-slate-500 dark:text-slate-400">{tenant.slug}.saas.io</p>
                  </div>
                </td>
                <td className="px-6 py-4">
                  <span className="rounded-full bg-blue-100 px-2 py-1 text-xs font-medium text-blue-700 dark:bg-blue-900/50 dark:text-blue-300 capitalize">
                    {tenant.plan}
                  </span>
                </td>
                <td className="px-6 py-4 text-slate-600 dark:text-slate-300">{tenant.users}</td>
                <td className="px-6 py-4 text-slate-600 dark:text-slate-300">${tenant.mrr}/mo</td>
                <td className="px-6 py-4">
                  <span className={`rounded-full px-2 py-1 text-xs font-medium ${
                    tenant.status === 'active' 
                      ? 'bg-emerald-100 text-emerald-700 dark:bg-emerald-900/50 dark:text-emerald-300' 
                      : 'bg-amber-100 text-amber-700 dark:bg-amber-900/50 dark:text-amber-300'
                  }`}>
                    {tenant.status}
                  </span>
                </td>
                <td className="px-6 py-4">
                  <button className="text-sm text-blue-500 hover:text-blue-700 dark:text-blue-400">{t('common.edit')}</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
