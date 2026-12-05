import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider, useAuth } from './auth/AuthContext'
import ProtectedRoute from './auth/ProtectedRoute'
import Layout from './components/Layout'
import Dashboard from './pages/Dashboard'
import Login from './pages/Login'
import Permissions from './pages/Permissions'
import Profile from './pages/Profile'
import Register from './pages/Register'
import Roles from './pages/Roles'
import Users from './pages/Users'

function Home() {
  const { hasRole } = useAuth()
  return hasRole('ADMIN', 'MANAGER') ? <Dashboard /> : <Navigate to="/profile" replace />
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route element={<ProtectedRoute><Layout /></ProtectedRoute>}>
            <Route index element={<Home />} />
            <Route path="users" element={<ProtectedRoute permission="USERS_READ"><Users /></ProtectedRoute>} />
            <Route path="roles" element={<ProtectedRoute permission="ROLES_READ"><Roles /></ProtectedRoute>} />
            <Route path="permissions" element={<ProtectedRoute permission="PERMISSIONS_READ"><Permissions /></ProtectedRoute>} />
            <Route path="profile" element={<Profile />} />
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}
