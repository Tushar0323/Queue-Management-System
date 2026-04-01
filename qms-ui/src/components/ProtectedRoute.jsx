import { Navigate, useLocation } from 'react-router-dom'

export default function ProtectedRoute({ auth, allowedRoles = [], children }) {
  const location = useLocation()

  if (!auth?.accessToken) {
    return <Navigate to="/login" state={{ from: location.pathname }} replace />
  }

  if (allowedRoles.length > 0 && !allowedRoles.includes(auth.role)) {
    return <Navigate to="/dashboard" replace />
  }

  return children
}
