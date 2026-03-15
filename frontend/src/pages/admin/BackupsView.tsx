import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Plus, Download, Trash2 } from 'lucide-react';
import { adminApi, BackupData } from '@/api/admin';

// Maps backup status to the badge utility class defined in the design system
const statusBadgeClass: Record<string, string> = {
  COMPLETED:   'badge badge-success',
  PENDING:     'badge badge-warning',
  FAILED:      'badge badge-danger',
  IN_PROGRESS: 'badge badge-info',
};

function formatBytes(bytes: number): string {
  if (bytes === 0) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB'];
  const index = Math.floor(Math.log(bytes) / Math.log(k));
  return `${parseFloat((bytes / Math.pow(k, index)).toFixed(1))} ${sizes[index]}`;
}

export default function BackupsView() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();

  const { data: backupsData, isLoading, error } = useQuery({
    queryKey: ['admin-backups'],
    queryFn: () => adminApi.getBackups(0, 20).then(r => r.data),
    staleTime: 30000,
  });

  const createMutation = useMutation({
    mutationFn: (data: { type: string; description?: string }) => adminApi.createBackup(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-backups'] });
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => adminApi.deleteBackup(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-backups'] });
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

  const backups: BackupData[] = backupsData?.content ?? [];

  const handleCreateBackup = () => {
    createMutation.mutate({ type: 'FULL', description: 'Manual backup from admin panel' });
  };

  return (
    <div>
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-zinc-900 dark:text-white">{t('admin.backups.title')}</h1>
          <p className="text-zinc-500 dark:text-zinc-400">{t('admin.backups.subtitle')}</p>
        </div>
        <button
          onClick={handleCreateBackup}
          disabled={createMutation.isPending}
          className="btn btn-primary flex items-center gap-2 disabled:opacity-50"
        >
          <Plus size={16} />
          {createMutation.isPending ? t('common.loading') : t('admin.backups.createBackup')}
        </button>
      </div>

      <div className="card overflow-hidden animate-in animate-in-1">
        {backups.length === 0 ? (
          <p className="p-8 text-center text-zinc-500 dark:text-zinc-400">No backups found</p>
        ) : (
          <table className="w-full">
            <thead className="bg-zinc-50 dark:bg-zinc-800/50 border-b border-zinc-200 dark:border-zinc-700">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                  Filename
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                  Type
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                  Size
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                  Status
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                  Created
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-zinc-500 uppercase tracking-wider dark:text-zinc-400">
                  {t('common.actions')}
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-zinc-100 dark:divide-zinc-800">
              {backups.map((backup) => (
                <tr key={backup.id} className="hover:bg-zinc-50 dark:hover:bg-zinc-800/50 transition-colors">
                  <td className="px-6 py-4">
                    <p className="font-medium text-zinc-900 dark:text-white">{backup.filename}</p>
                    {backup.description && (
                      <p className="text-sm text-zinc-500 dark:text-zinc-400">{backup.description}</p>
                    )}
                  </td>
                  <td className="px-6 py-4 text-zinc-600 dark:text-zinc-300 text-sm">{backup.type}</td>
                  <td className="px-6 py-4 text-zinc-600 dark:text-zinc-300 text-sm">{formatBytes(backup.fileSize)}</td>
                  <td className="px-6 py-4">
                    <span className={statusBadgeClass[backup.status] ?? 'badge badge-neutral'}>
                      {backup.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-sm text-zinc-500 dark:text-zinc-400 whitespace-nowrap">
                    {new Date(backup.createdAt).toLocaleString()}
                  </td>
                  <td className="px-6 py-4">
                    <div className="flex items-center gap-2">
                      <button className="btn btn-ghost p-2" aria-label="Download backup">
                        <Download size={15} />
                      </button>
                      <button
                        onClick={() => deleteMutation.mutate(backup.id)}
                        disabled={deleteMutation.isPending}
                        className="btn btn-danger p-2"
                        aria-label={t('common.delete')}
                      >
                        <Trash2 size={15} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
