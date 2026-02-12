import { apiClient } from './axios';
import type { Category, PostSummaryDto } from '../types';

export interface UserListDto {
  id: number;
  email: string;
  username: string;
  role: 'ADMIN' | 'MANAGER' | 'USER';
  postCount: number;
  commentCount: number;
  createdAt: string;
}

export interface DashboardStatistics {
  totalUsers: number;
  totalPosts: number;
  totalComments: number;
  totalAttachments: number;
  todayPosts: number;
  todayComments: number;
  postsByCategory: { categoryName: string; count: number }[];
  postsByMonth: { month: string; count: number }[];
  recentPosts: PostSummaryDto[];
  recentUsers: UserListDto[];
}

export const adminApi = {
  // Users
  getUsers: async (): Promise<UserListDto[]> => {
    const response = await apiClient.get<UserListDto[]>('/admin/users');
    return response.data;
  },

  updateUserRole: async (userId: number, role: string): Promise<UserListDto> => {
    const response = await apiClient.put<UserListDto>(`/admin/users/${userId}/role`, { role });
    return response.data;
  },

  deleteUser: async (userId: number): Promise<void> => {
    await apiClient.delete(`/admin/users/${userId}`);
  },

  // Categories
  createCategory: async (data: { name: string; description?: string }): Promise<Category> => {
    const response = await apiClient.post<Category>('/categories', data);
    return response.data;
  },

  updateCategory: async (id: number, data: { name: string; description?: string }): Promise<Category> => {
    const response = await apiClient.put<Category>(`/categories/${id}`, data);
    return response.data;
  },

  deleteCategory: async (id: number): Promise<void> => {
    await apiClient.delete(`/categories/${id}`);
  },

  // Statistics
  getStatistics: async (): Promise<DashboardStatistics> => {
    const response = await apiClient.get<DashboardStatistics>('/admin/statistics');
    return response.data;
  },
};
