import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export default function Register() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ username: '', email: '', password: '', firstName: '', lastName: '' })
  const [error, setError] = useState('')
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      await register(form)
      navigate('/profile')
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div className="auth-page">
      <form className="card auth-card" onSubmit={submit}>
        <h1>Inscription</h1>
        {error && <div className="alert">{error}</div>}
        <div className="row">
          <label>Prenom<input value={form.firstName} onChange={set('firstName')} /></label>
          <label>Nom<input value={form.lastName} onChange={set('lastName')} /></label>
        </div>
        <label>Nom d'utilisateur<input value={form.username} onChange={set('username')} required minLength={3} /></label>
        <label>Email<input type="email" value={form.email} onChange={set('email')} required /></label>
        <label>Mot de passe<input type="password" value={form.password} onChange={set('password')} required minLength={6} /></label>
        <button className="btn primary">Creer mon compte</button>
        <p className="small">Deja inscrit ? <Link to="/login">Se connecter</Link></p>
      </form>
    </div>
  )
}
