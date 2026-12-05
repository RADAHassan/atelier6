import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export default function Layout() {
  const { user, logout, can, hasRole } = useAuth()
  const navigate = useNavigate()
  return (
    <div className="app">
      <aside className="sidebar">
        <div className="brand">Atelier 6</div>
        <nav>
          {hasRole('ADMIN', 'MANAGER') && <NavLink to="/" end>Tableau de bord</NavLink>}
          {can('USERS_READ') && <NavLink to="/users">Utilisateurs</NavLink>}
          {can('ROLES_READ') && <NavLink to="/roles">Profils</NavLink>}
          {can('PERMISSIONS_READ') && <NavLink to="/permissions">Droits</NavLink>}
          <NavLink to="/profile">Mon profil</NavLink>
        </nav>
        <div className="sidebar-foot">
          <div className="who">{user.username}</div>
          <div className="small">{user.roles.map((r) => r.name).join(', ')}</div>
          <button className="btn ghost" onClick={() => { logout(); navigate('/login') }}>Deconnexion</button>
        </div>
      </aside>
      <main className="content"><Outlet /></main>
    </div>
  )
}
