package com.campushire.service;

import com.campushire.dto.JobDtos.*;
import com.campushire.model.*;
import org.springframework.stereotype.Component;

@Component
public class JobViewMapper {
    public JobDriveResponse job(JobDrive job, boolean eligible, boolean applied) {
        return new JobDriveResponse(
            job.getId(), job.getCompany().getId(), job.getCompany().getCompanyName(),
            job.getTitle(), job.getDescription(), job.getLocation(),
            job.getEmploymentType(), job.getMinCgpa(), job.getEligibleDepartments(),
            job.getRequiredSkills(), job.getDeadline(), job.getStatus(),
            job.getCreatedAt(), eligible, applied
        );
    }

    public ApplicationResponse application(JobApplication app) {
        return new ApplicationResponse(
            app.getId(), app.getJobDrive().getId(), app.getJobDrive().getTitle(),
            app.getJobDrive().getCompany().getCompanyName(), app.getStudent().getId(),
            app.getStudent().getUser().getName(), app.getStudent().getUser().getEmail(),
            app.getStudent().getRegisterNumber(), app.getStudent().getDepartment(),
            app.getStudent().getCgpa(), app.getStatus(), app.getRemarks(), app.getAppliedAt()
        );
    }
}
