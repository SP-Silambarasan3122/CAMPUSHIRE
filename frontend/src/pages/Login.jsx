import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const routeFor = (role) =>
  role === 'STUDENT' ? '/student' : role === 'COMPANY' ? '/company' : '/admin'

export default function Login() {
  const { user, login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  if (user) return <Navigate to={routeFor(user.role)} replace />

  const submit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setError('')
    try {
      const data = await login(form)
      navigate(routeFor(data.role))
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="auth-page">
      <form className="auth-card" onSubmit={submit}>
        <p className="eyebrow">Welcome back</p>
        <h1>Login to CampusHire</h1>
        {error && <div className="alert error">{error}</div>}
        <label>Email<input type="email" required value={form.email}
          onChange={(e) => setForm({ ...form, email: e.target.value })} /></label>
        <label>Password<input type="password" required value={form.password}
          onChange={(e) => setForm({ ...form, password: e.target.value })} /></label>
        <button className="btn btn-primary btn-large" disabled={loading}>
          {loading ? 'Signing in...' : 'Login'}
        </button>
        <p className="center muted">New user? <Link to="/register">Create account</Link></p>
        <div className="demo">
          <b>Demo accounts</b>
          <span>student@campushire.com / Student@123</span>
          <span>hr@techwave.com / Company@123</span>
          <span>admin@campushire.com / Admin@123</span>
        </div>
      </form>
    </main>
  )
}
