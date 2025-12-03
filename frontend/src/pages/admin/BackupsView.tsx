import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { adminApi, BackupData } from '@/api/admin';

const statusColors: Record<string, string> = {
  COMPLETED: 'bg-emerald-100 text-emerald-700 dark:bg-emerald-900/50 dark:text-emerald-300',
  PENDING: 'bg-amber-100 text-amber-700 dark:bg-amber-900/50 dark:text-amber-300',
  FAILED: 'bg-red-100 text-red-700 dark:bg-red-900/50 dark:text-red-300',
  IN_PROGRESS: 'bg-blue-100 text-blue-700 dark:bg-blue-900/50 dark:text-blue-300',
};

function formatBytes(bytes: number): string {
  if (bytes === 0) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return `${parseFloat((bytes / Math.pow(k, i)).toFixed(1))} ${sizes[i]}`;
}

export default function BackupsView() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [showCreateModal, setShowCreateModal] = useState(false);

  const { data: backupsData, isLoading, error } = useQuery({
    queryKey: ['admin-backups'],
    queryFn: () => adminApi.getBackups(0, 20).then(r => r.data),
    staleTime: 30000,
  });

  const createMutation = useMutation({
    mutationFn: (data: { type: string; description?: string }) => adminApi.createBackup(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-backups'] });
      setShowCreateModal(false);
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

  const backups = backupsData?.content || [];

  const handleCreateBackup = () => {
    createMutation.mutate({ type: 'FULL', description: 'Manual backup from admin panel' });
  };

  return (
    <div>
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-800 dark:text-white">{t('admin.backups.title')}</h1>
          <p className="text-slate-500 dark:text-slate-400">{t('admin.backups.subtitle')}</p>
        </div>
        <button 
          onClick={handleCreateBackup}
          disabled={createMutation.isPending}
          className="rounded-lg bg-blue-500 px-4 py-2 text-sm font-medium text-white hover:bg-blue-600 shadow-lg shadow-blue-500/30 disabled:opacity-50"
        >
          {createMutation.isPending ? t('common.loading') : '+ Create Backup'}
        </button>
      </div>

      {/* Backups List */}
      <div className="rounded-xl bg-slate-50 border border-slate-200 overflow-hidden dark:bg-slate-900 dark:border-slate-800">
        {backups.length === 0 ? (
          <p className="p-8 text-center text-slate-500 dark:text-slate-400">No backups found</p>
        ) : (
          <table className="w-full">
            <thead className="bg-slate-100 dark:bg-slate-800">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">Filename</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">Type</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">Size</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">Status</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">Created</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase dark:text-slate-400">{t('common.actions')}</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200 dark:divide-slate-700">
              {backups.map((backup) => (
                <tr key={backup.id} className="hover:bg-slate-100 dark:hover:bg-slate-800">
                  <td className="px-6 py-4">
                    <div>
                      <p className="font-medium text-slate-800 dark:text-white">{backup.filename}</p>
                      {backup.description && (
                        <p className="text-sm text-slate-500 dark:text-slate-400">{backup.description}</p>
                      )}
                    </div>
                  </td>
                  <td className="px-6 py-4 text-slate-600 dark:text-slate-300">{backup.type}</td>
                  <td className="px-6 py-4 text-slate-600 dark:text-slate-300">{formatBytes(backup.fileSize)}</td>
                  <td className="px-6 py-4">
                    <span className={`rounded-full px-2 py-1 text-xs font-medium ${statusColors[backup.status] || statusColors.PENDING}`}>
                      {backup.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-slate-500 dark:text-slate-400 text-sm">
                    {new Date(backup.createdAt).toLocaleString()}
                  </td>
                  <td className="px-6 py-4">
                    <button className="text-sm text-blue-500 hover:text-blue-700 dark:text-blue-400 mr-3">
                      Download
                    </button>
                    <button 
                      onClick={() => deleteMutation.mutate(backup.id)}
                      className="text-sm text-red-500 hover:text-red-700 dark:text-red-400"
                    >
                      {t('common.delete')}
                    </button>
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
