// User Types
export interface User {
  id: number;
  email: string;
  username: string;
  role: 'ADMIN' | 'MANAGER' | 'USER';
  createdAt: string;
  updatedAt: string;
}

export interface UserSummaryDto {
  id: number;
  username: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  username: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  user: User;
}

export interface TokenRefreshResponse {
  accessToken: string;
  tokenType?: string;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
  confirmPassword: string;
}

// Category Types
export interface Category {
  id: number;
  name: string;
  description: string;
  createdAt: string;
  updatedAt: string;
}

// Post Types
export interface Post {
  id: number;
  title: string;
  content: string;
  author: User;
  category: Category;
  viewCount: number;
  commentCount: number;
  attachments: Attachment[];
  createdAt: string;
  updatedAt: string;
}

export interface PostRequest {
  title: string;
  content: string;
  categoryId: number;
}

export interface PostSummaryDto {
  id: number;
  title: string;
  author: User;
  category: Category;
  viewCount: number;
  commentCount: number;
  createdAt: string;
}

export interface PostListResponse {
  content: PostSummaryDto[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

// Comment Types
export interface Comment {
  id: number;
  content: string;
  author: User;
  createdAt: string;
  updatedAt: string;
}

export interface CommentRequest {
  content: string;
}

// Attachment Types
export interface Attachment {
  id: number;
  fileName: string;
  fileSize: number;
  fileType: string;
  createdAt: string;
}

// Statistics Types
export interface Statistics {
  totalUsers: number;
  totalPosts: number;
  totalComments: number;
  postsByCategory: { categoryName: string; count: number }[];
  postsByMonth: { month: string; count: number }[];
}
