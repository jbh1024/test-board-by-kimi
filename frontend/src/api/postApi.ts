import { apiClient } from './axios';
import type { Post, PostRequest, PostListResponse, Category } from '../types';

export const postApi = {
  // Posts
  getPosts: async (params?: { 
    page?: number; 
    size?: number; 
    categoryId?: number;
    keyword?: string;
  }): Promise<PostListResponse> => {
    const response = await apiClient.get<PostListResponse>('/posts', { params });
    return response.data;
  },

  getPost: async (id: number): Promise<Post> => {
    const response = await apiClient.get<Post>(`/posts/${id}`);
    return response.data;
  },

  createPost: async (data: PostRequest): Promise<Post> => {
    const response = await apiClient.post<Post>('/posts', data);
    return response.data;
  },

  updatePost: async (id: number, data: PostRequest): Promise<Post> => {
    const response = await apiClient.put<Post>(`/posts/${id}`, data);
    return response.data;
  },

  deletePost: async (id: number): Promise<void> => {
    await apiClient.delete(`/posts/${id}`);
  },

  // Categories
  getCategories: async (): Promise<Category[]> => {
    const response = await apiClient.get<Category[]>('/categories');
    return response.data;
  },

  getCategory: async (id: number): Promise<Category> => {
    const response = await apiClient.get<Category>(`/categories/${id}`);
    return response.data;
  },
};
