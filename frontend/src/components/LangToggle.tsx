import { useLang } from '../context/LanguageContext';

export default function LangToggle({ className = '' }: { className?: string }) {
  const { lang, setLang } = useLang();
  return (
    <div className={`inline-flex items-center rounded-full border border-forest-200 bg-white p-1 text-sm ${className}`}>
      <button
        onClick={() => setLang('en')}
        className={`px-3 py-1 rounded-full transition ${lang === 'en' ? 'bg-forest-700 text-white' : 'text-forest-700 hover:bg-forest-50'}`}
      >
        EN
      </button>
      <button
        onClick={() => setLang('kn')}
        className={`px-3 py-1 rounded-full transition font-kannada ${lang === 'kn' ? 'bg-forest-700 text-white' : 'text-forest-700 hover:bg-forest-50'}`}
      >
        ಕನ್ನಡ
      </button>
    </div>
  );
}
