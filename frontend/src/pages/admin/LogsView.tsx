import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { adminApi, LogEntry, LogStats } from '@/api/admin';

const levelColors: Record<string, string> = {
  ERROR: 'bg-red-100 text-red-700 dark:bg-red-900/50 dark:text-red-300',
  WARN: 'bg-amber-100 text-amber-700 dark:bg-amber-900/50 dark:text-amber-300',
  INFO: 'bg-blue-100 text-blue-700 dark:bg-blue-900/50 dark:text-blue-300',
  DEBUG: 'bg-slate-100 text-slate-700 dark:bg-slate-700 dark:text-slate-300',
};

export default function LogsView() {
  const { t } = useTranslation();
  const [levelFilter, setLevelFilter] = useState<string>('');
  const [search, setSearch] = useState('');

  const { data: logsData, isLoading, error } = useQuery({
    queryKey: ['admin-logs', levelFilter, search],
    queryFn: () => adminApi.getLogs({ level: levelFilter || undefined, search: search || undefined, size: 50 }).then(r => r.data),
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

  const logs = logsData?.content || [];

  return (
    <div>
      <h1 className="mb-2 text-2xl font-bold text-slate-800 dark:text-white">{t('admin.logs.title')}</h1>
      <p className="mb-8 text-slate-500 dark:text-slate-400">{t('admin.logs.subtitle')}</p>

      {/* Stats */}
      {stats && (
        <div className="mb-6 grid gap-4 md:grid-cols-4">
          <div className="rounded-lg bg-slate-50 p-4 border border-slate-200 dark:bg-slate-900 dark:border-slate-800">
            <p className="text-sm text-slate-500 dark:text-slate-400">Total (24h)</p>
            <p className="text-2xl font-bold text-slate-800 dark:text-white">{stats.totalLogs}</p>
          </div>
          <div className="rounded-lg bg-red-50 p-4 border border-red-200 dark:bg-red-900/20 dark:border-red-800">
            <p className="text-sm text-red-600 dark:text-red-400">Errors</p>
            <p className="text-2xl font-bold text-red-700 dark:text-red-300">{stats.errorCount}</p>
          </div>
          <div className="rounded-lg bg-amber-50 p-4 border border-amber-200 dark:bg-amber-900/20 dark:border-amber-800">
            <p className="text-sm text-amber-600 dark:text-amber-400">Warnings</p>
            <p className="text-2xl font-bold text-amber-700 dark:text-amber-300">{stats.warnCount}</p>
          </div>
          <div className="rounded-lg bg-blue-50 p-4 border border-blue-200 dark:bg-blue-900/20 dark:border-blue-800">
            <p className="text-sm text-blue-600 dark:text-blue-400">Info</p>
            <p className="text-2xl font-bold text-blue-700 dark:text-blue-300">{stats.infoCount}</p>
          </div>
        </div>
      )}

      {/* Filters */}
      <div className="mb-4 flex gap-4">
        <input
          type="text"
          placeholder={t('common.search')}
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="flex-1 max-w-xs rounded-lg border border-slate-200 bg-white px-4 py-2 dark:border-slate-700 dark:bg-slate-800 dark:text-white"
        />
        <select
          value={levelFilter}
          onChange={(e) => setLevelFilter(e.target.value)}
          className="rounded-lg border border-slate-200 bg-white px-4 py-2 dark:border-slate-700 dark:bg-slate-800 dark:text-white"
        >
          <option value="">All Levels</option>
          <option value="ERROR">Error</option>
          <option value="WARN">Warning</option>
          <option value="INFO">Info</option>
          <option value="DEBUG">Debug</option>
        </select>
      </div>

      {/* Logs Table */}
      <div className="rounded-xl bg-slate-50 border border-slate-200 overflow-hidden dark:bg-slate-900 dark:border-slate-800">
        {logs.length === 0 ? (
          <p className="p-8 text-center text-slate-500 dark:text-slate-400">No logs found</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-100 dark:bg-slate-800">
                <tr>
                  <th className="px-4 py-3 text-left font-medium text-slate-500 dark:text-slate-400">Level</th>
                  <th className="px-4 py-3 text-left font-medium text-slate-500 dark:text-slate-400">Time</th>
                  <th className="px-4 py-3 text-left font-medium text-slate-500 dark:text-slate-400">Logger</th>
                  <th className="px-4 py-3 text-left font-medium text-slate-500 dark:text-slate-400">Message</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200 dark:divide-slate-700">
                {logs.map((log) => (
                  <tr key={log.id} className="hover:bg-slate-100 dark:hover:bg-slate-800">
                    <td className="px-4 py-3">
                      <span className={`rounded-full px-2 py-1 text-xs font-medium ${levelColors[log.level]}`}>
                        {log.level}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-slate-500 dark:text-slate-400 whitespace-nowrap">
                      {new Date(log.createdAt).toLocaleString()}
                    </td>
                    <td className="px-4 py-3 text-slate-600 dark:text-slate-300 font-mono text-xs">
                      {log.loggerName.split('.').pop()}
                    </td>
                    <td className="px-4 py-3 text-slate-800 dark:text-white max-w-md truncate">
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
