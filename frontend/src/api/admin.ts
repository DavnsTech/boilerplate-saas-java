import { apiClient } from './client';

export interface DashboardStats {
  totalTenants: number;
  activeUsers: number;
  mrr: number;
  activeSubscriptions: number;
}

export interface TenantData {
  id: number;
  name: string;
  slug: string;
  plan: string;
  users: number;
  mrr: number;
  status: string;
}

export interface UserData {
  id: number;
  email: string;
  name: string;
  role: string;
  tenant: string;
  lastLoginAt: string | null;
}

export interface PlanData {
  id: number;
  name: string;
  price: number;
  interval: string;
  features: string[];
  active: number;
}

export interface ModuleData {
  code: string;
  name: string;
  description: string;
  enabled: boolean;
}

export interface ThemeData {
  id: number;
  name: string;
  code: string;
  primary: string;
  secondary: string;
  isDefault: boolean;
}

export interface SettingsData {
  appName: string;
  supportEmail: string;
  rateLimitingEnabled: boolean;
  debugMode: boolean;
  smtpHost: string;
  smtpPort: number;
}

export interface LogEntry {
  id: number;
  level: 'ERROR' | 'WARN' | 'INFO' | 'DEBUG';
  message: string;
  loggerName: string;
  tenantId: number | null;
  createdAt: string;
}

export interface LogStats {
  totalLogs: number;
  errorCount: number;
  warnCount: number;
  infoCount: number;
}

export interface BackupData {
  id: number;
  tenantId: number | null;
  filename: string;
  fileSize: number;
  type: string;
  status: string;
  description: string;
  versionNumber: number;
  createdAt: string;
  completedAt: string | null;
}

export interface TranslationData {
  locale: string;
  translations: Record<string, string>;
}

// Use the existing apiClient with interceptors for consistent error handling
export const adminApi = {
  // Dashboard
  getStats: () => apiClient.get<DashboardStats>('/admin/stats'),
  
  // Tenants
  getTenants: () => apiClient.get<TenantData[]>('/admin/tenants'),
  
  // Users
  getUsers: () => apiClient.get<UserData[]>('/admin/users'),
  
  // Plans
  getPlans: () => apiClient.get<PlanData[]>('/admin/plans'),
  
  // Modules
  getModules: () => apiClient.get<ModuleData[]>('/admin/modules'),
  toggleModule: (code: string) => apiClient.put<ModuleData>(`/admin/modules/${code}/toggle`),
  
  // Themes
  getThemes: () => apiClient.get<ThemeData[]>('/admin/themes'),
  updateTheme: (id: number, data: Partial<ThemeData>) => apiClient.put<ThemeData>(`/admin/themes/${id}`, data),
  
  // Settings
  getSettings: () => apiClient.get<SettingsData>('/admin/settings'),
  updateSettings: (data: Partial<SettingsData>) => apiClient.put<SettingsData>('/admin/settings', data),

  // Logs
  getLogs: (params?: { level?: string; search?: string; page?: number; size?: number }) => 
    apiClient.get<{ content: LogEntry[]; totalElements: number }>('/api/v1/logs', { params }),
  getLogStats: (hours = 24) => apiClient.get<LogStats>(`/api/v1/logs/stats?hours=${hours}`),

  // Backups
  getBackups: (page = 0, size = 10) => 
    apiClient.get<{ content: BackupData[]; totalElements: number }>('/api/v1/backups', { params: { page, size } }),
  createBackup: (data: { tenantId?: number; type: string; description?: string }) => 
    apiClient.post<BackupData>('/api/v1/backups', data),
  deleteBackup: (id: number) => apiClient.delete(`/api/v1/backups/${id}`),
  downloadBackup: (id: number) => apiClient.get(`/api/v1/backups/${id}/download`, { responseType: 'blob' }),

  // Translations
  getTranslations: (locale: string) => apiClient.get<Record<string, string>>(`/api/v1/translations/${locale}`),
  getAvailableLocales: () => apiClient.get<string[]>('/api/v1/translations/locales'),
  setTranslation: (locale: string, key: string, value: string, namespace?: string) => 
    apiClient.post(`/api/v1/translations/${locale}`, { key, value, namespace }),
};
