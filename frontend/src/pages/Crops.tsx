import { useEffect, useState } from 'react';
import { api } from '../services/api';
import { Crop } from '../types';
import { useLang } from '../context/LanguageContext';

export default function Crops() {
  const { t, lang } = useLang();
  const [crops, setCrops] = useState<Crop[]>([]);
  const [loading, setLoading] = useState(true);
  const [q, setQ] = useState('');

  useEffect(() => { api.getCrops().then(setCrops).finally(() => setLoading(false)); }, []);

  const filtered = crops.filter(c => {
    const s = q.toLowerCase();
    return !s || c.nameEn.toLowerCase().includes(s) || c.nameKn.includes(q) || c.cropCode.toLowerCase().includes(s);
  });

  return (
    <div className="space-y-8">
      <div className="flex flex-col sm:flex-row sm:items-end sm:justify-between gap-4">
        <div>
          <p className="text-forest-600 font-medium">{t('crops')}</p>
          <h1 className="font-serif text-3xl font-bold text-forest-900 mt-1">{t('cropInfo')}</h1>
          <p className="text-forest-700/70 mt-2">Browse supported crops and basic growing information.</p>
        </div>
        <input value={q} onChange={e => setQ(e.target.value)} placeholder="Search crops..." className="px-4 py-3 rounded-xl border border-forest-200 bg-white w-full sm:w-72 focus:outline-none focus:ring-2 focus:ring-forest-500/30" />
      </div>

      {loading ? <p className="text-forest-700/60">{t('loading')}</p> : (
        <div className="grid sm:grid-cols-2 xl:grid-cols-3 gap-6">
          {filtered.map(c => (
            <div key={c.id} className="bg-white rounded-2xl border border-forest-100 shadow-soft overflow-hidden hover:shadow-lg transition">
              <div className="h-44 bg-forest-100 overflow-hidden">
                <img src={c.imageUrl} alt={c.nameEn} className="w-full h-full object-cover" onError={(e) => { (e.target as HTMLImageElement).src='https://images.unsplash.com/photo-1501004318641-b39e6451bec6?auto=format&fit=crop&w=800&q=60'; }} />
              </div>
              <div className="p-5">
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <h3 className="font-semibold text-lg text-forest-900">{lang === 'kn' ? c.nameKn : c.nameEn}</h3>
                    <p className="text-sm text-forest-700/60">{lang === 'kn' ? c.nameEn : c.nameKn}</p>
                  </div>
                  <span className="px-2.5 py-1 rounded-full bg-sage-100 text-forest-700 text-xs font-medium">{c.season}</span>
                </div>
                <p className="mt-3 text-sm text-forest-700/80 leading-relaxed">{lang === 'kn' ? c.descriptionKn : c.descriptionEn}</p>
                <p className="mt-4 text-xs text-forest-600 font-mono">code: {c.cropCode}</p>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
