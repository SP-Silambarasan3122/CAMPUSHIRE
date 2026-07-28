package com.campushire.service;

import com.campushire.dto.AdminDtos.*;
import com.campushire.dto.JobDtos.JobDriveResponse;
import com.campushire.model.*;
import com.campushire.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AdminService {
    private final UserRepository users;
    private final JobDriveRepository jobs;
    private final JobApplicationRepository applications;
    private final JobViewMapper mapper;

    public AdminService(UserRepository users, JobDriveRepository jobs,
                        JobApplicationRepository applications, JobViewMapper mapper) {
        this.users = users;
        this.jobs = jobs;
        this.applications = applications;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public AdminStats stats() {
        return new AdminStats(
            users.count(),
            users.countByRole(Role.STUDENT),
            users.countByRole(Role.COMPANY),
            jobs.count(),
            jobs.findByStatusOrderByCreatedAtDesc(JobStatus.OPEN).size(),
            applications.count(),
            applications.countByStatus(ApplicationStatus.SELECTED)
        );
    }

    @Transactional(readOnly = true)
    public List<UserSummary> users() {
        return users.findAll().stream().map(u -> new UserSummary(
            u.getId(), u.getName(), u.getEmail(), u.getRole(),
            u.isEnabled(), u.getCreatedAt()
        )).toList();
    }

    @Transactional(readOnly = true)
    public List<JobDriveResponse> jobs() {
        return jobs.findAllByOrderByCreatedAtDesc().stream()
            .map(job -> mapper.job(job, false, false)).toList();
    }
}
