import { Navigate, useLocation } from 'react-router'

export default function RequireAdmin({ children }) {
  const location = useLocation()
  const role = localStorage.getItem('role')

  if (role !== 'ADMIN') return <Navigate to="/" replace state={{ from: location }} />
  return children
}
