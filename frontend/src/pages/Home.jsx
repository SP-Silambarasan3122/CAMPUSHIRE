import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api/client'
import JobCard from '../components/JobCard'

export default function Home() {
  const [jobs, setJobs] = useState([])
  const [query, setQuery] = useState('')

  useEffect(() => {
    api.get('/public/jobs').then(({ data }) => setJobs(data)).catch(() => setJobs([]))
  }, [])

  const filtered = jobs.filter((job) =>
    `${job.title} ${job.companyName} ${job.location} ${job.requiredSkills}`
      .toLowerCase().includes(query.toLowerCase())
  )

  return (
    <main>
      <section className="hero">
        <div>
          <p className="eyebrow light">Campus placement made simple</p>
          <h1>Connect students, companies and placement teams.</h1>
          <p className="hero-copy">
            Manage placement drives, eligibility, applications and selection
            status in one secure full-stack platform.
          </p>
          <div className="hero-actions">
            <Link className="btn btn-primary btn-large" to="/register">Join CampusHire</Link>
            <Link className="btn btn-light btn-large" to="/login">Open dashboard</Link>
          </div>
        </div>
        <div className="hero-card">
          <div><b>01</b><span>Create academic or company profile</span></div>
          <div><b>02</b><span>Publish and discover placement drives</span></div>
          <div><b>03</b><span>Track every selection stage</span></div>
        </div>
      </section>

      <section className="page">
        <div className="section-heading">
          <div><p className="eyebrow">Open opportunities</p><h2>Latest placement drives</h2></div>
          <input
            className="search"
            placeholder="Search job, company, city or skill"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
        </div>
        <div className="card-grid">
          {filtered.length
            ? filtered.map((job) => <JobCard key={job.id} job={job} />)
            : <div className="empty">No open drives found.</div>}
        </div>
      </section>
    </main>
  )
}
