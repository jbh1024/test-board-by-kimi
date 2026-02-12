import { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { adminApi } from '../../api/adminApi';
import { postApi } from '../../api/postApi';
import type { Category } from '../../types';
import { useAuthStore } from '../../store/authStore';

export default function CategoryManagement() {
  const { t } = useTranslation();
  const { user } = useAuthStore();
  const [categories, setCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [isEditing, setIsEditing] = useState<number | null>(null);
  const [isCreating, setIsCreating] = useState(false);
  const [formData, setFormData] = useState({ name: '', description: '' });

  const isAdmin = user?.role === 'ADMIN';

  useEffect(() => {
    fetchCategories();
  }, []);

  const fetchCategories = async () => {
    try {
      const data = await postApi.getCategories();
      setCategories(data);
    } catch (err) {
      setError(t('category.loadError') || 'Failed to load categories');
    } finally {
      setLoading(false);
    }
  };

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!formData.name.trim()) return;

    try {
      await adminApi.createCategory(formData);
      setFormData({ name: '', description: '' });
      setIsCreating(false);
      fetchCategories();
    } catch (err: any) {
      alert(err.response?.data?.message || t('category.createError') || 'Failed to create');
    }
  };

  const handleUpdate = async (e: React.FormEvent, categoryId: number) => {
    e.preventDefault();
    if (!formData.name.trim()) return;

    try {
      await adminApi.updateCategory(categoryId, formData);
      setIsEditing(null);
      fetchCategories();
    } catch (err: any) {
      alert(err.response?.data?.message || t('category.updateError') || 'Failed to update');
    }
  };

  const handleDelete = async (categoryId: number) => {
    if (!confirm(t('category.deleteConfirm') || 'Are you sure?')) {
      return;
    }

    try {
      await adminApi.deleteCategory(categoryId);
      fetchCategories();
    } catch (err: any) {
      alert(err.response?.data?.message || t('category.deleteError') || 'Failed to delete');
    }
  };

  const startEdit = (category: Category) => {
    setFormData({
      name: category.name,
      description: category.description || '',
    });
    setIsEditing(category.id);
  };

  const startCreate = () => {
    setFormData({ name: '', description: '' });
    setIsCreating(true);
  };

  const cancelForm = () => {
    setIsCreating(false);
    setIsEditing(null);
    setFormData({ name: '', description: '' });
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="text-lg text-gray-600">{t('common.loading')}</div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-900">{t('nav.categories')}</h1>
        <button
          onClick={startCreate}
          disabled={isCreating}
          className="bg-indigo-600 text-white px-4 py-2 rounded-md hover:bg-indigo-700 disabled:bg-indigo-400"
        >
          + {t('category.createCategory')}
        </button>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
          {error}
        </div>
      )}

      {/* Create Form */}
      {isCreating && (
        <div className="bg-white p-6 rounded-lg shadow border border-gray-200">
          <h3 className="text-lg font-semibold mb-4">{t('category.createCategory')}</h3>
          <form onSubmit={handleCreate} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                {t('category.name')} <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                value={formData.name}
                onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                className="w-full px-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500"
                placeholder={t('category.name')}
                required
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                {t('category.description')}
              </label>
              <input
                type="text"
                value={formData.description}
                onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                className="w-full px-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500"
                placeholder={t('category.description')}
              />
            </div>
            <div className="flex justify-end gap-3">
              <button
                type="button"
                onClick={cancelForm}
                className="px-4 py-2 text-gray-700 hover:bg-gray-100 rounded-md"
              >
                {t('common.cancel')}
              </button>
              <button
                type="submit"
                className="px-4 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700"
              >
                {t('common.create')}
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Categories List */}
      <div className="bg-white shadow overflow-hidden border-b border-gray-200 sm:rounded-lg">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                ID
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                {t('category.name')}
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                {t('category.description')}
              </th>
              <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                {t('common.actions')}
              </th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-gray-200">
            {categories.length === 0 ? (
              <tr>
                <td colSpan={4} className="px-6 py-12 text-center text-gray-500">
                  {t('category.noCategories') || 'No categories'}
                </td>
              </tr>
            ) : (
              categories.map((category) => (
                <tr key={category.id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {category.id}
                  </td>
                  {isEditing === category.id ? (
                    <td colSpan={2} className="px-6 py-4">
                      <form onSubmit={(e) => handleUpdate(e, category.id)} className="space-y-3">
                        <input
                          type="text"
                          value={formData.name}
                          onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                          className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500"
                          placeholder={t('category.name')}
                          required
                        />
                        <input
                          type="text"
                          value={formData.description}
                          onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                          className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500"
                          placeholder={t('category.description')}
                        />
                        <div className="flex gap-2">
                          <button
                            type="submit"
                            className="px-3 py-1 bg-indigo-600 text-white text-sm rounded hover:bg-indigo-700"
                          >
                            {t('common.save')}
                          </button>
                          <button
                            type="button"
                            onClick={cancelForm}
                            className="px-3 py-1 text-gray-600 text-sm hover:bg-gray-100 rounded"
                          >
                            {t('common.cancel')}
                          </button>
                        </div>
                      </form>
                    </td>
                  ) : (
                    <>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <span className="px-2 inline-flex text-xs leading-5 font-semibold rounded-full bg-blue-100 text-blue-800">
                          {category.name}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-sm text-gray-500">
                        {category.description || '-'}
                      </td>
                    </>
                  )}
                  <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                    {isEditing !== category.id && (
                      <div className="flex justify-end gap-2">
                        <button
                          onClick={() => startEdit(category)}
                          className="text-indigo-600 hover:text-indigo-900"
                        >
                          {t('common.edit')}
                        </button>
                        {isAdmin && (
                          <button
                            onClick={() => handleDelete(category.id)}
                            className="text-red-600 hover:text-red-900"
                          >
                            {t('common.delete')}
                          </button>
                        )}
                      </div>
                    )}
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
