import { Navigate } from 'react-router-dom';
import { useAuthStore } from '../../store/authStore';
// User type removed - unused

interface ProtectedRouteProps {
  children: React.ReactNode;
  requiredRole?: 'ADMIN' | 'MANAGER' | 'USER';
  allowAdmin?: boolean;
}

export default function ProtectedRoute({ 
  children, 
  requiredRole,
  allowAdmin = false 
}: ProtectedRouteProps) {
  const { isAuthenticated, user, isLoading } = useAuthStore();

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-lg text-gray-600">로딩 중...</div>
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (requiredRole || allowAdmin) {
    const hasAccess = allowAdmin 
      ? user?.role === 'ADMIN' || user?.role === 'MANAGER'
      : user?.role === requiredRole || user?.role === 'ADMIN';
    
    if (!hasAccess) {
      return <Navigate to="/" replace />;
    }
  }

  return <>{children}</>;
}
