import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { LanguageSwitcher } from '@/components/LanguageSwitcher';

export default function HomePage() {
  const { t } = useTranslation();

  return (
    <div className="min-h-screen bg-gradient-to-br from-primary-50 via-white to-secondary-50">
      <header className="mx-auto flex max-w-7xl items-center justify-between px-4 py-6">
        <div className="text-xl font-bold text-primary-600">SaaS</div>
        <div className="flex items-center gap-4">
          <LanguageSwitcher />
          <Link to="/login" className="btn-outline">
            {t('auth.login')}
          </Link>
          <Link to="/register" className="btn-primary">
            {t('auth.register')}
          </Link>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-4 py-20">
        <div className="text-center">
          <h1 className="text-5xl font-bold tracking-tight text-gray-900 sm:text-6xl">
            {t('landing.hero.title')}
          </h1>
          <p className="mt-6 text-xl text-gray-600">
            {t('landing.hero.subtitle')}
          </p>
          <div className="mt-10 flex items-center justify-center gap-4">
            <Link to="/register" className="btn-primary px-8 py-3 text-lg">
              {t('auth.register')}
            </Link>
            <Link to="/login" className="btn-outline px-8 py-3 text-lg">
              {t('auth.login')}
            </Link>
          </div>
        </div>

        <div className="mt-32 grid gap-8 md:grid-cols-3">
          <div className="card text-center">
            <div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-full bg-primary-100">
              <svg className="h-6 w-6 text-primary-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
              </svg>
            </div>
            <h3 className="text-lg font-semibold">{t('landing.features.multiTenant.title')}</h3>
            <p className="mt-2 text-gray-600">{t('landing.features.multiTenant.desc')}</p>
          </div>

          <div className="card text-center">
            <div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-full bg-primary-100">
              <svg className="h-6 w-6 text-primary-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
              </svg>
            </div>
            <h3 className="text-lg font-semibold">{t('landing.features.secure.title')}</h3>
            <p className="mt-2 text-gray-600">{t('landing.features.secure.desc')}</p>
          </div>

          <div className="card text-center">
            <div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-full bg-primary-100">
              <svg className="h-6 w-6 text-primary-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 10h18M7 15h1m4 0h1m-7 4h12a3 3 0 003-3V8a3 3 0 00-3-3H6a3 3 0 00-3 3v8a3 3 0 003 3z" />
              </svg>
            </div>
            <h3 className="text-lg font-semibold">{t('landing.features.payments.title')}</h3>
            <p className="mt-2 text-gray-600">{t('landing.features.payments.desc')}</p>
          </div>
        </div>
      </main>

      <footer className="mt-20 border-t border-gray-200 py-8">
        <div className="mx-auto max-w-7xl px-4 text-center text-sm text-gray-500">
          Built by <a href="https://davnstech.com" className="text-primary-600 hover:underline">Davnstech.com</a>
        </div>
      </footer>
    </div>
  );
}
