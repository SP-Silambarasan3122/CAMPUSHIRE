package com.campushire.service;

import com.campushire.dto.AdminDtos.StudentStats;
import com.campushire.dto.JobDtos.*;
import com.campushire.dto.ProfileDtos.*;
import com.campushire.model.*;
import com.campushire.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;

@Service
public class StudentService {
    private final CurrentUserService currentUsers;
    private final StudentProfileRepository students;
    private final JobDriveRepository jobs;
    private final JobApplicationRepository applications;
    private final JobViewMapper mapper;

    public StudentService(CurrentUserService currentUsers,
                          StudentProfileRepository students,
                          JobDriveRepository jobs,
                          JobApplicationRepository applications,
                          JobViewMapper mapper) {
        this.currentUsers = currentUsers;
        this.students = students;
        this.jobs = jobs;
        this.applications = applications;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile() {
        return profileResponse(requireProfile());
    }

    @Transactional
    public StudentProfileResponse updateProfile(StudentProfileRequest request) {
        StudentProfile p = requireProfile();
        p.setRegisterNumber(clean(request.registerNumber()));
        p.setDepartment(clean(request.department()));
        p.setCgpa(request.cgpa());
        p.setGraduationYear(request.graduationYear());
        p.setSkills(clean(request.skills()));
        p.setPhone(clean(request.phone()));
        p.setResumeUrl(clean(request.resumeUrl()));
        return profileResponse(students.save(p));
    }

    @Transactional(readOnly = true)
    public List<JobDriveResponse> getOpenJobs() {
        StudentProfile p = requireProfile();
        return jobs.findByStatusOrderByCreatedAtDesc(JobStatus.OPEN).stream()
            .map(job -> mapper.job(
                job, isEligible(p, job),
                applications.existsByJobDrive_IdAndStudent_Id(job.getId(), p.getId())
            ))
            .toList();
    }

    @Transactional
    public ApplicationResponse apply(Long jobId) {
        StudentProfile p = requireProfile();
        JobDrive job = jobs.findById(jobId)
            .orElseThrow(() -> new IllegalArgumentException("Job drive not found"));
        if (!isEligible(p, job)) {
            throw new IllegalArgumentException(
                "Not eligible. Complete your profile and check CGPA or department."
            );
        }
        if (applications.existsByJobDrive_IdAndStudent_Id(jobId, p.getId())) {
            throw new IllegalArgumentException("You already applied for this drive");
        }
        JobApplication app = new JobApplication();
        app.setJobDrive(job);
        app.setStudent(p);
        app.setStatus(ApplicationStatus.APPLIED);
        return mapper.application(applications.save(app));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplications() {
        StudentProfile p = requireProfile();
        return applications.findByStudent_IdOrderByAppliedAtDesc(p.getId())
            .stream().map(mapper::application).toList();
    }

    @Transactional(readOnly = true)
    public StudentStats getStats() {
        Long id = requireProfile().getId();
        return new StudentStats(
            applications.countByStudent_Id(id),
            applications.countByStudent_IdAndStatus(id, ApplicationStatus.SHORTLISTED),
            applications.countByStudent_IdAndStatus(id, ApplicationStatus.INTERVIEW),
            applications.countByStudent_IdAndStatus(id, ApplicationStatus.SELECTED)
        );
    }

    private StudentProfile requireProfile() {
        User user = currentUsers.requireCurrentUser();
        return students.findByUser_Id(user.getId())
            .orElseThrow(() -> new IllegalStateException("Student profile not found"));
    }

    private boolean isEligible(StudentProfile p, JobDrive job) {
        if (job.getStatus() != JobStatus.OPEN ||
            job.getDeadline() == null ||
            job.getDeadline().isBefore(LocalDate.now())) return false;

        double cgpa = p.getCgpa() == null ? -1 : p.getCgpa();
        double minimum = job.getMinCgpa() == null ? 0 : job.getMinCgpa();
        if (cgpa < minimum) return false;

        String allowed = job.getEligibleDepartments();
        if (allowed == null || allowed.isBlank()) return true;
        if (p.getDepartment() == null || p.getDepartment().isBlank()) return false;

        return Arrays.stream(allowed.split(","))
            .map(String::trim)
            .anyMatch(item -> item.equalsIgnoreCase("ALL")
                || item.equalsIgnoreCase(p.getDepartment().trim()));
    }

    private StudentProfileResponse profileResponse(StudentProfile p) {
        return new StudentProfileResponse(
            p.getId(), p.getUser().getName(), p.getUser().getEmail(),
            p.getRegisterNumber(), p.getDepartment(), p.getCgpa(),
            p.getGraduationYear(), p.getSkills(), p.getPhone(), p.getResumeUrl()
        );
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
