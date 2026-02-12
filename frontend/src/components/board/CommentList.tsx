import { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { commentApi } from '../../api/commentApi';
import { useAuthStore } from '../../store/authStore';
import type { Comment } from '../../types';

interface CommentListProps {
  postId: number;
  commentCount: number;
}

export default function CommentList({ postId, commentCount }: CommentListProps) {
  const { t, i18n } = useTranslation();
  const { user, isAuthenticated } = useAuthStore();
  const [comments, setComments] = useState<Comment[]>([]);
  const [loading, setLoading] = useState(true);
  const [newComment, setNewComment] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [editContent, setEditContent] = useState('');

  useEffect(() => {
    fetchComments();
  }, [postId]);

  const fetchComments = async () => {
    try {
      const data = await commentApi.getComments(postId);
      setComments(data);
    } catch (err) {
      console.error('Failed to fetch comments:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newComment.trim()) return;

    setSubmitting(true);
    try {
      await commentApi.createComment(postId, { content: newComment });
      setNewComment('');
      fetchComments();
    } catch (err) {
      alert(t('comment.writeError') || 'Failed to write comment');
    } finally {
      setSubmitting(false);
    }
  };

  const handleEdit = (comment: Comment) => {
    setEditingId(comment.id);
    setEditContent(comment.content);
  };

  const handleUpdate = async (commentId: number) => {
    if (!editContent.trim()) return;

    try {
      await commentApi.updateComment(postId, commentId, { content: editContent });
      setEditingId(null);
      fetchComments();
    } catch (err: any) {
      alert(err.response?.data?.message || t('comment.editError') || 'Failed to edit comment');
    }
  };

  const handleDelete = async (commentId: number) => {
    if (!confirm(t('comment.deleteConfirm'))) return;

    try {
      await commentApi.deleteComment(postId, commentId);
      fetchComments();
    } catch (err: any) {
      alert(err.response?.data?.message || t('comment.deleteError') || 'Failed to delete comment');
    }
  };

  const canEdit = (comment: Comment) => {
    if (!user) return false;
    return user.id === comment.author.id || user.role === 'ADMIN' || user.role === 'MANAGER';
  };

  const canDelete = () => {
    if (!user) return false;
    return user.role === 'ADMIN';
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
    return <div className="text-center py-4 text-gray-500">{t('common.loading')}</div>;
  }

  return (
    <div className="space-y-6">
      <h3 className="text-lg font-semibold text-gray-900">
        {t('comment.title')} {commentCount}{t('comment.countSuffix') || ''}
      </h3>

      {/* Comment Form */}
      {isAuthenticated ? (
        <form onSubmit={handleSubmit} className="space-y-3">
          <textarea
            value={newComment}
            onChange={(e) => setNewComment(e.target.value)}
            placeholder={t('comment.placeholder')}
            rows={3}
            className="w-full px-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
          />
          <div className="flex justify-end">
            <button
              type="submit"
              disabled={submitting || !newComment.trim()}
              className="px-4 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700 disabled:bg-indigo-400"
            >
              {submitting ? t('common.processing') : t('comment.write')}
            </button>
          </div>
        </form>
      ) : (
        <div className="text-center py-4 bg-gray-50 rounded-md">
          <p className="text-gray-600">
            {t('comment.loginRequired') || 'Please'}{' '}
            <a href="/login" className="text-indigo-600 hover:underline">
              {t('common.login')}
            </a>
            {' '}{t('comment.toWrite') || 'to write a comment'}
          </p>
        </div>
      )}

      {/* Comments List */}
      <div className="space-y-4">
        {comments.length === 0 ? (
          <div className="text-center py-8 text-gray-500">
            {t('comment.noComments')}
          </div>
        ) : (
          comments.map((comment) => (
            <div key={comment.id} className="bg-gray-50 p-4 rounded-md">
              {editingId === comment.id ? (
                <div className="space-y-3">
                  <textarea
                    value={editContent}
                    onChange={(e) => setEditContent(e.target.value)}
                    rows={3}
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
                  />
                  <div className="flex justify-end gap-2">
                    <button
                      onClick={() => setEditingId(null)}
                      className="px-3 py-1 text-sm text-gray-600 hover:text-gray-800"
                    >
                      {t('common.cancel')}
                    </button>
                    <button
                      onClick={() => handleUpdate(comment.id)}
                      className="px-3 py-1 text-sm bg-indigo-600 text-white rounded hover:bg-indigo-700"
                    >
                      {t('common.save')}
                    </button>
                  </div>
                </div>
              ) : (
                <>
                  <div className="flex justify-between items-start mb-2">
                    <div className="flex items-center gap-2">
                      <div className="w-8 h-8 bg-indigo-100 rounded-full flex items-center justify-center">
                        <span className="text-sm text-indigo-600 font-medium">
                          {comment.author.username.charAt(0)}
                        </span>
                      </div>
                      <span className="font-medium text-gray-900">
                        {comment.author.username}
                      </span>
                      <span className="text-sm text-gray-500">
                        {formatDate(comment.createdAt)}
                        {comment.createdAt !== comment.updatedAt && ` (${t('common.modified')})`}
                      </span>
                    </div>
                    <div className="flex gap-2">
                      {canEdit(comment) && (
                        <button
                          onClick={() => handleEdit(comment)}
                          className="text-sm text-gray-500 hover:text-gray-700"
                        >
                          {t('common.edit')}
                        </button>
                      )}
                      {canDelete() && (
                        <button
                          onClick={() => handleDelete(comment.id)}
                          className="text-sm text-red-500 hover:text-red-700"
                        >
                          {t('common.delete')}
                        </button>
                      )}
                    </div>
                  </div>
                  <p className="text-gray-800 whitespace-pre-wrap">
                    {comment.content}
                  </p>
                </>
              )}
            </div>
          ))
        )}
      </div>
    </div>
  );
}
