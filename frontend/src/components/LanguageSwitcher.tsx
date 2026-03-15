import { Globe } from "lucide-react";
import { useTranslation } from "react-i18next";

const languages = [
  { code: "en", label: "English" },
  { code: "fr", label: "Français" },
];

export function LanguageSwitcher() {
  const { i18n } = useTranslation();

  const handleChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    i18n.changeLanguage(e.target.value);
  };

  return (
    <div className="relative inline-flex items-center">
      <Globe
        size={15}
        strokeWidth={1.75}
        className="pointer-events-none absolute left-2.5 text-zinc-400 dark:text-zinc-500"
        aria-hidden="true"
      />
      <select
        value={i18n.language}
        onChange={handleChange}
        aria-label="Select language"
        className="h-9 appearance-none rounded-lg border border-zinc-300 bg-white py-0 pl-8 pr-3 text-sm text-zinc-700 transition-colors hover:border-zinc-400 focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-500/20 dark:border-zinc-700 dark:bg-zinc-900 dark:text-zinc-300 dark:hover:border-zinc-600 dark:focus:border-indigo-500"
      >
        {languages.map((lang) => (
          <option key={lang.code} value={lang.code}>
            {lang.label}
          </option>
        ))}
      </select>
    </div>
  );
}
