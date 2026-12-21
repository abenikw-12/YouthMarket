import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function RoleBasedRoute({ allowedRoles, children }) {
  const { user } = useAuth();

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  const hasAccess = user.roles?.some((r) => allowedRoles.includes(r));
  if (!hasAccess) {
    return <Navigate to="/" replace />;
  }

  return children;
}
