import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { adminApi } from '../../api/adminApi';
import type { DashboardStatistics } from '../../api/adminApi';

export default function AdminDashboard() {
  const { t, i18n } = useTranslation();
  const [stats, setStats] = useState<DashboardStatistics | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchStatistics();
  }, []);

  const fetchStatistics = async () => {
    try {
      const data = await adminApi.getStatistics();
      setStats(data);
    } catch (err: any) {
      setError(t('admin.statisticsError'));
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString(i18n.language === 'ko' ? 'ko-KR' : i18n.language === 'ja' ? 'ja-JP' : i18n.language === 'zh' ? 'zh-CN' : 'en-US');
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="text-lg text-gray-600">{t('common.loading')}</div>
      </div>
    );
  }

  if (error || !stats) {
    return (
      <div className="text-center py-12">
        <div className="text-red-600 mb-4">{error || t('admin.dataError')}</div>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      <h1 className="text-2xl font-bold text-gray-900">{t('nav.dashboard')}</h1>

      {/* Stats Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard
          title={t('admin.totalUsers')}
          value={stats.totalUsers}
          icon="👥"
          color="blue"
        />
        <StatCard
          title={t('admin.totalPosts')}
          value={stats.totalPosts}
          icon="📝"
          color="green"
        />
        <StatCard
          title={t('admin.totalComments')}
          value={stats.totalComments}
          icon="💬"
          color="purple"
        />
        <StatCard
          title={t('admin.todayPosts')}
          value={stats.todayPosts}
          icon="📈"
          color="orange"
        />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        {/* Posts by Category */}
        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            {t('category.postsByCategory')}
          </h3>
          <div className="space-y-3">
            {stats.postsByCategory.length === 0 ? (
              <p className="text-gray-500 text-center py-4">{t('common.noData')}</p>
            ) : (
              stats.postsByCategory.map((item) => (
                <div key={item.categoryName} className="flex items-center">
                  <span className="w-32 text-sm text-gray-600 truncate">
                    {item.categoryName}
                  </span>
                  <div className="flex-1 mx-4">
                    <div className="h-4 bg-gray-100 rounded-full overflow-hidden">
                      <div
                        className="h-full bg-indigo-500 rounded-full"
                        style={{
                          width: `${stats.totalPosts > 0 ? (item.count / stats.totalPosts) * 100 : 0}%`,
                        }}
                      />
                    </div>
                  </div>
                  <span className="w-12 text-sm text-gray-900 text-right">
                    {item.count}
                  </span>
                </div>
              ))
            )}
          </div>
        </div>

        {/* Posts by Month */}
        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            {t('admin.postsByMonth')}
          </h3>
          <div className="space-y-3">
            {stats.postsByMonth.map((item) => (
              <div key={item.month} className="flex items-center">
                <span className="w-20 text-sm text-gray-600">{item.month}</span>
                <div className="flex-1 mx-4">
                  <div className="h-4 bg-gray-100 rounded-full overflow-hidden">
                    <div
                      className="h-full bg-green-500 rounded-full"
                      style={{
                        width: `${Math.max(...stats.postsByMonth.map(m => m.count)) > 0 
                          ? (item.count / Math.max(...stats.postsByMonth.map(m => m.count))) * 100 
                          : 0}%`,
                      }}
                    />
                  </div>
                </div>
                <span className="w-12 text-sm text-gray-900 text-right">
                  {item.count}
                </span>
              </div>
            ))}
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        {/* Recent Posts */}
        <div className="bg-white rounded-lg shadow p-6">
          <div className="flex justify-between items-center mb-4">
            <h3 className="text-lg font-semibold text-gray-900">{t('admin.recentPosts')}</h3>
            <Link to="/admin/posts" className="text-sm text-indigo-600 hover:underline">
              {t('common.viewAll')}
            </Link>
          </div>
          <div className="space-y-3">
            {stats.recentPosts.length === 0 ? (
              <p className="text-gray-500 text-center py-4">{t('admin.noRecentPosts')}</p>
            ) : (
              stats.recentPosts.map((post) => (
                <div key={post.id} className="flex items-center justify-between py-2 border-b last:border-0">
                  <div>
                    <Link
                      to={`/posts/${post.id}`}
                      className="text-sm font-medium text-gray-900 hover:text-indigo-600"
                    >
                      {post.title}
                    </Link>
                    <p className="text-xs text-gray-500">
                      {post.author.username} · {post.category.name}
                    </p>
                  </div>
                  <span className="text-xs text-gray-400">
                    {formatDate(post.createdAt)}
                  </span>
                </div>
              ))
            )}
          </div>
        </div>

        {/* Recent Users */}
        <div className="bg-white rounded-lg shadow p-6">
          <div className="flex justify-between items-center mb-4">
            <h3 className="text-lg font-semibold text-gray-900">{t('user.recentUsers')}</h3>
            <Link to="/admin/users" className="text-sm text-indigo-600 hover:underline">
              {t('common.viewAll')}
            </Link>
          </div>
          <div className="space-y-3">
            {stats.recentUsers.length === 0 ? (
              <p className="text-gray-500 text-center py-4">{t('user.noRecentUsers')}</p>
            ) : (
              stats.recentUsers.map((user) => (
                <div key={user.id} className="flex items-center justify-between py-2 border-b last:border-0">
                  <div className="flex items-center gap-3">
                    <div className="w-8 h-8 bg-indigo-100 rounded-full flex items-center justify-center">
                      <span className="text-sm text-indigo-600 font-medium">
                        {user.username.charAt(0)}
                      </span>
                    </div>
                    <div>
                      <p className="text-sm font-medium text-gray-900">{user.username}</p>
                      <p className="text-xs text-gray-500">{user.email}</p>
                    </div>
                  </div>
                  <div className="text-right">
                    <span className={`text-xs px-2 py-1 rounded ${
                      user.role === 'ADMIN' 
                        ? 'bg-red-100 text-red-700' 
                        : user.role === 'MANAGER'
                        ? 'bg-blue-100 text-blue-700'
                        : 'bg-gray-100 text-gray-700'
                    }`}>
                      {user.role === 'ADMIN' ? t('user.roleAdmin') : user.role === 'MANAGER' ? t('user.roleManager') : t('user.roleUser')}
                    </span>
                    <p className="text-xs text-gray-400 mt-1">
                      {formatDate(user.createdAt)}
                    </p>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

interface StatCardProps {
  title: string;
  value: number;
  icon: string;
  color: 'blue' | 'green' | 'purple' | 'orange';
}

function StatCard({ title, value, icon, color }: StatCardProps) {
  const colorClasses = {
    blue: 'bg-blue-50 text-blue-600',
    green: 'bg-green-50 text-green-600',
    purple: 'bg-purple-50 text-purple-600',
    orange: 'bg-orange-50 text-orange-600',
  };

  return (
    <div className="bg-white rounded-lg shadow p-6">
      <div className="flex items-center justify-between">
        <div>
          <p className="text-sm text-gray-500 mb-1">{title}</p>
          <p className="text-3xl font-bold text-gray-900">{value.toLocaleString()}</p>
        </div>
        <div className={`w-12 h-12 rounded-lg flex items-center justify-center text-2xl ${colorClasses[color]}`}>
          {icon}
        </div>
      </div>
    </div>
  );
}
