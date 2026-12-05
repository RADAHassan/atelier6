import { useEffect, useState } from 'react'
import { permissionApi } from '../api'
import { useAuth } from '../auth/AuthContext'
import Modal from '../components/Modal'

export default function Permissions() {
  const { can } = useAuth()
  const [perms, setPerms] = useState([])
  const [error, setError] = useState('')
  const [editing, setEditing] = useState(null)

  const load = () => permissionApi.list().then(setPerms).catch((e) => setError(e.message))
  useEffect(() => { load() }, [])

  const save = async (e) => {
    e.preventDefault()
    const { id, name, description } = editing
    try {
      if (id) await permissionApi.update(id, { name, description })
      else await permissionApi.create({ name, description })
      setEditing(null)
      load()
    } catch (err) {
      setEditing({ ...editing, error: err.message })
    }
  }

  const remove = async (p) => {
    if (!confirm(`Supprimer le droit ${p.name} ? Il sera retire de tous les profils.`)) return
    try {
      await permissionApi.remove(p.id)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <>
      <div className="page-head">
        <h1>Droits <span className="badge">Jersey REST</span></h1>
        {can('PERMISSIONS_WRITE') && (
          <button className="btn primary" onClick={() => setEditing({ name: '', description: '' })}>+ Nouveau droit</button>
        )}
      </div>
      {error && <div className="alert">{error}</div>}
      <div className="card table-wrap">
        <table>
          <thead><tr><th>Nom</th><th>Description</th><th></th></tr></thead>
          <tbody>
            {perms.map((p) => (
              <tr key={p.id}>
                <td><code>{p.name}</code></td>
                <td>{p.description}</td>
                <td className="actions">
                  {can('PERMISSIONS_WRITE') && (
                    <>
                      <button className="btn small" onClick={() => setEditing({ id: p.id, name: p.name, description: p.description || '' })}>Modifier</button>
                      <button className="btn small danger" onClick={() => remove(p)}>Supprimer</button>
                    </>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {editing && (
        <Modal title={editing.id ? 'Modifier le droit' : 'Nouveau droit'} onClose={() => setEditing(null)}>
          <form className="form" onSubmit={save}>
            {editing.error && <div className="alert">{editing.error}</div>}
            <label>Nom (ex : REPORTS_READ)
              <input value={editing.name} onChange={(e) => setEditing({ ...editing, name: e.target.value })} required />
            </label>
            <label>Description
              <input value={editing.description} onChange={(e) => setEditing({ ...editing, description: e.target.value })} />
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
