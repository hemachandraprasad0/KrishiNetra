import { Link } from 'react-router-dom';
import { useLang } from '../context/LanguageContext';
import LangToggle from '../components/LangToggle';
import { useAuth } from '../context/AuthContext';

export default function Landing() {
  const { t } = useLang();
  const { user } = useAuth();

  return (
    <div className="min-h-screen bg-offwhite text-charcoal">
      {/* Nav */}
      <header className="sticky top-0 z-30 bg-offwhite/90 backdrop-blur border-b border-forest-100">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-20 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-forest-700 text-white flex items-center justify-center">
              <svg className="w-6 h-6" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                <path d="M17 8C8 10 5.9 16.17 3.82 21.34L5.71 22l1-2.3A4.49 4.49 0 008 20c4 0 8.5-3 11-10 1-2.5 2-5.5 2-8 0 0-1 2-4 2-2 0-3-1-4-2 0 2.5 1 4 4 6z" />
              </svg>
            </div>
            <span className="font-serif text-2xl font-semibold text-forest-900">{t('appName')}</span>
          </div>
          <div className="hidden md:flex items-center gap-8 text-sm font-medium text-forest-800">
            <a href="#features" className="hover:text-forest-600 transition">{t('features')}</a>
            <a href="#how" className="hover:text-forest-600 transition">{t('howItWorks')}</a>
            <a href="#crops" className="hover:text-forest-600 transition">{t('crops')}</a>
          </div>
          <div className="flex items-center gap-3">
            <LangToggle className="hidden sm:inline-flex" />
            {user ? (
              <Link to="/dashboard" className="px-5 py-2.5 rounded-full bg-forest-700 text-white text-sm font-medium hover:bg-forest-800 transition shadow-soft">{t('dashboard')}</Link>
            ) : (
              <>
                <Link to="/login" className="hidden sm:inline-block px-4 py-2 text-sm font-medium text-forest-800 hover:text-forest-600">{t('login')}</Link>
                <Link to="/register" className="px-5 py-2.5 rounded-full bg-forest-700 text-white text-sm font-medium hover:bg-forest-800 transition shadow-soft">{t('getStarted')}</Link>
              </>
            )}
          </div>
        </div>
      </header>

      {/* Hero */}
      <section className="relative overflow-hidden">
        <div className="absolute inset-0 leaf-pattern opacity-60" />
        <div className="absolute -top-24 -right-24 w-96 h-96 bg-sage-200/50 rounded-full blur-3xl" />
        <div className="absolute bottom-0 -left-24 w-80 h-80 bg-forest-100 rounded-full blur-3xl" />
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20 lg:py-28 relative">
          <div className="grid lg:grid-cols-2 gap-14 items-center">
            <div className="animate-float-up">
              <span className="inline-flex items-center gap-2 px-4 py-2 rounded-full bg-forest-50 border border-forest-100 text-forest-700 text-sm font-medium mb-6">
                <span className="w-2 h-2 rounded-full bg-emerald-500" />
                {t('heroBadge')}
              </span>
              <h1 className="font-serif text-4xl sm:text-5xl lg:text-6xl font-bold text-forest-900 leading-tight tracking-tight">
                {t('heroTitle')}
              </h1>
              <p className="mt-6 text-lg text-forest-800/75 leading-relaxed max-w-xl">
                {t('heroSubtitle')}
              </p>
              <div className="mt-10 flex flex-wrap items-center gap-4">
                <Link to={user ? '/dashboard' : '/register'} className="px-7 py-3.5 rounded-full bg-forest-700 text-white font-medium hover:bg-forest-800 transition shadow-soft">
                  {t('getStarted')}
                </Link>
                <a href="#how" className="px-7 py-3.5 rounded-full border border-forest-200 text-forest-800 font-medium hover:bg-forest-50 transition">
                  {t('learnMore')}
                </a>
              </div>
              <div className="mt-10 flex items-center gap-8 text-sm text-forest-700">
                <div className="flex items-center gap-2">
                  <svg className="w-5 h-5 text-forest-600" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
                  <span>AI screening</span>
                </div>
                <div className="flex items-center gap-2">
                  <svg className="w-5 h-5 text-forest-600" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d="M3 5h12M9 3v2m1.048 9.5A18.022 18.022 0 016.412 9m6.088 9h7M11 21l5-10 5 10M12.751 5C11.783 10.77 8.07 15.61 3 18.129" /></svg>
                  <span>English + ಕನ್ನಡ</span>
                </div>
              </div>
            </div>

            <div className="relative animate-float-up delay-2">
              <div className="rounded-3xl overflow-hidden shadow-2xl border border-forest-100 bg-forest-50 p-3 sm:p-4">
                <img src="https://images.unsplash.com/photo-1466692476868-aef1dfb1e735?auto=format&fit=crop&w=1200&q=80" alt="Healthy green crop leaves" className="w-full h-[420px] object-contain object-center rounded-2xl" />
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Features */}
      <section id="features" className="py-20 bg-white border-y border-forest-100">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="max-w-2xl">
            <p className="text-forest-600 font-medium mb-3">{t('features')}</p>
            <h2 className="font-serif text-3xl sm:text-4xl font-bold text-forest-900">Everything a farmer needs, in one place.</h2>
          </div>
          <div className="mt-12 grid sm:grid-cols-2 lg:grid-cols-4 gap-6">
            {[
              { icon: 'M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z', title: t('feat1'), desc: t('feat1d') },
              { icon: 'M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4', title: t('feat2'), desc: t('feat2d') },
              { icon: 'M3 15a4 4 0 004 4h9a5 5 0 10-.1-9.999 5.002 5.002 0 10-9.78 2.096A4.001 4.001 0 003 15z', title: t('feat3'), desc: t('feat3d') },
              { icon: 'M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z', title: t('feat4'), desc: t('feat4d') },
            ].map((f, i) => (
              <div key={i} className="group p-6 rounded-2xl bg-offwhite border border-forest-100 hover:border-forest-200 hover:shadow-soft transition">
                <div className="w-12 h-12 rounded-xl bg-forest-700 text-white flex items-center justify-center mb-5 group-hover:scale-105 transition">
                  <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d={f.icon} /></svg>
                </div>
                <h3 className="font-semibold text-lg text-forest-900 mb-2">{f.title}</h3>
                <p className="text-sm text-forest-800/70 leading-relaxed">{f.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* How it works */}
      <section id="how" className="py-20">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center max-w-2xl mx-auto">
            <p className="text-forest-600 font-medium mb-3">{t('howItWorks')}</p>
            <h2 className="font-serif text-3xl sm:text-4xl font-bold text-forest-900">Simple steps to healthier crops</h2>
          </div>
          <div className="mt-14 grid md:grid-cols-3 gap-8">
            {[
              { n: '01', title: t('step1Title'), desc: t('step1Desc') },
              { n: '02', title: t('step2Title'), desc: t('step2Desc') },
              { n: '03', title: t('step3Title'), desc: t('step3Desc') },
            ].map((s) => (
              <div key={s.n} className="relative p-8 rounded-2xl bg-white border border-forest-100">
                <span className="text-5xl font-serif font-bold text-forest-100">{s.n}</span>
                <h3 className="mt-4 text-xl font-semibold text-forest-900">{s.title}</h3>
                <p className="mt-3 text-forest-800/70 leading-relaxed">{s.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Crop preview */}
      <section id="crops" className="py-20 bg-forest-900 text-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid lg:grid-cols-2 gap-10 items-center">
            <div>
              <p className="text-sage-300 font-medium mb-3">{t('crops')}</p>
              <h2 className="font-serif text-3xl sm:text-4xl font-bold">Built for the crops you grow.</h2>
              <p className="mt-5 text-white/75 leading-relaxed max-w-lg">
                KrishiNetra supports common crops including tomato, potato, apple, grape, maize and more — with crop info and disease screening in one place.
              </p>
              <Link to={user ? '/crops' : '/register'} className="inline-flex mt-8 px-6 py-3 rounded-full bg-sage-200 text-forest-900 font-medium hover:bg-white transition">
                {user ? t('cropInfo') : t('getStarted')}
              </Link>
            </div>
            <div className="grid grid-cols-2 gap-4">
              {[
                { name: 'Tomato', img: 'https://images.unsplash.com/photo-1546094096-0df4bcaaa337?auto=format&fit=crop&w=600&q=70' },
                { name: 'Potato', img: 'https://images.unsplash.com/photo-1518977676601-b53f82aba655?auto=format&fit=crop&w=600&q=70' },
                { name: 'Grape', img: 'https://images.unsplash.com/photo-1537640538966-79f369143f8f?auto=format&fit=crop&w=600&q=70' },
                { name: 'Maize', img: 'https://images.unsplash.com/photo-1551754655-cd27e38d2076?auto=format&fit=crop&w=600&q=70' },
              ].map((c) => (
                <div key={c.name} className="relative rounded-2xl overflow-hidden group">
                  <img src={c.img} alt={c.name} className="w-full h-44 object-cover group-hover:scale-105 transition duration-500" />
                  <div className="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent" />
                  <span className="absolute bottom-3 left-4 font-medium">{c.name}</span>
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="py-20">
        <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="rounded-3xl bg-forest-700 text-white p-10 md:p-14 flex flex-col md:flex-row items-start md:items-center justify-between gap-8">
            <div>
              <h2 className="font-serif text-3xl font-bold">Ready to protect your crops?</h2>
              <p className="mt-3 text-white/80 max-w-xl">Create a free account, upload a leaf image, and get an AI screening with practical recommendations.</p>
            </div>
            <Link to={user ? '/detect' : '/register'} className="px-7 py-3.5 rounded-full bg-white text-forest-800 font-semibold hover:bg-sage-100 transition flex-shrink-0">
              {user ? t('scanNow') : t('getStarted')}
            </Link>
          </div>
          <p className="mt-6 text-xs text-forest-700/60 text-center max-w-3xl mx-auto">{t('disclaimer')}</p>
        </div>
      </section>

      <footer className="border-t border-forest-100 py-10">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 flex flex-col sm:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-lg bg-forest-700 text-white flex items-center justify-center">
              <svg className="w-4 h-4" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                <path d="M17 8C8 10 5.9 16.17 3.82 21.34L5.71 22l1-2.3A4.49 4.49 0 008 20c4 0 8.5-3 11-10 1-2.5 2-5.5 2-8 0 0-1 2-4 2-2 0-3-1-4-2 0 2.5 1 4 4 6z" />
              </svg>
            </div>
            <span className="font-serif text-lg font-semibold text-forest-900">{t('appName')}</span>
          </div>
          <p className="text-sm text-forest-700/70">{t('footerText')}</p>
          <p className="text-sm text-forest-700/60">© 2026 KrishiNetra</p>
        </div>
      </footer>
    </div>
  );
}
