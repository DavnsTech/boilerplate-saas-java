import { Link, Outlet, useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { LanguageSwitcher } from '@/components/LanguageSwitcher';
import { ThemeToggle } from '@/components/ThemeToggle';

const navItems = [
  { path: '/demo', labelKey: 'admin.nav.dashboard', icon: '📊' },
  { path: '/demo/tenants', labelKey: 'admin.nav.tenants', icon: '🏢' },
  { path: '/demo/users', labelKey: 'admin.nav.users', icon: '👥' },
  { path: '/demo/billing', labelKey: 'admin.nav.billing', icon: '💳' },
  { path: '/demo/modules', labelKey: 'admin.nav.modules', icon: '🧩' },
  { path: '/demo/themes', labelKey: 'admin.nav.themes', icon: '🎨' },
  { path: '/demo/translations', labelKey: 'admin.nav.translations', icon: '🌐' },
  { path: '/demo/logs', labelKey: 'admin.nav.logs', icon: '📋' },
  { path: '/demo/backups', labelKey: 'admin.nav.backups', icon: '💾' },
  { path: '/demo/settings', labelKey: 'admin.nav.settings', icon: '⚙️' },
];

export default function AdminLayout() {
  const location = useLocation();
  const { t } = useTranslation();

  return (
    <div className="min-h-screen bg-white dark:bg-slate-950">
      {/* Sidebar */}
      <aside className="fixed inset-y-0 left-0 w-64 border-r border-slate-200 bg-slate-50 dark:border-slate-800 dark:bg-slate-900">
        <div className="p-6">
          <h1 className="text-xl font-bold text-blue-600 dark:text-blue-400">{t('admin.title')}</h1>
          <p className="text-xs text-slate-500 dark:text-slate-400">{t('admin.subtitle')}</p>
        </div>
        
        <nav className="mt-2 px-3">
          <div className="space-y-1">
            {navItems.map((item) => (
              <Link
                key={item.path}
                to={item.path}
                className={`flex items-center gap-3 rounded-lg px-4 py-2.5 text-sm font-medium transition-all ${
                  location.pathname === item.path
                    ? 'bg-blue-500 text-white shadow-md shadow-blue-500/30'
                    : 'text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800'
                }`}
              >
                <span className="text-lg">{item.icon}</span> {t(item.labelKey)}
              </Link>
            ))}
          </div>
        </nav>

        <div className="absolute bottom-0 left-0 right-0 border-t border-slate-200 p-4 dark:border-slate-800">
          <Link to="/" className="flex items-center gap-2 text-sm text-slate-500 hover:text-slate-700 dark:text-slate-400 dark:hover:text-slate-200">
            ← {t('admin.backToSite')}
          </Link>
        </div>
      </aside>

      {/* Main Content */}
      <main className="ml-64">
        {/* Header */}
        <header className="sticky top-0 z-10 border-b border-slate-200 bg-white/80 px-8 py-4 backdrop-blur-sm dark:border-slate-800 dark:bg-slate-950/80">
          <div className="flex items-center justify-end gap-3">
            <ThemeToggle />
            <LanguageSwitcher />
            <span className="rounded-full bg-emerald-100 px-3 py-1 text-xs font-medium text-emerald-700 dark:bg-emerald-900/50 dark:text-emerald-400">
              {t('admin.demoMode')}
            </span>
            <div className="h-9 w-9 rounded-full bg-gradient-to-br from-blue-500 to-purple-500 flex items-center justify-center text-white text-sm font-bold shadow-lg">
              SA
            </div>
          </div>
        </header>

        <div className="p-8">
          <Outlet />
        </div>
      </main>
    </div>
  );
}
