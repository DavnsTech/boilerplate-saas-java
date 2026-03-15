import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { UserPlus, Search } from 'lucide-react';
import { adminApi, UserData } from '@/api/admin';

function formatRelativeTime(dateStr: string | null, t: (key: string, options?: Record<string, unknown>) => string): string {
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

function getRoleBadgeClass(role: string): string {
  if (role.includes('ADMIN')) return 'badge badge-danger';
  if (role.includes('STAFF')) return 'badge badge-info';
  return 'badge badge-neutral';
}

function getUserInitials(name: string): string {
  return name.split(' ').map(n => n[0]).join('').toUpperCase();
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
          <h1 className="text-2xl font-bold text-zinc-900 dark:text-white">{t('admin.users.title')}</h1>
          <p className="text-zinc-500 dark:text-zinc-400">
            {t('admin.users.subtitle')} ({users.length})
          </p>
        </div>
        <button className="btn btn-primary flex items-center gap-2">
          <UserPlus size={16} />
          {t('admin.users.inviteUser')}
        </button>
      </div>

      <div className="mb-4 relative w-full max-w-md">
        <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-zinc-400" />
        <input
          type="text"
          placeholder={t('admin.users.searchPlaceholder')}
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
                {t('admin.users.columns.user')}
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                {t('admin.users.columns.role')}
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                {t('admin.users.columns.tenant')}
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                {t('admin.users.columns.lastLogin')}
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                {t('admin.users.columns.actions')}
              </th>
            </tr>
          </thead>
          <tbody className="divide-y divide-zinc-100 dark:divide-zinc-800">
            {filtered.map((user) => (
              <tr key={user.id} className="hover:bg-zinc-50 dark:hover:bg-zinc-800/50 transition-colors">
                <td className="px-6 py-4">
                  <div className="flex items-center gap-3">
                    <div className="h-8 w-8 rounded-full bg-zinc-200 dark:bg-zinc-700 flex items-center justify-center text-xs font-semibold text-zinc-700 dark:text-zinc-200">
                      {getUserInitials(user.name)}
                    </div>
                    <div>
                      <p className="font-medium text-zinc-900 dark:text-white">{user.name}</p>
                      <p className="text-sm text-zinc-500 dark:text-zinc-400">{user.email}</p>
                    </div>
                  </div>
                </td>
                <td className="px-6 py-4">
                  <span className={getRoleBadgeClass(user.role)}>{user.role}</span>
                </td>
                <td className="px-6 py-4 text-zinc-600 dark:text-zinc-300">{user.tenant}</td>
                <td className="px-6 py-4 text-sm text-zinc-500 dark:text-zinc-400">
                  {formatRelativeTime(user.lastLoginAt, t)}
                </td>
                <td className="px-6 py-4 flex items-center gap-2">
                  <button className="btn btn-ghost text-sm">{t('common.edit')}</button>
                  <button className="btn btn-danger text-sm">{t('common.delete')}</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
