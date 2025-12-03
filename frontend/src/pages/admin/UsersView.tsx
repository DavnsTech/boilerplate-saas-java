import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { adminApi, UserData } from '@/api/admin';

function formatRelativeTime(dateStr: string | null, t: (key: string) => string): string {
  if (!dateStr) return t('common.never');
  const date = new Date(dateStr);
  const now = new Date();
  const diffMs = now.getTime() - date.getTime();
  const diffMins = Math.floor(diffMs / 60000);
  const diffHours = Math.floor(diffMs / 3600000);
  const diffDays = Math.floor(diffMs / 86400000);

  if (diffMins < 1) return t('common.justNow');
  if (diffMins < 60) return t('common.minutesAgo', { count: diffMins });
  if (diffHours < 24) return t('common.hoursAgo', { count: diffHours });
  return t('common.daysAgo', { count: diffDays });
}

export default function UsersView() {
  const { t } = useTranslation();
  const [search, setSearch] = useState('');
  
  const { data: users = [], isLoading, error } = useQuery<UserData[]>({
    queryKey: ['admin-users'],
    queryFn: () => adminApi.getUsers().then(r => r.data),
  });

  const filtered = users.filter(u => 
    u.email.toLowerCase().includes(search.toLowerCase()) ||
    u.name.toLowerCase().includes(search.toLowerCase())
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
          <h1 className="text-2xl font-bold text-slate-800 dark:text-white">{t('admin.users.title')}</h1>
          <p className="text-slate-500 dark:text-slate-400">{t('admin.users.subtitle')} ({users.length})</p>
        </div>
        <button className="rounded-lg bg-blue-500 px-4 py-2 text-sm font-medium text-white hover:bg-blue-600 shadow-lg shadow-blue-500/30">
          + {t('admin.users.inviteUser')}
        </button>
      </div>

      <div className="mb-4">
        <input
          type="text"
          placeholder={t('admin.users.searchPlaceholder')}
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="w-full max-w-md rounded-lg border border-slate-200 bg-white px-4 py-2 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20 dark:border-slate-700 dark:bg-slate-800 dark:text-white dark:placeholder-slate-400"
        />
      </div>

      <div className="rounded-xl bg-slate-50 border border-slate-200 overflow-hidden dark:bg-slate-900 dark:border-slate-800">
        <table className="w-full">
          <thead className="bg-slate-100 dark:bg-slate-800">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">{t('admin.users.columns.user')}</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">{t('admin.users.columns.role')}</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">{t('admin.users.columns.tenant')}</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">{t('admin.users.columns.lastLogin')}</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">{t('admin.users.columns.actions')}</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200 dark:divide-slate-700">
            {filtered.map((user) => (
              <tr key={user.id} className="hover:bg-slate-100 dark:hover:bg-slate-800">
                <td className="px-6 py-4">
                  <div className="flex items-center gap-3">
                    <div className="h-8 w-8 rounded-full bg-slate-200 dark:bg-slate-700 flex items-center justify-center text-sm font-medium text-slate-700 dark:text-slate-200">
                      {user.name.split(' ').map(n => n[0]).join('')}
                    </div>
                    <div>
                      <p className="font-medium text-slate-800 dark:text-white">{user.name}</p>
                      <p className="text-sm text-slate-500 dark:text-slate-400">{user.email}</p>
                    </div>
                  </div>
                </td>
                <td className="px-6 py-4">
                  <span className={`rounded-full px-2 py-1 text-xs font-medium ${
                    user.role.includes('ADMIN') ? 'bg-purple-100 text-purple-700 dark:bg-purple-900/50 dark:text-purple-300' : 
                    user.role.includes('STAFF') ? 'bg-blue-100 text-blue-700 dark:bg-blue-900/50 dark:text-blue-300' : 
                    'bg-slate-100 text-slate-700 dark:bg-slate-700 dark:text-slate-300'
                  }`}>
                    {user.role}
                  </span>
                </td>
                <td className="px-6 py-4 text-slate-600 dark:text-slate-300">{user.tenant}</td>
                <td className="px-6 py-4 text-slate-500 dark:text-slate-400 text-sm">{formatRelativeTime(user.lastLoginAt, t)}</td>
                <td className="px-6 py-4">
                  <button className="text-sm text-blue-500 hover:text-blue-700 dark:text-blue-400 mr-3">{t('common.edit')}</button>
                  <button className="text-sm text-red-500 hover:text-red-700 dark:text-red-400">{t('common.delete')}</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
