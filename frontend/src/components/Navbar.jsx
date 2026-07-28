import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const signOut = () => {
    logout()
    navigate('/')
  }

  return (
    <header className="navbar">
      <Link className="brand" to="/">
        <span className="brand-mark">CH</span>
        CampusHire
      </Link>
      <nav>
        <Link to="/">Jobs</Link>
        {user ? (
          <>
            <Link to="/dashboard">Dashboard</Link>
            <span className="user-chip">{user.name} · {user.role}</span>
            <button className="btn btn-ghost" onClick={signOut}>Logout</button>
          </>
        ) : (
          <>
            <Link to="/login">Login</Link>
            <Link className="btn btn-primary" to="/register">Create account</Link>
          </>
        )}
      </nav>
    </header>
  )
}
