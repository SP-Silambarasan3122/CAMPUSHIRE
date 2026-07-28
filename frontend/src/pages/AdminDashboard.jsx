import { useEffect, useState } from 'react'
import api from '../api/client'
import StatCard from '../components/StatCard'

export default function AdminDashboard() {
  const [stats, setStats] = useState({})
  const [users, setUsers] = useState([])
  const [jobs, setJobs] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([
      api.get('/admin/stats'),
      api.get('/admin/users'),
      api.get('/admin/jobs')
    ])
      .then(([s, u, j]) => {
        setStats(s.data)
        setUsers(u.data)
        setJobs(j.data)
      })
      .catch((err) =>
        setError(err.response?.data?.message || 'Unable to load admin dashboard')
      )
  }, [])

  return (
    <main className="dashboard">
      <section className="dashboard-banner">
        <p className="eyebrow light">Administration</p>
        <h1>CampusHire control centre</h1>
        <p>Review platform users, placement drives and selection performance.</p>
      </section>

      {error && <div className="alert error">{error}</div>}

      <section className="stats-grid">
        <StatCard label="Students" value={stats.students} />
        <StatCard label="Companies" value={stats.companies} />
        <StatCard label="Open jobs" value={stats.openJobs} />
        <StatCard label="Selections" value={stats.selectedStudents} />
      </section>

      <section className="panel">
        <div className="panel-heading">
          <div><p className="eyebrow">Accounts</p><h2>Registered users</h2></div>
          <span className="muted">{stats.totalUsers || 0} total users</span>
        </div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Joined</th></tr></thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td>{u.name}</td><td>{u.email}</td>
                  <td><span className="status">{u.role}</span></td>
                  <td>{new Date(u.createdAt).toLocaleDateString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      <section className="panel">
        <div className="panel-heading">
          <div><p className="eyebrow">Opportunities</p><h2>All placement drives</h2></div>
          <span className="muted">{stats.totalJobs || 0} total drives</span>
        </div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Company</th><th>Role</th><th>Location</th><th>Min CGPA</th><th>Status</th></tr></thead>
            <tbody>
              {jobs.map((job) => (
                <tr key={job.id}>
                  <td>{job.companyName}</td><td>{job.title}</td><td>{job.location}</td>
                  <td>{job.minCgpa}</td>
                  <td><span className={`status status-${job.status.toLowerCase()}`}>{job.status}</span></td>
                </tr>
              ))}
              {!jobs.length && <tr><td colSpan="5">No job drives.</td></tr>}
            </tbody>
          </table>
        </div>
      </section>
    </main>
  )
}
