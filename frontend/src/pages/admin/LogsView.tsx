import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Search, AlertCircle, AlertTriangle, Info, Activity } from 'lucide-react';
import { adminApi, LogEntry } from '@/api/admin';

// Maps server log level to the badge utility class defined in the design system
const levelBadgeClass: Record<string, string> = {
  ERROR: 'badge badge-danger',
  WARN:  'badge badge-warning',
  INFO:  'badge badge-info',
  DEBUG: 'badge badge-neutral',
};

export default function LogsView() {
  const { t } = useTranslation();
  const [levelFilter, setLevelFilter] = useState<string>('');
  const [search, setSearch] = useState('');

  const { data: logsData, isLoading, error } = useQuery({
    queryKey: ['admin-logs', levelFilter, search],
    queryFn: () =>
      adminApi.getLogs({ level: levelFilter || undefined, search: search || undefined, size: 50 })
        .then(r => r.data),
    staleTime: 10000,
  });

  const { data: stats } = useQuery({
    queryKey: ['admin-logs-stats'],
    queryFn: () => adminApi.getLogStats(24).then(r => r.data),
    staleTime: 30000,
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

  const logs: LogEntry[] = logsData?.content ?? [];

  return (
    <div>
      <h1 className="mb-2 text-2xl font-bold text-zinc-900 dark:text-white">{t('admin.logs.title')}</h1>
      <p className="mb-8 text-zinc-500 dark:text-zinc-400">{t('admin.logs.subtitle')}</p>

      {stats && (
        <div className="mb-6 grid gap-4 md:grid-cols-4">
          <div className="card p-4 animate-in animate-in-1">
            <div className="flex items-center justify-between mb-1">
              <p className="text-sm text-zinc-500 dark:text-zinc-400">Total (24h)</p>
              <Activity size={16} className="text-zinc-400" />
            </div>
            <p className="text-2xl font-bold text-zinc-900 dark:text-white">{stats.totalLogs}</p>
          </div>
          <div className="card p-4 animate-in animate-in-2 border-red-200 dark:border-red-800/50">
            <div className="flex items-center justify-between mb-1">
              <p className="text-sm text-red-600 dark:text-red-400">Errors</p>
              <AlertCircle size={16} className="text-red-500" />
            </div>
            <p className="text-2xl font-bold text-red-700 dark:text-red-300">{stats.errorCount}</p>
          </div>
          <div className="card p-4 animate-in animate-in-3 border-amber-200 dark:border-amber-800/50">
            <div className="flex items-center justify-between mb-1">
              <p className="text-sm text-amber-600 dark:text-amber-400">Warnings</p>
              <AlertTriangle size={16} className="text-amber-500" />
            </div>
            <p className="text-2xl font-bold text-amber-700 dark:text-amber-300">{stats.warnCount}</p>
          </div>
          <div className="card p-4 animate-in animate-in-4 border-blue-200 dark:border-blue-800/50">
            <div className="flex items-center justify-between mb-1">
              <p className="text-sm text-blue-600 dark:text-blue-400">Info</p>
              <Info size={16} className="text-blue-500" />
            </div>
            <p className="text-2xl font-bold text-blue-700 dark:text-blue-300">{stats.infoCount}</p>
          </div>
        </div>
      )}

      <div className="mb-4 flex gap-3">
        <div className="relative flex-1 max-w-xs">
          <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-zinc-400" />
          <input
            type="text"
            placeholder={t('common.search')}
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="input w-full pl-9"
          />
        </div>
        <select
          value={levelFilter}
          onChange={(e) => setLevelFilter(e.target.value)}
          className="input w-auto"
        >
          <option value="">All Levels</option>
          <option value="ERROR">Error</option>
          <option value="WARN">Warning</option>
          <option value="INFO">Info</option>
          <option value="DEBUG">Debug</option>
        </select>
      </div>

      <div className="card overflow-hidden animate-in animate-in-5">
        {logs.length === 0 ? (
          <p className="p-8 text-center text-zinc-500 dark:text-zinc-400">No logs found</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-zinc-50 dark:bg-zinc-800/50 border-b border-zinc-200 dark:border-zinc-700">
                <tr>
                  <th className="px-4 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400 w-24">Level</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400 w-40">Time</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400 w-36">Logger</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">Message</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-zinc-100 dark:divide-zinc-800">
                {logs.map((log) => (
                  <tr key={log.id} className="hover:bg-zinc-50 dark:hover:bg-zinc-800/50 transition-colors">
                    <td className="px-4 py-3">
                      <span className={levelBadgeClass[log.level] ?? 'badge badge-neutral'}>
                        {log.level}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-zinc-500 dark:text-zinc-400 whitespace-nowrap text-xs">
                      {new Date(log.createdAt).toLocaleString()}
                    </td>
                    <td className="px-4 py-3 text-zinc-600 dark:text-zinc-300 font-mono text-xs truncate max-w-[144px]">
                      {log.loggerName.split('.').pop()}
                    </td>
                    <td className="px-4 py-3 text-zinc-800 dark:text-white max-w-md truncate">
                      {log.message}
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
