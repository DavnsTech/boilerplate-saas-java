import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { AlertCircle } from 'lucide-react';
import { useRegister } from '@/hooks/useAuth';
import { isApiError } from '@/api/client';
import { ThemeToggle } from '@/components/ThemeToggle';

const DOT_GRID =
  'radial-gradient(circle, rgba(99,102,241,0.25) 1px, transparent 1px)';

function BrandPanel() {
  return (
    <div
      className="relative hidden flex-col justify-between overflow-hidden bg-zinc-900 p-12 lg:flex"
      style={{ backgroundImage: DOT_GRID, backgroundSize: '24px 24px' }}
    >
      <span className="text-xl font-bold tracking-tight text-white">SaaS</span>
      <div>
        <blockquote className="text-2xl font-semibold leading-snug tracking-tight text-white">
          "Join teams already shipping with confidence."
        </blockquote>
        <p className="mt-4 text-sm text-zinc-400">
          Get started in under 60 seconds.
        </p>
      </div>
      <p className="text-xs text-zinc-600">
        &copy; {new Date().getFullYear()} Davnstech.com
      </p>
    </div>
  );
}

interface ErrorAlertProps {
  message: string;
}

function ErrorAlert({ message }: ErrorAlertProps) {
  return (
    <div
      role="alert"
      className="flex items-start gap-2.5 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700 dark:border-red-500/20 dark:bg-red-500/10 dark:text-red-400"
    >
      <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" aria-hidden="true" />
      <span>{message}</span>
    </div>
  );
}

export default function RegisterPage() {
  const { t } = useTranslation();
  const register = useRegister();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = (event: React.FormEvent) => {
    event.preventDefault();
    setError('');

    if (password !== confirmPassword) {
      setError(t('errors.passwordMismatch'));
      return;
    }

    if (password.length < 8) {
      setError(t('errors.passwordTooShort'));
      return;
    }

    register.mutate(
      { email, password, firstName, lastName },
      {
        onError: (err) => {
          if (isApiError(err)) {
            setError(err.response.data.message);
          } else {
            setError(t('errors.networkError'));
          }
        },
      }
    );
  };

  return (
    <div className="grid min-h-screen lg:grid-cols-2">
      <BrandPanel />

      {/* Right side — form panel */}
      <div className="relative flex items-center justify-center bg-zinc-50 px-6 py-12 dark:bg-zinc-950">
        <div className="absolute right-4 top-4">
          <ThemeToggle />
        </div>

        <div className="w-full max-w-sm animate-in animate-in-1">
          <div className="mb-8">
            <span className="mb-6 block text-lg font-bold tracking-tight text-primary-600 lg:hidden">
              SaaS
            </span>
            <h1 className="text-2xl font-bold tracking-tight text-zinc-900 dark:text-zinc-50">
              {t('auth.register')}
            </h1>
            <p className="mt-1 text-sm text-zinc-500 dark:text-zinc-400">
              {t('auth.hasAccount')}{' '}
              <Link
                to="/login"
                className="font-medium text-primary-600 hover:underline dark:text-primary-400"
              >
                {t('auth.login')}
              </Link>
            </p>
          </div>

          {error && <div className="mb-5"><ErrorAlert message={error} /></div>}

          <form onSubmit={handleSubmit} className="space-y-4" noValidate>
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label
                  htmlFor="firstName"
                  className="mb-1.5 block text-sm font-medium text-zinc-700 dark:text-zinc-300"
                >
                  {t('auth.firstName')}
                </label>
                <input
                  id="firstName"
                  type="text"
                  className="input"
                  value={firstName}
                  onChange={(event) => setFirstName(event.target.value)}
                  autoComplete="given-name"
                />
              </div>
              <div>
                <label
                  htmlFor="lastName"
                  className="mb-1.5 block text-sm font-medium text-zinc-700 dark:text-zinc-300"
                >
                  {t('auth.lastName')}
                </label>
                <input
                  id="lastName"
                  type="text"
                  className="input"
                  value={lastName}
                  onChange={(event) => setLastName(event.target.value)}
                  autoComplete="family-name"
                />
              </div>
            </div>

            <div>
              <label
                htmlFor="email"
                className="mb-1.5 block text-sm font-medium text-zinc-700 dark:text-zinc-300"
              >
                {t('auth.email')}
              </label>
              <input
                id="email"
                type="email"
                className="input"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                required
                aria-required="true"
                autoComplete="email"
              />
            </div>

            <div>
              <label
                htmlFor="password"
                className="mb-1.5 block text-sm font-medium text-zinc-700 dark:text-zinc-300"
              >
                {t('auth.password')}
              </label>
              <input
                id="password"
                type="password"
                className="input"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                required
                aria-required="true"
                autoComplete="new-password"
              />
            </div>

            <div>
              <label
                htmlFor="confirmPassword"
                className="mb-1.5 block text-sm font-medium text-zinc-700 dark:text-zinc-300"
              >
                {t('auth.confirmPassword')}
              </label>
              <input
                id="confirmPassword"
                type="password"
                className="input"
                value={confirmPassword}
                onChange={(event) => setConfirmPassword(event.target.value)}
                required
                aria-required="true"
                autoComplete="new-password"
              />
            </div>

            <button
              type="submit"
              className="btn-primary w-full"
              disabled={register.isPending}
            >
              {register.isPending ? t('common.loading') : t('auth.register')}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
