import { NavLink, Outlet } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import Header from './Header';

export default function AdminLayout() {
  const { t } = useTranslation();

  const navItems = [
    { path: '/admin', label: t('nav.dashboard'), icon: '📊' },
    { path: '/admin/users', label: t('nav.users'), icon: '👥' },
    { path: '/admin/posts', label: t('nav.posts'), icon: '📝' },
    { path: '/admin/categories', label: t('nav.categories'), icon: '📁' },
  ];

  return (
    <div className="min-h-screen bg-gray-50">
      <Header />
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="flex gap-8">
          {/* Left Sidebar Menu */}
          <aside className="w-64 flex-shrink-0">
            <div className="bg-white rounded-lg shadow">
              <div className="p-4 border-b">
                <h2 className="text-lg font-semibold text-gray-800">{t('nav.admin')}</h2>
              </div>
              <nav className="p-2">
                {navItems.map((item) => (
                  <NavLink
                    key={item.path}
                    to={item.path}
                    end={item.path === '/admin'}
                    className={({ isActive }) =>
                      `flex items-center gap-3 px-4 py-3 rounded-lg transition-colors ${
                        isActive
                          ? 'bg-indigo-50 text-indigo-700 font-medium'
                          : 'text-gray-600 hover:bg-gray-50'
                      }`
                    }
                  >
                    <span>{item.icon}</span>
                    <span>{item.label}</span>
                  </NavLink>
                ))}
              </nav>
            </div>
          </aside>

          {/* Main Content */}
          <main className="flex-1 min-w-0">
            <Outlet />
          </main>
        </div>
      </div>
    </div>
  );
}
