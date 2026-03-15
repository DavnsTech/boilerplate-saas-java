import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { ArrowLeft } from 'lucide-react';

export default function NotFoundPage() {
  const { t } = useTranslation();

  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-zinc-50 px-6 dark:bg-zinc-950">
      <div className="text-center">
        <p className="animate-in animate-in-1 text-sm font-medium tracking-widest text-primary-600 dark:text-primary-400">
          404
        </p>
        <h1 className="animate-in animate-in-2 mt-3 text-6xl font-bold tracking-tighter text-zinc-900 dark:text-zinc-50 sm:text-8xl">
          {t('errors.notFound')}
        </h1>
        <p className="animate-in animate-in-3 mt-4 text-base text-zinc-500 dark:text-zinc-400">
          {t('errors.notFound')}
        </p>
        <div className="animate-in animate-in-4 mt-10">
          <Link to="/" className="btn-primary gap-2">
            <ArrowLeft className="h-4 w-4" aria-hidden="true" />
            {t('nav.home')}
          </Link>
        </div>
      </div>
    </div>
  );
}
