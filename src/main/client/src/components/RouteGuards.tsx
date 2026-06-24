import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { currentRole } from '../api/auth';

export function RequireAuth({ children }: { children: React.ReactNode }) {
  const token = localStorage.getItem('yaatraa_token');
  const location = useLocation();
  if (!token) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }
  return <>{children}</>;
}

const ROLE_HOME: Record<string, string> = {
  TRAVELLER: '/traveller',
  PROVIDER: '/provider',
  ADMIN: '/admin'
};

export function RequireRole({ role, children }: { role: string; children: React.ReactNode }) {
  const userRole = currentRole();
  if (!userRole) {
    return <Navigate to="/login" replace />;
  }
  if (userRole !== role) {
    return <Navigate to={ROLE_HOME[userRole] || '/login'} replace />;
  }
  return <>{children}</>;
}

export function AuthLayout() {
  return (
    <RequireAuth>
      <Outlet />
    </RequireAuth>
  );
}
