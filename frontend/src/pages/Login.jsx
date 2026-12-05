import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export default function Login() {
  const { user, login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ username: '', password: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  if (user) return <Navigate to="/" replace />

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    setBusy(true)
    try {
      await login(form.username, form.password)
      navigate('/')
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="auth-page">
      <form className="card auth-card" onSubmit={submit}>
        <h1>Connexion</h1>
        <p className="muted">Gestion des profils et des droits</p>
        {error && <div className="alert">{error}</div>}
        <label>Nom d'utilisateur ou email
          <input value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} required autoFocus />
        </label>
        <label>Mot de passe
          <input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required />
        </label>
        <button className="btn primary" disabled={busy}>{busy ? 'Connexion...' : 'Se connecter'}</button>
        <p className="small">Pas de compte ? <Link to="/register">Creer un compte</Link></p>
        <p className="small muted">Demo : admin / admin123 &middot; manager / manager123 &middot; user / user123</p>
      </form>
    </div>
  )
}
