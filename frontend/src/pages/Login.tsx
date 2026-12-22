import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useLang } from '../context/LanguageContext';
import LangToggle from '../components/LangToggle';

export default function Login() {
  const { t, setLang } = useLang();
  const { login } = useAuth();
  const nav = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const onSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const user = await api.login({ email: email.trim(), password });
      login(user);
      if (user.language === 'kn' || user.language === 'en') setLang(user.language);
      nav('/dashboard');
    } catch (err: any) {
      setError(err.message || 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-offwhite flex">
      <div className="hidden lg:flex lg:w-1/2 bg-forest-900 text-white p-12 flex-col justify-between relative overflow-hidden">
        <div className="absolute inset-0 opacity-20" style={{backgroundImage: 'radial-gradient(circle at 1px 1px, #b5c2a3 1px, transparent 0)', backgroundSize: '24px 24px'}} />
        <Link to="/" className="flex items-center gap-3 relative">
          <div className="w-10 h-10 rounded-xl bg-white/10 flex items-center justify-center">
            <svg className="w-6 h-6 text-sage-200" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
              <path d="M17 8C8 10 5.9 16.17 3.82 21.34L5.71 22l1-2.3A4.49 4.49 0 008 20c4 0 8.5-3 11-10 1-2.5 2-5.5 2-8 0 0-1 2-4 2-2 0-3-1-4-2 0 2.5 1 4 4 6z" />
            </svg>
          </div>
          <span className="font-serif text-2xl font-semibold">{t('appName')}</span>
        </Link>
        <div className="relative">
          <p className="text-sage-300 font-medium mb-4">KrishiNetra</p>
          <h1 className="font-serif text-4xl xl:text-5xl font-bold leading-tight max-w-md">{t('heroTitle')}</h1>
          <p className="mt-6 text-white/70 max-w-md leading-relaxed">{t('heroSubtitle')}</p>
        </div>
        <p className="text-sm text-white/50 relative">? 2026 KrishiNetra</p>
      </div>

      <div className="flex-1 flex items-center justify-center p-6 sm:p-10">
        <div className="w-full max-w-md">
          <div className="flex items-center justify-between mb-10">
            <Link to="/" className="lg:hidden flex items-center gap-2">
              <div className="w-9 h-9 rounded-lg bg-forest-700 text-white flex items-center justify-center">
                <svg className="w-5 h-5" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                  <path d="M17 8C8 10 5.9 16.17 3.82 21.34L5.71 22l1-2.3A4.49 4.49 0 008 20c4 0 8.5-3 11-10 1-2.5 2-5.5 2-8 0 0-1 2-4 2-2 0-3-1-4-2 0 2.5 1 4 4 6z" />
                </svg>
              </div>
              <span className="font-serif text-xl font-semibold text-forest-900">{t('appName')}</span>
            </Link>
            <div className="ml-auto"><LangToggle /></div>
          </div>

          <h2 className="font-serif text-3xl font-bold text-forest-900">{t('welcomeBack')}</h2>
          <p className="mt-2 text-forest-700/70">{t('loginSubtitle')}</p>

          {error && <div className="mt-6 p-4 rounded-xl bg-red-50 border border-red-100 text-red-700 text-sm">{error}</div>}

          <form onSubmit={onSubmit} className="mt-8 space-y-5">
            <div>
              <label className="block text-sm font-medium text-forest-800 mb-2">{t('email')}</label>
              <input type="email" required value={email} onChange={e => setEmail(e.target.value)}
                className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30 focus:border-forest-500" placeholder="farmer@example.com" />
            </div>
            <div>
              <label className="block text-sm font-medium text-forest-800 mb-2">{t('password')}</label>
              <input type="password" required value={password} onChange={e => setPassword(e.target.value)}
                className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30 focus:border-forest-500" placeholder="••••••••" />
            </div>
            <button type="submit" disabled={loading}
              className="w-full py-3.5 rounded-xl bg-forest-700 text-white font-medium hover:bg-forest-800 transition disabled:opacity-60 shadow-soft">
              {loading ? t('loading') : t('login')}
            </button>
          </form>

          <p className="mt-8 text-sm text-forest-700/70 text-center">
            {t('noAccount')}{' '}
            <Link to="/register" className="text-forest-700 font-semibold hover:underline">{t('register')}</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
