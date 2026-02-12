import { apiClient } from './axios';
import type { Attachment } from '../types';

export const fileApi = {
  uploadFile: async (postId: number, file: File): Promise<Attachment> => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('postId', postId.toString());

    const response = await apiClient.post<Attachment>('/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  getAttachments: async (postId: number): Promise<Attachment[]> => {
    const response = await apiClient.get<Attachment[]>(`/files/post/${postId}`);
    return response.data;
  },

  downloadFile: (attachmentId: number): string => {
    const baseUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';
    return `${baseUrl}/files/${attachmentId}/download`;
  },

  deleteFile: async (attachmentId: number): Promise<void> => {
    await apiClient.delete(`/files/${attachmentId}`);
  },
};
