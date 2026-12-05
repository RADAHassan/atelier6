import { useState } from 'react'
import { userApi } from '../api'
import { useAuth } from '../auth/AuthContext'

export default function Profile() {
  const { user } = useAuth()
  const [pw, setPw] = useState({ old: '', next: '', confirm: '' })
  const [msg, setMsg] = useState(null)

  const submit = async (e) => {
    e.preventDefault()
    if (pw.next !== pw.confirm) {
      setMsg({ error: true, text: 'Les mots de passe ne correspondent pas' })
      return
    }
    try {
      await userApi.changePassword(pw.old, pw.next)
      setMsg({ text: 'Mot de passe modifie' })
      setPw({ old: '', next: '', confirm: '' })
    } catch (err) {
      setMsg({ error: true, text: err.message })
    }
  }

  return (
    <>
      <h1>Mon profil</h1>
      <div className="grid">
        <div className="card">
          <h3>{[user.firstName, user.lastName].filter(Boolean).join(' ') || user.username}</h3>
          <dl>
            <dt>Nom d'utilisateur</dt><dd>{user.username}</dd>
            <dt>Email</dt><dd>{user.email}</dd>
            <dt>Profils</dt><dd>{user.roles.map((r) => <span className="chip" key={r.id}>{r.name}</span>)}</dd>
            <dt>Droits</dt><dd>{user.permissions.map((p) => <span className="chip light" key={p}>{p}</span>)}</dd>
          </dl>
        </div>
        <form className="card form" onSubmit={submit}>
          <h3>Changer mon mot de passe</h3>
          {msg && <div className={msg.error ? 'alert' : 'alert ok'}>{msg.text}</div>}
          <label>Ancien mot de passe
            <input type="password" value={pw.old} onChange={(e) => setPw({ ...pw, old: e.target.value })} required />
          </label>
          <label>Nouveau mot de passe
            <input type="password" value={pw.next} onChange={(e) => setPw({ ...pw, next: e.target.value })} required minLength={6} />
          </label>
          <label>Confirmation
            <input type="password" value={pw.confirm} onChange={(e) => setPw({ ...pw, confirm: e.target.value })} required minLength={6} />
          </label>
          <button className="btn primary">Enregistrer</button>
        </form>
      </div>
    </>
  )
}
