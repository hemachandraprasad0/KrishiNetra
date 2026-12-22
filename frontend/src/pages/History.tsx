import { useEffect, useState } from 'react';
import { api } from '../services/api';
import { Detection } from '../types';
import { useLang } from '../context/LanguageContext';
import SeverityBadge from '../components/SeverityBadge';

export default function History() {
  const { t, lang } = useLang();
  const [items, setItems] = useState<Detection[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selected, setSelected] = useState<Detection | null>(null);

  const load = async () => {
    setLoading(true);
    try { setItems(await api.getHistory()); }
    catch (e: any) { setError(e.message); }
    finally { setLoading(false); }
  };

  useEffect(() => { load(); }, []);

  const onDelete = async (id: number) => {
    if (!confirm(t('deleteConfirm'))) return;
    try {
      await api.deleteDetection(id);
      setItems(prev => prev.filter(x => x.id !== id));
      if (selected?.id === id) setSelected(null);
    } catch (e: any) { alert(e.message); }
  };

  return (
    <div className="space-y-8">
      <div>
        <p className="text-forest-600 font-medium">{t('history')}</p>
        <h1 className="font-serif text-3xl font-bold text-forest-900 mt-1">{t('recentDetections')}</h1>
        <p className="text-forest-700/70 mt-2">Review past scans, recommendations, and outcomes.</p>
      </div>

      {error && <div className="p-4 rounded-xl bg-red-50 text-red-700 border border-red-100 text-sm">{error}</div>}

      <div className="grid lg:grid-cols-5 gap-6">
        <div className="lg:col-span-3 bg-white rounded-2xl border border-forest-100 shadow-soft overflow-hidden">
          <div className="px-6 py-4 border-b border-forest-100 flex items-center justify-between">
            <h2 className="font-semibold text-forest-900">{t('report')}</h2>
            <span className="text-sm text-forest-700/60">{items.length} records</span>
          </div>
          {loading ? (
            <div className="p-8 text-forest-700/60">{t('loading')}</div>
          ) : items.length === 0 ? (
            <div className="p-10 text-center text-forest-700/70">
              <p className="font-medium text-forest-800">{t('noData')}</p>
              <p className="text-sm mt-1">Your detection reports will appear here.</p>
            </div>
          ) : (
            <div className="divide-y divide-forest-100">
              {items.map((d) => (
                <div key={d.id} className={`p-4 sm:p-5 flex items-center gap-4 hover:bg-forest-50/50 cursor-pointer ${selected?.id === d.id ? 'bg-forest-50' : ''}`} onClick={() => setSelected(d)}>
                  <img src={d.imageUrl} alt="leaf" className="w-16 h-16 rounded-xl object-cover bg-forest-100 flex-shrink-0" onError={(e) => { (e.target as HTMLImageElement).style.visibility='hidden'; }} />
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center gap-2 flex-wrap">
                      <p className="font-medium text-forest-900 truncate">{d.diseaseDisplay}</p>
                      <SeverityBadge severity={d.isHealthy ? 'LOW' : 'HIGH'} />
                    </div>
                    <p className="text-sm text-forest-700/70 mt-1">{lang === 'kn' ? d.cropNameKn : d.cropNameEn} ? {d.confidencePercent}%</p>
                    <p className="text-xs text-forest-700/50 mt-1">{d.createdAt ? new Date(d.createdAt).toLocaleString() : ''}</p>
                  </div>
                  <div className="flex items-center gap-2">
                    <button onClick={(e) => { e.stopPropagation(); setSelected(d); }} className="px-3 py-2 text-xs rounded-lg border border-forest-200 text-forest-700 hover:bg-white">{t('view')}</button>
                    <button onClick={(e) => { e.stopPropagation(); onDelete(d.id); }} className="px-3 py-2 text-xs rounded-lg border border-red-200 text-red-700 hover:bg-red-50">{t('delete')}</button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="lg:col-span-2 bg-white rounded-2xl border border-forest-100 shadow-soft p-6">
          <h2 className="font-semibold text-forest-900">{t('detectionResult')}</h2>
          {!selected ? (
            <p className="mt-6 text-sm text-forest-700/60">Select a record to view details.</p>
          ) : (
            <div className="mt-5 space-y-4">
              <img src={selected.imageUrl} alt="leaf" className="w-full h-52 object-cover rounded-xl bg-forest-100" onError={(e) => { (e.target as HTMLImageElement).style.display='none'; }} />
              <div>
                <p className="text-xs text-forest-700/60 uppercase tracking-wider">{lang === 'kn' ? selected.cropNameKn : selected.cropNameEn}</p>
                <h3 className="text-xl font-bold text-forest-900 mt-1">{selected.diseaseDisplay}</h3>
                <div className="mt-2 flex items-center gap-2 flex-wrap">
                  <span className={`px-2.5 py-1 rounded-full text-xs font-medium ${selected.isHealthy ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'}`}>{selected.isHealthy ? t('healthy') : t('diseased')}</span>
                  <span className="text-sm text-forest-700">{selected.confidencePercent}% {t('confidence')}</span>
                </div>
              </div>
              <div className="text-sm text-forest-700/80 space-y-1">
                <p><span className="text-forest-700/60">{t('date')}:</span> {selected.createdAt ? new Date(selected.createdAt).toLocaleString() : '-'}</p>
                <p><span className="text-forest-700/60">{t('model')}:</span> {selected.modelName} v{selected.modelVersion}</p>
                <p><span className="text-forest-700/60">{t('predictedLabel')}:</span> <span className="font-mono text-xs">{selected.predictedLabel}</span></p>
              </div>
              <div>
                <h4 className="font-medium text-forest-900 mb-2">{t('recommendations')}</h4>
                <div className="space-y-2">
                  {selected.recommendations?.map((r, i) => (
                    <div key={i} className="p-3 rounded-lg bg-offwhite border border-forest-100">
                      <div className="flex items-center justify-between gap-2">
                        <p className="text-sm font-medium text-forest-900">{lang === 'kn' ? r.titleKn : r.titleEn}</p>
                        <SeverityBadge severity={r.severity} />
                      </div>
                      <p className="text-xs text-forest-700/80 mt-1 leading-relaxed">{lang === 'kn' ? r.descriptionKn : r.descriptionEn}</p>
                    </div>
                  ))}
                  {!selected.recommendations?.length && <p className="text-sm text-forest-700/60">{t('noRecommendations')}</p>}
                </div>
              </div>
              <button onClick={() => window.print()} className="w-full px-4 py-2.5 rounded-xl border border-forest-200 text-forest-800 text-sm font-medium hover:bg-forest-50">
                {t('downloadReport')}
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
