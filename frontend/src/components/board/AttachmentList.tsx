import { useTranslation } from 'react-i18next';
import { fileApi } from '../../api/fileApi';
import { useAuthStore } from '../../store/authStore';
import type { Attachment } from '../../types';

interface AttachmentListProps {
  attachments: Attachment[];
  onDelete?: (attachmentId: number) => void;
}

export default function AttachmentList({ attachments, onDelete }: AttachmentListProps) {
  const { t } = useTranslation();
  const { user } = useAuthStore();

  const canDelete = () => {
    if (!user) return false;
    return user.role === 'ADMIN';
  };

  const handleDownload = (attachment: Attachment) => {
    const downloadUrl = fileApi.downloadFile(attachment.id);
    window.open(downloadUrl, '_blank');
  };

  const handleDelete = async (attachmentId: number) => {
    if (!confirm(t('file.deleteConfirm') || 'Are you sure you want to delete this file?')) return;

    try {
      await fileApi.deleteFile(attachmentId);
      onDelete?.(attachmentId);
    } catch (err: any) {
      alert(err.response?.data?.message || t('file.deleteError') || 'Failed to delete file');
    }
  };

  const formatFileSize = (bytes: number): string => {
    if (bytes === 0) return '0 B';
    const k = 1024;
    const sizes = ['B', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(1)) + ' ' + sizes[i];
  };

  const getFileIcon = (fileType: string) => {
    if (fileType.startsWith('image/')) {
      return (
        <svg className="h-5 w-5 text-purple-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
        </svg>
      );
    }
    if (fileType === 'application/pdf') {
      return (
        <svg className="h-5 w-5 text-red-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 21h10a2 2 0 002-2V9.414a1 1 0 00-.293-.707l-5.414-5.414A1 1 0 0012.586 3H7a2 2 0 00-2 2v14a2 2 0 002 2z" />
        </svg>
      );
    }
    return (
      <svg className="h-5 w-5 text-blue-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
      </svg>
    );
  };

  if (attachments.length === 0) {
    return null;
  }

  return (
    <div className="mt-6 p-4 bg-gray-50 rounded-md">
      <h4 className="text-sm font-medium text-gray-700 mb-3">
        {t('file.attachments')} ({attachments.length})
      </h4>
      <ul className="space-y-2">
        {attachments.map((attachment) => (
          <li
            key={attachment.id}
            className="flex items-center justify-between p-2 bg-white rounded border border-gray-200"
          >
            <div className="flex items-center gap-3">
              {getFileIcon(attachment.fileType)}
              <div>
                <p className="text-sm font-medium text-gray-900">
                  {attachment.fileName}
                </p>
                <p className="text-xs text-gray-500">
                  {formatFileSize(attachment.fileSize)}
                </p>
              </div>
            </div>
            <div className="flex items-center gap-2">
              <button
                onClick={() => handleDownload(attachment)}
                className="text-sm text-indigo-600 hover:text-indigo-800 px-2 py-1"
                title={t('file.download')}
              >
                <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
                </svg>
              </button>
              {canDelete() && onDelete && (
                <button
                  onClick={() => handleDelete(attachment.id)}
                  className="text-sm text-red-500 hover:text-red-700 px-2 py-1"
                  title={t('file.delete')}
                >
                  <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                  </svg>
                </button>
              )}
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
