import { useEffect, useMemo, useState } from 'react';
import { api } from '../services/api';
import { Crop, Detection } from '../types';
import { useLang } from '../context/LanguageContext';
import SeverityBadge from '../components/SeverityBadge';

export default function Detect() {
  const { t, lang } = useLang();
  const [crops, setCrops] = useState<Crop[]>([]);
  const [cropCode, setCropCode] = useState('');
  const [file, setFile] = useState<File | null>(null);
  const [preview, setPreview] = useState<string>('');
  const [notes, setNotes] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [result, setResult] = useState<Detection | null>(null);

  useEffect(() => { api.getCrops().then(setCrops).catch(() => {}); }, []);

  const selectedCrop = useMemo(() => crops.find(c => c.cropCode === cropCode), [crops, cropCode]);

  const onFile = (f: File | null) => {
    setFile(f);
    setResult(null);
    setError('');
    if (preview) URL.revokeObjectURL(preview);
    setPreview(f ? URL.createObjectURL(f) : '');
  };

  const onSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!file || !cropCode) { setError('Please select a crop and upload an image.'); return; }
    setLoading(true);
    setError('');
    try {
      const fd = new FormData();
      fd.append('cropCode', cropCode);
      fd.append('image', file);
      if (notes) fd.append('notes', notes);
      const res = await api.detect(fd);
      setResult(res);
    } catch (err: any) {
      setError(err.message || 'Detection failed.');
    } finally {
      setLoading(false);
    }
  };

  const reset = () => { setFile(null); if (preview) URL.revokeObjectURL(preview); setPreview(''); setResult(null); setNotes(''); setError(''); };

  return (
    <div className="space-y-8">
      <div>
        <p className="text-forest-600 font-medium">{t('detect')}</p>
        <h1 className="font-serif text-3xl font-bold text-forest-900 mt-1">{t('uploadLeaf')}</h1>
        <p className="text-forest-700/70 mt-2">Upload a clear leaf image. The AI model will screen for disease and return recommendations.</p>
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-2xl border border-forest-100 shadow-soft p-6">
          <form onSubmit={onSubmit} className="space-y-5">
            <div>
              <label className="block text-sm font-medium text-forest-800 mb-2">{t('selectCrop')} *</label>
              <select value={cropCode} onChange={e => setCropCode(e.target.value)} required
                className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30 focus:border-forest-500">
                <option value="">{t('selectCropPlaceholder')}</option>
                {crops.map(c => <option key={c.cropCode} value={c.cropCode}>{lang === 'kn' ? c.nameKn : c.nameEn} ({c.cropCode})</option>)}
              </select>
              {selectedCrop && <p className="mt-2 text-xs text-forest-700/70">{lang === 'kn' ? selectedCrop.descriptionKn : selectedCrop.descriptionEn}</p>}
            </div>

            <div>
              <label className="block text-sm font-medium text-forest-800 mb-2">{t('uploadLeaf')} *</label>
              <label className="block cursor-pointer">
                <div className={`border-2 border-dashed rounded-2xl p-6 text-center transition ${preview ? 'border-forest-300 bg-forest-50/40' : 'border-forest-200 hover:border-forest-400 hover:bg-forest-50/40'}`}>
                  {preview ? (
                    <div className="space-y-3">
                      <img src={preview} alt="Preview" className="max-h-64 mx-auto rounded-xl object-contain" />
                      <p className="text-sm text-forest-700">{file?.name}</p>
                      <p className="text-xs text-forest-600">Click to change image</p>
                    </div>
                  ) : (
                    <div className="py-8">
                      <div className="w-14 h-14 rounded-full bg-forest-100 text-forest-700 flex items-center justify-center mx-auto mb-4">
                        <svg className="w-7 h-7" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" /></svg>
                      </div>
                      <p className="text-forest-800 font-medium">{t('uploadHint')}</p>
                      <p className="text-xs text-forest-600 mt-2">JPG, PNG, WEBP ? Max 10MB</p>
                    </div>
                  )}
                </div>
                <input type="file" accept="image/*" className="hidden" onChange={e => onFile(e.target.files?.[0] || null)} />
              </label>
            </div>

            <div>
              <label className="block text-sm font-medium text-forest-800 mb-2">{t('notes')}</label>
              <textarea value={notes} onChange={e => setNotes(e.target.value)} rows={3}
                className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30 focus:border-forest-500" placeholder="e.g. Spots noticed 3 days ago" />
            </div>

            {error && <div className="p-4 rounded-xl bg-red-50 border border-red-100 text-red-700 text-sm">{error}</div>}

            <div className="flex gap-3">
              <button type="submit" disabled={loading || !file || !cropCode}
                className="flex-1 py-3.5 rounded-xl bg-forest-700 text-white font-medium hover:bg-forest-800 transition disabled:opacity-60 shadow-soft">
                {loading ? t('analyzing') : t('analyze')}
              </button>
              <button type="button" onClick={reset} className="px-5 py-3.5 rounded-xl border border-forest-200 text-forest-800 hover:bg-forest-50 transition">
                {t('clear')}
              </button>
            </div>
          </form>
        </div>

        <div className="bg-white rounded-2xl border border-forest-100 shadow-soft p-6">
          <h2 className="font-semibold text-lg text-forest-900">{t('detectionResult')}</h2>
          <p className="text-sm text-forest-700/60 mt-1">AI screening output and recommendations.</p>

          {!result && !loading && (
            <div className="mt-10 text-center py-10 text-forest-700/60">
              <div className="w-16 h-16 rounded-full bg-forest-50 mx-auto flex items-center justify-center mb-4">
                <svg className="w-8 h-8 text-forest-500" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" /></svg>
              </div>
              <p>Result will appear here after analysis.</p>
            </div>
          )}

          {loading && (
            <div className="mt-10 text-center py-10">
              <div className="w-12 h-12 border-4 border-forest-100 border-t-forest-700 rounded-full animate-spin mx-auto" />
              <p className="mt-4 text-forest-800 font-medium">{t('analyzing')}</p>
              <p className="text-sm text-forest-700/60 mt-1">Sending image to AI service...</p>
            </div>
          )}

          {result && (
            <div className="mt-6 space-y-5">
              <div className={`p-5 rounded-2xl border ${result.isHealthy ? 'bg-emerald-50 border-emerald-100' : 'bg-amber-50 border-amber-100'}`}>
                <div className="flex items-start justify-between gap-4">
                  <div>
                    <p className="text-xs font-medium uppercase tracking-wider text-forest-700/70">{t('resultFor')} {lang === 'kn' ? result.cropNameKn : result.cropNameEn}</p>
                    <h3 className="text-2xl font-bold text-forest-900 mt-1">{result.diseaseDisplay}</h3>
                    <p className="text-sm text-forest-700 mt-2">{t('predictedLabel')}: <span className="font-mono text-xs">{result.predictedLabel}</span></p>
                  </div>
                  <div className={`px-3 py-1.5 rounded-full text-sm font-semibold ${result.isHealthy ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'}`}>
                    {result.isHealthy ? t('healthy') : t('diseased')}
                  </div>
                </div>
                <div className="mt-4">
                  <div className="flex items-center justify-between text-sm mb-1">
                    <span className="text-forest-700">{t('confidence')}</span>
                    <span className="font-semibold text-forest-900">{result.confidencePercent}%</span>
                  </div>
                  <div className="w-full h-2.5 bg-white/70 rounded-full overflow-hidden border border-forest-100">
                    <div className={`h-full rounded-full ${result.isHealthy ? 'bg-emerald-500' : 'bg-amber-500'}`} style={{ width: `${Math.min(100, result.confidencePercent)}%` }} />
                  </div>
                </div>
                <p className="mt-3 text-xs text-forest-700/70">{t('model')}: {result.modelName} v{result.modelVersion}</p>
              </div>

              <div>
                <h3 className="font-semibold text-forest-900 mb-3">{t('recommendations')}</h3>
                <div className="space-y-3">
                  {result.recommendations?.length ? result.recommendations.map((r, i) => (
                    <div key={i} className="p-4 rounded-xl border border-forest-100 bg-offwhite">
                      <div className="flex items-start justify-between gap-3">
                        <p className="font-medium text-forest-900">{lang === 'kn' ? r.titleKn : r.titleEn}</p>
                        <SeverityBadge severity={r.severity} />
                      </div>
                      <p className="text-sm text-forest-700/80 mt-2 leading-relaxed">{lang === 'kn' ? r.descriptionKn : r.descriptionEn}</p>
                    </div>
                  )) : <p className="text-sm text-forest-700/60">{t('noRecommendations')}</p>}
                </div>
              </div>

              <p className="text-xs text-forest-700/60 bg-forest-50 p-3 rounded-lg border border-forest-100">{t('disclaimer')}</p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
