// Client HTTP : REST (Jersey, /api/**) et GraphQL (/graphql). Le jeton JWT est envoye
// dans l'en-tete Authorization ; aucune session/cookie n'est utilisee (API stateless).
export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080'

const TOKEN_KEY = 'atelier6_token'
export const tokenStore = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (t) => localStorage.setItem(TOKEN_KEY, t),
  clear: () => localStorage.removeItem(TOKEN_KEY),
}

let onUnauthorized = () => {}
export const setUnauthorizedHandler = (fn) => { onUnauthorized = fn }

function headers() {
  const h = { 'Content-Type': 'application/json', Accept: 'application/json' }
  const t = tokenStore.get()
  if (t) h.Authorization = `Bearer ${t}`
  return h
}

export async function rest(path, { method = 'GET', body } = {}) {
  const res = await fetch(`${API_URL}/api${path}`, {
    method,
    headers: headers(),
    body: body === undefined ? undefined : JSON.stringify(body),
  })
  if (res.status === 401 && !path.startsWith('/auth/login')) onUnauthorized()
  if (res.status === 204) return null
  const data = await res.json().catch(() => null)
  if (!res.ok) throw new Error(data?.message || `Erreur ${res.status}`)
  return data
}

export async function graphql(query, variables = {}) {
  const res = await fetch(`${API_URL}/graphql`, {
    method: 'POST',
    headers: headers(),
    body: JSON.stringify({ query, variables }),
  })
  if (res.status === 401) onUnauthorized()
  const data = await res.json().catch(() => null)
  if (!data) throw new Error(`Erreur ${res.status}`)
  if (data.errors?.length) {
    const e = data.errors[0]
    const type = e.extensions?.classification
    if (type === 'FORBIDDEN') throw new Error("Vous n'avez pas les droits pour cette operation")
    if (type === 'UNAUTHORIZED') { onUnauthorized(); throw new Error('Session expiree') }
    throw new Error(e.message)
  }
  return data.data
}

// ---------- Requetes GraphQL (gestion des utilisateurs) ----------
const USER_FIELDS = 'id username email firstName lastName enabled createdAt permissions roles { id name }'

export const userApi = {
  list: (search) =>
    graphql(`query($s: String) { users(search: $s) { ${USER_FIELDS} } }`, { s: search || null }).then((d) => d.users),
  create: (input) =>
    graphql(`mutation($i: CreateUserInput!) { createUser(input: $i) { ${USER_FIELDS} } }`, { i: input }).then((d) => d.createUser),
  update: (id, input) =>
    graphql(`mutation($id: ID!, $i: UpdateUserInput!) { updateUser(id: $id, input: $i) { ${USER_FIELDS} } }`, { id, i: input })
      .then((d) => d.updateUser),
  setEnabled: (id, enabled) =>
    graphql('mutation($id: ID!, $e: Boolean!) { setUserEnabled(id: $id, enabled: $e) { id enabled } }', { id, e: enabled }),
  remove: (id) => graphql('mutation($id: ID!) { deleteUser(id: $id) }', { id }),
  changePassword: (oldPassword, newPassword) =>
    graphql('mutation($o: String!, $n: String!) { changePassword(oldPassword: $o, newPassword: $n) }', { o: oldPassword, n: newPassword }),
}

// ---------- Web services Jersey ----------
export const authApi = {
  login: (username, password) => rest('/auth/login', { method: 'POST', body: { username, password } }),
  register: (data) => rest('/auth/register', { method: 'POST', body: data }),
  me: () => rest('/auth/me'),
}

export const roleApi = {
  list: () => rest('/roles'),
  create: (data) => rest('/roles', { method: 'POST', body: data }),
  update: (id, data) => rest(`/roles/${id}`, { method: 'PUT', body: data }),
  remove: (id) => rest(`/roles/${id}`, { method: 'DELETE' }),
}

export const permissionApi = {
  list: () => rest('/permissions'),
  create: (data) => rest('/permissions', { method: 'POST', body: data }),
  update: (id, data) => rest(`/permissions/${id}`, { method: 'PUT', body: data }),
  remove: (id) => rest(`/permissions/${id}`, { method: 'DELETE' }),
}

export const statsApi = { get: () => rest('/stats') }
