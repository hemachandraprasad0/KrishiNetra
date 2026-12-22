import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../services/api';
import { DashboardStats } from '../types';
import { useAuth } from '../context/AuthContext';
import { useLang } from '../context/LanguageContext';
import SeverityBadge from '../components/SeverityBadge';

export default function Dashboard() {
  const { user } = useAuth();
  const { t, lang } = useLang();
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    api.getStats().then(setStats).catch(e => setError(e.message)).finally(() => setLoading(false));
  }, []);

  const cards = [
    { label: t('totalScans'), value: stats?.totalDetections ?? 0, color: 'bg-forest-700 text-white', icon: 'M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z' },
    { label: t('healthyScans'), value: stats?.healthyCount ?? 0, color: 'bg-emerald-50 text-emerald-800 border border-emerald-100', icon: 'M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z' },
    { label: t('diseasedScans'), value: stats?.diseasedCount ?? 0, color: 'bg-amber-50 text-amber-800 border border-amber-100', icon: 'M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z' },
  ];

  return (
    <div className="space-y-8">
      <div className="flex flex-col sm:flex-row sm:items-end sm:justify-between gap-4">
        <div>
          <p className="text-forest-600 font-medium">{t('overview')}</p>
          <h1 className="font-serif text-3xl font-bold text-forest-900 mt-1">
            {lang === 'kn' ? `ನಮಸ್ಕಾರ, ${user?.name?.split(' ')[0] || ''}` : `Hello, ${user?.name?.split(' ')[0] || 'Farmer'}`}
          </h1>
          <p className="text-forest-700/70 mt-2">Track your crop health, scan leaves, and plan with weather insights.</p>
        </div>
        <Link to="/detect" className="inline-flex items-center gap-2 px-5 py-3 rounded-xl bg-forest-700 text-white font-medium hover:bg-forest-800 transition shadow-soft w-fit">
          <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d="M12 4v16m8-8H4" /></svg>
          {t('newScan')}
        </Link>
      </div>

      {error && <div className="p-4 rounded-xl bg-red-50 text-red-700 border border-red-100 text-sm">{error}</div>}

      <div className="grid sm:grid-cols-2 xl:grid-cols-3 gap-5">
        {cards.map((c) => (
          <div key={c.label} className={`rounded-2xl p-6 ${c.color} shadow-soft`}>
            <div className="flex items-start justify-between gap-4">
              <div>
                <p className={`text-sm ${c.color.includes('text-white') ? 'text-white/80' : 'text-forest-700/70'}`}>{c.label}</p>
                <p className="mt-2 text-3xl font-bold">{loading ? '?' : c.value}</p>
              </div>
              <div className={`w-11 h-11 rounded-xl flex items-center justify-center ${c.color.includes('text-white') ? 'bg-white/15' : 'bg-white'}`}>
                <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d={c.icon} /></svg>
              </div>
            </div>
          </div>
        ))}
      </div>

      <div className="grid lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 bg-white rounded-2xl border border-forest-100 shadow-soft">
          <div className="px-6 py-5 border-b border-forest-100 flex items-center justify-between">
            <div>
              <h2 className="font-semibold text-lg text-forest-900">{t('recentDetections')}</h2>
              <p className="text-sm text-forest-700/60">Your latest leaf scans</p>
            </div>
            <Link to="/history" className="text-sm font-medium text-forest-700 hover:text-forest-900">{t('viewAll')} ?</Link>
          </div>
          <div className="p-6">
            {loading ? (
              <p className="text-forest-700/60">{t('loading')}</p>
            ) : !stats?.recentDetections?.length ? (
              <div className="text-center py-10">
                <div className="w-14 h-14 rounded-full bg-forest-50 text-forest-600 flex items-center justify-center mx-auto mb-4">
                  <svg className="w-7 h-7" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d="M9 13h6m-3-3v6m5 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" /></svg>
                </div>
                <p className="text-forest-800 font-medium">{t('noData')}</p>
                <p className="text-sm text-forest-700/60 mt-1">Start by scanning a leaf image.</p>
                <Link to="/detect" className="inline-flex mt-4 px-4 py-2 rounded-lg bg-forest-700 text-white text-sm font-medium">{t('scanNow')}</Link>
              </div>
            ) : (
              <div className="space-y-4">
                {stats.recentDetections.map((d) => (
                  <div key={d.id} className="flex items-center gap-4 p-4 rounded-xl border border-forest-100 hover:bg-forest-50/50 transition">
                    <img src={d.imageUrl} alt="leaf" className="w-16 h-16 rounded-lg object-cover bg-forest-100" onError={(e) => { (e.target as HTMLImageElement).style.display='none'; }} />
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center gap-2 flex-wrap">
                        <p className="font-medium text-forest-900 truncate">{d.diseaseDisplay}</p>
                        <SeverityBadge severity={d.isHealthy ? 'LOW' : 'HIGH'} />
                      </div>
                      <p className="text-sm text-forest-700/70 mt-1">{lang === 'kn' ? d.cropNameKn : d.cropNameEn} ? {d.confidencePercent}% {t('confidence')}</p>
                    </div>
                    <div className="text-xs text-forest-700/60 hidden sm:block">{new Date(d.createdAt).toLocaleDateString()}</div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        <div className="bg-white rounded-2xl border border-forest-100 shadow-soft p-6">
          <h2 className="font-semibold text-lg text-forest-900">{t('quickActions')}</h2>
          <p className="text-sm text-forest-700/60 mt-1">Common tasks</p>
          <div className="mt-6 space-y-3">
            <Link to="/detect" className="flex items-center gap-4 p-4 rounded-xl border border-forest-100 hover:border-forest-300 hover:bg-forest-50 transition">
              <div className="w-10 h-10 rounded-lg bg-forest-700 text-white flex items-center justify-center">
                <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d="M3 9a2 2 0 012-2h.93a2 2 0 001.664-.89l.812-1.22A2 2 0 0110.07 4h3.86a2 2 0 011.664.89l.812 1.22A2 2 0 0018.07 7H19a2 2 0 012 2v9a2 2 0 01-2 2H5a2 2 0 01-2-2V9z" /><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d="M15 13a3 3 0 11-6 0 3 3 0 016 0z" /></svg>
              </div>
              <div>
                <p className="font-medium text-forest-900">{t('newScan')}</p>
                <p className="text-xs text-forest-700/60">Upload a leaf image</p>
              </div>
            </Link>
            <Link to="/weather" className="flex items-center gap-4 p-4 rounded-xl border border-forest-100 hover:border-forest-300 hover:bg-forest-50 transition">
              <div className="w-10 h-10 rounded-lg bg-sage-200 text-forest-800 flex items-center justify-center">
                <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d="M3 15a4 4 0 004 4h9a5 5 0 10-.1-9.999 5.002 5.002 0 10-9.78 2.096A4.001 4.001 0 003 15z" /></svg>
              </div>
              <div>
                <p className="font-medium text-forest-900">{t('checkWeather')}</p>
                <p className="text-xs text-forest-700/60">Forecast & risk indicators</p>
              </div>
            </Link>
            <Link to="/profile" className="flex items-center gap-4 p-4 rounded-xl border border-forest-100 hover:border-forest-300 hover:bg-forest-50 transition">
              <div className="w-10 h-10 rounded-lg bg-forest-100 text-forest-800 flex items-center justify-center">
                <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" /></svg>
              </div>
              <div>
                <p className="font-medium text-forest-900">{t('manageProfile')}</p>
                <p className="text-xs text-forest-700/60">Farm & personal details</p>
              </div>
            </Link>
          </div>

          <div className="mt-6 p-4 rounded-xl bg-amber-50 border border-amber-100">
            <p className="text-xs text-amber-800 leading-relaxed"><span className="font-semibold">Note:</span> {t('disclaimer')}</p>
          </div>
        </div>
      </div>
    </div>
  );
}
