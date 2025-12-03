import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  const { t } = useTranslation();

  return (
    <div className="flex min-h-screen flex-col items-center justify-center">
      <h1 className="text-6xl font-bold text-gray-900">404</h1>
      <p className="mt-4 text-xl text-gray-600">{t('errors.notFound')}</p>
      <Link to="/" className="btn-primary mt-8">
        {t('nav.home')}
      </Link>
    </div>
  );
}

