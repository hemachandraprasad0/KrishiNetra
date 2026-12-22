import { useEffect, useState } from 'react';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useLang } from '../context/LanguageContext';

export default function Profile() {
  const { user, updateUser } = useAuth();
  const { t, lang, setLang } = useLang();
  const [form, setForm] = useState({ name: '', phone: '', location: '', farmSize: '', soilType: '', language: lang });
  const [saving, setSaving] = useState(false);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    if (user) {
      setForm({
        name: user.name || '',
        phone: user.phone || '',
        location: user.location || '',
        farmSize: user.farmSize != null ? String(user.farmSize) : '',
        soilType: user.soilType || '',
        language: user.language === 'kn' ? 'kn' : user.language === 'en' ? 'en' : lang,
      });
    }
  }, [user]);

  const set = (k: string, v: string) => setForm(p => ({ ...p, [k]: v }));

  const onSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true); setMsg(''); setError('');
    try {
      const updated = await api.updateProfile({ ...form, farmSize: form.farmSize ? parseFloat(form.farmSize) : null });
      updateUser(updated);
      setLang((updated.language as any) || 'en');
      setMsg('Profile saved successfully.');
    } catch (err: any) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="space-y-8 max-w-4xl">
      <div>
        <p className="text-forest-600 font-medium">{t('profile')}</p>
        <h1 className="font-serif text-3xl font-bold text-forest-900 mt-1">{t('farmerProfile')}</h1>
        <p className="text-forest-700/70 mt-2">Manage your personal and farm details.</p>
      </div>

      <div className="grid md:grid-cols-3 gap-6">
        <div className="bg-white rounded-2xl border border-forest-100 shadow-soft p-6">
          <div className="w-16 h-16 rounded-2xl bg-forest-700 text-white flex items-center justify-center text-2xl font-serif font-bold">
            {user?.name?.charAt(0)?.toUpperCase() || 'F'}
          </div>
          <h2 className="mt-4 font-semibold text-lg text-forest-900">{user?.name}</h2>
          <p className="text-sm text-forest-700/70">{user?.email}</p>
          <div className="mt-6 space-y-3 text-sm">
            <div className="flex justify-between gap-4"><span className="text-forest-700/60">{t('location')}</span><span className="text-forest-900 font-medium text-right">{user?.location || '-'}</span></div>
            <div className="flex justify-between gap-4"><span className="text-forest-700/60">{t('farmSize')}</span><span className="text-forest-900 font-medium">{user?.farmSize ?? '-'} {user?.farmSize ? 'acres' : ''}</span></div>
            <div className="flex justify-between gap-4"><span className="text-forest-700/60">{t('soilType')}</span><span className="text-forest-900 font-medium text-right">{user?.soilType || '-'}</span></div>
            <div className="flex justify-between gap-4"><span className="text-forest-700/60">{t('language')}</span><span className="text-forest-900 font-medium">{user?.language === 'kn' ? 'ಕನ್ನಡ' : 'English'}</span></div>
          </div>
        </div>

        <div className="md:col-span-2 bg-white rounded-2xl border border-forest-100 shadow-soft p-6">
          <h2 className="font-semibold text-lg text-forest-900">{t('personalInfo')}</h2>
          {msg && <div className="mt-4 p-3 rounded-xl bg-emerald-50 text-emerald-700 border border-emerald-100 text-sm">{msg}</div>}
          {error && <div className="mt-4 p-3 rounded-xl bg-red-50 text-red-700 border border-red-100 text-sm">{error}</div>}
          <form onSubmit={onSubmit} className="mt-6 space-y-4">
            <div className="grid sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-forest-800 mb-2">{t('name')}</label>
                <input value={form.name} onChange={e => set('name', e.target.value)} className="w-full px-4 py-3 rounded-xl border border-forest-200 focus:outline-none focus:ring-2 focus:ring-forest-500/30" />
              </div>
              <div>
                <label className="block text-sm font-medium text-forest-800 mb-2">{t('phone')}</label>
                <input value={form.phone} onChange={e => set('phone', e.target.value)} className="w-full px-4 py-3 rounded-xl border border-forest-200 focus:outline-none focus:ring-2 focus:ring-forest-500/30" />
              </div>
            </div>
            <div className="grid sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-forest-800 mb-2">{t('location')}</label>
                <input value={form.location} onChange={e => set('location', e.target.value)} className="w-full px-4 py-3 rounded-xl border border-forest-200 focus:outline-none focus:ring-2 focus:ring-forest-500/30" />
              </div>
              <div>
                <label className="block text-sm font-medium text-forest-800 mb-2">{t('farmSize')}</label>
                <input type="number" step="0.1" min="0" value={form.farmSize} onChange={e => set('farmSize', e.target.value)} className="w-full px-4 py-3 rounded-xl border border-forest-200 focus:outline-none focus:ring-2 focus:ring-forest-500/30" />
              </div>
            </div>
            <div className="grid sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-forest-800 mb-2">{t('soilType')}</label>
                <input value={form.soilType} onChange={e => set('soilType', e.target.value)} className="w-full px-4 py-3 rounded-xl border border-forest-200 focus:outline-none focus:ring-2 focus:ring-forest-500/30" />
              </div>
              <div>
                <label className="block text-sm font-medium text-forest-800 mb-2">{t('language')}</label>
                <select value={form.language} onChange={e => { set('language', e.target.value); setLang(e.target.value as any); }} className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30">
                  <option value="en">English</option>
                  <option value="kn">ಕನ್ನಡ (Kannada)</option>
                </select>
              </div>
            </div>
            <button type="submit" disabled={saving} className="px-6 py-3 rounded-xl bg-forest-700 text-white font-medium hover:bg-forest-800 transition disabled:opacity-60">
              {saving ? t('loading') : t('save')}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
