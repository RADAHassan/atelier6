import { useEffect, useState } from 'react'
import { permissionApi, roleApi } from '../api'
import { useAuth } from '../auth/AuthContext'
import Modal from '../components/Modal'

export default function Roles() {
  const { can, refresh } = useAuth()
  const [roles, setRoles] = useState([])
  const [perms, setPerms] = useState([])
  const [error, setError] = useState('')
  const [editing, setEditing] = useState(null)
  const canReadPerms = can('PERMISSIONS_READ')

  const load = () => roleApi.list().then(setRoles).catch((e) => setError(e.message))

  useEffect(() => {
    load()
    if (canReadPerms) permissionApi.list().then(setPerms).catch(() => {})
  }, [canReadPerms])

  const save = async (e) => {
    e.preventDefault()
    const { id, name, description, permissionIds } = editing
    try {
      const body = { name, description, permissionIds }
      if (id) await roleApi.update(id, body)
      else await roleApi.create(body)
      setEditing(null)
      load()
      refresh() // les droits de l'utilisateur connecte ont pu changer
    } catch (err) {
      setEditing({ ...editing, error: err.message })
    }
  }

  const remove = async (r) => {
    if (!confirm(`Supprimer le profil ${r.name} ?`)) return
    setError('')
    try {
      await roleApi.remove(r.id)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  const toggle = (pid) => {
    const ids = editing.permissionIds
    setEditing({ ...editing, permissionIds: ids.includes(pid) ? ids.filter((x) => x !== pid) : [...ids, pid] })
  }

  return (
    <>
      <div className="page-head">
        <h1>Profils <span className="badge">Jersey REST</span></h1>
        {can('ROLES_WRITE') && (
          <button className="btn primary" onClick={() => setEditing({ name: '', description: '', permissionIds: [] })}>+ Nouveau profil</button>
        )}
      </div>
      {error && <div className="alert">{error}</div>}
      <div className="grid">
        {roles.map((r) => (
          <div className="card" key={r.id}>
            <div className="page-head">
              <h3>{r.name}</h3>
              {can('ROLES_WRITE') && (
                <div className="actions">
                  <button className="btn small" onClick={() => setEditing({
                    id: r.id, name: r.name, description: r.description || '', permissionIds: r.permissions.map((p) => p.id),
                  })}>Modifier</button>
                  <button className="btn small danger" onClick={() => remove(r)}>Supprimer</button>
                </div>
              )}
            </div>
            <p className="muted">{r.description}</p>
            <div>
              {r.permissions.map((p) => <span className="chip" key={p.id} title={p.description}>{p.name}</span>)}
              {r.permissions.length === 0 && <span className="muted small">Aucun droit</span>}
            </div>
          </div>
        ))}
      </div>

      {editing && (
        <Modal title={editing.id ? 'Modifier le profil' : 'Nouveau profil'} onClose={() => setEditing(null)}>
          <form className="form" onSubmit={save}>
            {editing.error && <div className="alert">{editing.error}</div>}
            <label>Nom<input value={editing.name} onChange={(e) => setEditing({ ...editing, name: e.target.value })} required /></label>
            <label>Description
              <input value={editing.description} onChange={(e) => setEditing({ ...editing, description: e.target.value })} />
            </label>
            <fieldset>
              <legend>Droits</legend>
              {perms.map((p) => (
                <label key={p.id} className="check">
                  <input type="checkbox" checked={editing.permissionIds.includes(p.id)} onChange={() => toggle(p.id)} />
                  {p.name} <span className="muted small">{p.description}</span>
                </label>
              ))}
            </fieldset>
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
