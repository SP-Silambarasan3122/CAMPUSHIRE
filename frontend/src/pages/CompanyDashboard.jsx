import { useEffect, useState } from 'react'
import api from '../api/client'
import StatCard from '../components/StatCard'

const blankJob = {
  title: '', description: '', location: '', employmentType: 'Full-time',
  minCgpa: 0, eligibleDepartments: 'CSE, IT', requiredSkills: '', deadline: ''
}

export default function CompanyDashboard() {
  const [profile, setProfile] = useState({ companyName: '', website: '', description: '' })
  const [job, setJob] = useState(blankJob)
  const [jobs, setJobs] = useState([])
  const [applications, setApplications] = useState([])
  const [selectedJob, setSelectedJob] = useState(null)
  const [stats, setStats] = useState({})
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')

  const load = async () => {
    try {
      const [p, j, s] = await Promise.all([
        api.get('/company/profile'),
        api.get('/company/jobs'),
        api.get('/company/stats')
      ])
      setProfile(p.data)
      setJobs(j.data)
      setStats(s.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load dashboard')
    }
  }

  useEffect(() => { load() }, [])

  const saveProfile = async (e) => {
    e.preventDefault()
    try {
      await api.put('/company/profile', profile)
      setNotice('Company profile updated')
      await load()
    } catch (err) {
      setError(err.response?.data?.message || 'Profile update failed')
    }
  }

  const createJob = async (e) => {
    e.preventDefault()
    setError('')
    try {
      await api.post('/company/jobs', { ...job, minCgpa: Number(job.minCgpa) })
      setJob(blankJob)
      setNotice('Placement drive published')
      await load()
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to create drive')
    }
  }

  const openApplicants = async (item) => {
    try {
      const { data } = await api.get(`/company/jobs/${item.id}/applications`)
      setSelectedJob(item)
      setApplications(data)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load applicants')
    }
  }

  const toggleJob = async (item) => {
    await api.patch(`/company/jobs/${item.id}/status`, {
      status: item.status === 'OPEN' ? 'CLOSED' : 'OPEN'
    })
    await load()
  }

  const updateApplication = async (id, status) => {
    try {
      await api.patch(`/company/applications/${id}/status`, {
        status,
        remarks: status === 'SELECTED' ? 'Congratulations! You are selected.' : ''
      })
      if (selectedJob) await openApplicants(selectedJob)
      await load()
    } catch (err) {
      setError(err.response?.data?.message || 'Status update failed')
    }
  }

  return (
    <main className="dashboard">
      <section className="dashboard-banner">
        <p className="eyebrow light">Recruiter workspace</p>
        <h1>{profile.companyName || 'Company Dashboard'}</h1>
        <p>Create placement drives and manage student applications.</p>
      </section>

      {notice && <div className="alert success">{notice}</div>}
      {error && <div className="alert error">{error}</div>}

      <section className="stats-grid">
        <StatCard label="Total drives" value={stats.totalJobs} />
        <StatCard label="Open drives" value={stats.openJobs} />
        <StatCard label="Applications" value={stats.totalApplications} />
        <StatCard label="Selected" value={stats.selected} />
      </section>

      <section className="two-column">
        <div className="panel">
          <div className="panel-heading"><div><p className="eyebrow">Company</p><h2>Profile</h2></div></div>
          <form className="stack-form" onSubmit={saveProfile}>
            <label>Company name<input required value={profile.companyName || ''}
              onChange={(e) => setProfile({ ...profile, companyName: e.target.value })} /></label>
            <label>Website<input type="url" value={profile.website || ''}
              onChange={(e) => setProfile({ ...profile, website: e.target.value })} /></label>
            <label>Description<textarea value={profile.description || ''}
              onChange={(e) => setProfile({ ...profile, description: e.target.value })} /></label>
            <button className="btn btn-primary">Save company</button>
          </form>
        </div>

        <div className="panel">
          <div className="panel-heading"><div><p className="eyebrow">New opportunity</p><h2>Create drive</h2></div></div>
          <form className="form-grid" onSubmit={createJob}>
            <label>Job title<input required value={job.title}
              onChange={(e) => setJob({ ...job, title: e.target.value })} /></label>
            <label>Location<input required value={job.location}
              onChange={(e) => setJob({ ...job, location: e.target.value })} /></label>
            <label>Employment type<select value={job.employmentType}
              onChange={(e) => setJob({ ...job, employmentType: e.target.value })}>
              <option>Full-time</option><option>Internship</option><option>Contract</option>
            </select></label>
            <label>Minimum CGPA<input type="number" min="0" max="10" step="0.1" required value={job.minCgpa}
              onChange={(e) => setJob({ ...job, minCgpa: e.target.value })} /></label>
            <label>Eligible departments<input value={job.eligibleDepartments}
              onChange={(e) => setJob({ ...job, eligibleDepartments: e.target.value })} /></label>
            <label>Deadline<input type="date" required value={job.deadline}
              onChange={(e) => setJob({ ...job, deadline: e.target.value })} /></label>
            <label className="full">Required skills<input value={job.requiredSkills}
              onChange={(e) => setJob({ ...job, requiredSkills: e.target.value })} /></label>
            <label className="full">Description<textarea required value={job.description}
              onChange={(e) => setJob({ ...job, description: e.target.value })} /></label>
            <div className="full"><button className="btn btn-primary">Publish drive</button></div>
          </form>
        </div>
      </section>

      <section className="panel">
        <div className="panel-heading"><div><p className="eyebrow">Manage</p><h2>Placement drives</h2></div></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Role</th><th>Location</th><th>Deadline</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>
              {jobs.map((item) => (
                <tr key={item.id}>
                  <td>{item.title}</td><td>{item.location}</td>
                  <td>{new Date(`${item.deadline}T00:00:00`).toLocaleDateString()}</td>
                  <td><span className={`status status-${item.status.toLowerCase()}`}>{item.status}</span></td>
                  <td className="actions">
                    <button className="btn btn-small" onClick={() => openApplicants(item)}>Applicants</button>
                    <button className="btn btn-small btn-ghost" onClick={() => toggleJob(item)}>
                      {item.status === 'OPEN' ? 'Close' : 'Reopen'}
                    </button>
                  </td>
                </tr>
              ))}
              {!jobs.length && <tr><td colSpan="5">No drives created.</td></tr>}
            </tbody>
          </table>
        </div>
      </section>

      {selectedJob && (
        <section className="panel">
          <div className="panel-heading">
            <div><p className="eyebrow">Applicants</p><h2>{selectedJob.title}</h2></div>
            <span className="muted">{applications.length} applications</span>
          </div>
          <div className="table-wrap">
            <table>
              <thead><tr><th>Student</th><th>Register No.</th><th>Department</th><th>CGPA</th><th>Status</th><th>Update</th></tr></thead>
              <tbody>
                {applications.map((a) => (
                  <tr key={a.id}>
                    <td><b>{a.studentName}</b><small>{a.studentEmail}</small></td>
                    <td>{a.registerNumber || '—'}</td><td>{a.department || '—'}</td><td>{a.cgpa ?? '—'}</td>
                    <td><span className={`status status-${a.status.toLowerCase()}`}>{a.status}</span></td>
                    <td><select value={a.status} onChange={(e) => updateApplication(a.id, e.target.value)}>
                      <option>APPLIED</option><option>SHORTLISTED</option><option>INTERVIEW</option>
                      <option>SELECTED</option><option>REJECTED</option>
                    </select></td>
                  </tr>
                ))}
                {!applications.length && <tr><td colSpan="6">No applications for this drive.</td></tr>}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </main>
  )
}
