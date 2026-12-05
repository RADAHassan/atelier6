import { useCallback, useEffect, useState } from 'react'
import { roleApi, userApi } from '../api'
import { useAuth } from '../auth/AuthContext'
import Modal from '../components/Modal'

const empty = { username: '', email: '', password: '', firstName: '', lastName: '', enabled: true, roleIds: [] }

export default function Users() {
  const { user: me, can } = useAuth()
  const [users, setUsers] = useState([])
  const [roles, setRoles] = useState([])
  const [search, setSearch] = useState('')
  const [error, setError] = useState('')
  const [editing, setEditing] = useState(null) // null | { mode, data, error }
  const canReadRoles = can('ROLES_READ')

  const load = useCallback(() => {
    userApi.list(search).then(setUsers).catch((e) => setError(e.message))
  }, [search])

  useEffect(() => {
    const t = setTimeout(load, 250)
    return () => clearTimeout(t)
  }, [load])

  useEffect(() => {
    if (canReadRoles) roleApi.list().then(setRoles).catch(() => {})
  }, [canReadRoles])

  const run = async (fn) => {
    setError('')
    try {
      await fn()
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  const save = async (e) => {
    e.preventDefault()
    const { mode, data } = editing
    try {
      if (mode === 'create') {
        await userApi.create(data)
      } else {
        const { id, username, password, ...rest } = data
        await userApi.update(id, { ...rest, password: password || null })
      }
      setEditing(null)
      load()
    } catch (err) {
      setEditing({ ...editing, error: err.message })
    }
  }

  const set = (k, v) => setEditing({ ...editing, data: { ...editing.data, [k]: v } })
  const toggleRole = (id) => {
    const ids = editing.data.roleIds
    set('roleIds', ids.includes(id) ? ids.filter((x) => x !== id) : [...ids, id])
  }
  const openEdit = (u) => setEditing({
    mode: 'edit',
    data: {
      id: u.id, username: u.username, email: u.email, password: '',
      firstName: u.firstName || '', lastName: u.lastName || '', enabled: u.enabled,
      roleIds: u.roles.map((r) => r.id),
    },
  })

  return (
    <>
      <div className="page-head">
        <h1>Utilisateurs <span className="badge">GraphQL</span></h1>
        {can('USERS_WRITE') && (
          <button className="btn primary" onClick={() => setEditing({ mode: 'create', data: { ...empty } })}>+ Nouvel utilisateur</button>
        )}
      </div>
      {error && <div className="alert">{error}</div>}
      <input className="search" placeholder="Rechercher (nom d'utilisateur ou email)..." value={search}
        onChange={(e) => setSearch(e.target.value)} />
      <div className="card table-wrap">
        <table>
          <thead>
            <tr><th>Utilisateur</th><th>Email</th><th>Profils</th><th>Statut</th><th></th></tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id}>
                <td>
                  <strong>{u.username}</strong>
                  <div className="muted small">{[u.firstName, u.lastName].filter(Boolean).join(' ')}</div>
                </td>
                <td>{u.email}</td>
                <td>{u.roles.map((r) => <span key={r.id} className="chip">{r.name}</span>)}</td>
                <td><span className={`status ${u.enabled ? 'on' : 'off'}`}>{u.enabled ? 'Actif' : 'Desactive'}</span></td>
                <td className="actions">
                  {can('USERS_WRITE') && (
                    <>
                      <button className="btn small" onClick={() => openEdit(u)}>Modifier</button>
                      {u.username !== me.username && (
                        <button className="btn small" onClick={() => run(() => userApi.setEnabled(u.id, !u.enabled))}>
                          {u.enabled ? 'Desactiver' : 'Activer'}
                        </button>
                      )}
                    </>
                  )}
                  {can('USERS_DELETE') && u.username !== me.username && (
                    <button className="btn small danger"
                      onClick={() => confirm(`Supprimer ${u.username} ?`) && run(() => userApi.remove(u.id))}>
                      Supprimer
                    </button>
                  )}
                </td>
              </tr>
            ))}
            {users.length === 0 && <tr><td colSpan={5} className="muted center">Aucun utilisateur</td></tr>}
          </tbody>
        </table>
      </div>

      {editing && (
        <Modal title={editing.mode === 'create' ? 'Nouvel utilisateur' : `Modifier ${editing.data.username}`}
          onClose={() => setEditing(null)}>
          <form onSubmit={save} className="form">
            {editing.error && <div className="alert">{editing.error}</div>}
            {editing.mode === 'create' && (
              <label>Nom d'utilisateur
                <input value={editing.data.username} onChange={(e) => set('username', e.target.value)} required minLength={3} />
              </label>
            )}
            <div className="row">
              <label>Prenom<input value={editing.data.firstName} onChange={(e) => set('firstName', e.target.value)} /></label>
              <label>Nom<input value={editing.data.lastName} onChange={(e) => set('lastName', e.target.value)} /></label>
            </div>
            <label>Email
              <input type="email" value={editing.data.email} onChange={(e) => set('email', e.target.value)} required />
            </label>
            <label>{editing.mode === 'create' ? 'Mot de passe' : 'Nouveau mot de passe (vide = inchange)'}
              <input type="password" value={editing.data.password} onChange={(e) => set('password', e.target.value)}
                required={editing.mode === 'create'} minLength={6} />
            </label>
            {roles.length > 0 && (
              <fieldset>
                <legend>Profils</legend>
                {roles.map((r) => (
                  <label key={r.id} className="check">
                    <input type="checkbox" checked={editing.data.roleIds.includes(r.id)} onChange={() => toggleRole(r.id)} /> {r.name}
                  </label>
                ))}
              </fieldset>
            )}
            <label className="check">
              <input type="checkbox" checked={editing.data.enabled} onChange={(e) => set('enabled', e.target.checked)} /> Compte actif
            </label>
            <div className="modal-foot">
              <button type="button" className="btn" onClick={() => setEditing(null)}>Annuler</button>
              <button className="btn primary">Enregistrer</button>
            </div>
          </form>
        </Modal>
      )}
    </>
  )
}
