import { apiClient } from './axios';
import type { Comment, CommentRequest } from '../types';

export const commentApi = {
  getComments: async (postId: number): Promise<Comment[]> => {
    const response = await apiClient.get<Comment[]>(`/posts/${postId}/comments`);
    return response.data;
  },

  createComment: async (postId: number, data: CommentRequest): Promise<Comment> => {
    const response = await apiClient.post<Comment>(`/posts/${postId}/comments`, data);
    return response.data;
  },

  updateComment: async (postId: number, commentId: number, data: CommentRequest): Promise<Comment> => {
    const response = await apiClient.put<Comment>(`/posts/${postId}/comments/${commentId}`, data);
    return response.data;
  },

  deleteComment: async (postId: number, commentId: number): Promise<void> => {
    await apiClient.delete(`/posts/${postId}/comments/${commentId}`);
  },
};
