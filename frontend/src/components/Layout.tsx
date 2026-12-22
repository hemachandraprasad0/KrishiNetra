import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useLang } from '../context/LanguageContext';
import LangToggle from './LangToggle';

const navItems = [
  { to: '/dashboard', key: 'dashboard', icon: 'M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6' },
  { to: '/detect', key: 'detect', icon: 'M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z' },
  { to: '/history', key: 'history', icon: 'M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z' },
  { to: '/crops', key: 'crops', icon: 'M5 3v4M3 5h4M6 17v4m-2-2h4m5-16l2.286 6.857L21 12l-5.714 2.143L13 21l-2.286-6.857L5 12l5.714-2.143L13 3z' },
  { to: '/weather', key: 'weather', icon: 'M3 15a4 4 0 004 4h9a5 5 0 10-.1-9.999 5.002 5.002 0 10-9.78 2.096A4.001 4.001 0 003 15z' },
  { to: '/profile', key: 'profile', icon: 'M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z' },
];

export default function Layout() {
  const { user, logout } = useAuth();
  const { t } = useLang();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <div className="min-h-screen bg-offwhite flex">
      {/* Sidebar */}
      <aside className="hidden md:flex md:w-72 md:flex-col md:fixed md:inset-y-0 bg-forest-900 text-white">
        <div className="px-6 py-6 border-b border-white/10">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-sage-300/20 flex items-center justify-center">
              <svg className="w-6 h-6 text-sage-200" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                <path d="M17 8C8 10 5.9 16.17 3.82 21.34L5.71 22l1-2.3A4.49 4.49 0 008 20c4 0 8.5-3 11-10 1-2.5 2-5.5 2-8 0 0-1 2-4 2-2 0-3-1-4-2 0 2.5 1 4 4 6z" />
              </svg>
            </div>
            <div>
              <div className="font-serif text-xl font-semibold tracking-tight">{t('appName')}</div>
              <div className="text-xs text-white/60">Farmer Portal</div>
            </div>
          </div>
        </div>

        <nav className="flex-1 px-4 py-6 space-y-1">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) =>
                `flex items-center gap-3 px-4 py-3 rounded-xl text-sm font-medium transition ${
                  isActive ? 'bg-white/10 text-white' : 'text-white/70 hover:bg-white/5 hover:text-white'
                }`
              }
            >
              <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d={item.icon} /></svg>
              {t(item.key)}
            </NavLink>
          ))}
        </nav>

        <div className="p-4 border-t border-white/10">
          <div className="px-4 py-3 rounded-xl bg-white/5 mb-3">
            <div className="text-sm font-medium truncate">{user?.name}</div>
            <div className="text-xs text-white/60 truncate">{user?.email}</div>
          </div>
          <button onClick={handleLogout} className="w-full flex items-center gap-3 px-4 py-3 rounded-xl text-sm text-white/80 hover:bg-white/5 hover:text-white transition">
            <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.8} d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" /></svg>
            {t('logout')}
          </button>
        </div>
      </aside>

      {/* Main */}
      <div className="flex-1 md:ml-72">
        {/* Top bar */}
        <header className="sticky top-0 z-20 bg-offwhite/90 backdrop-blur border-b border-forest-100">
          <div className="px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
            <div className="flex items-center gap-3 md:hidden">
              <div className="w-9 h-9 rounded-lg bg-forest-700 text-white flex items-center justify-center">
                <svg className="w-5 h-5" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                  <path d="M17 8C8 10 5.9 16.17 3.82 21.34L5.71 22l1-2.3A4.49 4.49 0 008 20c4 0 8.5-3 11-10 1-2.5 2-5.5 2-8 0 0-1 2-4 2-2 0-3-1-4-2 0 2.5 1 4 4 6z" />
                </svg>
              </div>
              <span className="font-serif text-lg font-semibold text-forest-900">{t('appName')}</span>
            </div>
            <div className="hidden md:block">
              <p className="text-sm text-forest-700/70">{t('tagline')}</p>
            </div>
            <div className="flex items-center gap-3">
              <LangToggle />
              <div className="hidden sm:flex items-center gap-2 pl-3 border-l border-forest-100">
                <div className="w-8 h-8 rounded-full bg-forest-100 text-forest-700 flex items-center justify-center text-sm font-semibold">
                  {user?.name?.charAt(0)?.toUpperCase() || 'F'}
                </div>
                <span className="text-sm text-forest-800 font-medium max-w-[140px] truncate">{user?.name}</span>
              </div>
            </div>
          </div>
          {/* Mobile nav */}
          <div className="md:hidden border-t border-forest-100 px-2 py-2 flex gap-1 overflow-x-auto">
            {navItems.map((item) => (
              <NavLink key={item.to} to={item.to} className={({isActive}) => `px-3 py-2 rounded-lg text-xs font-medium whitespace-nowrap ${isActive ? 'bg-forest-700 text-white' : 'text-forest-700 hover:bg-forest-50'}`}>
                {t(item.key)}
              </NavLink>
            ))}
            <button onClick={handleLogout} className="px-3 py-2 rounded-lg text-xs font-medium text-red-700 hover:bg-red-50 whitespace-nowrap">{t('logout')}</button>
          </div>
        </header>

        <main className="px-4 sm:px-6 lg:px-8 py-8">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
