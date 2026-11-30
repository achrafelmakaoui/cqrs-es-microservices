import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api, auth } from '../api'

export default function Login() {
  const [username, setUsername] = useState('admin')
  const [password, setPassword] = useState('admin123')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  async function submit(e) {
    e.preventDefault()
    setLoading(true); setError('')
    try {
      auth.save(await api.login(username, password))
      navigate('/')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-page">
      <form className="card login" onSubmit={submit}>
        <span className="logo big">◆</span>
        <h1>Connexion</h1>
        <p className="muted">Authentification JWT via auth-service · Spring Cloud Gateway</p>
        <label>Utilisateur<input value={username} onChange={e => setUsername(e.target.value)} /></label>
        <label>Mot de passe<input type="password" value={password} onChange={e => setPassword(e.target.value)} /></label>
        {error && <div className="alert">{error}</div>}
        <button disabled={loading}>{loading ? 'Connexion…' : 'Se connecter'}</button>
        <p className="muted small">Comptes de démo : admin / admin123 (ADMIN) · user / user123 (USER)</p>
      </form>
    </div>
  )
}
