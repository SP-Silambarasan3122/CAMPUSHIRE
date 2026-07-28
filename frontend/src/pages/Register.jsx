import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Register() {
  const { user, register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({
    name: '', email: '', password: '', role: 'STUDENT'
  })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  if (user) return <Navigate to="/dashboard" replace />

  const submit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setError('')
    try {
      const data = await register(form)
      navigate(data.role === 'COMPANY' ? '/company' : '/student')
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="auth-page">
      <form className="auth-card" onSubmit={submit}>
        <p className="eyebrow">Start your journey</p>
        <h1>Create account</h1>
        {error && <div className="alert error">{error}</div>}
        <label>Full name / Contact name<input required value={form.name}
          onChange={(e) => setForm({ ...form, name: e.target.value })} /></label>
        <label>Email<input type="email" required value={form.email}
          onChange={(e) => setForm({ ...form, email: e.target.value })} /></label>
        <label>Password<input type="password" minLength="6" required value={form.password}
          onChange={(e) => setForm({ ...form, password: e.target.value })} /></label>
        <label>Account type<select value={form.role}
          onChange={(e) => setForm({ ...form, role: e.target.value })}>
          <option value="STUDENT">Student</option>
          <option value="COMPANY">Company / Recruiter</option>
        </select></label>
        <button className="btn btn-primary btn-large" disabled={loading}>
          {loading ? 'Creating...' : 'Create account'}
        </button>
        <p className="center muted">Already registered? <Link to="/login">Login</Link></p>
      </form>
    </main>
  )
}
