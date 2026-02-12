import { apiClient } from './axios';
import type { LoginRequest, RegisterRequest, AuthResponse, User, TokenRefreshResponse, ChangePasswordRequest } from '../types';

export const authApi = {
  login: async (data: LoginRequest): Promise<AuthResponse> => {
    const response = await apiClient.post<AuthResponse>('/auth/login', data);
    return response.data;
  },

  register: async (data: RegisterRequest): Promise<AuthResponse> => {
    const response = await apiClient.post<AuthResponse>('/auth/register', data);
    return response.data;
  },

  refreshToken: async (refreshToken: string): Promise<TokenRefreshResponse> => {
    const response = await apiClient.post<TokenRefreshResponse>('/auth/refresh', {
      refreshToken,
    });
    return response.data;
  },

  getCurrentUser: async (): Promise<User> => {
    const response = await apiClient.get<User>('/auth/me');
    return response.data;
  },

  changePassword: async (data: ChangePasswordRequest): Promise<User> => {
    const response = await apiClient.put<User>('/auth/password', data);
    return response.data;
  },

  resetPassword: async (userId: number, newPassword: string): Promise<User> => {
    const response = await apiClient.put<User>(`/auth/password/reset/${userId}`, {
      newPassword,
    });
    return response.data;
  },
};
