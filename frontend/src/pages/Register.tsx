import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useLang } from '../context/LanguageContext';
import LangToggle from '../components/LangToggle';

export default function Register() {
  const { t, lang, setLang } = useLang();
  const { login } = useAuth();
  const nav = useNavigate();
  const [form, setForm] = useState({ name: '', email: '', password: '', phone: '', location: '', farmSize: '', soilType: '', language: lang });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const set = (k: string, v: string) => setForm(p => ({ ...p, [k]: v }));

  const onSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const payload = { ...form, email: form.email.trim(), name: form.name.trim(), farmSize: form.farmSize ? parseFloat(form.farmSize) : null };
      const user = await api.register(payload);
      login(user);
      setLang((user.language as any) || 'en');
      nav('/dashboard');
    } catch (err: any) {
      setError(err.message || 'Registration failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-offwhite flex">
      <div className="hidden lg:flex lg:w-[42%] bg-forest-900 text-white p-12 flex-col justify-between relative overflow-hidden">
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
          <h1 className="font-serif text-4xl font-bold leading-tight max-w-md">Join a smarter way to care for your crops.</h1>
          <p className="mt-6 text-white/70 max-w-md leading-relaxed">Detect diseases early, get bilingual recommendations, and track your farm's health.</p>
          <div className="mt-8 space-y-3 text-sm text-white/80">
            {['AI leaf disease screening', 'Weather & risk indicators', 'Detection history & reports'].map(x => (
              <div key={x} className="flex items-center gap-3"><span className="w-5 h-5 rounded-full bg-sage-300/20 flex items-center justify-center text-sage-200">?</span>{x}</div>
            ))}
          </div>
        </div>
        <p className="text-sm text-white/50 relative">? 2026 KrishiNetra</p>
      </div>

      <div className="flex-1 flex items-center justify-center p-6 sm:p-10">
        <div className="w-full max-w-lg">
          <div className="flex items-center justify-between mb-8">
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

          <h2 className="font-serif text-3xl font-bold text-forest-900">{t('createAccount')}</h2>
          <p className="mt-2 text-forest-700/70">{t('registerSubtitle')}</p>

          {error && <div className="mt-6 p-4 rounded-xl bg-red-50 border border-red-100 text-red-700 text-sm">{error}</div>}

          <form onSubmit={onSubmit} className="mt-8 space-y-4">
            <div className="grid sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-forest-800 mb-2">{t('name')} *</label>
                <input required value={form.name} onChange={e => set('name', e.target.value)} className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30 focus:border-forest-500" />
              </div>
              <div>
                <label className="block text-sm font-medium text-forest-800 mb-2">{t('phone')}</label>
                <input value={form.phone} onChange={e => set('phone', e.target.value)} className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30 focus:border-forest-500" />
              </div>
            </div>
            <div>
              <label className="block text-sm font-medium text-forest-800 mb-2">{t('email')} *</label>
              <input type="email" required value={form.email} onChange={e => set('email', e.target.value)} className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30 focus:border-forest-500" />
            </div>
            <div>
              <label className="block text-sm font-medium text-forest-800 mb-2">{t('password')} * <span className="text-forest-500 font-normal">(min 6 chars)</span></label>
              <input type="password" required minLength={6} value={form.password} onChange={e => set('password', e.target.value)} className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30 focus:border-forest-500" />
            </div>
            <div className="grid sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-forest-800 mb-2">{t('location')}</label>
                <input value={form.location} onChange={e => set('location', e.target.value)} placeholder="e.g. Bengaluru" className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30 focus:border-forest-500" />
              </div>
              <div>
                <label className="block text-sm font-medium text-forest-800 mb-2">{t('farmSize')}</label>
                <input type="number" step="0.1" min="0" value={form.farmSize} onChange={e => set('farmSize', e.target.value)} className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30 focus:border-forest-500" />
              </div>
            </div>
            <div className="grid sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-forest-800 mb-2">{t('soilType')}</label>
                <input value={form.soilType} onChange={e => set('soilType', e.target.value)} placeholder="e.g. Red soil" className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30 focus:border-forest-500" />
              </div>
              <div>
                <label className="block text-sm font-medium text-forest-800 mb-2">{t('language')}</label>
                <select value={form.language} onChange={e => { set('language', e.target.value); setLang(e.target.value as any); }} className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30 focus:border-forest-500">
                  <option value="en">English</option>
                  <option value="kn">ಕನ್ನಡ (Kannada)</option>
                </select>
              </div>
            </div>
            <button type="submit" disabled={loading} className="w-full py-3.5 rounded-xl bg-forest-700 text-white font-medium hover:bg-forest-800 transition disabled:opacity-60 shadow-soft">
              {loading ? t('loading') : t('createAccount')}
            </button>
          </form>

          <p className="mt-8 text-sm text-forest-700/70 text-center">
            {t('haveAccount')}{' '}
            <Link to="/login" className="text-forest-700 font-semibold hover:underline">{t('login')}</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
