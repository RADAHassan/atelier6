import { Navigate } from 'react-router-dom'
import { useAuth } from './AuthContext'

export default function ProtectedRoute({ children, permission, roles }) {
  const { user, loading, can, hasRole } = useAuth()
  if (loading) return <div className="center muted">Chargement...</div>
  if (!user) return <Navigate to="/login" replace />
  if ((permission && !can(permission)) || (roles && !hasRole(...roles))) {
    return (
      <div className="card">
        <h2>Acces refuse</h2>
        <p className="muted">Vous n'avez pas le droit d'acceder a cette page.</p>
      </div>
    )
  }
  return children
}
