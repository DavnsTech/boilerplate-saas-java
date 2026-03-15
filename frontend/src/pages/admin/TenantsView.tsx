import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Plus, Search } from 'lucide-react';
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
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-zinc-900 dark:text-white">{t('admin.tenants.title')}</h1>
          <p className="text-zinc-500 dark:text-zinc-400">
            {t('admin.tenants.subtitle')} ({tenants.length})
          </p>
        </div>
        <button className="btn btn-primary flex items-center gap-2">
          <Plus size={16} />
          {t('admin.tenants.newTenant')}
        </button>
      </div>

      <div className="mb-4 relative w-full max-w-md">
        <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-zinc-400" />
        <input
          type="text"
          placeholder={t('admin.tenants.searchPlaceholder')}
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="input w-full pl-9"
        />
      </div>

      <div className="card overflow-hidden animate-in animate-in-1">
        <table className="w-full">
          <thead className="bg-zinc-50 dark:bg-zinc-800/50 border-b border-zinc-200 dark:border-zinc-700">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                {t('admin.tenants.columns.tenant')}
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                {t('admin.tenants.columns.plan')}
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                {t('admin.tenants.columns.users')}
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                {t('admin.tenants.columns.mrr')}
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                {t('admin.tenants.columns.status')}
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                {t('admin.tenants.columns.actions')}
              </th>
            </tr>
          </thead>
          <tbody className="divide-y divide-zinc-100 dark:divide-zinc-800">
            {filtered.map((tenant) => (
              <tr key={tenant.id} className="hover:bg-zinc-50 dark:hover:bg-zinc-800/50 transition-colors">
                <td className="px-6 py-4">
                  <p className="font-medium text-zinc-900 dark:text-white">{tenant.name}</p>
                  <p className="text-sm text-zinc-500 dark:text-zinc-400">{tenant.slug}.saas.io</p>
                </td>
                <td className="px-6 py-4">
                  <span className="badge badge-info capitalize">{tenant.plan}</span>
                </td>
                <td className="px-6 py-4 text-zinc-600 dark:text-zinc-300">{tenant.users}</td>
                <td className="px-6 py-4 text-zinc-600 dark:text-zinc-300">${tenant.mrr}/mo</td>
                <td className="px-6 py-4">
                  <span className={tenant.status === 'active' ? 'badge badge-success' : 'badge badge-warning'}>
                    {tenant.status}
                  </span>
                </td>
                <td className="px-6 py-4">
                  <button className="btn btn-ghost text-sm">{t('common.edit')}</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
