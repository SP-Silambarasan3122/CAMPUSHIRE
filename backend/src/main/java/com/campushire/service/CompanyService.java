package com.campushire.service;

import com.campushire.dto.AdminDtos.CompanyStats;
import com.campushire.dto.JobDtos.*;
import com.campushire.dto.ProfileDtos.*;
import com.campushire.model.*;
import com.campushire.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CompanyService {
    private final CurrentUserService currentUsers;
    private final CompanyProfileRepository companies;
    private final JobDriveRepository jobs;
    private final JobApplicationRepository applications;
    private final JobViewMapper mapper;

    public CompanyService(CurrentUserService currentUsers,
                          CompanyProfileRepository companies,
                          JobDriveRepository jobs,
                          JobApplicationRepository applications,
                          JobViewMapper mapper) {
        this.currentUsers = currentUsers;
        this.companies = companies;
        this.jobs = jobs;
        this.applications = applications;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public CompanyProfileResponse getProfile() {
        return profileResponse(requireProfile());
    }

    @Transactional
    public CompanyProfileResponse updateProfile(CompanyProfileRequest request) {
        CompanyProfile p = requireProfile();
        p.setCompanyName(request.companyName().trim());
        p.setWebsite(clean(request.website()));
        p.setDescription(clean(request.description()));
        return profileResponse(companies.save(p));
    }

    @Transactional
    public JobDriveResponse createJob(JobDriveRequest request) {
        JobDrive job = new JobDrive();
        applyRequest(job, request);
        job.setCompany(requireProfile());
        job.setStatus(JobStatus.OPEN);
        return mapper.job(jobs.save(job), false, false);
    }

    @Transactional(readOnly = true)
    public List<JobDriveResponse> getJobs() {
        Long companyId = requireProfile().getId();
        return jobs.findByCompany_IdOrderByCreatedAtDesc(companyId)
            .stream().map(job -> mapper.job(job, false, false)).toList();
    }

    @Transactional
    public JobDriveResponse updateJob(Long id, JobDriveRequest request) {
        JobDrive job = requireOwnedJob(id);
        applyRequest(job, request);
        return mapper.job(jobs.save(job), false, false);
    }

    @Transactional
    public JobDriveResponse updateStatus(Long id, JobStatusRequest request) {
        JobDrive job = requireOwnedJob(id);
        job.setStatus(request.status());
        return mapper.job(jobs.save(job), false, false);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplications(Long jobId) {
        requireOwnedJob(jobId);
        return applications.findByJobDrive_IdOrderByAppliedAtDesc(jobId)
            .stream().map(mapper::application).toList();
    }

    @Transactional
    public ApplicationResponse updateApplication(Long id, ApplicationStatusRequest request) {
        JobApplication app = applications.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        Long currentCompanyId = requireProfile().getId();
        if (!app.getJobDrive().getCompany().getId().equals(currentCompanyId)) {
            throw new IllegalArgumentException("You cannot update this application");
        }
        app.setStatus(request.status());
        app.setRemarks(clean(request.remarks()));
        return mapper.application(applications.save(app));
    }

    @Transactional(readOnly = true)
    public CompanyStats getStats() {
        Long id = requireProfile().getId();
        return new CompanyStats(
            jobs.countByCompany_Id(id),
            jobs.countByCompany_IdAndStatus(id, JobStatus.OPEN),
            applications.countByJobDrive_Company_Id(id),
            applications.countByJobDrive_Company_IdAndStatus(id, ApplicationStatus.SHORTLISTED),
            applications.countByJobDrive_Company_IdAndStatus(id, ApplicationStatus.SELECTED)
        );
    }

    private CompanyProfile requireProfile() {
        User user = currentUsers.requireCurrentUser();
        return companies.findByUser_Id(user.getId())
            .orElseThrow(() -> new IllegalStateException("Company profile not found"));
    }

    private JobDrive requireOwnedJob(Long id) {
        CompanyProfile company = requireProfile();
        JobDrive job = jobs.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Job drive not found"));
        if (!job.getCompany().getId().equals(company.getId())) {
            throw new IllegalArgumentException("You cannot manage this job drive");
        }
        return job;
    }

    private void applyRequest(JobDrive job, JobDriveRequest r) {
        job.setTitle(r.title().trim());
        job.setDescription(r.description().trim());
        job.setLocation(r.location().trim());
        job.setEmploymentType(r.employmentType().trim());
        job.setMinCgpa(r.minCgpa());
        job.setEligibleDepartments(clean(r.eligibleDepartments()));
        job.setRequiredSkills(clean(r.requiredSkills()));
        job.setDeadline(r.deadline());
    }

    private CompanyProfileResponse profileResponse(CompanyProfile p) {
        return new CompanyProfileResponse(
            p.getId(), p.getUser().getName(), p.getUser().getEmail(),
            p.getCompanyName(), p.getWebsite(), p.getDescription()
        );
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
