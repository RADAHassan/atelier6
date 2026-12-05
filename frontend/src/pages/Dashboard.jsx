import { useEffect, useState } from 'react'
import { statsApi } from '../api'

export default function Dashboard() {
  const [stats, setStats] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    statsApi.get().then(setStats).catch((e) => setError(e.message))
  }, [])

  const tiles = stats && [
    ['Utilisateurs', stats.users],
    ['Comptes actifs', stats.enabledUsers],
    ['Comptes desactives', stats.disabledUsers],
    ['Profils', stats.roles],
    ['Droits', stats.permissions],
  ]

  return (
    <>
      <h1>Tableau de bord</h1>
      {error && <div className="alert">{error}</div>}
      <div className="tiles">
        {tiles?.map(([label, value]) => (
          <div className="card tile" key={label}>
            <div className="muted small">{label}</div>
            <div className="tile-value">{value}</div>
          </div>
        ))}
      </div>
    </>
  )
}
