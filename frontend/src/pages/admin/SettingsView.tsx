import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Check } from 'lucide-react';
import { adminApi, SettingsData } from '@/api/admin';

const defaultSettings: SettingsData = {
  appName:              'SaaS Boilerplate',
  supportEmail:         'support@saas.io',
  rateLimitingEnabled:  true,
  debugMode:            false,
  smtpHost:             'smtp.example.com',
  smtpPort:             587,
};

function ToggleSwitch({ checked, onToggle }: { checked: boolean; onToggle: () => void }) {
  return (
    <button
      onClick={onToggle}
      role="switch"
      aria-checked={checked}
      className={`relative h-6 w-11 rounded-full transition-colors focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2 ${
        checked ? 'bg-primary-600' : 'bg-zinc-300 dark:bg-zinc-600'
      }`}
    >
      <span
        className={`absolute top-0.5 left-0.5 h-5 w-5 rounded-full bg-white shadow transition-transform ${
          checked ? 'translate-x-5' : 'translate-x-0'
        }`}
      />
    </button>
  );
}

export default function SettingsView() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();

  const { data: formData = defaultSettings, isLoading, error } = useQuery<SettingsData>({
    queryKey: ['admin-settings'],
    queryFn: () => adminApi.getSettings().then(r => r.data),
    staleTime: 30000,
  });

  const updateMutation = useMutation({
    mutationFn: (data: Partial<SettingsData>) => adminApi.updateSettings(data),
    onSuccess: (response) => {
      queryClient.setQueryData(['admin-settings'], response.data);
    },
  });

  // Optimistic local update keeps the form responsive while the mutation is in flight
  const handleFieldChange = (field: keyof SettingsData, value: string | number | boolean) => {
    queryClient.setQueryData(['admin-settings'], { ...formData, [field]: value });
  };

  const handleSave = () => {
    updateMutation.mutate(formData);
  };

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
      <h1 className="mb-2 text-2xl font-bold text-zinc-900 dark:text-white">{t('admin.settings.title')}</h1>
      <p className="mb-8 text-zinc-500 dark:text-zinc-400">{t('admin.settings.subtitle')}</p>

      <div className="space-y-6">
        <div className="card p-6 animate-in animate-in-1">
          <h2 className="mb-4 text-base font-semibold text-zinc-900 dark:text-white">{t('admin.settings.general')}</h2>
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-zinc-700 dark:text-zinc-300 mb-1.5">
                {t('admin.settings.appName')}
              </label>
              <input
                type="text"
                value={formData.appName}
                onChange={(e) => handleFieldChange('appName', e.target.value)}
                className="input w-full max-w-md"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-zinc-700 dark:text-zinc-300 mb-1.5">
                {t('admin.settings.supportEmail')}
              </label>
              <input
                type="email"
                value={formData.supportEmail}
                onChange={(e) => handleFieldChange('supportEmail', e.target.value)}
                className="input w-full max-w-md"
              />
            </div>
          </div>
        </div>

        <div className="card p-6 animate-in animate-in-2">
          <h2 className="mb-4 text-base font-semibold text-zinc-900 dark:text-white">{t('admin.settings.security')}</h2>
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <div>
                <p className="font-medium text-zinc-700 dark:text-zinc-200">{t('admin.settings.rateLimiting')}</p>
                <p className="text-sm text-zinc-500 dark:text-zinc-400">{t('admin.settings.rateLimitingDesc')}</p>
              </div>
              <ToggleSwitch
                checked={formData.rateLimitingEnabled}
                onToggle={() => handleFieldChange('rateLimitingEnabled', !formData.rateLimitingEnabled)}
              />
            </div>
            <div className="flex items-center justify-between">
              <div>
                <p className="font-medium text-zinc-700 dark:text-zinc-200">{t('admin.settings.debugMode')}</p>
                <p className="text-sm text-zinc-500 dark:text-zinc-400">{t('admin.settings.debugModeDesc')}</p>
              </div>
              <ToggleSwitch
                checked={formData.debugMode}
                onToggle={() => handleFieldChange('debugMode', !formData.debugMode)}
              />
            </div>
          </div>
        </div>

        <div className="card p-6 animate-in animate-in-3">
          <h2 className="mb-4 text-base font-semibold text-zinc-900 dark:text-white">{t('admin.settings.emailConfig')}</h2>
          <div className="grid gap-4 md:grid-cols-2">
            <div>
              <label className="block text-sm font-medium text-zinc-700 dark:text-zinc-300 mb-1.5">
                {t('admin.settings.smtpHost')}
              </label>
              <input
                type="text"
                value={formData.smtpHost}
                onChange={(e) => handleFieldChange('smtpHost', e.target.value)}
                className="input w-full"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-zinc-700 dark:text-zinc-300 mb-1.5">
                {t('admin.settings.smtpPort')}
              </label>
              <input
                type="number"
                value={formData.smtpPort}
                onChange={(e) => handleFieldChange('smtpPort', parseInt(e.target.value) || 587)}
                className="input w-full"
              />
            </div>
          </div>
        </div>

        <div className="flex items-center gap-4 animate-in animate-in-4">
          <button
            onClick={handleSave}
            disabled={updateMutation.isPending}
            className="btn btn-primary disabled:opacity-50"
          >
            {updateMutation.isPending ? t('common.loading') : t('admin.settings.saveSettings')}
          </button>

          {updateMutation.isSuccess && (
            <span className="flex items-center gap-1.5 text-sm font-medium text-emerald-600 dark:text-emerald-400">
              <Check size={15} />
              {t('admin.saved')}
            </span>
          )}
        </div>
      </div>
    </div>
  );
}
