import { useEffect, useRef, useState } from 'react';
import { api } from '../services/api';
import { LocationSuggestion, WeatherData } from '../types';
import { useLang } from '../context/LanguageContext';
import { useAuth } from '../context/AuthContext';

export default function Weather() {
  const { t, lang } = useLang();
  const { user } = useAuth();
  const [location, setLocation] = useState(user?.location || 'Bengaluru');
  const [data, setData] = useState<WeatherData | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [suggestions, setSuggestions] = useState<LocationSuggestion[]>([]);
  const [showSuggestions, setShowSuggestions] = useState(false);
  const [suggestLoading, setSuggestLoading] = useState(false);
  const [activeIndex, setActiveIndex] = useState(-1);
  const skipNextSuggestRef = useRef(false);

  useEffect(() => {
    const query = location.trim();
    if (skipNextSuggestRef.current) {
      skipNextSuggestRef.current = false;
      setSuggestions([]);
      setShowSuggestions(false);
      return;
    }
    if (query.length < 2) {
      setSuggestions([]);
      setShowSuggestions(false);
      return;
    }
    const timer = window.setTimeout(async () => {
      setSuggestLoading(true);
      try {
        const results = await api.searchLocations(query);
        setSuggestions(results);
        setShowSuggestions(results.length > 0);
        setActiveIndex(-1);
      } catch {
        setSuggestions([]);
        setShowSuggestions(false);
      } finally {
        setSuggestLoading(false);
      }
    }, 300);
    return () => window.clearTimeout(timer);
  }, [location]);

  const selectSuggestion = async (s: LocationSuggestion) => {
    skipNextSuggestRef.current = true;
    setLocation(s.label);
    setSuggestions([]);
    setShowSuggestions(false);
    setActiveIndex(-1);
    setLoading(true);
    setError('');
    try {
      const d = await api.getWeatherByCoords(s.latitude, s.longitude);
      setData(d);
    } catch (err: any) {
      setError(err.message);
      setData(null);
    } finally {
      setLoading(false);
    }
  };

  const fetchWeather = async (e?: React.FormEvent) => {
    e?.preventDefault();
    if (showSuggestions && activeIndex >= 0 && suggestions[activeIndex]) {
      await selectSuggestion(suggestions[activeIndex]);
      return;
    }
    const query = location.trim();
    if (!query) return;
    setShowSuggestions(false);
    setLoading(true);
    setError('');
    try { setData(await api.getWeather(query)); }
    catch (err: any) { setError(err.message); setData(null); }
    finally { setLoading(false); }
  };

  const useCurrentLocation = () => {
    if (!navigator.geolocation) {
      setError(t('geoNotSupported'));
      return;
    }
    skipNextSuggestRef.current = true;
    setLoading(true);
    setError('');
    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        try {
          const d = await api.getWeatherByCoords(pos.coords.latitude, pos.coords.longitude);
          setData(d);
          setLocation(d.location || t('currentLocation'));
        } catch (err: any) {
          setError(err.message || t('locationUnavailable'));
          setData(null);
        } finally {
          setLoading(false);
        }
      },
      (err) => {
        setLoading(false);
        setError(err.code === 1 ? t('locationPermissionDenied') : t('locationUnavailable'));
      },
      { enableHighAccuracy: true, timeout: 10000, maximumAge: 300000 }
    );
  };

  const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (!showSuggestions || suggestions.length === 0) return;
    if (e.key === 'ArrowDown') {
      e.preventDefault();
      setActiveIndex((i) => (i + 1) % suggestions.length);
    } else if (e.key === 'ArrowUp') {
      e.preventDefault();
      setActiveIndex((i) => (i <= 0 ? suggestions.length - 1 : i - 1));
    } else if (e.key === 'Enter' && activeIndex >= 0) {
      e.preventDefault();
      void selectSuggestion(suggestions[activeIndex]);
    } else if (e.key === 'Escape') {
      setShowSuggestions(false);
      setActiveIndex(-1);
    }
  };

  const severityStyle = (s: string) => {
    const k = (s || '').toUpperCase();
    if (k === 'HIGH') return 'bg-red-50 border-red-100 text-red-800';
    if (k === 'MEDIUM') return 'bg-amber-50 border-amber-100 text-amber-800';
    return 'bg-emerald-50 border-emerald-100 text-emerald-800';
  };

  return (
    <div className="space-y-8">
      <div>
        <p className="text-forest-600 font-medium">{t('weather')}</p>
        <h1 className="font-serif text-3xl font-bold text-forest-900 mt-1">{t('weatherForecast')}</h1>
        <p className="text-forest-700/70 mt-2">Check local weather and simple environmental risk indicators for your farm.</p>
      </div>

      <form onSubmit={fetchWeather} className="flex flex-col sm:flex-row gap-3">
        <div className="relative flex-1">
          <input
            value={location}
            onChange={e => setLocation(e.target.value)}
            onKeyDown={handleKeyDown}
            onBlur={() => { window.setTimeout(() => setShowSuggestions(false), 120); }}
            placeholder={t('searchLocation')}
            autoComplete="off"
            className="w-full px-4 py-3 rounded-xl border border-forest-200 bg-white focus:outline-none focus:ring-2 focus:ring-forest-500/30"
          />
          {showSuggestions && suggestions.length > 0 && (
            <ul className="absolute z-20 mt-1 w-full max-h-64 overflow-auto rounded-xl border border-forest-100 bg-white shadow-lg">
              {suggestLoading && <li className="px-4 py-2 text-xs text-forest-700/60">{t('searchingLocations')}</li>}
              {suggestions.map((s, i) => (
                <li key={`${s.name}-${s.latitude}-${s.longitude}`}>
                  <button
                    type="button"
                    onMouseDown={(e) => { e.preventDefault(); void selectSuggestion(s); }}
                    className={`w-full px-4 py-3 text-left text-sm hover:bg-forest-50 ${i === activeIndex ? 'bg-forest-50' : ''}`}
                  >
                    <span className="font-medium text-forest-900">{s.name}</span>
                    {(s.admin1 || s.country) && (
                      <span className="ml-2 text-forest-700/60">{[s.admin1, s.country].filter(Boolean).join(', ')}</span>
                    )}
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>
        <button type="submit" disabled={loading} className="px-6 py-3 rounded-xl bg-forest-700 text-white font-medium hover:bg-forest-800 transition disabled:opacity-60">
          {loading ? t('loading') : t('getWeather')}
        </button>
        <button type="button" onClick={useCurrentLocation} disabled={loading} className="px-6 py-3 rounded-xl border border-forest-300 text-forest-800 font-medium hover:bg-forest-50 transition disabled:opacity-60">
          {t('useCurrentLocation')}
        </button>
      </form>

      {error && <div className="p-4 rounded-xl bg-red-50 text-red-700 border border-red-100 text-sm">{error}</div>}

      {data && (
        <>
          <div className="grid md:grid-cols-3 gap-5">
            <div className="bg-white rounded-2xl border border-forest-100 shadow-soft p-6">
              <p className="text-sm text-forest-700/70">{t('temperature')}</p>
              <p className="mt-2 text-3xl font-bold text-forest-900">{data.current?.temperature_2m ?? '-'}{'\u00B0C'}</p>
              <p className="text-sm text-forest-700/60">Current</p>
            </div>
            <div className="bg-white rounded-2xl border border-forest-100 shadow-soft p-6">
              <p className="text-sm text-forest-700/70">{t('humidity')}</p>
              <p className="mt-2 text-3xl font-bold text-forest-900">{data.current?.relative_humidity_2m ?? '-'}%</p>
              <p className="text-sm text-forest-700/60">Relative humidity</p>
            </div>
            <div className="bg-white rounded-2xl border border-forest-100 shadow-soft p-6">
              <p className="text-sm text-forest-700/70">{t('wind')}</p>
              <p className="mt-2 text-3xl font-bold text-forest-900">{data.current?.wind_speed_10m ?? '-'} <span className="text-base font-medium">km/h</span></p>
              <p className="text-sm text-forest-700/60">{t('precipitation')}: {data.current?.precipitation ?? 0} mm</p>
            </div>
          </div>

          <div className="grid lg:grid-cols-2 gap-6">
            <div className="bg-white rounded-2xl border border-forest-100 shadow-soft p-6">
              <h2 className="font-semibold text-lg text-forest-900">{t('forecast')}</h2>
              <div className="mt-4 space-y-3">
                {data.daily?.map((d) => (
                  <div key={d.date} className="flex items-center justify-between gap-4 p-3 rounded-xl bg-offwhite border border-forest-100">
                    <div>
                      <p className="font-medium text-forest-900">{new Date(d.date).toLocaleDateString(lang === 'kn' ? 'kn-IN' : 'en-IN', { weekday: 'short', day: 'numeric', month: 'short' })}</p>
                      <p className="text-xs text-forest-700/60">{d.weatherText}</p>
                    </div>
                    <div className="text-sm text-forest-800 font-medium">{d.tempMin}{'\u00B0'} / {d.tempMax}{'\u00B0C'}</div>
                    <div className="text-xs text-forest-700/70">{d.precipitation} mm</div>
                  </div>
                ))}
              </div>
            </div>

            <div className="bg-white rounded-2xl border border-forest-100 shadow-soft p-6">
              <h2 className="font-semibold text-lg text-forest-900">{t('riskIndicators')}</h2>
              <p className="text-sm text-forest-700/60 mt-1">Rule-based indicators from current weather (not sensor data).</p>
              <div className="mt-4 space-y-3">
                {data.risks?.map((r, i) => (
                  <div key={i} className={`p-4 rounded-xl border ${severityStyle(r.severity)}`}>
                    <div className="flex items-center justify-between gap-3">
                      <p className="font-medium">{lang === 'kn' ? r.titleKn : r.titleEn}</p>
                      <span className="text-xs font-semibold">{r.severity}</span>
                    </div>
                    <p className="text-sm mt-1 opacity-90 leading-relaxed">{lang === 'kn' ? r.descriptionKn : r.descriptionEn}</p>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </>
      )}

      {!data && !loading && !error && (
        <div className="bg-white rounded-2xl border border-forest-100 p-10 text-center text-forest-700/70">
          <p>Enter a location to see weather and farm risk indicators.</p>
        </div>
      )}
    </div>
  );
}
