export default function JobCard({ job, onApply, studentView = false }) {
  return (
    <article className="job-card">
      <div className="row-between">
        <div>
          <p className="eyebrow">{job.companyName}</p>
          <h3>{job.title}</h3>
        </div>
        <span className={`status status-${job.status.toLowerCase()}`}>{job.status}</span>
      </div>
      <p className="muted">{job.description}</p>
      <div className="tags">
        <span>{job.location}</span>
        <span>{job.employmentType}</span>
        <span>Min CGPA {job.minCgpa}</span>
      </div>
      <div className="job-details">
        <p><b>Departments:</b> {job.eligibleDepartments || 'All'}</p>
        <p><b>Skills:</b> {job.requiredSkills || 'Not specified'}</p>
        <p><b>Deadline:</b> {new Date(`${job.deadline}T00:00:00`).toLocaleDateString()}</p>
      </div>
      {studentView && (
        <button
          className="btn btn-primary"
          disabled={job.applied || !job.eligible}
          onClick={() => onApply(job.id)}
        >
          {job.applied ? 'Already applied' : job.eligible ? 'Apply now' : 'Not eligible'}
        </button>
      )}
    </article>
  )
}
