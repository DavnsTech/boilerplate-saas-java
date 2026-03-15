import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Zap, Shield, CreditCard } from 'lucide-react';
import { ThemeToggle } from '@/components/ThemeToggle';
import { LanguageSwitcher } from '@/components/LanguageSwitcher';

// Dot grid is defined inline so it responds correctly to dark mode via Tailwind's class strategy
const DOT_GRID_LIGHT =
  'radial-gradient(circle, #d4d4d8 1px, transparent 1px)';
const DOT_GRID_DARK =
  'radial-gradient(circle, #3f3f46 1px, transparent 1px)';

function NavBar() {
  const { t } = useTranslation();

  return (
    <header className="mx-auto flex max-w-7xl items-center justify-between px-6 py-5">
      <span className="text-xl font-bold tracking-tight text-primary-600">
        SaaS
      </span>
      <nav className="flex items-center gap-3">
        <LanguageSwitcher />
        <ThemeToggle />
        <Link to="/login" className="btn-outline">
          {t('auth.login')}
        </Link>
        <Link to="/register" className="btn-primary">
          {t('auth.register')}
        </Link>
      </nav>
    </header>
  );
}

interface FeatureCardProps {
  icon: React.ReactNode;
  title: string;
  description: string;
  animationClass: string;
}

function FeatureCard({ icon, title, description, animationClass }: FeatureCardProps) {
  return (
    <div
      className={`card text-center transition-all duration-200 hover:border-primary-300 hover:shadow-md dark:hover:border-primary-700 ${animationClass} animate-in`}
    >
      <div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-xl bg-primary-50 text-primary-600 dark:bg-primary-500/10 dark:text-primary-400">
        {icon}
      </div>
      <h3 className="text-base font-semibold tracking-tight text-zinc-900 dark:text-zinc-100">
        {title}
      </h3>
      <p className="mt-2 text-sm leading-relaxed text-zinc-500 dark:text-zinc-400">
        {description}
      </p>
    </div>
  );
}

export default function HomePage() {
  const { t } = useTranslation();

  return (
    // The background color is set on <body> via Tailwind base styles; we layer the dot grid on top
    <div className="relative min-h-screen">
      <div
        className="pointer-events-none absolute inset-0 dark:hidden"
        style={{ backgroundImage: DOT_GRID_LIGHT, backgroundSize: '24px 24px' }}
        aria-hidden="true"
      />
      <div
        className="pointer-events-none absolute inset-0 hidden dark:block"
        style={{ backgroundImage: DOT_GRID_DARK, backgroundSize: '24px 24px' }}
        aria-hidden="true"
      />

      <div className="relative">
        <NavBar />

        <main className="mx-auto max-w-7xl px-6 pb-24 pt-16">
          <section className="animate-in animate-in-1 py-20 text-center">
            <h1 className="text-5xl font-bold tracking-tighter text-zinc-900 dark:text-zinc-50 sm:text-7xl">
              {t('landing.hero.title')}
            </h1>
            <p className="mx-auto mt-6 max-w-2xl text-lg leading-relaxed text-zinc-500 dark:text-zinc-400">
              {t('landing.hero.subtitle')}
            </p>
            <div className="mt-10 flex flex-wrap items-center justify-center gap-4">
              <Link to="/register" className="btn-primary px-8 py-3 text-base">
                {t('auth.register')}
              </Link>
              <Link to="/login" className="btn-outline px-8 py-3 text-base">
                {t('auth.login')}
              </Link>
            </div>
          </section>

          <section className="mt-24 grid gap-6 md:grid-cols-3">
            <FeatureCard
              icon={<Zap className="h-6 w-6" />}
              title={t('landing.features.multiTenant.title')}
              description={t('landing.features.multiTenant.desc')}
              animationClass="animate-in-2"
            />
            <FeatureCard
              icon={<Shield className="h-6 w-6" />}
              title={t('landing.features.secure.title')}
              description={t('landing.features.secure.desc')}
              animationClass="animate-in-3"
            />
            <FeatureCard
              icon={<CreditCard className="h-6 w-6" />}
              title={t('landing.features.payments.title')}
              description={t('landing.features.payments.desc')}
              animationClass="animate-in-4"
            />
          </section>
        </main>

        <footer className="border-t border-zinc-200 py-8 dark:border-zinc-800">
          <p className="text-center text-sm text-zinc-400">
            Built by{' '}
            <a
              href="https://davnstech.com"
              className="text-primary-600 hover:underline dark:text-primary-400"
              target="_blank"
              rel="noopener noreferrer"
            >
              Davnstech.com
            </a>
          </p>
        </footer>
      </div>
    </div>
  );
}
