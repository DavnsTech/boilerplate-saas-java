import { Link, Outlet, useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import {
  LayoutDashboard,
  Building2,
  Users,
  CreditCard,
  Puzzle,
  Palette,
  Globe,
  FileText,
  HardDrive,
  Settings,
  ArrowLeft,
} from 'lucide-react';
import { LanguageSwitcher } from '@/components/LanguageSwitcher';
import { ThemeToggle } from '@/components/ThemeToggle';

const navItems = [
  { path: '/demo',               labelKey: 'admin.nav.dashboard',     icon: LayoutDashboard },
  { path: '/demo/tenants',       labelKey: 'admin.nav.tenants',        icon: Building2 },
  { path: '/demo/users',         labelKey: 'admin.nav.users',          icon: Users },
  { path: '/demo/billing',       labelKey: 'admin.nav.billing',        icon: CreditCard },
  { path: '/demo/modules',       labelKey: 'admin.nav.modules',        icon: Puzzle },
  { path: '/demo/themes',        labelKey: 'admin.nav.themes',         icon: Palette },
  { path: '/demo/translations',  labelKey: 'admin.nav.translations',   icon: Globe },
  { path: '/demo/logs',          labelKey: 'admin.nav.logs',           icon: FileText },
  { path: '/demo/backups',       labelKey: 'admin.nav.backups',        icon: HardDrive },
  { path: '/demo/settings',      labelKey: 'admin.nav.settings',       icon: Settings },
];

export default function AdminLayout() {
  const location = useLocation();
  const { t } = useTranslation();

  return (
    <div className="min-h-screen bg-zinc-50 dark:bg-zinc-950">
      <aside className="fixed inset-y-0 left-0 w-64 bg-zinc-950 flex flex-col">
        <div className="px-6 py-6 border-b border-zinc-800">
          <h1 className="text-xl font-bold text-white tracking-tight">{t('admin.title')}</h1>
          <p className="text-xs text-zinc-500 mt-0.5">{t('admin.subtitle')}</p>
        </div>

        <nav className="flex-1 overflow-y-auto px-3 py-4">
          <div className="space-y-0.5">
            {navItems.map((item) => {
              const Icon = item.icon;
              const isActive = location.pathname === item.path;
              return (
                <Link
                  key={item.path}
                  to={item.path}
                  className={`flex items-center gap-3 rounded-lg px-4 py-2.5 text-sm font-medium transition-all ${
                    isActive
                      ? 'bg-primary-600 text-white'
                      : 'text-zinc-400 hover:text-white hover:bg-zinc-800/50'
                  }`}
                >
                  <Icon size={16} className="shrink-0" />
                  {t(item.labelKey)}
                </Link>
              );
            })}
          </div>
        </nav>

        <div className="px-3 py-4 border-t border-zinc-800">
          <Link
            to="/"
            className="flex items-center gap-2 px-4 py-2.5 text-sm text-zinc-400 hover:text-white transition-colors rounded-lg hover:bg-zinc-800/50"
          >
            <ArrowLeft size={16} className="shrink-0" />
            {t('admin.backToSite')}
          </Link>
        </div>
      </aside>

      <main className="ml-64">
        <header className="sticky top-0 z-10 border-b border-zinc-200 bg-white/80 dark:border-zinc-800 dark:bg-zinc-950/80 backdrop-blur-sm px-8 py-4">
          <div className="flex items-center justify-end gap-3">
            <ThemeToggle />
            <LanguageSwitcher />
            <span className="badge badge-success">{t('admin.demoMode')}</span>
            <div className="h-9 w-9 rounded-full bg-gradient-to-br from-primary-500 to-indigo-600 flex items-center justify-center text-white text-sm font-bold shadow">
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
