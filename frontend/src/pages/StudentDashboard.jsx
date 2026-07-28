import { useEffect, useState } from 'react'
import api from '../api/client'
import JobCard from '../components/JobCard'
import StatCard from '../components/StatCard'

const blank = {
  registerNumber: '', department: '', cgpa: '',
  graduationYear: '', skills: '', phone: '', resumeUrl: ''
}

export default function StudentDashboard() {
  const [profile, setProfile] = useState(blank)
  const [jobs, setJobs] = useState([])
  const [applications, setApplications] = useState([])
  const [stats, setStats] = useState({})
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')

  const load = async () => {
    try {
      const [p, j, a, s] = await Promise.all([
        api.get('/student/profile'),
        api.get('/student/jobs'),
        api.get('/student/applications'),
        api.get('/student/stats')
      ])
      setProfile({
        ...blank, ...p.data,
        cgpa: p.data.cgpa ?? '',
        graduationYear: p.data.graduationYear ?? ''
      })
      setJobs(j.data)
      setApplications(a.data)
      setStats(s.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load dashboard')
    }
  }

  useEffect(() => { load() }, [])

  const saveProfile = async (e) => {
    e.preventDefault()
    setError('')
    try {
      await api.put('/student/profile', {
        ...profile,
        cgpa: profile.cgpa === '' ? null : Number(profile.cgpa),
        graduationYear: profile.graduationYear === ''
          ? null : Number(profile.graduationYear)
      })
      setNotice('Profile updated successfully')
      await load()
    } catch (err) {
      setError(err.response?.data?.message || 'Profile update failed')
    }
  }

  const apply = async (jobId) => {
    setError('')
    try {
      await api.post(`/student/jobs/${jobId}/apply`)
      setNotice('Application submitted successfully')
      await load()
    } catch (err) {
      setError(err.response?.data?.message || 'Application failed')
    }
  }

  return (
    <main className="dashboard">
      <section className="dashboard-banner">
        <p className="eyebrow light">Student workspace</p>
        <h1>Hello, {profile.name || 'Student'}</h1>
        <p>Complete your profile, check eligibility and track applications.</p>
      </section>

      {notice && <div className="alert success">{notice}</div>}
      {error && <div className="alert error">{error}</div>}

      <section className="stats-grid">
        <StatCard label="Applications" value={stats.totalApplications} />
        <StatCard label="Shortlisted" value={stats.shortlisted} />
        <StatCard label="Interviews" value={stats.interviews} />
        <StatCard label="Selected" value={stats.selected} />
      </section>

      <section className="panel">
        <div className="panel-heading">
          <div><p className="eyebrow">Profile</p><h2>Eligibility information</h2></div>
        </div>
        <form className="form-grid" onSubmit={saveProfile}>
          <label>Register number<input value={profile.registerNumber || ''}
            onChange={(e) => setProfile({ ...profile, registerNumber: e.target.value })} /></label>
          <label>Department<input placeholder="CSE" value={profile.department || ''}
            onChange={(e) => setProfile({ ...profile, department: e.target.value })} /></label>
          <label>CGPA<input type="number" min="0" max="10" step="0.01" value={profile.cgpa}
            onChange={(e) => setProfile({ ...profile, cgpa: e.target.value })} /></label>
          <label>Graduation year<input type="number" value={profile.graduationYear}
            onChange={(e) => setProfile({ ...profile, graduationYear: e.target.value })} /></label>
          <label>Phone<input value={profile.phone || ''}
            onChange={(e) => setProfile({ ...profile, phone: e.target.value })} /></label>
          <label>Resume URL<input type="url" value={profile.resumeUrl || ''}
            onChange={(e) => setProfile({ ...profile, resumeUrl: e.target.value })} /></label>
          <label className="full">Skills<textarea value={profile.skills || ''}
            placeholder="Java, React, SQL, Spring Boot"
            onChange={(e) => setProfile({ ...profile, skills: e.target.value })} /></label>
          <div className="full"><button className="btn btn-primary">Save profile</button></div>
        </form>
      </section>

      <section className="panel">
        <div className="panel-heading">
          <div><p className="eyebrow">Placement drives</p><h2>Open opportunities</h2></div>
          <span className="muted">Apply is enabled when CGPA and department match.</span>
        </div>
        <div className="card-grid">
          {jobs.length
            ? jobs.map((job) => <JobCard key={job.id} job={job} onApply={apply} studentView />)
            : <div className="empty">No open drives available.</div>}
        </div>
      </section>

      <section className="panel">
        <div className="panel-heading">
          <div><p className="eyebrow">Progress</p><h2>My applications</h2></div>
        </div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Role</th><th>Company</th><th>Status</th><th>Remarks</th><th>Applied</th></tr></thead>
            <tbody>
              {applications.map((a) => (
                <tr key={a.id}>
                  <td>{a.jobTitle}</td><td>{a.companyName}</td>
                  <td><span className={`status status-${a.status.toLowerCase()}`}>{a.status}</span></td>
                  <td>{a.remarks || '—'}</td>
                  <td>{new Date(a.appliedAt).toLocaleDateString()}</td>
                </tr>
              ))}
              {!applications.length && <tr><td colSpan="5">No applications yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </section>
    </main>
  )
}
