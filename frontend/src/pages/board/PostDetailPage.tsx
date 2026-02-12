import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { postApi } from '../../api/postApi';
import { useAuthStore } from '../../store/authStore';
import type { Post, Attachment } from '../../types';
import CommentList from '../../components/board/CommentList';
import AttachmentList from '../../components/board/AttachmentList';
import FileUpload from '../../components/board/FileUpload';

export default function PostDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { t, i18n } = useTranslation();
  const { user } = useAuthStore();
  
  const [post, setPost] = useState<Post | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);

  useEffect(() => {
    if (id) {
      fetchPost(parseInt(id));
    }
  }, [id]);

  const fetchPost = async (postId: number) => {
    setLoading(true);
    try {
      const data = await postApi.getPost(postId);
      setPost(data);
    } catch (err: any) {
      setError(t('post.loadingError'));
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async () => {
    if (!id) return;
    
    try {
      await postApi.deletePost(parseInt(id));
      navigate('/');
    } catch (err: any) {
      alert(err.response?.data?.message || t('post.deleteError'));
    }
  };

  const handleAttachmentUpload = (attachment: Attachment) => {
    if (post) {
      setPost({
        ...post,
        attachments: [...(post.attachments || []), attachment],
      });
    }
  };

  const handleAttachmentDelete = (attachmentId: number) => {
    if (post) {
      setPost({
        ...post,
        attachments: post.attachments?.filter(a => a.id !== attachmentId) || [],
      });
    }
  };

  const canEdit = () => {
    if (!user || !post) return false;
    return user.id === post.author.id || user.role === 'ADMIN' || user.role === 'MANAGER';
  };

  const canDelete = () => {
    if (!user) return false;
    return user.role === 'ADMIN';
  };

  const canUploadFile = () => {
    if (!user || !post) return false;
    return user.id === post.author.id || user.role === 'ADMIN' || user.role === 'MANAGER';
  };

  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleString(i18n.language === 'ko' ? 'ko-KR' : i18n.language === 'ja' ? 'ja-JP' : i18n.language === 'zh' ? 'zh-CN' : 'en-US', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="text-lg text-gray-600">{t('common.loading')}</div>
      </div>
    );
  }

  if (error || !post) {
    return (
      <div className="text-center py-12">
        <div className="text-red-600 mb-4">{error || t('post.notFound')}</div>
        <Link to="/" className="text-indigo-600 hover:underline">
          {t('common.backToList')}
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      {/* Header */}
      <div className="flex justify-between items-start">
        <div>
          <div className="flex items-center gap-3 mb-2">
            <span className="px-3 py-1 bg-blue-100 text-blue-800 rounded-full text-sm font-medium">
              {post.category.name}
            </span>
            <span className="text-sm text-gray-500">
              {t('common.views')} {post.viewCount}
            </span>
          </div>
          <h1 className="text-2xl font-bold text-gray-900">{post.title}</h1>
        </div>
        <div className="flex gap-2">
          {canEdit() && (
            <Link
              to={`/posts/${post.id}/edit`}
              className="px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200"
            >
              {t('common.edit')}
            </Link>
          )}
          {canDelete() && (
            <button
              onClick={() => setShowDeleteConfirm(true)}
              className="px-4 py-2 bg-red-100 text-red-700 rounded-md hover:bg-red-200"
            >
              {t('common.delete')}
            </button>
          )}
        </div>
      </div>

      {/* Author Info */}
      <div className="flex items-center gap-4 py-4 border-b border-gray-200">
        <div className="w-10 h-10 bg-indigo-100 rounded-full flex items-center justify-center">
          <span className="text-indigo-600 font-medium">
            {post.author.username.charAt(0)}
          </span>
        </div>
        <div>
          <div className="font-medium text-gray-900">{post.author.username}</div>
          <div className="text-sm text-gray-500">
            {t('common.created')}: {formatDate(post.createdAt)}
            {post.createdAt !== post.updatedAt && (
              <span className="ml-2">({t('common.modified')}: {formatDate(post.updatedAt)})</span>
            )}
          </div>
        </div>
      </div>

      {/* Content */}
      <div className="prose max-w-none py-6">
        <div className="whitespace-pre-wrap text-gray-800 leading-relaxed">
          {post.content}
        </div>
      </div>

      {/* Attachments */}
      <AttachmentList 
        attachments={post.attachments || []} 
        onDelete={canDelete() ? handleAttachmentDelete : undefined}
      />

      {/* File Upload (for author/manager/admin) */}
      {canUploadFile() && (
        <div className="mt-6">
          <FileUpload postId={post.id} onUploadSuccess={handleAttachmentUpload} />
        </div>
      )}

      {/* Actions */}
      <div className="flex justify-between items-center pt-6 border-t border-gray-200">
        <Link
          to="/"
          className="text-indigo-600 hover:text-indigo-800 font-medium"
        >
          {t('common.backToList')}
        </Link>
        <div className="flex gap-2">
          {canEdit() && (
            <Link
              to={`/posts/${post.id}/edit`}
              className="px-4 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700"
            >
              {t('post.edit')}
            </Link>
          )}
        </div>
      </div>

      {/* Delete Confirmation Modal */}
      {showDeleteConfirm && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 max-w-md w-full mx-4">
            <h3 className="text-lg font-bold text-gray-900 mb-4">
              {t('post.deletePost')}
            </h3>
            <p className="text-gray-600 mb-6">
              {t('post.deleteConfirm')}
            </p>
            <div className="flex justify-end gap-3">
              <button
                onClick={() => setShowDeleteConfirm(false)}
                className="px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200"
              >
                {t('common.cancel')}
              </button>
              <button
                onClick={handleDelete}
                className="px-4 py-2 bg-red-600 text-white rounded-md hover:bg-red-700"
              >
                {t('common.delete')}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Comments Section */}
      <div className="mt-12 pt-8 border-t border-gray-200">
        <CommentList 
          postId={post.id} 
          commentCount={post.commentCount}
        />
      </div>
    </div>
  );
}
