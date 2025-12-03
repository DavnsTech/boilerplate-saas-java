import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { adminApi, SettingsData } from '@/api/admin';

const defaultSettings: SettingsData = {
  appName: 'SaaS Boilerplate',
  supportEmail: 'support@saas.io',
  rateLimitingEnabled: true,
  debugMode: false,
  smtpHost: 'smtp.example.com',
  smtpPort: 587,
};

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

  // Handle field change by mutating optimistically
  const handleFieldChange = (field: keyof SettingsData, value: string | number | boolean) => {
    const newData = { ...formData, [field]: value };
    queryClient.setQueryData(['admin-settings'], newData);
  };

  const handleSave = () => {
    updateMutation.mutate(formData);
  };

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
      <h1 className="mb-2 text-2xl font-bold text-slate-800 dark:text-white">{t('admin.settings.title')}</h1>
      <p className="mb-8 text-slate-500 dark:text-slate-400">{t('admin.settings.subtitle')}</p>

      <div className="space-y-6">
        {/* General */}
        <div className="rounded-xl bg-slate-50 p-6 border border-slate-200 dark:bg-slate-900 dark:border-slate-800">
          <h2 className="mb-4 text-lg font-semibold text-slate-800 dark:text-white">{t('admin.settings.general')}</h2>
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">{t('admin.settings.appName')}</label>
              <input 
                type="text" 
                value={formData.appName}
                onChange={(e) => handleFieldChange('appName', e.target.value)}
                className="w-full max-w-md rounded-lg border border-slate-200 bg-white px-4 py-2 dark:border-slate-700 dark:bg-slate-800 dark:text-white" 
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">{t('admin.settings.supportEmail')}</label>
              <input 
                type="email" 
                value={formData.supportEmail}
                onChange={(e) => handleFieldChange('supportEmail', e.target.value)}
                className="w-full max-w-md rounded-lg border border-slate-200 bg-white px-4 py-2 dark:border-slate-700 dark:bg-slate-800 dark:text-white" 
              />
            </div>
          </div>
        </div>

        {/* Security */}
        <div className="rounded-xl bg-slate-50 p-6 border border-slate-200 dark:bg-slate-900 dark:border-slate-800">
          <h2 className="mb-4 text-lg font-semibold text-slate-800 dark:text-white">{t('admin.settings.security')}</h2>
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <div>
                <p className="font-medium text-slate-700 dark:text-slate-200">{t('admin.settings.rateLimiting')}</p>
                <p className="text-sm text-slate-500 dark:text-slate-400">{t('admin.settings.rateLimitingDesc')}</p>
              </div>
              <button 
                onClick={() => handleFieldChange('rateLimitingEnabled', !formData.rateLimitingEnabled)}
                className={`relative h-6 w-11 rounded-full transition-colors ${formData.rateLimitingEnabled ? 'bg-blue-500' : 'bg-slate-300 dark:bg-slate-600'}`}
              >
                <span className={`absolute top-0.5 h-5 w-5 rounded-full bg-white shadow transition-transform ${formData.rateLimitingEnabled ? 'right-0.5' : 'left-0.5'}`} />
              </button>
            </div>
            <div className="flex items-center justify-between">
              <div>
                <p className="font-medium text-slate-700 dark:text-slate-200">{t('admin.settings.debugMode')}</p>
                <p className="text-sm text-slate-500 dark:text-slate-400">{t('admin.settings.debugModeDesc')}</p>
              </div>
              <button 
                onClick={() => handleFieldChange('debugMode', !formData.debugMode)}
                className={`relative h-6 w-11 rounded-full transition-colors ${formData.debugMode ? 'bg-blue-500' : 'bg-slate-300 dark:bg-slate-600'}`}
              >
                <span className={`absolute top-0.5 h-5 w-5 rounded-full bg-white shadow transition-transform ${formData.debugMode ? 'right-0.5' : 'left-0.5'}`} />
              </button>
            </div>
          </div>
        </div>

        {/* Email */}
        <div className="rounded-xl bg-slate-50 p-6 border border-slate-200 dark:bg-slate-900 dark:border-slate-800">
          <h2 className="mb-4 text-lg font-semibold text-slate-800 dark:text-white">{t('admin.settings.emailConfig')}</h2>
          <div className="grid gap-4 md:grid-cols-2">
            <div>
              <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">{t('admin.settings.smtpHost')}</label>
              <input 
                type="text" 
                value={formData.smtpHost}
                onChange={(e) => handleFieldChange('smtpHost', e.target.value)}
                className="w-full rounded-lg border border-slate-200 bg-white px-4 py-2 dark:border-slate-700 dark:bg-slate-800 dark:text-white" 
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">{t('admin.settings.smtpPort')}</label>
              <input 
                type="number" 
                value={formData.smtpPort}
                onChange={(e) => handleFieldChange('smtpPort', parseInt(e.target.value) || 587)}
                className="w-full rounded-lg border border-slate-200 bg-white px-4 py-2 dark:border-slate-700 dark:bg-slate-800 dark:text-white" 
              />
            </div>
          </div>
        </div>

        <button 
          onClick={handleSave}
          disabled={updateMutation.isPending}
          className="rounded-lg bg-blue-500 px-6 py-2 text-sm font-medium text-white hover:bg-blue-600 shadow-lg shadow-blue-500/30 disabled:opacity-50"
        >
          {updateMutation.isPending ? t('common.loading') : t('admin.settings.saveSettings')}
        </button>
        
        {updateMutation.isSuccess && (
          <span className="ml-4 text-sm text-emerald-600 dark:text-emerald-400">✓ {t('admin.saved')}</span>
        )}
      </div>
    </div>
  );
}
